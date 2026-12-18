# Poziom IV — Lekcja 8 (24) — Projekt etapowy: kompletny plugin Spigot

**Poziom:** IV — Praktyczne pluginy Spigot  
**Lekcja:** 8 z 8 w Poziomie IV (24 z 36 w całym kursie)  
**Temat:** projektowanie, implementacja, konfiguracja, uprawnienia, zdarzenia, scheduler, trwałe dane, testowanie i dokumentacja pluginu SimpleWarpX  
**Czas:** 150–180 minut (najlepiej dwa lub trzy spotkania)  
**Potrzebujesz:** IntelliJ IDEA, JDK 21, Gradle 9.3.0 lub Wrappera z lekcji 15, lokalnego serwera Spigot 1.21.11, klienta Minecraft Java Edition  
**Wymagana wiedza:** wszystkie dotychczasowe lekcje, w szczególności lekcje 15–23

---

## 1. Co dziś zbudujemy?

Gratulacje! To ostatnia lekcja Poziomu IV. Zaczynałaś od krótkich programów konsolowych, później tworzyłaś klasy i kolekcje, poznałaś Spigot API, napisałaś plugin Powitanie i rozbudowałaś go aż do zapisu danych.

Dzisiaj nie dopisujemy kolejnej funkcji do Powitanie. Stworzymy **osobny, samodzielny plugin SimpleWarpX**, który ma jasno określone zadanie: zarządzanie publicznymi punktami teleportacji.

Plugin będzie mógł istnieć na serwerze bez Powitanie. Wykorzystamy poznane już mechanizmy, ale połączymy je od początku w uporządkowany projekt. W następnej lekcji ten sam projekt przeniesiemy na Paper.

| Komenda | Działanie |
|---|---|
| /swx help | Pomoc dopasowana do uprawnień nadawcy. |
| /swx list | Wyświetla zatwierdzone warpy. |
| /swx go nazwa | Rozpoczyna opóźnioną teleportację. |
| /swx cancel | Anuluje własną oczekującą teleportację. |
| /swx set nazwa | Tworzy lub aktualizuje publiczny warp. |
| /swx delete nazwa | Trwale usuwa publiczny warp. |
| /swx reload | Odświeża konfigurację i komunikaty. |

Pełna nazwa komendy to /simplewarpx, a /swx jest aliasem. Używamy jednej komendy głównej, dzięki czemu nie zajmujemy popularnych nazw, takich jak /warp, które mogą być już używane przez inne pluginy.

**Wersja docelowa: SimpleWarpX 1.0.0.**

Nie musisz przepisywać całego projektu za jednym razem. Każdy etap ma osobną odpowiedzialność, a po każdym możesz sprawdzić, czy rozumiesz jego działanie. Dopiero po połączeniu wszystkich klas będziemy mogli skompilować kompletny plugin. Fragmenty Bukkit API nie są samodzielnymi programami Kotlin.

## 2. Najpierw wymagania, dopiero potem kod

Profesjonalne tworzenie pluginu zaczyna się od odpowiedzi na pytanie: **co nasz program ma robić, dla kogo i w jakich sytuacjach ma odmówić?**

Ustalmy wymagania:

- Gracz może wyświetlać listę warpów, teleportować się i anulować oczekiwanie.
- Osoba z dodatkowym uprawnieniem może zapisać albo usunąć punkt.
- Administrator może zmieniać opóźnienie i komunikaty bez restartowania całego serwera.
- Konsola może wyświetlać listę, usuwać warpy i przeładowywać ustawienia, ale nie może teleportować się ani zapisywać własnego położenia.
- Teleportacja domyślnie następuje po 3 sekundach przy 20 TPS, o ile gracz nie zmieni bloku, nie zostanie teleportowany przez inny mechanizm, nie umrze ani nie opuści serwera.
- Cel sprawdzamy przed zaplanowaniem zadania i ponownie przed teleportacją.
- Warp utworzony lub usunięty z powodzeniem pozostaje w zapisanym stanie po normalnym restarcie.
- Przy błędzie odczytu plugin nie nadpisuje starego pliku pustą konfiguracją.

Wersja pierwsza celowo nie zawiera ekonomii, prywatnych warpów, menu GUI, SQL, automatycznego ładowania chunków, wsparcia Folia ani komunikatów Adventure. Nie musimy dodawać wszystkiego, co umiemy. Każda funkcja powinna odpowiadać na rzeczywistą potrzebę tego projektu.

### Kryteria akceptacji

Kryterium akceptacji to sprawdzalny warunek, po którym uznamy funkcję za wykonaną. Na przykład „plugin przechowuje warpy” jest dosyć ogólnym wymaganiem. Konkretny test brzmi: po zapisaniu warpa rynek, potwierdzeniu sukcesu, zatrzymaniu i ponownym uruchomieniu serwera warp rynek jest widoczny na liście i dostępny, jeśli teren spełnia warunki teleportacji.

Projekt uznamy za zakończony, kiedy sprawdzimy przypadki sukcesu, niepoprawne argumenty, uprawnienia, cykl życia zadań, awarię zapisu i restart.

## 3. Etap pierwszy — przygotowanie samodzielnego projektu

W IntelliJ IDEA utwórz nowy projekt Kotlin/Gradle (lub szablon Bukkit zgodnie z lekcją 15). Nie zmieniaj nazwy ani zawartości projektu Powitanie. Nowy projekt ma swoją nazwę, pakiet, metadane oraz katalog danych.

| Pole | Wartość |
|---|---|
| Nazwa | SimpleWarpX |
| Group ID | pl.nauka |
| Pakiet | pl.nauka.simplewarpx |
| Wersja pluginu | 1.0.0 |
| Docelowe API | Spigot 1.21.11 |
| JDK | 21 |
| Gradle | 9.3.0 |

W ZIP znajdziesz niezależny układ projektu wraz z plikami build.gradle.kts i settings.gradle.kts. Archiwum nie zawiera jeszcze binarnych plików Wrappera. Jeśli masz działający Wrapper z projektu lekcji 15, skopiuj do nowego projektu gradlew, gradlew.bat i katalog gradle/wrapper. Sprawdź w gradle-wrapper.properties, czy dystrybucja to Gradle 9.3.0. Alternatywnie użyj zainstalowanego Gradle 9.3.0 i wygeneruj Wrapper:

```bash
gradle :wrapper --gradle-version 9.3.0
```

Nie używaj losowego pliku JAR pobranego z internetu zamiast Wrappera. W IntelliJ ustaw JDK 21 jako SDK i Gradle JVM, zaimportuj projekt Gradle i zaczekaj na synchronizację.

### settings.gradle.kts

```kotlin
rootProject.name = "SimpleWarpX"
```

### build.gradle.kts

```kotlin
plugins {
    kotlin("jvm") version "2.3.20"
    id("com.gradleup.shadow") version "9.3.0"
}

group = "pl.nauka"
version = "1.0.0"

repositories {
    mavenCentral()
    maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
}

dependencies {
    compileOnly("org.spigotmc:spigot-api:1.21.11-R0.1-SNAPSHOT")
    implementation(kotlin("stdlib"))
}

kotlin {
    jvmToolchain(21)
}

tasks.shadowJar {
    archiveClassifier.set("all")
}

tasks.build {
    dependsOn(tasks.shadowJar)
}
```

Zależności są takie same jak w lekcji 15. Spigot API jest dostarczane przez serwer w czasie działania pluginu, więc ustawiamy compileOnly. Bibliotekę standardową Kotlin trzeba zapewnić na serwerze — w tym projekcie Shadow dołącza ją do JAR-a z końcówką -all.jar. Nie pakujemy do niego całego Spigot API.

Utwórz też plik .gitignore, aby nie wysyłać katalogów build, .gradle, .idea i lokalnych danych serwera. W referencyjnym projekcie znajdziesz gotową wersję.

## 4. Etap drugi — dzielimy odpowiedzialności

Zamiast tworzyć jedną ogromną klasę zaprojektujemy pięć klas odpowiedzialnych za działanie pluginu i jeden mały model.

```text
SimpleWarpX
  | start, stop, konfiguracja, rejestracja
  |
  +-- WarpCommand  --------> WarpService <-------- WarpListener
      komendy i              logika warpow          zdarzenia
      uprawnienia                  |
                                   v
                               WarpStore
                           format i zapis danych
                                   |
                                   v
                               WarpPoint
                          model zapisanego miejsca
```

| Plik | Odpowiedzialność |
|---|---|
| SimpleWarpX.kt | Cykl życia pluginu i komunikaty. |
| WarpPoint.kt | Model punktu, porównanie bloku i walidacja nazwy. |
| WarpStore.kt | Odczyt, walidacja, serializacja oraz atomowy zapis pliku. |
| WarpService.kt | Aktualny stan, dodawanie, usuwanie i teleportacje. |
| WarpCommand.kt | Sprawdzenie uprawnień, argumenty, pomoc i podpowiedzi. |
| WarpListener.kt | Reakcja na ruch, teleportację, śmierć i wyjście gracza. |

