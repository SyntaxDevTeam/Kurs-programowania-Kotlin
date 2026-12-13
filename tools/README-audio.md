# Generowanie nagrań lektorskich

Nagrania MP3 są przechowywane w `lektor/audio/` na gałęzi main, jako zwykłe pliki Git (nie GitHub Release). Generator przetwarza maksymalnie trzy lekcje równocześnie, w kolejności numerów. Domyślne ustawienia: Marek (pl-PL-MarekNeural), tempo +15% (około 25% szybciej względem -8%). Manifest zawiera sumy SHA-256 źródeł, ustawień i audio. Nie zmieniaj go ręcznie. Usunięcie tekstu nie usuwa automatycznie jego MP3.

## Lokalnie (Linux)

```bash
sudo apt install pipx ffmpeg git
pipx install edge-tts
pipx ensurepath
```

Po ponownym otwarciu terminala:

```bash
git clone https://github.com/SyntaxDevTeam/Kurs-programowania-Kotlin.git
cd Kurs-programowania-Kotlin
python3 tools/generate_audio.py --workers 3
git add lektor/audio/
git commit -m "Update course narration"
git push origin main
```

Do generowania poza repozytorium: `python3 tools/generate_audio.py --output "$HOME/Dokumenty/Kursy/Kotlin/audio"`.
Aby zmienić tempo: `--rate=+25%`. Opcja `--force` wymusza regenerację. Nie uruchamiaj równolegle kilku procesów generatora dla tego samego katalogu.

## GitHub Actions

Workflow Narracja kursu (MP3) uruchamia się po zmianie tekstów, ręcznie oraz raz dziennie jako mechanizm ponawiania. Wysyła poprawnie wygenerowane MP3 i manifest do main. Nie wykonuje force push. Jeśli main zmieni się w trakcie generowania, push może zostać odrzucony; następne uruchomienie ponowi pracę. Wymaga uprawnień contents: write i zezwolenia reguł gałęzi na push z GitHub Actions.

Git przechowuje także stare wersje MP3, więc repozytorium będzie rosło. Generator odrzuca pojedyncze pliki większe niż 95 MiB, poniżej limitu GitHub 100 MiB. Rozważ Git LFS, jeśli rozmiar repozytorium stanie się problemem.

edge-tts używa nieoficjalnego dostępu do usługi Microsoft Edge, wymaga internetu i może podlegać blokadom lub limitom. Przed publiczną dystrybucją sprawdź warunki użytkowania głosów; samo działanie narzędzia nie stanowi licencji na publikację nagrań. Oficjalną alternatywą jest Azure Speech.
