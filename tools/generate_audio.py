#!/usr/bin/env python3
"""Generate changed Kotlin narration files with up to three concurrent TTS jobs."""
import argparse
from concurrent.futures import ThreadPoolExecutor, as_completed
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import tempfile
import time

ROOT = Path(__file__).resolve().parents[1]
PATTERN = re.compile(r"^Lekcja_(\d+)_Tekst_dla_lektora\.txt$")
MAX_BYTES = 95 * 1024 * 1024


def digest(data):
    return hashlib.sha256(data).hexdigest()


def run(command, timeout):
    return subprocess.run(command, check=True, capture_output=True,
                          text=True, timeout=timeout)


def generate_with_progress(source, audio, target, voice, rate, attempt):
    command = ["edge-tts", "--voice", voice, f"--rate={rate}",
               "--file", str(source), "--write-media", str(audio)]
    print(f"[{target.name}] START próba {attempt}/3 | {source.stat().st_size} B tekstu",
          flush=True)
    started = last_growth = last_report = time.monotonic()
    previous_size = 0
    with tempfile.TemporaryFile() as diagnostics:
        with subprocess.Popen(command, stdout=diagnostics, stderr=diagnostics) as process:
            try:
                while process.poll() is None:
                    now = time.monotonic()
                    size = audio.stat().st_size if audio.exists() else 0
                    if size > previous_size:
                        previous_size = size
                        last_growth = now
                    elapsed = int(now - started)
                    idle = int(now - last_growth)
                    if now - last_report >= 10:
                        status = "odbieranie audio" if size else "oczekiwanie na pierwsze dane"
                        print(f"[{target.name}] {status} | {size / 1024:.1f} KiB | "
                              f"czas {elapsed}s | bez nowych danych {idle}s", flush=True)
                        last_report = now
                    if now - last_growth >= 120:
                        raise RuntimeError(f"Brak nowych danych audio przez {idle}s "
                                           f"(odebrano {size} B)")
                    if now - started >= 1800:
                        raise RuntimeError(f"Przekroczono limit czasu ({elapsed}s)")
                    time.sleep(1)
                if process.returncode:
                    diagnostics.seek(0)
                    detail = diagnostics.read().decode("utf-8", errors="replace")
                    raise RuntimeError(f"edge-tts exit={process.returncode}: {detail[-2000:]}")
            finally:
                if process.poll() is None:
                    process.terminate()
                    try:
                        process.wait(timeout=5)
                    except subprocess.TimeoutExpired:
                        process.kill()
                        process.wait()
    print(f"[{target.name}] ODEBRANO {audio.stat().st_size / 1024:.1f} KiB "
          f"w {time.monotonic() - started:.1f}s; walidacja FFmpeg", flush=True)


def synthesize(data, target, voice, rate):
    for attempt in range(1, 4):
        try:
            with tempfile.TemporaryDirectory(prefix="tts-") as directory:
                source = Path(directory) / "source.txt"
                audio = Path(directory) / "audio.mp3"
                source.write_text(data.decode("utf-8-sig"), encoding="utf-8")
                generate_with_progress(source, audio, target, voice, rate, attempt)
                if not 1024 < audio.stat().st_size < MAX_BYTES:
                    raise RuntimeError("Plik pusty lub przekracza limit rozmiaru.")
                run(["ffmpeg", "-nostdin", "-v", "error", "-xerror",
                     "-i", str(audio), "-map", "0:a:0", "-f", "null", "-"], 180)
                content = audio.read_bytes()
                # Atomically replace only after successful validation.
                with tempfile.NamedTemporaryFile(dir=target.parent, delete=False) as f:
                    temp_path = Path(f.name)
                    f.write(content)
                try:
                    os.replace(temp_path, target)
                finally:
                    temp_path.unlink(missing_ok=True)
                return digest(content)
        except (OSError, RuntimeError, subprocess.SubprocessError) as exc:
            detail = getattr(exc, "stderr", None) or str(exc)
            print(f"{target.name}: próba {attempt}/3: {detail[-600:]}", flush=True)
            if attempt == 3:
                raise
            time.sleep(10 * 2 ** (attempt - 1))