Właścicielem aktywnej mapy warpów jest WarpService. Komenda nie czyta i nie zapisuje samodzielnie YAML. Listener nie tworzy własnej instancji serwisu — ma dostęp do tej samej instancji co komenda.

To ważna zasada: jeżeli dwa obiekty działają na tym samym stanie, nie twórzmy dwóch niezależnych map. Zamiast tego przekazujemy jedną instancję przez konstruktor. Poznałaś już kompozycję i taki sposób łączenia obiektów na Poziomie II. Teraz wykorzystujemy je w praktyce.

## 5. Etap trzeci — model WarpPoint i nazwa warpa

Zapisywany punkt powinien przechowywać wyłącznie potrzebne informacje. Zamiast trzymać obiekt World, zapamiętujemy UUID. Zamiast zapisywać żywy obiekt Player, zapamiętujemy położenie blokowe oraz obrót.

Utwórz plik WarpPoint.kt.

```kotlin
package pl.nauka.simplewarpx

import org.bukkit.Location
import java.util.UUID

internal data class WarpPoint(
    val worldId: UUID,
    val x: Int,
    val y: Int,
    val z: Int,
    val yaw: Float,
    val pitch: Float
) {
    companion object {
        fun from(location: Location): WarpPoint {
            return WarpPoint(
                checkNotNull(location.world).uid,
                location.blockX, location.blockY, location.blockZ,
                location.yaw, location.pitch
            )
        }
    }

    fun sameBlock(location: Location): Boolean {
        return location.world?.uid == worldId &&
            location.blockX == x && location.blockY == y && location.blockZ == z
    }
}

private val warpNamePattern = Regex("[a-z0-9_-]{1,24}")

internal fun warpName(raw: String): String? {
    val name = raw.lowercase()
    return name.takeIf { warpNamePattern.matches(it) }
}
```

from to funkcja w companion object. Dzięki niej możemy utworzyć punkt przez WarpPoint.from(player.location), bez powtarzania wszystkich pól w miejscach, które korzystają z lokalizacji.

sameBlock porównuje świat i współrzędne bloków, ale nie sprawdza yaw ani pitch. Wykorzystamy ją do sprawdzenia, czy gracz nadal stoi w tym samym bloku, w którym zlecił teleportację. Obracanie głowy i drobny ruch wewnątrz jednego bloku są dozwolone. Nie jest to mechanizm anulowania przy każdej zmianie współrzędnej ułamkowej — taką politykę można zaprojektować inaczej.

Nazwę warpa sprawdzamy w funkcji warpName. lowercase normalizuje wielkość liter, a takeIf zwraca nazwę, jeżeli spełnia wzorzec, lub null, jeśli nie spełnia.

### Samodzielny przykład Kotlin

```kotlin-run
private val pattern = Regex("[a-z0-9_-]{1,24}")

fun warpName(raw: String): String? {
    val name = raw.lowercase()
    return name.takeIf { pattern.matches(it) }
}

fun main() {
    println(warpName("Rynek"))
    println(warpName("spawn_2"))
    println(warpName("moj.warp"))
    println(warpName("dwa slowa"))
}
```

Wynik:

```text
rynek
spawn_2
null
null
```

Funkcję wywołamy zarówno przy tworzeniu i wyszukiwaniu warpa, jak i podczas wczytywania pliku. Dzięki temu reguła nazwy nie zostanie skopiowana w kilka miejsc z ryzykiem różnic. Przy odczycie dodatkowo wymagamy, aby nazwa w pliku była już zapisana w postaci znormalizowanej.

## 6. Etap czwarty — odczyt danych i magazyn warpów

Z lekcji 23 wiemy, że ustawień administratora nie powinniśmy mieszać z danymi użytkowników. SimpleWarpX zapisze warpy w pliku plugins/SimpleWarpX/warps.yml.

Przykładowy **schemat** danych:

```yaml
version: 1
warps:
  rynek:
    world-id: "a1b2c3d4-e5f6-4789-a123-b4567890cdef"
    x: 120
    y: 65
    z: -45
    yaw: 90.0
    pitch: 0.0
```

Identyfikator i współrzędne są przykładowe. Nie kopiuj ich do istniejącego serwera.

Tak jak w Powitanie stosujemy ograniczenia rozmiaru. Maksymalnie 128 publicznych warpów i dokument do 128 KiB (131072 bajtów). Zapis całej niewielkiej mapy YAML jest przejrzysty, ale nie będzie dobrym wyborem dla wszystkich dużych serwerów. W kolejnych poziomach poznamy bardziej rozbudowane sposoby przechowywania danych.

Utwórz WarpStore.kt.

```kotlin
package pl.nauka.simplewarpx

import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.nio.file.StandardOpenOption
import java.util.UUID

internal class WarpStore(private val file: Path) {
    companion object {
        const val MAX_WARPS = 128
        private const val MAX_BYTES = 128 * 1024
        private val FIELDS = setOf("world-id", "x", "y", "z", "yaw", "pitch")
    }

    // Glowny watek, podczas startu.
    fun load(): Map<String, WarpPoint> {
        val bytes = try {
            Files.newInputStream(file).use { it.readNBytes(MAX_BYTES + 1) }
        } catch (_: NoSuchFileException) {
            return emptyMap()
        }
        require(bytes.size <= MAX_BYTES) { "Plik warps.yml przekracza limit rozmiaru." }

        val text = Charsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString()
        val yaml = YamlConfiguration()
        yaml.loadFromString(text)
        require(yaml.getKeys(false) == setOf("version", "warps") &&
            yaml.isInt("version") && yaml.getInt("version") == 1
        ) { "Nieznany lub bledny format warps.yml." }

        val section = checkNotNull(yaml.getConfigurationSection("warps")) {
            "Brak sekcji warps."
        }
        val names = section.getKeys(false)
        require(names.size <= MAX_WARPS) { "Przekroczono limit warpow." }

        val points = mutableMapOf<String, WarpPoint>()
        for (name in names) {
            require(warpName(name) == name) { "Niepoprawna nazwa warpa: $name" }
            val s = checkNotNull(section.getConfigurationSection(name))
            require(s.getKeys(false) == FIELDS) { "Niepoprawne pola: $name" }
            val world = s.get("world-id") as? String ?: error("Brak world-id.")
            val uuid = UUID.fromString(world)
            require(uuid.toString() == world) { "Niepoprawne world-id." }
            val pitch = angle(s, "pitch")
            require(pitch in -90f..90f) { "Niepoprawny pitch." }

            points[name] = WarpPoint(
                uuid, coordinate(s, "x"), coordinate(s, "y"), coordinate(s, "z"),
                angle(s, "yaw"), pitch
            )
        }
        return points.toMap()
    }

    private fun coordinate(s: ConfigurationSection, key: String): Int {
        return s.get(key) as? Int ?: error("Niepoprawna wspolrzedna: $key")
    }

    private fun angle(s: ConfigurationSection, key: String): Float {
        val number = s.get(key) as? Number ?: error("Niepoprawny kat: $key")
        return number.toFloat().also {
            require(it.isFinite()) { "Kat musi byc skonczony." }
        }
    }

    // Glowny watek: przygotowanie tekstu YAML.
    fun serialize(points: Map<String, WarpPoint>): String {
        require(points.size <= MAX_WARPS)
        val yaml = YamlConfiguration()
        yaml.set("version", 1)
        val warps = yaml.createSection("warps")
        for ((name, p) in points) {
            require(warpName(name) == name)
            require(p.yaw.isFinite() && p.pitch.isFinite() && p.pitch in -90f..90f)
            val s = warps.createSection(name)
            s.set("world-id", p.worldId.toString())
            s.set("x", p.x)
            s.set("y", p.y)
            s.set("z", p.z)
            s.set("yaw", p.yaw.toDouble())
            s.set("pitch", p.pitch.toDouble())
        }

        val text = yaml.saveToString()
        require(text.toByteArray(Charsets.UTF_8).size <= MAX_BYTES)
        return text
    }

    // Watek roboczy: wylacznie I/O JDK, bez Bukkit API.
    fun writeAtomically(text: String) {
        val temp = Files.createTempFile(file.parent, "warps-", ".tmp")
        try {
            Files.writeString(temp, text, Charsets.UTF_8)
            FileChannel.open(temp, StandardOpenOption.WRITE).use { it.force(true) }
            Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
        } catch (e: Exception) {
            try {
                Files.deleteIfExists(temp)
            } catch (cleanup: Exception) {
                e.addSuppressed(cleanup)
            }
            throw e
        }
    }
}
```

Podobnie jak w poprzedniej lekcji rozpoznajemy brak pliku jako poprawną sytuację początkową, ale błędu odczytu nie traktujemy jako pustej bazy. Odczyt i walidacja odbywają się na głównym wątku przy starcie pluginu. Sprawdzamy ograniczoną liczbę bajtów, wersję formatu, sekcję, znormalizowane nazwy, UUID, całkowite współrzędne oraz skończone kąty.

serialize przyjmuje mapę, tworzy nową instancję YamlConfiguration i zwraca niezmienny tekst. Nie przechowujemy tej instancji konfiguracji pomiędzy zapisami. Podczas gry przygotowanie małego dokumentu odbywa się na głównym wątku. Operacje dyskowe w writeAtomically będą wykonywane przez pracownika asynchronicznego.

Przypomnij sobie z lekcji 23: zapisujemy pełny tekst do unikalnego pliku tymczasowego, zamykamy plik po force, następnie próbujemy atomowo zastąpić główny dokument. Jeśli system plików nie obsłuży wymaganej atomowej podmiany, zgłaszamy błąd. Nie próbujemy automatycznie nadpisać właściwego pliku w mniej bezpieczny sposób.

To nie jest gwarancja niezniszczalności danych podczas utraty zasilania czy uszkodzenia dysku. Nadal potrzebujemy kopii zapasowych. Podczas normalnego restartu wcześniej zatwierdzone dane powinny zostać zachowane.

## 7. Etap piąty — projektujemy logikę warpów

WarpService zarządza dwoma niezależnymi rodzajami stanu:

1. Zatwierdzoną mapą warpów, którą odtwarzamy z pliku.
2. Uchwytami czasowych zadań teleportacji dla poszczególnych graczy.

Pierwszy stan musi przetrwać restart. Drugi nie powinien — nie chcemy, aby po uruchomieniu serwera nagle wykonywała się stara teleportacja.

### Jak zapisać nowy warp bez utraty poprzedniej wersji?

Tworzymy nową migawkę przez dodanie pary nazwa do Punkt. Nie modyfikujemy mapy, która jest aktualnie zatwierdzona. Odczyt nadal korzysta ze starych danych.

```kotlin-run
fun main() {
    val points = mapOf("rynek" to 120)
    val next = points + ("las" to 40)
    println(points.keys.joinToString())
    println(next.keys.sorted().joinToString())
}
```

Wynik:

```text
rynek
las, rynek
```

W naszym serwisie zapisujący pracownik otrzyma tekst i ścieżkę do pliku, a kolejka przekaże wynik. Dopiero po sukcesie podmienimy całe points. Gdy operacja nie powiedzie się, stary stan pozostanie dostępny.

Jeden plik wymaga uporządkowania kolejnych migawek. Dlatego nie dopuszczamy drugiego zapisu podczas oczekiwania na pierwszy. Administrator otrzyma komunikat o zajętości i będzie mógł ponowić komendę po jej zakończeniu.

### Jak zaplanować teleportację?

Zadanie go przypomina mechanizm przypomnień z lekcji 22. Przed zleceniem pracy sprawdzamy nazwę, istnienie celu, brak drugiej teleportacji i jego dostępność. Następnie zapamiętamy blok, z którego gracz rozpoczął oczekiwanie.

Przebieg działania:

```text
/swx go rynek
    |
 sprawdz punkt i gracza
    |
 zaplanuj zadanie (np. 60 tickow)
    |
 +-- zmiana bloku, inny teleport, cancel, quit lub smierc
 |     -> anuluj zadanie
 |
 +-- minelo opoznienie
       -> usun uchwyt z mapy
       -> ponownie sprawdz gracza, uprawnienie, blok, punkt
       -> ponownie sprawdz bezpieczenstwo miejsca
       -> teleportuj albo odmow
```

Dlaczego sprawdzamy punkt dwukrotnie? Bo podczas oczekiwania administrator może go zmienić albo usunąć, chunk może zostać wyładowany, a inny gracz może postawić blok w miejscu docelowym.

Porównujemy aktualny punkt z migawką zapamiętaną przy zleceniu. Data class porównuje wartości pól. Jeśli aktualny punkt różni się lub został usunięty, anulujemy teleportację. Jeśli aktualny punkt jest identyczny, może zostać użyty. Nie jest to licznik wszystkich historycznych zmian punktu.

### Bezpieczeństwo miejsca docelowego

Stosujemy ostrożne ograniczenie edukacyjne z lekcji 21: dozwolone, pełne bloki podłoża, powietrze na nogi i głowę, załadowany świat oraz chunk, poprawną wysokość i granicę świata. Nie ładujemy automatycznie chunków. Zwróć uwagę, że nawet poprawne miejsce może później stać się niebezpieczne. Nie jest to pełny mechanizm analizy wszystkich zagrożeń w Minecraft ani gwarancja zachowania innych pluginów.

## 8. Kompletny WarpService.kt

To najdłuższa klasa w projekcie. Czytaj ją etapami: lista i modyfikacje warpów, planowanie teleportacji, sprawdzanie celu, zapis oraz zatrzymanie.

```kotlin
package pl.nauka.simplewarpx

import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerTeleportEvent
import org.bukkit.scheduler.BukkitTask
import java.util.UUID
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.logging.Level

internal class WarpService(private val plugin: SimpleWarpX) {
    private val store = WarpStore(plugin.dataFolder.toPath().resolve("warps.yml"))
    private var points = store.load()
    private val pending = mutableMapOf<UUID, BukkitTask>()
    private var receiver: BukkitTask? = null
    private var worker: BukkitTask? = null

    private val safeGround = setOf(
        Material.STONE, Material.COBBLESTONE, Material.GRASS_BLOCK,
        Material.DIRT, Material.OAK_PLANKS
    )

    fun names(): List<String> = points.keys.sorted()

    fun set(player: Player, raw: String) {
        val name = warpName(raw)
        if (name == null) {
            plugin.tell(player, "invalid-name")
            return
        }
        if (name !in points && points.size >= WarpStore.MAX_WARPS) {
            plugin.tell(player, "limit")
            return
        }

        val point = WarpPoint.from(player.location)
        if (safeTarget(point) == null) {
            plugin.tell(player, "unsafe")
            return
        }
        save(player, points + (name to point), "saved", name)
    }

    fun delete(sender: CommandSender, raw: String) {
        val name = warpName(raw)
        if (name == null) {
            plugin.tell(sender, "invalid-name")
            return
        }
        if (name !in points) {
            plugin.tell(sender, "missing", mapOf("name" to name))
            return
        }
        save(sender, points - name, "deleted", name)
    }

    fun list(sender: CommandSender) {
        val names = names()
        if (names.isEmpty()) {
            plugin.tell(sender, "empty")
        } else {
            // Ograniczona dlugosc jednej wiadomosci, maks. 128 nazw lacznie.
            for (part in names.chunked(10)) {
                plugin.tell(sender, "list", mapOf("names" to part.joinToString(", ")))
            }
        }
    }

    fun go(player: Player, raw: String) {
        val name = warpName(raw)
        if (name == null) {
            plugin.tell(player, "invalid-name")
            return
        }
        val expected = points[name]
        if (expected == null) {
            plugin.tell(player, "missing", mapOf("name" to name))
            return
        }
        val uuid = player.uniqueId
        if (uuid in pending) {
            plugin.tell(player, "already-waiting")
            return
        }
        if (player.isDead || safeTarget(expected) == null) {
            plugin.tell(player, "unsafe")
            return
        }

        val origin = WarpPoint.from(player.location)
        val seconds = plugin.config.getLong("teleport-delay-seconds", 3L).coerceIn(1L, 30L)

        val task = Bukkit.getScheduler().runTaskLater(plugin, Runnable {
            pending.remove(uuid)
            val online = Bukkit.getPlayer(uuid) ?: return@Runnable
            if (online !== player || online.isDead) return@Runnable
            if (!online.hasPermission("simplewarpx.use")) {
                plugin.tell(online, "no-permission")
                return@Runnable
            }
            if (!origin.sameBlock(online.location)) {
                plugin.tell(online, "moved")
                return@Runnable
            }

            // Nie teleportujemy do punktu zmienionego lub usunietego podczas oczekiwania.
            if (points[name] != expected) {
                plugin.tell(online, "changed")
                return@Runnable
            }

            val target = safeTarget(expected)
            if (target == null) {
                plugin.tell(online, "unsafe")
                return@Runnable
            }
            val ok = online.teleport(target, PlayerTeleportEvent.TeleportCause.PLUGIN)
            plugin.tell(online, if (ok) "teleported" else "teleport-failed", mapOf("name" to name))
        }, seconds * 20L)

        pending[uuid] = task
        plugin.tell(player, "waiting", mapOf("name" to name, "seconds" to seconds.toString()))
    }

    fun isWaiting(player: Player): Boolean = player.uniqueId in pending

    fun cancel(player: Player, reason: String? = null): Boolean {
        val task = pending.remove(player.uniqueId) ?: return false
        task.cancel()
        if (reason != null) plugin.tell(player, reason)
        return true
    }

    private fun safeTarget(p: WarpPoint): Location? {
        val world = Bukkit.getWorld(p.worldId) ?: return null
        if (p.y <= world.minHeight || p.y >= world.maxHeight - 1) return null
        if (!world.isChunkLoaded(Math.floorDiv(p.x, 16), Math.floorDiv(p.z, 16))) return null

        val target = Location(world, p.x + 0.5, p.y.toDouble(), p.z + 0.5, p.yaw, p.pitch)
        val border = world.worldBorder
        if (!border.isInside(target.clone().add(-0.49, 0.0, -0.49)) ||
            !border.isInside(target.clone().add(0.49, 0.0, 0.49))
        ) return null

        if (world.getBlockAt(p.x, p.y - 1, p.z).type !in safeGround) return null
        if (!world.getBlockAt(p.x, p.y, p.z).type.isAir) return null
        if (!world.getBlockAt(p.x, p.y + 1, p.z).type.isAir) return null
        return target
    }

    private fun save(
        sender: CommandSender, next: Map<String, WarpPoint>, success: String, name: String
    ) {
        if (receiver != null) {
            plugin.tell(sender, "busy")
            return
        }
        val text = try {
            store.serialize(next)
        } catch (e: Exception) {
            plugin.logger.log(Level.WARNING, "Nie mozna przygotowac danych warpow.", e)
            plugin.tell(sender, "save-error")
            return
        }

        val uuid = (sender as? Player)?.uniqueId
        val results = ConcurrentLinkedQueue<Result<Unit>>()
        val fileStore = store
        val scheduler = Bukkit.getScheduler()

        receiver = scheduler.runTaskTimer(plugin, Runnable {
            val result = results.poll() ?: return@Runnable
            receiver?.cancel()
            receiver = null
            worker = null

            val error = result.exceptionOrNull()
            if (error == null) {
                points = next
            } else {
                plugin.logger.log(Level.WARNING, "Zapis warps.yml nie powiodl sie.", error)
            }

            if (uuid != null && Bukkit.getPlayer(uuid) !== sender) return@Runnable
            if (error == null) plugin.tell(sender, success, mapOf("name" to name))
            else plugin.tell(sender, "save-error")
        }, 1L, 10L)

        worker = scheduler.runTaskAsynchronously(plugin, Runnable {
            val result = try {
                fileStore.writeAtomically(text)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
            results.add(result)
        })

        plugin.tell(sender, "saving")
    }

    fun stop() {
        pending.values.forEach { it.cancel() }
        pending.clear()
        if (receiver != null) plugin.logger.warning("Zatrzymanie podczas niepotwierdzonego zapisu.")
        receiver?.cancel()
        receiver = null
        worker?.cancel()
        worker = null
    }
}
```