def save_state(path, state):
    tmp = path.with_suffix(".tmp")
    tmp.write_text(json.dumps(state, ensure_ascii=False, sort_keys=True, indent=2)
                   + "\n", encoding="utf-8")
    os.replace(tmp, path)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--source", type=Path, default=ROOT / "lektor")
    parser.add_argument("--output", type=Path, default=ROOT / "lektor" / "audio")
    parser.add_argument("--voice", default="pl-PL-MarekNeural")
    parser.add_argument("--rate", default="+15%")
    parser.add_argument("--workers", type=int, choices=(1, 2, 3), default=3)
    parser.add_argument("--force", action="store_true")
    args = parser.parse_args()
    args.output.mkdir(parents=True, exist_ok=True)
    state_path = args.output / "manifest.json"
    state = json.loads(state_path.read_text(encoding="utf-8")) if state_path.exists() else {}
    if not isinstance(state, dict):
        raise ValueError("Niepoprawny manifest")
    profile = json.dumps([1, args.voice, args.rate], separators=(",", ":")).encode()
    sources = {}
    for path in args.source.iterdir():
        match = PATTERN.fullmatch(path.name)
        if path.is_file() and match:
            number = int(match.group(1))
            if number in sources:
                raise ValueError(f"Powtórzony numer lekcji: {number}")
            sources[number] = path
    if not sources:
        raise RuntimeError("Nie znaleziono tekstów lektorskich")
    jobs, failures, skipped = {}, [], 0
    successful = 0
    print(f"START: {len(sources)} lekcji | {args.workers} workerów | "
          f"{args.voice} | tempo {args.rate}", flush=True)
    with ThreadPoolExecutor(max_workers=args.workers) as executor:
        for number, source in sorted(sources.items()):
            data = source.read_bytes()
            try:
                if not data.decode("utf-8-sig").strip():
                    raise ValueError("Pusty tekst")
            except ValueError as exc:
                failures.append(f"{source.name}: {exc}")
                continue
            target = args.output / f"Lekcja_{number:02d}.mp3"
            fingerprint = digest(profile + b"\0" + data)
            old = state.get(target.name, {})
            if (not args.force and old.get("source_sha256") == fingerprint
                    and target.is_file() and target.stat().st_size > 1024
                    and digest(target.read_bytes()) == old.get("audio_sha256")):
                print(f"POMINIĘTO {target.name}: aktualny", flush=True)
                skipped += 1
                continue
            print(f"KOLEJKA {source.name} -> {target.name}", flush=True)
            jobs[executor.submit(synthesize, data, target, args.voice, args.rate)] = (
                target, fingerprint, source.name)
        for future in as_completed(jobs):
            target, fingerprint, source = jobs[future]
            try:
                audio_hash = future.result()
                state[target.name] = {"source": source, "source_sha256": fingerprint,
                                      "audio_sha256": audio_hash,
                                      "voice": args.voice, "rate": args.rate}
                save_state(state_path, state)
                successful += 1
                print(f"GOTOWE {target.name} | {target.stat().st_size / 1024 / 1024:.2f} MiB", flush=True)
            except Exception as exc:
                failures.append(f"{target.name}: {exc}")
                print(f"BŁĄD {target.name}: {exc}", flush=True)
            completed = successful + skipped + len(failures)
            print(f"POSTĘP: {completed}/{len(sources)} ({completed / len(sources):.0%}) | "
                  f"nowe: {successful} | aktualne: {skipped} | błędy: {len(failures)}", flush=True)
    for failure in failures:
        print(f"BŁĄD {failure}", flush=True)
    print(f"Lekcje: {len(sources)}, pominięte: {skipped}, błędy: {len(failures)}", flush=True)
    return 1 if failures else 0


if __name__ == "__main__":
    raise SystemExit(main())