### Lista i modyfikacje

names zwraca uporządkowaną alfabetycznie listę nazw, a nie mapę, którą inna klasa mogłaby zmienić. list dzieli nazwy na grupy po dziesięć, dzięki czemu pojedyncza wiadomość nie staje się niepotrzebnie długa.

set sprawdza nazwę, limit oraz cel. Aktualizacja istniejącej nazwy nie zwiększa liczby warpów, więc jest możliwa również przy osiągniętym limicie.

delete nie wymaga obiektu Player. Usunięcia punktu nie wykonujemy w określonym miejscu w świecie, dlatego może je zlecić również konsola. Sprawdzenie uprawnienia znajdzie się w obsłudze komendy.

### Opóźnienie i uchwyt

Domyślna wartość teleport-delay-seconds to 3, ograniczona przez coerceIn do przedziału 1–30. Przy 20 TPS trzy sekundy odpowiadają 60 tickom. Przy obciążonym serwerze upłynie więcej czasu rzeczywistego.

Nie używamy Thread.sleep. runTaskLater od razu oddaje BukkitTask, który umieszczamy w mapie pending pod UUID gracza. Jeżeli gracz zlecił już teleportację, nie tworzymy drugiego zadania.

W callbacku najpierw usuwamy uchwyt z mapy, sprawdzamy aktualnego gracza, jego sesję, stan życia i uprawnienie do teleportacji. W czasie oczekiwania uprawnienie może przecież zostać odebrane.

Potem sprawdzamy blok startowy i aktualny punkt. Dopiero teraz ponownie wywołujemy safeTarget i teleport. Boolean zwracany przez teleport informuje, czy serwer wykonał operację. Nie wysyłamy komunikatu sukcesu niezależnie od wyniku.

### Dlaczego usuwamy zadanie przed teleportacją?

Teleportacja sama wywołuje zdarzenie teleportacji. Listener będzie anulował zadania, kiedy gracz zostanie przeniesiony w inne miejsce. Gdybyśmy pozostawili uchwyt w mapie podczas własnej teleportacji, moglibyśmy zgłosić anulowanie własnej ukończonej operacji. Usunięcie go na początku callbacku rozwiązuje ten problem.

### Asynchroniczny zapis

Cała logika odczytu aktualnej mapy, serializacji YAML oraz zatwierdzenia stanu działa synchronicznie. runTaskAsynchronously wykonuje wyłącznie writeAtomically z przygotowanym tekstem; nie potrzebuje Bukkit API.

Timer odbierający rezultat odpyta kolejkę po jednym ticku, potem co dziesięć ticków. Nie oczekuje w blokującej pętli. Przypisuje nową mapę dopiero po sukcesie, a w razie błędu loguje wyjątek. Jeżeli gracz wyjdzie, udany zapis nadal zostanie zatwierdzony, choć stara sesja nie dostanie wiadomości.

stop anuluje wszystkie oczekujące teleportacje, timer odbioru i próbuje anulować pracownika zapisu. Nie zapisuje ponownie starej mapy przy wyłączeniu, gdyż potwierdzone zmiany znajdują się już w pliku. Rozpoczęta operacja dyskowa może nie zostać natychmiast przerwana; przed zatrzymaniem serwera czekamy na potwierdzenia. Nie wspieramy gorącego ponownego ładowania pluginu ani używania jednego pliku przez dwa procesy.

## 9. Etap szósty — zdarzenia i anulowanie teleportacji

Przy opóźnionej teleportacji komenda może się zakończyć wcześniej niż oczekiwanie. Gracz nadal porusza się po świecie. Listener musi móc anulować zaplanowane zadanie.

Nie modyfikujemy samego zdarzenia ruchu. Nie zatrzymujemy gracza w miejscu — pozwalamy mu normalnie chodzić, ale anulujemy oczekującą teleportację.

```kotlin
package pl.nauka.simplewarpx

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.entity.PlayerDeathEvent
import org.bukkit.event.player.PlayerMoveEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.event.player.PlayerTeleportEvent

internal class WarpListener(private val service: WarpService) : Listener {
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onMove(event: PlayerMoveEvent) {
        if (!service.isWaiting(event.player)) return
        val to = event.to ?: return
        val from = event.from
        if (from.world != to.world || from.blockX != to.blockX ||
            from.blockY != to.blockY || from.blockZ != to.blockZ
        ) {
            service.cancel(event.player, "moved")
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onTeleport(event: PlayerTeleportEvent) {
        // Wlasne zadanie usunelo uchwyt z mapy przed teleportacja.
        service.cancel(event.player, "moved")
    }

    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        service.cancel(event.player)
    }

    @EventHandler
    fun onDeath(event: PlayerDeathEvent) {
        service.cancel(event.entity)
    }
}
```

PlayerMoveEvent może być wywoływany często, również przy obrocie. Dlatego zaczynamy od szybkiego sprawdzenia isWaiting. Jeżeli gracz nie ma oczekującej teleportacji, nic więcej nie robimy. Nie czytamy pliku ani bloków świata w każdym zdarzeniu ruchu.

Porównujemy blockX, blockY, blockZ oraz świat. Jeżeli gracz przekroczy granicę bloku, anulujemy oczekiwanie. Powrót do poprzedniego bloku nie przywraca anulowanego zadania. Zmiana samego kierunku patrzenia nie anuluje.

PlayerTeleportEvent obsługujemy osobno. Ma własną listę handlerów, mimo że rozszerza zdarzenie ruchu. W praktyce nie chcemy polegać na tym, że listener ruchu otrzyma wszystkie zdarzenia teleportacji. Akceptowana inna teleportacja anuluje oczekiwanie, nawet jeśli prowadzi do tego samego bloku. Listener własnej ukończonej teleportacji nie znajdzie już uchwytu.

EventPriority.MONITOR pozwala obserwować końcowy stan zdarzenia po zwykłych priorytetach. ignoreCancelled oznacza, że metoda nie obsłuży zdarzenia już anulowanego. Na tym priorytecie nie anulujemy ani nie modyfikujemy zdarzenia Bukkit — zmieniamy tylko własne zaplanowane zadanie, zgodnie z założeniem poprawnie działających innych pluginów.

PlayerQuitEvent i PlayerDeathEvent usuwają zadanie bez wysłania kolejnego komunikatu. Wszystkie te zdarzenia wykonujemy w klasycznym modelu Spigot. Nasza mapa zleceń nie jest współdzielona z wątkiem zapisującym dane.

## 10. Etap siódmy — komendy, argumenty i uprawnienia

Przypomnijmy trzy uprawnienia:

| Uprawnienie | Domyślnie | Do czego służy |
|---|---|---|
| simplewarpx.use | Wszyscy | Podstawowy dostęp, lista, teleportacja, anulowanie. |
| simplewarpx.manage | Operator | Tworzenie, aktualizowanie i usuwanie warpów. |
| simplewarpx.reload | Operator | Przeładowanie ustawień. |

Każda podkomenda wymaga simplewarpx.use. Zarządzanie i reload wymagają dodatkowych uprawnień. Główna komenda ma również podstawowe uprawnienie w plugin.yml, ale sprawdzamy je jawnie w kodzie.

### Kompletny WarpCommand.kt

```kotlin
package pl.nauka.simplewarpx

import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.command.TabCompleter
import org.bukkit.entity.Player

internal class WarpCommand(
    private val plugin: SimpleWarpX,
    private val service: WarpService
) : CommandExecutor, TabCompleter {

    override fun onCommand(sender: CommandSender, command: Command,
        label: String, args: Array<out String>): Boolean {
        if (!sender.hasPermission("simplewarpx.use")) {
            plugin.tell(sender, "no-permission")
            return true
        }
        val sub = args.firstOrNull()?.lowercase() ?: "help"
        when (sub) {
            "help" -> {
                if (args.size > 1) return usage(sender)
                help(sender)
            }
            "list" -> {
                if (args.size != 1) return usage(sender)
                service.list(sender)
            }
            "go", "set" -> {
                if (sub == "set" && !sender.hasPermission("simplewarpx.manage")) return denied(sender)
                if (args.size != 2) return usage(sender)
                if (sender !is Player) return playerOnly(sender)
                if (sub == "go") service.go(sender, args[1])
                else service.set(sender, args[1])
            }
            "delete" -> {
                if (!sender.hasPermission("simplewarpx.manage")) return denied(sender)
                if (args.size != 2) return usage(sender)
                service.delete(sender, args[1])
            }
            "cancel" -> {
                if (args.size != 1) return usage(sender)
                if (sender !is Player) return playerOnly(sender)
                if (!service.cancel(sender, "cancelled")) plugin.tell(sender, "nothing-to-cancel")
            }
            "reload" -> {
                if (!sender.hasPermission("simplewarpx.reload")) return denied(sender)
                if (args.size != 1) return usage(sender)
                plugin.reloadConfig()
                plugin.tell(sender, "reloaded")
            }
            else -> return usage(sender)
        }
        return true
    }

    private fun denied(sender: CommandSender): Boolean {
        plugin.tell(sender, "no-permission")
        return true
    }

    private fun playerOnly(sender: CommandSender): Boolean {
        plugin.tell(sender, "player-only")
        return true
    }

    private fun usage(sender: CommandSender): Boolean {
        plugin.tell(sender, "usage")
        return true
    }

    private fun help(sender: CommandSender) {
        plugin.tell(sender, "help-list")
        if (sender is Player) {
            plugin.tell(sender, "help-go")
            plugin.tell(sender, "help-cancel")
            if (sender.hasPermission("simplewarpx.manage")) plugin.tell(sender, "help-set")
        }
        if (sender.hasPermission("simplewarpx.manage")) plugin.tell(sender, "help-delete")
        if (sender.hasPermission("simplewarpx.reload")) plugin.tell(sender, "help-reload")
    }

    override fun onTabComplete(sender: CommandSender, command: Command,
        alias: String, args: Array<out String>): List<String> {
        if (!sender.hasPermission("simplewarpx.use")) return emptyList()
        if (args.size == 1) {
            val options = mutableListOf("help", "list")
            if (sender is Player) {
                options.addAll(listOf("go", "cancel"))
                if (sender.hasPermission("simplewarpx.manage")) options.add("set")
            }
            if (sender.hasPermission("simplewarpx.manage")) options.add("delete")
            if (sender.hasPermission("simplewarpx.reload")) options.add("reload")
            return options.filter { it.startsWith(args[0], ignoreCase = true) }.sorted()
        }
        if (args.size == 2) {
            val sub = args[0].lowercase()
            if ((sub == "go" && sender is Player) ||
                (sub == "delete" && sender.hasPermission("simplewarpx.manage"))
            ) {
                return service.names().filter { it.startsWith(args[1], ignoreCase = true) }
            }
        }
        return emptyList()
    }
}
```

onCommand rozdziela pierwsze słowo przez when. Każda gałąź sprawdza liczbę argumentów. Dla go i set sprawdzamy, czy nadawca jest graczem. Dla set i delete sprawdzamy uprawnienie zarządzania, a dla reload uprawnienie przeładowania.

Ważne: ukrywanie nieuprawnionych komend w podpowiedziach nie zapewnia bezpieczeństwa. Gracz wciąż może wpisać komendę ręcznie. Dlatego osobno sprawdzamy uprawnienia w onCommand. Podpowiedzi i pomoc mają tylko poprawić wygodę, a nie zastąpić kontrolę dostępu.

onTabComplete zwraca dostępne podkomendy, a dla go i delete może podpowiadać aktualne zatwierdzone nazwy. Nie zwracamy null, aby w przypadkach bez przewidzianych podpowiedzi nie otrzymać domyślnej listy nicków graczy.

reload przeładowuje config.yml. Nie podmienia WarpService i nie odczytuje warps.yml. Nowe zlecenia teleportacji korzystają z nowych ustawień, a wcześniej zaplanowane zadania zachowują ustalone opóźnienie. Komunikaty są pobierane z aktualnej konfiguracji w chwili ich wysłania.

## 11. Etap ósmy — klasa główna SimpleWarpX

Mamy wszystkie potrzebne składniki. Połączymy je w klasie JavaPlugin.

```kotlin
package pl.nauka.simplewarpx

import org.bukkit.ChatColor
import org.bukkit.command.CommandSender
import org.bukkit.plugin.java.JavaPlugin
import java.util.logging.Level

class SimpleWarpX : JavaPlugin() {
    private var service: WarpService? = null

    override fun onEnable() {
        saveDefaultConfig()
        val loaded = try {
            WarpService(this)
        } catch (e: Exception) {
            logger.log(Level.SEVERE, "Nie mozna wczytac warps.yml. Plugin wylaczony; plik zachowany.", e)
            server.pluginManager.disablePlugin(this)
            return
        }

        service = loaded
        val handler = WarpCommand(this, loaded)
        val command = checkNotNull(getCommand("simplewarpx")) { "Brak komendy w plugin.yml" }
        command.setExecutor(handler)
        command.tabCompleter = handler
        server.pluginManager.registerEvents(WarpListener(loaded), this)
        logger.info("SimpleWarpX gotowy. Liczba warpow: ${loaded.names().size}")
    }

    override fun onDisable() {
        service?.stop()
        service = null
        logger.info("SimpleWarpX wylaczony.")
    }

    internal fun tell(sender: CommandSender, key: String,
        values: Map<String, String> = emptyMap()) {
        var text = config.getString("messages.$key") ?: "&cBrak komunikatu: $key"
        text = text.replace("{prefix}", config.getString("prefix") ?: "")
        for ((name, value) in values) {
            text = text.replace("{$name}", value)
        }
        sender.sendMessage(ChatColor.translateAlternateColorCodes('&', text))
    }
}
```

W onEnable przygotowujemy konfigurację, tworzymy jedną instancję WarpService i odczytujemy dane. Przy błędzie wczytania logujemy przyczynę, wyłączamy plugin i kończymy funkcję. Nie rejestrujemy komend oraz listenerów z niepoprawną mapą.

Jeśli odczyt się powiedzie, przekazujemy tę samą instancję do WarpCommand oraz WarpListener. Scheduler nie działa, dopóki gracz nie zleci teleportacji albo zapisu. W onDisable zwalniamy wszystkie własne zadania.

tell obsługuje wspólny sposób wysyłania komunikatów. Odczytuje tekst z config.yml, podstawia prefix i przekazane placeholdery, a potem tłumaczy kolory z &. Nie rozrzucamy powtarzających się tekstów i formatowania po komendach.

## 12. Etap dziewiąty — metadane i konfiguracja

### plugin.yml

Utwórz plik src/main/resources/plugin.yml. Nazwa klasy głównej musi odpowiadać pakietowi, a nazwy uprawnień odpowiadać tym kontrolowanym w kodzie.

```yaml
name: SimpleWarpX
version: '1.0.0'
main: pl.nauka.simplewarpx.SimpleWarpX
api-version: '1.21.11'
description: Edukacyjny plugin publicznych warpow

commands:
  simplewarpx:
    description: Zarzadzanie warpami i teleportacja
    aliases: [swx]
    usage: '/<command> help'
    permission: simplewarpx.use

permissions:
  simplewarpx.use:
    description: Dostep do listy i teleportacji
    default: true
  simplewarpx.manage:
    description: Tworzenie, aktualizowanie i usuwanie warpow
    default: op
  simplewarpx.reload:
    description: Przeladowanie ustawien pluginu
    default: op
```

### config.yml

W pliku src/main/resources/config.yml umieść wszystkie ustawienia i komunikaty.

```yaml
prefix: "&8[&bSimpleWarpX&8]&r "
# Czas w sekundach przy 20 TPS. Zakres: 1-30.
teleport-delay-seconds: 3

messages:
  no-permission: "{prefix}&cNie masz uprawnienia."
  player-only: "{prefix}&cTej komendy moze uzyc tylko gracz."
  usage: "{prefix}&eUzyj /swx help."
  invalid-name: "{prefix}&cNazwa: 1-24 znakow a-z, 0-9, _ lub -."
  limit: "{prefix}&cOsiagnieto limit 128 warpow."
  unsafe: "{prefix}&cCel jest niedostepny lub nie spelnia warunkow bezpieczenstwa."
  missing: "{prefix}&cWarp {name} nie istnieje."
  saving: "{prefix}&7Trwa zapis danych..."
  busy: "{prefix}&eInny zapis w toku. Sprobuj ponownie."
  save-error: "{prefix}&cZapis nie powiodl sie. Sprawdz konsole."
  saved: "{prefix}&aZapisano warp {name}."
  deleted: "{prefix}&aUsunieto warp {name}."
  empty: "{prefix}&7Nie ma zadnych warpow."
  list: "{prefix}&fWarpy: {names}"
  waiting: "{prefix}&eTeleportacja do {name} za okolo {seconds} s przy 20 TPS. Nie zmieniaj bloku."
  already-waiting: "{prefix}&eMasz juz oczekujaca teleportacje."
  moved: "{prefix}&cTeleportacja anulowana z powodu ruchu lub innej teleportacji."
  changed: "{prefix}&cWarp zostal zmieniony lub usuniety. Sprobuj ponownie."
  cancelled: "{prefix}&eAnulowano teleportacje."
  nothing-to-cancel: "{prefix}&7Nie masz oczekujacej teleportacji."
  teleported: "{prefix}&aTeleportowano do warpa {name}."
  teleport-failed: "{prefix}&cSerwer nie wykonal teleportacji."
  reloaded: "{prefix}&aPrzeladowano ustawienia."
  help-list: "&7/swx list &8- &flista warpow"
  help-go: "&7/swx go <nazwa> &8- &fteleportacja"
  help-cancel: "&7/swx cancel &8- &fanulowanie teleportacji"
  help-set: "&7/swx set <nazwa> &8- &futworzenie lub aktualizacja"
  help-delete: "&7/swx delete <nazwa> &8- &fusuwanie"
  help-reload: "&7/swx reload &8- &fprzeladowanie ustawien"
```

Odszukaj klucze wiadomości zawierające placeholdery {name}, {seconds} oraz {names}. Każdy ma określone znaczenie. Nie wszystkie komunikaty otrzymują te same dane. Zmieniając ich treść, zachowaj takie placeholdery, które są przekazywane w danym miejscu kodu.

Administrator może ustawić teleport-delay-seconds. Program odczytuje wartość liczbową i ogranicza ją do 1–30. W razie braku poprawnej liczby posługuje się wartością domyślną zgodnie z mechanizmem konfiguracji Bukkit. Gdy wpisze 0, otrzyma jedną sekundę, a gdy wpisze 1000, otrzyma trzydzieści. Nie uruchamiamy teleportacji natychmiast ani nie tworzymy zadań z nieograniczonym oczekiwaniem.

## 13. Kompletna struktura projektu

```text
SimpleWarpX/
├── .gitignore
├── README.md
├── settings.gradle.kts
├── build.gradle.kts
└── src/main/
    ├── kotlin/pl/nauka/simplewarpx/
    │   ├── SimpleWarpX.kt
    │   ├── WarpCommand.kt
    │   ├── WarpListener.kt
    │   ├── WarpPoint.kt
    │   ├── WarpService.kt
    │   └── WarpStore.kt
    └── resources/
        ├── plugin.yml
        └── config.yml
```

**Projekt do pobrania:** [24_simplewarpx.zip](../projekty/24_simplewarpx.zip).

To niezależny projekt Gradle z kompletem źródeł, zasobów, ustawień budowania i README. Nie zawiera danych serwera, gotowego JAR-a ani binarnego Wrappera. Przygotuj Wrapper zgodnie z sekcją 3 lub użyj zainstalowanego Gradle 9.3.0. Nie musisz kopiować żadnego kodu Powitanie.

Najważniejszą różnicą w porównaniu z wcześniejszymi archiwami referencyjnymi jest to, że teraz masz pełną konfigurację projektu, a nie tylko src przeznaczone do istniejącego szablonu Powitanie.

## 14. Budujemy i instalujemy plugin

W konsoli projektu z Wrapperem wykonaj:

Linux/macOS:

```bash
./gradlew clean build
```

Windows (PowerShell):

```powershell
.\gradlew.bat clean build
```

Jeżeli używasz zainstalowanego Gradle 9.3.0:

```bash
gradle clean build
```

Po poprawnym zakończeniu odnajdź w build/libs plik SimpleWarpX-1.0.0-all.jar, czyli wynik Shadow z biblioteką standardową Kotlina.

Zatrzymaj własny serwer testowy, skopiuj JAR do plugins i uruchom ponownie. Nie musisz usuwać Powitanie, gdyż oba pluginy mają inne nazwy i komendy. Na testach wygodniej może być użyć osobnego katalogu serwera, aby odróżnić ich działanie.

Jeśli wszystko działa, w logu powinna pojawić się informacja SimpleWarpX gotowy wraz z liczbą zapisanych warpów. Sprawdź utworzenie plugins/SimpleWarpX/config.yml. Plik warps.yml powstanie dopiero po pierwszym udanym zapisie.

Jeśli widzisz błąd kompilacji, wejdź w jego pierwsze wystąpienie i sprawdź nazwę pliku oraz wiersz. Jeśli błąd pojawia się przy uruchomieniu, odczytaj stack trace, zweryfikuj nazwę klasy głównej, plugin.yml, wersję JDK oraz to, czy zainstalowano JAR z Kotlin runtime. Nie rozwiązuj problemów przez losowe aktualizowanie wszystkich zależności.

## 15. Testujemy projekt — przypadki poprawne i uprawnienia

Wszystkie dalsze testy wykonujemy na lokalnym serwerze. Przygotuj dwa bezpieczne miejsca w załadowanych chunkach, na przykład na kamieniu lub ziemi, z wolnym miejscem na stopy i głowę.

### Próba A — pierwszy warp i lista

1. Jako operator wpisz /swx list. W nowym projekcie lista jest pusta.
2. Stań w pierwszym miejscu i użyj /swx set Rynek.
3. Poczekaj na komunikat Zapisano warp rynek.
4. Przejdź do drugiego miejsca i zapisz /swx set port.
5. Użyj /swx list. Lista ma zawierać port i rynek.
6. Sprawdź warps.yml w katalogu danych SimpleWarpX. Version ma wartość 1, a sekcja warps zawiera dwa rekordy.

Przetestuj także /swx set z kropką, nazwą dłuższą niż 24 znaki lub brakiem argumentu. Program powinien odmówić. Niepoprawny zapis nie powinien pojawić się w pliku.

### Próba B — kontrola uprawnień

W bezpiecznym środowisku testowym użyj drugiego konta bez OP albo tymczasowo odbierz swoje uprawnienie operatora z konsoli. Użyj /swx help i sprawdź podpowiedzi klawiszem Tab.

Zwykły gracz może zobaczyć listę, teleportować się i anulować zlecenie. Nie powinien tworzyć, usuwać ani przeładowywać przez komendę. Spróbuj wpisać te polecenia ręcznie — nie wystarczy brak podpowiedzi. Przywróć dostęp operatorski z konsoli potrzebny w dalszych testach.

W konsoli wpisz swx list, swx go rynek, swx set rynek, swx delete nieistniejacy oraz swx reload. Lista i reload powinny być dostępne przy odpowiednich uprawnieniach. go i set wymagają gracza. delete może działać z konsoli, ale w tej próbie wybraliśmy nieistniejący warp, aby niczego nie usunąć.

## 16. Testujemy scheduler i zdarzenia

### Próba C — udana teleportacja i anulowanie

Stań przed próbą w innym bezpiecznym, załadowanym miejscu. Wpisz /swx go rynek. Poczekaj bez zmiany bloku. Po 60 tickach (około 3 sekund przy normalnych 20 TPS) powinna nastąpić teleportacja.

Zleć kolejną teleportację i szybko wpisz /swx cancel. Następnie odczekaj dłużej niż ustawiony okres — teleportacja nie powinna nastąpić. Powtórne cancel powinno zgłosić brak oczekującego zadania.

Zleć go dwa razy przed upływem opóźnienia. Drugi raz powinien zostać odrzucony. Po wykonaniu lub anulowaniu pierwszego można zaplanować następne.

### Próba D — zdarzenia

Wykonaj osobne zlecenia i sprawdź:

| Czynność w trakcie oczekiwania | Oczekiwany wynik |
|---|---|
| Obracanie głowy bez zmiany bloku | Teleportacja może się wykonać. |
| Przejście do sąsiedniego bloku | Anulowanie. |
| Przeniesienie inną komendą teleportacji | Anulowanie. |
| Rozłączenie gracza | Zadanie usunięte; po ponownym logowaniu brak teleportacji. |
| Śmierć gracza (tylko na kopii lokalnego serwera, bez cennych przedmiotów) | Zadanie usunięte; po odrodzeniu brak teleportacji. |

Jeśli chcesz mieć więcej czasu na próbę, ustaw teleport-delay-seconds na 10 w config.yml i użyj /swx reload przed zleceniem. Możesz potwierdzić, że reload nie wpływa na już oczekujące zadanie.

### Próba E — zmiana stanu w trakcie oczekiwania

Zleć teleportację do rynek z ustawionym dłuższym opóźnieniem. Za pomocą drugiego uprawnionego gracza albo konsoli usuń warp i poczekaj na potwierdzenie zapisu przed wykonaniem teleportacji. Oczekujemy odmowy z informacją, że punkt się zmienił. Odtwórz warp po próbie.

Przy innej próbie nie zmieniaj rekordu, ale na lokalnym serwerze umieść pełny blok w miejscu docelowym na wysokości stóp lub głowy przed upływem opóźnienia. Jeśli drugi test dostępności odrzuci miejsce, gracz nie zostanie tam przeniesiony. Przywróć bezpieczne miejsce.

## 17. Testujemy trwałość i reakcje na błędy

### Próba F — zapis i restart

Zapisz lub zaktualizuj rynek i port. Poczekaj na potwierdzenia. Zatrzymaj serwer komendą stop i uruchom ponownie. Sprawdź /swx list. Oba punkty powinny istnieć. Jeśli chunk jest niezaładowany, odwiedź jego okolice przed próbą go; nie myl odmowy teleportacji z utratą danych.

Użyj /swx delete port i poczekaj na potwierdzenie. Zrestartuj serwer. Port nie powinien pojawiać się na liście lub w podpowiedziach, a rynek ma pozostać. Utwórz też dwa warpy w krótkim odstępie czasu. Jeśli drugi zapis został odrzucony z powodu trwającej operacji, powtórz go po sukcesie pierwszego. Żaden zaakceptowany zapis nie powinien zniknąć.

### Próba G — błędne dane

Na lokalnym serwerze zatrzymaj plugin przez normalne zatrzymanie całego serwera. Wykonaj kopię warps.yml poza katalogiem danych. W kopii testowej zmień version z 1 na 99, zapisz i uruchom. Plugin ma przerwać włączenie z informacją w konsoli, zachowując dokument bez podmieniania go na pustą mapę. Przywróć działający plik po zatrzymaniu serwera.

Możesz powtórzyć test z niepoprawną współrzędną, ale nie testuj tego na rzeczywistych danych graczy.

### Próba H — kontrolowany błąd zapisu

Wykorzystaj taki sam sposób jak w lekcji 23. Tylko na kopii lokalnego testowego serwera, przy działającym pluginie, odłóż warps.yml pod nazwą warps-test-kopia.yml i utwórz pusty katalog o nazwie warps.yml. Nie wykonuj reload danych.

Zleć zmianę punktu, np. /swx set rynek w innym bezpiecznym miejscu. Gdy próba atomowej podmiany pliku na katalog się nie powiedzie, oczekuj informacji o błędzie i zachowania starego punktu w pamięci. Usuń wyłącznie pusty katalog testowy warps.yml i przywróć plik z kopii. Zleć ponownie zmianę po odebraniu błędu. Nie używaj tej próby na serwerze produkcyjnym.

## 18. Dokumentujemy projekt i przygotowujemy go do kolejnego poziomu

README projektu ma pomóc innej osobie zbudować, zainstalować i używać pluginu. Nie musi być długą reklamą. Powinien zawierać:

- Co robi SimpleWarpX i dla jakiej platformy powstał.
- Wymagania JDK, API i Gradle.
- Instrukcję budowania i wskazanie właściwego JAR-a.
- Tabelę komend, uprawnień i nadawców.
- Opis katalogu danych i kopii zapasowych.
- Znane ograniczenia: załadowane chunki, konserwatywne sprawdzanie celu, limit rekordów, jeden zapis naraz, brak hot reloadu i brak potwierdzonego wsparcia Folia.

Gotowy README znajduje się w ZIP. Przeczytaj go po zbudowaniu projektu i sprawdź, czy inna osoba mogłaby według instrukcji zainstalować plugin.

Kod można opublikować w swoim repozytorium po sprawdzeniu .gitignore oraz zasad licencji. Nie dodawaj danych graczy, całego serwera, wygenerowanego JAR-a do kodu źródłowego ani konfiguracji zawierającej prywatne informacje. Nie deklaruj kompatybilności z serwerami, których nie przetestowałaś.

SimpleWarpX został zaprojektowany pod Spigot API. Następna lekcja pokaże migrację na Paper: będziemy mogli porównać, co zmienia sama zależność oraz silnik, a co wymaga zmiany kodu. Nie używamy jeszcze żadnych funkcji dostępnych wyłącznie w Paper.

## 19. Typowe błędy

| Objaw | Przykładowa przyczyna | Co sprawdzić? |
|---|---|---|
| Plugin nie włącza się | Błędna klasa main, YAML lub brak runtime Kotlin | plugin.yml, log, właściwy JAR. |
| Warp nie zostaje zapisany | Niepoprawna nazwa, limit, niedostępny cel lub I/O | Komunikat, konsola, warps.yml i uprawnienia. |
| /swx go blokuje grę | Thread.sleep lub blokujące oczekiwanie dodane do kodu | Nieblokujące zadanie runTaskLater. |
| Każdy obrót anuluje teleportację | Porównanie całych Location zamiast bloków | Porównanie świata i blockX/Y/Z. |
| Własny teleport powoduje anulowanie | Zadanie pozostało w pending podczas teleport | Usunięcie uchwytu przed teleportacją. |
| Nieuprawniony gracz usuwa warp | Ukryto podpowiedź, ale nie sprawdzono uprawnienia | Sprawdzenie onCommand. |
| Część warpów znika po zapisie | Równoległe migawki nadpisują plik | Jeden zapis naraz. |
| Po błędnym odczycie dane znikają | Błąd potraktowany jako pusta mapa | Przerwanie startu bez zapisu. |

## 20. Zadania do samodzielnego wykonania

Projekt referencyjny jest bazą do ćwiczeń. Najpierw uruchom wersję 1.0.0 i sprawdź opisane próby. Następnie pracuj na kopii kodu.

### Zadanie 1 — nazwij punkt (łatwe)

Napisz samodzielną funkcję normalizującą nazwę warpa według reguły z projektu. Sprawdź napisy Rynek, DOM_1, a-b, znak kropki oraz nazwę o 25 znakach. Wypisz wyniki.

### Zadanie 2 — wybór odpowiedzialności (łatwe)

Wskaż klasę odpowiedzialną za: odczyt YAML, sprawdzenie uprawnienia do usunięcia, anulowanie przy ruchu, sprawdzenie bezpiecznego celu, rejestrację listenerów oraz przechowywanie UUID świata w modelu.

### Zadanie 3 — ustawienia (łatwe)

Zmień config.yml, aby teleportacja trwała około pięciu sekund przy 20 TPS. Przeładuj konfigurację. Ile ticków oznacza to dla nowej teleportacji? Jak zachowa się już aktywne zadanie? Sprawdź wartości 0 i 40, a po próbach przywróć domyślną.

### Zadanie 4 — test bezpieczeństwa (średnie)

Zapisz warp, a następnie zmień jego podłoże lub umieść blok na wysokości głowy. Spróbuj teleportacji. Przywróć poprawny teren i spróbuj ponownie. Wyjaśnij, dlaczego samo istnienie wpisu w pliku nie może gwarantować dostępności celu.

### Zadanie 5 — szczegóły warpa (średnie)

Dodaj /swx info nazwa dla każdego nadawcy z podstawowym uprawnieniem. Wyświetl nazwę, UUID świata oraz współrzędne zatwierdzonego punktu. Nie próbuj ładować świata tylko w celu wyświetlenia informacji. Dodaj pomoc, podpowiedzi i komunikat dla błędnej nazwy lub nieistniejącego warpa. Nie udostępniaj całej modyfikowalnej mapy.

### Zadanie 6 — anulowanie przy każdej zmianie pozycji (średnie)

Zmień regułę anulowania tak, aby nawet ruch wewnątrz tego samego bloku anulował teleportację, ale obracanie głowy nadal było dozwolone. Porównuj dokładne współrzędne x, y, z oraz świat w zdarzeniu ruchu. Pamiętaj, by zaktualizować również końcowe sprawdzenie pozycji przed teleportacją. Nie zastępuj tego porównaniem całej Location.

### Zadanie 7 — zmiana limitu (trudniejsze)

W kopii projektu ustaw limit trzech warpów. Dopilnuj spójności odczytu, serializacji, sprawdzania przed zapisem oraz komunikatu. Utwórz trzy warpy, spróbuj dodać czwarty, zaktualizuj istniejący i usuń jeden przed dodaniem następnego. Wyjaśnij, dlaczego zmniejszenie limitu może uniemożliwić odczyt wcześniej większej bazy. Użyj pustego testowego katalogu danych.

### Zadanie 8 — zaliczenie Poziomu IV: SimpleWarpX 1.0.1

Połącz polecenie info z wybraną polityką ruchu, zaktualizuj wersję w plugin.yml i build.gradle.kts oraz uzupełnij README. Zbuduj plugin, przejdź przez próby A–H, zapisz wyniki (oczekiwane i rzeczywiste), wykonaj restart i kopię zapasową. Udokumentuj ewentualne nieudane próby wraz z przyczyną.

Zaliczenie nie oznacza jedynie uzyskania JAR-a — chodzi o zrozumienie, potwierdzenie działania i umiejętność diagnozy własnego projektu.

## 21. Mini-test

1. Dlaczego SimpleWarpX nie potrzebuje Powitanie na serwerze?
2. Która klasa posiada zatwierdzoną mapę warpów?
3. Dlaczego komenda i listener otrzymują tę samą instancję WarpService?
4. Dlaczego nazwa warpa nie może zawierać kropki?
5. Czym różnią się config.yml i warps.yml?
6. Co oznacza default: op przy uprawnieniu?
7. Dlaczego brak podpowiedzi komendy nie jest zabezpieczeniem?
8. Ile ticków odpowiada trzem sekundom przy 20 TPS?
9. Dlaczego sprawdzamy dostępność celu ponownie przed teleportacją?
10. Dlaczego usuwamy uchwyt zadania przed własnym teleportem?
11. Jaką pracę można przenieść poza główny wątek przy zapisie i kiedy wolno zmienić mapę?
12. Co powinien zrobić plugin, gdy nie może poprawnie odczytać istniejącego pliku?

## 22. Odpowiedzi i przykładowe rozwiązania

### Zadanie 1 — nazwa

```kotlin-run
fun normalize(raw: String): String? =
    raw.lowercase().takeIf { Regex("[a-z0-9_-]{1,24}").matches(it) }

fun main() {
    for (name in listOf("Rynek", "DOM_1", "a-b", ".", "a".repeat(25))) {
        println(normalize(name))
    }
}
```

Wynik: rynek, dom_1, a-b, null, null.

### Zadanie 2 — odpowiedzialność

WarpStore odczytuje YAML. WarpCommand kontroluje uprawnienie. WarpListener reaguje na ruch. WarpService sprawdza cel. SimpleWarpX rejestruje listenery. WarpPoint przechowuje UUID świata.

### Zadanie 3 — ustawienia

teleport-delay-seconds: 5 oznacza 100 ticków. Reload wpływa na nowe zadania; już zaplanowane zachowują poprzednie opóźnienie. Wartość 0 zostanie ograniczona do 1, a 40 do 30. Po próbie przywróć 3.

### Zadanie 4 — bezpieczeństwo

Zapisany punkt to informacja o miejscu w określonej chwili. Zmiana terenu może spowodować odmowę podczas ponownego sprawdzenia. Poprawne przywrócenie miejsca powinno umożliwić teleportację, jeśli pozostałe warunki również są spełnione.

### Zadanie 5 — szczegóły

Dodaj do WarpService metodę, która korzysta z istniejącej funkcji walidacji:

```kotlin
fun info(sender: CommandSender, raw: String) {
    val name = warpName(raw)
    if (name == null) {
        plugin.tell(sender, "invalid-name")
        return
    }
    val p = points[name]
    if (p == null) {
        plugin.tell(sender, "missing", mapOf("name" to name))
        return
    }
    plugin.tell(sender, "info", mapOf(
        "name" to name,
        "world" to p.worldId.toString(),
        "x" to p.x.toString(),
        "y" to p.y.toString(),
        "z" to p.z.toString()
    ))
}
```

Do when w WarpCommand dodaj:

```kotlin
"info" -> {
    if (args.size != 2) return usage(sender)
    service.info(sender, args[1])
}
```

Metoda onCommand sprawdza już simplewarpx.use. Uzupełnij config.yml:

```yaml
  info: "{prefix}&f{name}: {world}, X={x}, Y={y}, Z={z}"
  help-info: "&7/swx info <nazwa> &8- &fszczegoly warpa"
```

Dodaj help-info do pomocy dostępnej wszystkim, info do podstawowych podpowiedzi, a w warunku podpowiadania drugiego argumentu uwzględnij także sub == "info". Nie musisz pobierać obiektu World — wystarczy zapisany UUID.

### Zadanie 6 — dokładna pozycja

W WarpListener zmień porównywanie koordynatów:

```kotlin
if (from.world != to.world || from.x != to.x ||
    from.y != to.y || from.z != to.z
) {
    service.cancel(event.player, "moved")
}
```

To wpływa na zdarzenia ruchu. Zamiast zapamiętać origin typu WarpPoint w metodzie go, zapamiętaj kopię Location na głównym wątku:

```kotlin
val origin = player.location.clone()
```

W callbacku zamiast origin.sameBlock użyj:

```kotlin
val now = online.location
if (origin.world != now.world || origin.x != now.x ||
    origin.y != now.y || origin.z != now.z
) {
    plugin.tell(online, "moved")
    return@Runnable
}
```

Obiekt Location jest używany tutaj tylko w synchronicznym zadaniu. Nie przekazujemy go do pracownika zapisującego plik. Zaktualizuj tekst waiting, README i próby testowe — zmieniła się polityka ruchu.

### Zadanie 7 — limit

Zmień MAX_WARPS w WarpStore na 3. Metody load i serialize oraz sprawdzanie w WarpService używają tej samej stałej. Zaktualizuj wartość w komunikacie limit w config.yml oraz opis w README. Jeśli masz istniejący plik z czterema warpami, plugin powinien odmówić wczytania go przy nowym limicie. Nie usunie automatycznie czwartego warpa. W prawdziwym projekcie zmiana ograniczenia wymaga uwzględnienia już zapisanych danych.

### Zadanie 8 — kryteria zaliczenia

Wersja 1.0.1 uruchamia się na testowym Spigot 1.21.11, wykonuje wszystkie potrzebne komendy, respektuje uprawnienia, anuluje zadania zgodnie z przyjętą polityką i zachowuje tylko potwierdzone zmiany po normalnym restarcie. Odmowa lub błąd zapisu nie mogą być sygnalizowane jako sukces. README odpowiada rzeczywistemu działaniu.

### Mini-test — odpowiedzi

1. Ma własne klasy, komendy, dane i build Gradle, bez zależności od Powitanie.
2. WarpService.
3. Dzięki temu działają na tym samym stanie i tych samych uchwytach.
4. Kropka jest separatorem ścieżek konfiguracji Bukkit; stosujemy nazwę zgodną z ustalonym wzorcem.
5. Config to ustawienia, warps to zapisane miejsca.
6. Uprawnienie jest domyślnie dostępne operatorom.
7. Polecenie można wpisać ręcznie; potrzebna jest kontrola w obsłudze komendy.
8. 60.
9. Teren, dostępność świata i punkt mogły się zmienić.
10. Aby listener własnej teleportacji nie anulował już wykonywanego zadania.
11. Operacje plikowe; pamięć zatwierdzamy synchronicznie po pomyślnym zapisie.
12. Przerwać włączanie, zalogować błąd i zachować plik bez nadpisywania.

## 23. Podsumowanie — zakończenie Poziomu IV

Twój pierwszy samodzielny projekt łączący wszystkie podstawy Spigot jest już zaprojektowany. SimpleWarpX **1.0.0** łączy klasy, komendy z argumentami, uprawnienia, zdarzenia, konfigurację, scheduler, bezpieczną pracę z obiektami świata oraz trwałe dane.

Najważniejsze, czego się nauczyłaś, to nie liczba komend, ale umiejętność podzielenia problemu na części: jedna klasa zarządza danymi, jedna logiką, jedna komendami, inna zdarzeniami. Potrafisz prześledzić przebieg działania, a także ustalić, co powinien zrobić program, gdy coś pójdzie nie tak.

Zachowaj projekt po własnych testach. Wersja referencyjna jest dostępna jako [24_simplewarpx.zip](../projekty/24_simplewarpx.zip). Będzie podstawą migracji do Paper na kolejnym poziomie.

## Dokumentacja

- [Spigot API — JavaPlugin](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/plugin/java/JavaPlugin.html)
- [Spigot API — BukkitScheduler](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/scheduler/BukkitScheduler.html)
- [Spigot API — PlayerMoveEvent](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/event/player/PlayerMoveEvent.html)
- [Spigot API — PlayerTeleportEvent](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/event/player/PlayerTeleportEvent.html)
- [Spigot API — EventPriority](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/event/EventPriority.html)
- [Spigot API — YamlConfiguration](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/configuration/file/YamlConfiguration.html)
- [Gradle — Wrapper](https://docs.gradle.org/current/userguide/gradle_wrapper.html)
- [JDK 21 — Files](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/file/Files.html)

---

**Poziom IV — Praktyczne pluginy Spigot: ukończony (8/8 lekcji).**

**Następna: Poziom V — Lekcja 1 (25) — Migracja Spigot → Paper.** Przeniesiemy SimpleWarpX na Paper, sprawdzimy jego dotychczasowe funkcje i nauczymy się rozróżniać wspólne API od możliwości charakterystycznych dla Paper.
