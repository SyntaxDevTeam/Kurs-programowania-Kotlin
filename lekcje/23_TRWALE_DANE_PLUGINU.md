# Poziom IV — Lekcja 7 (23) — Trwałe dane pluginu

**Poziom:** IV — Praktyczne pluginy Spigot  
**Lekcja:** 7 z 8 w Poziomie IV (23 z 36 w całym kursie)  
**Temat:** pamięć i trwałość danych, ścieżki, YAML i JSON, walidacja, zapis atomowy, asynchroniczne I/O, kopie zapasowe  
**Czas:** 120–150 minut (najlepiej dwa spotkania)  
**Potrzebujesz:** projektu Powitanie z lekcji 22, IntelliJ IDEA, lokalnego serwera Spigot 1.21.11, JDK 21, klienta Minecraft Java Edition  
**Wymagana wiedza:** klasy danych, mapy, null, wyjątki, konfiguracja YAML, BukkitScheduler i główny wątek

---

## 1. Co dziś zbudujemy?

W lekcji 21 stworzyłaś system domów i warpów. Pamięta on zapisane punkty, dopóki serwer działa. Jeśli jednak zatrzymasz serwer i uruchomisz go ponownie, mapy zostaną utworzone od początku. Wszystkie zapisane miejsca znikną.

Dzisiaj rozbudujemy Powitanie do wersji **1.7.0**. Nauczymy plugin odczytywania i zapisywania swoich danych w pliku podroze.yml. Komendy pozostaną znajome:

| Komenda | Działanie po zmianie |
|---|---|
| /pw ustawdom | Zapisuje pozycję do trwałych danych; potwierdzenie pojawi się po udanym zapisie. |
| /pw dom | Odczytuje zatwierdzony dom z pamięci i sprawdza jego dostępność. |
| /pw ustawwarp nazwa | Zapisuje publiczny warp z odpowiednim uprawnieniem. |
| /pw warp nazwa | Teleportuje do zatwierdzonego publicznego punktu. |
| /pw reload | Odświeża ustawienia, ale nie przeładowuje pliku danych. |

Zachowujemy menu, listenery, podpowiedzi i raport z poprzednich lekcji. Nadal obowiązują ograniczenia bezpieczeństwa teleportacji: punkt musi znajdować się w załadowanym świecie, załadowanym chunku i bezpiecznym miejscu. Zapisany punkt nie daje gwarancji, że teren później będzie niezmieniony.

**Cel lekcji:** zrozumieć pełną drogę danych — od obiektu w pamięci, przez zapis do pliku, aż do ponownego odtworzenia obiektu po restarcie.

## 2. Pamięć operacyjna a trwały zapis

Gdy wykonujesz poniższy kod, tworzysz mapę istniejącą w pamięci programu.

```kotlin-run
fun main() {
    val domy = mutableMapOf<String, String>()
    domy["Alicja"] = "las"
    domy["Tomek"] = "gory"

    println(domy["Alicja"])
    println(domy.size)
}
```

Wynik:

```text
las
2
```

Uruchom program drugi raz. Mapa powstaje od nowa i program ponownie wstawia te same wartości (dlatego wynik wygląda identycznie). Gdyby program przyjmował miejsca od użytkownika, nie odzyskałby wpisów z poprzedniego uruchomienia bez ich zapisania.

Trwały zapis oznacza przechowywanie danych na nośniku, tak aby można je było odczytać po zakończeniu bieżącego procesu. Plik jest jednym z najprostszych sposobów. Trwałość nie oznacza jednak, że plik nigdy nie zniknie: można go usunąć, uszkodzić lub utracić razem z dyskiem. Dlatego później wykonamy także kopię zapasową.

```text
Dzialajacy plugin           Dysk
     [mapa domow]   ------> podroze.yml
          |                    |
      zatrzymanie              |
          X                    |
     nowy plugin   <------ odczyt pliku
     [nowa mapa]
```

W tej lekcji plik będzie źródłem danych przy uruchomieniu, a po odczycie plugin będzie korzystać z map w pamięci. Nie odczytujemy całego pliku przy każdym użyciu /pw dom.

## 3. Konfiguracja to nie dane użytkowników

Z lekcji 19 znasz config.yml. Zawiera ustawienia przygotowane dla administratora, takie jak prefix, komunikaty i włączenie podpowiedzi.

Rozdzielamy dwa rodzaje informacji:

| Plik | Przeznaczenie | Kto zwykle zmienia zawartość? |
|---|---|---|
| config.yml | Ustawienia działania pluginu i komunikaty | Administrator |
| podroze.yml | Zapisane domy i publiczne warpy | Plugin podczas używania komend |
| plugin.yml (w JAR) | Metadane, komendy i uprawnienia | Autor kodu podczas budowania |

Możesz zmienić kolor komunikatu bez utraty zapisanych domów. Komenda reload odczytuje config.yml; dane podróży pozostają w pamięci. Nie edytuj podroze.yml podczas pracy serwera. Plugin może później zapisać nowszą migawkę i nadpisać Twoje ręczne zmiany. Zatrzymaj serwer, zrób kopię, a dopiero potem ewentualnie zmieniaj plik.

Podroze.yml powstanie po pierwszym udanym zapisie punktu. Nie dodajemy go do src/main/resources jako pliku z rzeczywistymi danymi graczy.

## 4. Ścieżki i katalog danych pluginu

Każdy plugin ma własny katalog danych. W naszym przypadku otrzymujemy go z właściwości dataFolder.

```kotlin
val katalog = plugin.dataFolder.toPath()
val plik = katalog.resolve("podroze.yml")
```

toPath zamienia obiekt File na Path, a resolve dołącza nazwę do ścieżki. Nie wstawiamy na sztywno ukośników, litery dysku ani bezwzględnej ścieżki z naszego komputera.

Na standardowej instalacji zobaczysz mniej więcej:

```text
serwer/
├── plugins/
│   ├── Powitanie-1.7.0-all.jar
│   └── Powitanie/
│       ├── config.yml
│       └── podroze.yml
├── world/
└── server.properties
```

Wcześniejsza metoda saveDefaultConfig przygotowuje katalog i domyślną konfigurację, jeśli jej brakuje. Plik podróży tworzymy samodzielnie.

W przykładzie używamy wyłącznie nazwy podroze.yml ustalonej przez autora. Nigdy nie tworzymy ścieżki do pliku na podstawie dowolnego argumentu komendy. Argument warp powinien być nazwą punktu w danych, a nie nazwą pliku. Mogłoby to prowadzić do przypadkowego dostępu do plików spoza katalogu pluginu.

### Samodzielny przykład Kotlin

Poniższy program korzysta z osobnego katalogu tymczasowego. Po ćwiczeniu usuwa wyłącznie utworzone przez siebie plik i katalog.

```kotlin-run
import java.nio.file.Files

fun main() {
    val katalog = Files.createTempDirectory("nauka-kotlin-")
    val plik = katalog.resolve("notatka.txt")

    try {
        Files.writeString(plik, "Witaj w Kotlinie!", Charsets.UTF_8)
        println(Files.readString(plik, Charsets.UTF_8))
    } finally {
        Files.deleteIfExists(plik)
        Files.deleteIfExists(katalog)
    }
}
```

Wynik:

```text
Witaj w Kotlinie!
```

Files.writeString zapisuje tekst do pliku, tworząc go lub zastępując jego zawartość w typowym wywołaniu bez dodatkowych opcji. Files.readString odczytuje tekst. UTF-8 jest kodowaniem znaków, dzięki któremu poprawnie zapisujemy również polskie litery.

finally wykona się także po wyjątku. W tym ćwiczeniu sprząta pliki tymczasowe. W rzeczywistym pluginie nie usuwamy głównego pliku podróży po użyciu.

## 5. Format danych — YAML i JSON

Mapa w programie nie jest automatycznie tekstem. Potrzebujemy umowy, która określi sposób zapisania jej zawartości.

Serializacja to zamiana danych z obiektów programu na zapis nadający się do przechowywania lub przesłania. Deserializacja polega na odtworzeniu danych z takiego zapisu.

YAML znasz już z config.yml. Zapis jednego domu może wyglądać tak:

```yaml
version: 1
homes:
  "d9428888-122b-4b1f-9437-4af6ab39a21c":
    world-id: "a1b2c3d4-e5f6-4789-a123-b4567890cdef"
    x: 120
    y: 65
    z: -45
    yaw: 90.0
    pitch: 0.0
warps: {}
```

Te identyfikatory są przykładowe, a nie identyfikatorami świata Twojego serwera. Nie kopiuj tego pliku jako gotowych danych do teleportacji.

JSON to inny tekstowy format. Te same przykładowe dane można przedstawić tak:

```json
{
  "version": 1,
  "homes": {
    "d9428888-122b-4b1f-9437-4af6ab39a21c": {
      "world-id": "a1b2c3d4-e5f6-4789-a123-b4567890cdef",
      "x": 120,
      "y": 65,
      "z": -45,
      "yaw": 90.0,
      "pitch": 0.0
    }
  },
  "warps": {}
}
```

W JSON tytuły kluczy i tekst umieszczamy w podwójnych cudzysłowach, obiekty w nawiasach klamrowych, a elementy oddzielamy przecinkami. Standardowy JSON nie zawiera komentarzy. YAML w zwykłym zapisie wykorzystuje wcięcia do określenia struktury. Oba formaty mogą przedstawiać liczby, tekst, kolekcje i obiekty.

W naszym pluginie wybieramy YAML, ponieważ Bukkit udostępnia YamlConfiguration. Nie będziemy własnoręcznie składać tekstu YAML lub JSON przez łączenie napisów, ponieważ niepoprawne kodowanie znaków specjalnych mogłoby zepsuć strukturę. Do JSON w innych projektach użyjemy właściwej biblioteki.

## 6. Jakie informacje trzeba zapisać?

W lekcji 21 stworzyliśmy klasę Punkt. Jej zadaniem jest przechowywanie współrzędnych bez trzymania żywego obiektu World albo Player.

```kotlin
internal data class Punkt(
    val worldId: UUID,
    val x: Int,
    val y: Int,
    val z: Int,
    val yaw: Float,
    val pitch: Float
)
```

worldId to UUID świata. Używamy go zamiast samej nazwy. Nazwa może ulec zmianie, a świat może nie być obecnie załadowany. Plik nadal opisuje zapisane miejsce, lecz przy próbie teleportacji Bukkit.getWorld może zwrócić null. Nie tworzymy wówczas nowego świata o przypadkowej nazwie.

Współrzędne bloków są liczbami całkowitymi, w tym ujemnymi. Wciąż teleportujemy gracza na środek bloku w poziomie z zachowaniem jego zapisanego kierunku patrzenia. Kąty zapisujemy jako liczby, nie napis z symbolem stopnia.

UUID gracza będzie kluczem domu. Pozwala odszukać jego własny punkt niezależnie od zmiany nicku, o ile serwer zachowuje tę samą tożsamość gracza. Zmiana trybu uwierzytelniania serwera może zmienić przypisywane UUID; nasz przykład nie wykonuje migracji takich danych.

Nazwa warpa będzie kluczem publicznego punktu, np. rynek. Zgodnie z poprzednią lekcją dopuszczamy od 1 do 24 małych liter a–z, cyfr, podkreślników i myślników. Nie dopuszczamy kropki, która w konfiguracji Bukkit oznacza separator ścieżki.

## 7. Jedna migawka zamiast modyfikowania dwóch map

Przenosimy Punkt do nowego pliku MagazynPodrozy.kt. Obok tworzymy klasę DanePodrozy, która grupuje dwie mapy.

```kotlin
internal data class DanePodrozy(
    val domy: Map<UUID, Punkt> = emptyMap(),
    val warpy: Map<String, Punkt> = emptyMap()
)
```

internal ogranicza widoczność do bieżącego modułu. Nie potrzebujemy udostępniać tej klasy innym pluginom. Map oznacza interfejs do odczytu. Sama deklaracja typu Map nie gwarantuje, że mapy są niezmienne — dlatego tworzymy nowe mapy i nie udostępniamy modyfikowalnych referencji.

Gdy gracz zapisuje dom, nie modyfikujemy od razu obowiązującego stanu. Tworzymy nową wersję z użyciem copy oraz operatora plus.

```kotlin-run
data class Dane(val domy: Map<String, String>)

fun main() {
    val stare = Dane(mapOf("Alicja" to "las"))
    val nowe = stare.copy(domy = stare.domy + ("Alicja" to "gory"))
    println(stare.domy["Alicja"])
    println(nowe.domy["Alicja"])
}
```

Wynik:

```text
las
gory
```

Plus dla Map tworzy mapę z nową lub zmienioną parą. copy tworzy nowy obiekt Dane. Nie jest to automatyczna głęboka kopia wszystkich obiektów; w projekcie wartości Punkt składają się z prostych właściwości val i UUID. Nie modyfikujemy ich później.

Stara migawka pozostaje aktywna do czasu, aż zapis nowej migawki zakończy się sukcesem. Jeśli zapis się nie powiedzie, poprzedni stan w pamięci będzie nadal dostępny.

## 8. YamlConfiguration i walidacja podczas odczytu

YamlConfiguration pozwala budować strukturę YAML i odczytywać istniejący tekst.

```kotlin
val yaml = YamlConfiguration()
yaml.set("version", 1)
val homes = yaml.createSection("homes")
val warps = yaml.createSection("warps")
val tekst = yaml.saveToString()
```

createSection tworzy sekcję nawet wtedy, gdy jest pusta. saveToString przygotowuje zapis tekstowy. Nie umieszcza go jeszcze na dysku.

Odwrotna operacja wygląda następująco:

```kotlin
val yaml = YamlConfiguration()
yaml.loadFromString(tekst)
val wersja = yaml.getInt("version")
```

Gdy tekst jest uszkodzony, loadFromString zgłasza wyjątek. To dla nas ważne. Nie chcemy mylić błędu parsowania z pustą bazą danych. Nie używamy tutaj wygodnej statycznej metody loadConfiguration, która przy niektórych błędach może zwrócić pustą konfigurację po zalogowaniu problemu.

Rozpoznajemy trzy różne sytuacje:

1. Brak pliku — pierwsze uruchomienie lub brak dotychczasowych zapisów.
2. Istniejący poprawny plik — odtwarzamy wszystkie zapisane punkty.
3. Plik niedostępny, uszkodzony lub niepoprawny — kończymy włączanie pluginu i pozostawiamy plik bez zmian.

Nie wystarczy sprawdzić, czy cały dokument jest legalnym YAML-em. Na przykład x: "las" jest poprawną składnią YAML, ale niepoprawną współrzędną. getInt może zwrócić wartość zastępczą, jeżeli ścieżka nie zawiera oczekiwanej liczby. Nie chcemy przypadkowego teleportu pod współrzędną zero. Potrzebujemy walidacji struktury i typów.

Sprawdzamy numer formatu, istnienie obu sekcji, nazwy kluczy, komplet pól, UUID, całkowite współrzędne i skończone kąty. Pitch musi należeć do zakresu od minus 90 do 90 stopni. Nie sprawdzamy przy odczycie, czy teren nadal jest bezpieczny — robimy to tuż przed teleportacją, tak jak w lekcji 21.

Pole version określa format pliku danych, a nie wersję pluginu. Dzisiaj jego wartość to 1, mimo że Powitanie ma wersję 1.7.0. W przyszłości zmiana formatu może wymagać migracji. Nieznanej wersji nie próbujemy automatycznie interpretować.

## 9. Jak chronić poprzednie dane przy zapisie?

Najprostszy zapis do pliku byłby taki:

```kotlin
// Uproszczony zapis — nie wykorzystujemy go dla podroze.yml.
Files.writeString(plik, tekst, Charsets.UTF_8)
```

Problem polega na tym, że jeśli istniejący plik zostanie otwarty do zastąpienia, a w trakcie zapisu wystąpi błąd, możemy skończyć z niekompletnym dokumentem. Stara wersja mogła zostać już skrócona.

Zamiast tego najpierw tworzymy niewielki plik tymczasowy w tym samym katalogu, zapisujemy całą nową treść, prosimy FileChannel o utrwalenie danych, a dopiero później próbujemy podmienić właściwy plik jedną operacją atomową.

```text
                 podroze.yml (stary, nadal dostepny)
                          |
    nowy tekst --> podroze-xxxx.tmp
                   zapis i force
                          |
           udane atomowe przeniesienie
                          |
                 podroze.yml (nowy)
```

Jeżeli operacja zapisu pliku tymczasowego się nie powiedzie, nie dotykamy głównego pliku. Jeśli system plików nie obsługuje wymaganej atomowej podmiany, zgłaszamy błąd zamiast przechodzić automatycznie na ryzykowne nadpisanie. Obsługa zastąpienia istniejącego pliku przy ATOMIC_MOVE zależy od implementacji systemu plików. Kod musi uwzględniać odmowę także wtedy, gdy miejsce docelowe już istnieje.

Atomowy zapis chroni przed typową sytuacją częściowego nadpisania głównego pliku, ale nie jest kopią zapasową. Nawet force(true) nie daje gwarancji przetrwania wszystkich awarii sprzętu, utraty zasilania czy uszkodzenia nośnika; metadane katalogu również mają znaczenie. Przy normalnym restarcie potwierdzony zapis powinien być odczytany. Nie obiecujemy niezawodności bazy transakcyjnej.

## 10. Tworzymy klasę MagazynPodrozy

W pakiecie pl.nauka.powitanie dodaj MagazynPodrozy.kt. Klasa zna sposób odczytu, serializacji i zapisania danych. Nie obsługuje komend ani teleportacji.

Wprowadzamy świadome limity edukacyjnego pluginu: maksymalnie 256 domów, 128 warpów i plik do 256 KiB (262144 bajty). Taki niewielki plik odczytujemy i walidujemy jednorazowo podczas włączenia pluginu; w trakcie pracy ograniczamy ilość danych serializowanych na głównym wątku.

Nie są to uniwersalne limity produkcyjnych pluginów. W przyszłości przy większych danych zastosujemy bazę SQL. Nawet mała operacja dyskowa może się opóźnić, dlatego zapis wykonywany podczas gry zostanie przeniesiony poza główny wątek.

```kotlin
package pl.nauka.powitanie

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

internal data class Punkt(
    val worldId: UUID,
    val x: Int,
    val y: Int,
    val z: Int,
    val yaw: Float,
    val pitch: Float
)

internal data class DanePodrozy(
    val domy: Map<UUID, Punkt> = emptyMap(),
    val warpy: Map<String, Punkt> = emptyMap()
)

internal class MagazynPodrozy(private val plik: Path) {
    companion object {
        const val MAX_DOMY = 256
        const val MAX_WARPY = 128
        private const val MAX_BAJTY = 256 * 1024
        private val NAZWA_WARPA = Regex("[a-z0-9_-]{1,24}")
        private val POLA_PUNKTU = setOf("world-id", "x", "y", "z", "yaw", "pitch")
    }

    // Tylko przy starcie pluginu, na glownym watku.
    fun odczytaj(): DanePodrozy {
        val bajty = try {
            Files.newInputStream(plik).use { it.readNBytes(MAX_BAJTY + 1) }
        } catch (_: NoSuchFileException) {
            return DanePodrozy()
        }
        require(bajty.size <= MAX_BAJTY) { "Plik podroze.yml jest za duzy." }

        val tekst = Charsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bajty)).toString()
        val yaml = YamlConfiguration()
        yaml.loadFromString(tekst)
        require(yaml.getKeys(false) == setOf("version", "homes", "warps") &&
            yaml.isInt("version") && yaml.getInt("version") == 1
        ) { "Nieznany lub niepoprawny format podroze.yml." }

        val homes = checkNotNull(yaml.getConfigurationSection("homes")) {
            "Brak sekcji homes."
        }
        val warps = checkNotNull(yaml.getConfigurationSection("warps")) {
            "Brak sekcji warps."
        }
        require(homes.getKeys(false).size <= MAX_DOMY &&
            warps.getKeys(false).size <= MAX_WARPY
        ) { "Przekroczono limit punktow." }

        val domy = mutableMapOf<UUID, Punkt>()
        for (klucz in homes.getKeys(false)) {
            val uuid = UUID.fromString(klucz)
            require(uuid.toString() == klucz) { "Niepoprawny klucz domu: $klucz" }
            domy[uuid] = odczytajPunkt(homes, klucz)
        }

        val publiczne = mutableMapOf<String, Punkt>()
        for (klucz in warps.getKeys(false)) {
            require(NAZWA_WARPA.matches(klucz)) { "Niepoprawna nazwa warpa: $klucz" }
            publiczne[klucz] = odczytajPunkt(warps, klucz)
        }
        return DanePodrozy(domy.toMap(), publiczne.toMap())
    }

    private fun odczytajPunkt(rodzic: ConfigurationSection, klucz: String): Punkt {
        val s = checkNotNull(rodzic.getConfigurationSection(klucz)) {
            "Brak sekcji punktu: $klucz"
        }
        require(s.getKeys(false) == POLA_PUNKTU) { "Niepoprawne pola punktu: $klucz" }

        val swiat = s.get("world-id") as? String
            ?: error("Brak tekstowego world-id: $klucz")
        val uuid = UUID.fromString(swiat)
        require(uuid.toString() == swiat) { "Niepoprawny UUID swiata: $klucz" }

        fun wspolrzedna(nazwa: String): Int {
            return s.get(nazwa) as? Int ?: error("Niepoprawna wspolrzedna: $nazwa")
        }
        fun kat(nazwa: String): Float {
            val liczba = s.get(nazwa) as? Number ?: error("Niepoprawny kat: $nazwa")
            val wartosc = liczba.toFloat()
            require(wartosc.isFinite()) { "Kat musi byc skonczony: $nazwa" }
            return wartosc
        }

        val pitch = kat("pitch")
        require(pitch in -90f..90f) { "Niepoprawny pitch." }
        return Punkt(uuid, wspolrzedna("x"), wspolrzedna("y"), wspolrzedna("z"),
            kat("yaw"), pitch)
    }

    // Glowny watek: Bukkit YAML -> niezmienny tekst.
    fun serializuj(dane: DanePodrozy): String {
        require(dane.domy.size <= MAX_DOMY && dane.warpy.size <= MAX_WARPY)
        val yaml = YamlConfiguration()
        yaml.set("version", 1)
        val homes = yaml.createSection("homes")
        val warps = yaml.createSection("warps")
        for ((uuid, p) in dane.domy) zapiszPunkt(homes.createSection(uuid.toString()), p)
        for ((nazwa, p) in dane.warpy) {
            require(NAZWA_WARPA.matches(nazwa))
            zapiszPunkt(warps.createSection(nazwa), p)
        }

        val tekst = yaml.saveToString()
        require(tekst.toByteArray(Charsets.UTF_8).size <= MAX_BAJTY)
        return tekst
    }

    private fun zapiszPunkt(s: ConfigurationSection, p: Punkt) {
        require(p.yaw.isFinite() && p.pitch.isFinite() && p.pitch in -90f..90f)
        s.set("world-id", p.worldId.toString())
        s.set("x", p.x)
        s.set("y", p.y)
        s.set("z", p.z)
        s.set("yaw", p.yaw.toDouble())
        s.set("pitch", p.pitch.toDouble())
    }

    // Watek roboczy: tylko operacje plikowe JDK, bez Bukkit API.
    fun zapiszAtomowo(tekst: String) {
        val tymczasowy = Files.createTempFile(plik.parent, "podroze-", ".tmp")
        try {
            Files.writeString(tymczasowy, tekst, Charsets.UTF_8)
            FileChannel.open(tymczasowy, StandardOpenOption.WRITE).use { it.force(true) }
            Files.move(
                tymczasowy, plik,
                StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING
            )
        } catch (e: Exception) {
            try {
                Files.deleteIfExists(tymczasowy)
            } catch (sprzatanie: Exception) {
                e.addSuppressed(sprzatanie)
            }
            throw e
        }
    }
}
```

### Etap A — odczyt ograniczonej liczby bajtów

Files.newInputStream otwiera plik do odczytu. use zamyka strumień po zakończeniu bloku również w przypadku wyjątku. readNBytes pobiera maksymalnie wskazaną liczbę bajtów. Wczytujemy o jeden bajt więcej niż limit, aby rozpoznać, czy jest przekroczony. Nie ładujemy do pamięci wielkiego pliku przed sprawdzeniem rozmiaru.

NoSuchFileException oznacza, że nie znaleziono pliku. Tylko w tej sytuacji przy starcie zwracamy puste dane. Inne wyjątki przekazujemy dalej. Nie traktujemy na przykład braku uprawnień jako braku zapisanych domów.

Dekoder UTF-8 zamienia bajty na tekst i odrzuca błędne kodowanie. YamlConfiguration odczytuje tekst. Wymagamy trzech głównych kluczy i znanej wersji. Brak nawet jednej wymaganej sekcji oznacza błąd, a nie puste dane.

### Etap B — walidacja i odtworzenie punktów

Dla każdego domu sprawdzamy, czy klucz jest prawidłowym UUID w formacie kanonicznym. Dla warpa sprawdzamy wyrażenie regularne. Następnie odczytujemy sekcję Punkt.

Funkcje wspolrzedna i kat istnieją wewnątrz odczytajPunkt. To lokalne funkcje, które korzystają z odczytywanej sekcji. as? wykonuje bezpieczne rzutowanie — zwraca null, jeśli wartość nie pasuje do oczekiwanego typu. error zgłasza wyjątek z informacją dla osoby diagnozującej problem. Nie wstawiamy domyślnych współrzędnych.

Sprawdzamy wszystkie rekordy, zanim zwrócimy gotowe DanePodrozy. Jeśli choć jeden jest niepoprawny, odczyt kończy się błędem. To zamierzona ostrożność: nie usuwamy po cichu niepoprawnego rekordu z mapy, aby późniejszy zapis nie utracił jego oryginalnej treści.

Zauważ, że to walidacja naszego schematu, a nie pełny system ochrony parsera przed dowolnymi spreparowanymi dokumentami. Plik traktujemy jako lokalny plik zarządzany przez plugin i administratora; nie publikujemy go ani nie przyjmujemy danych YAML przesłanych przez gracza.

### Etap C — serializacja na głównym wątku

Tworzymy świeżą instancję YamlConfiguration, ustawiamy nr formatu, tworzymy dwie sekcje i wypełniamy je polami punktów. Nie współdzielimy YamlConfiguration pomiędzy wątkami. saveToString zwraca String — ten tekst jest już niezmienny i możemy przekazać go pracownikowi.

Współrzędne i kąty zachowujemy jako liczby. Konwertujemy UUID na tekst, aby po restarcie dało się odtworzyć identyfikator. Przy zapisie również sprawdzamy limity oraz poprawność wartości.

### Etap D — zapis roboczy

zapiszAtomowo korzysta wyłącznie z pliku i klas JDK. Files.createTempFile wybiera unikalną tymczasową nazwę w katalogu docelowym. Po zapisaniu tekstu otwieramy FileChannel i wywołujemy force(true), a następnie zamykamy kanał. Files.move próbuje atomowo podmienić właściwy plik.

Jeśli wystąpi wyjątek, próbujemy usunąć tylko plik tymczasowy. Nie usuwamy podroze.yml. Jeśli sprzątanie również się nie powiedzie, dołączamy dodatkowy wyjątek do pierwotnego, aby zachować informację o obu problemach. Plik .tmp może pozostać po awarii procesu. Nigdy nie wczytujemy go automatycznie jako prawidłowej bazy.

## 11. Łączymy trwałe dane z klasą Podroze

W poprzedniej wersji Podroze przechowywała dwie mutowalne mapy. Teraz użyjemy jednej właściwości dane oraz magazynu przygotowanego dla pliku podroze.yml.

Mechanizm zapisu jest podobny do raportu diagnostycznego z lekcji 22:

```text
Glowny watek                         Watek roboczy
 /pw ustawdom
      |
 sprawdz punkt, limit, poprzedni zapis
 utworz nowa migawke i tekst
      | -------------------------> zapisz plik tymczasowy
      |                             force i atomowe move
 odczyty nadal korzystaja                 |
 ze starego stanu                   rezultat lub wyjatek
      | <------------------------- kolejka wyniku
      |
 sukces? -> zastap dane w pamieci
 blad?   -> zachowaj poprzednie dane
 pokaz odpowiedz, zwolnij blokade
```

Oto kompletny Podroze.kt. Zachowujemy wszystkie warunki bezpieczeństwa teleportacji z lekcji 21.

```kotlin
package pl.nauka.powitanie

import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerTeleportEvent
import org.bukkit.scheduler.BukkitTask
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.logging.Level

class Podroze(private val plugin: Powitanie) {
    private val magazyn = MagazynPodrozy(plugin.dataFolder.toPath().resolve("podroze.yml"))
    private var dane = magazyn.odczytaj()
    private var odbior: BukkitTask? = null
    private var pracownik: BukkitTask? = null
    private val nazwaWarpa = Regex("[a-z0-9_-]{1,24}")

    private val podloze = setOf(
        Material.STONE,
        Material.COBBLESTONE,
        Material.GRASS_BLOCK,
        Material.DIRT,
        Material.OAK_PLANKS
    )

    fun pokazPozycje(player: Player) {
        val l = player.location
        player.sendMessage(
            plugin.message("position", mapOf(
                "world" to player.world.name,
                "x" to l.blockX.toString(),
                "y" to l.blockY.toString(),
                "z" to l.blockZ.toString()
            ))
        )
    }

    fun pokazBlok(player: Player) {
        val l = player.location
        val world = player.world
        val y = l.blockY - 1
        if (y !in world.minHeight until world.maxHeight ||
            !world.isChunkLoaded(Math.floorDiv(l.blockX, 16), Math.floorDiv(l.blockZ, 16))
        ) {
            player.sendMessage(plugin.message("block-unavailable"))
            return
        }

        val block = world.getBlockAt(l.blockX, y, l.blockZ)
        player.sendMessage(
            plugin.message("block-below", mapOf("material" to block.type.name))
        )
    }

    private fun punkt(location: Location): Punkt {
        return Punkt(
            checkNotNull(location.world).uid,
            location.blockX,
            location.blockY,
            location.blockZ,
            location.yaw,
            location.pitch
        )
    }

    private fun bezpiecznyCel(p: Punkt): Location? {
        val world = Bukkit.getWorld(p.worldId) ?: return null

        if (p.y <= world.minHeight || p.y >= world.maxHeight - 1) return null

        val chunkX = Math.floorDiv(p.x, 16)
        val chunkZ = Math.floorDiv(p.z, 16)
        if (!world.isChunkLoaded(chunkX, chunkZ)) return null

        val cel = Location(
            world, p.x + 0.5, p.y.toDouble(), p.z + 0.5, p.yaw, p.pitch
        )
        val border = world.worldBorder
        if (!border.isInside(cel.clone().add(-0.49, 0.0, -0.49)) ||
            !border.isInside(cel.clone().add(0.49, 0.0, 0.49))
        ) return null

        val dol = world.getBlockAt(p.x, p.y - 1, p.z)
        val nogi = world.getBlockAt(p.x, p.y, p.z)
        val glowa = world.getBlockAt(p.x, p.y + 1, p.z)

        if (dol.type !in podloze) return null
        if (!nogi.type.isAir || !glowa.type.isAir) return null

        return cel
    }

    private fun teleportuj(player: Player, p: Punkt) {
        val cel = bezpiecznyCel(p)
        if (cel == null) {
            player.sendMessage(plugin.message("travel-unsafe"))
            return
        }
        val ok = player.teleport(cel, PlayerTeleportEvent.TeleportCause.PLUGIN)
        val key = if (ok) "travel-success" else "travel-failed"
        player.sendMessage(plugin.message(key))
    }

    fun spawn(player: Player) {
        teleportuj(player, punkt(player.world.spawnLocation))
    }

    fun ustawDom(player: Player) {
        val p = punkt(player.location)
        if (bezpiecznyCel(p) == null) {
            player.sendMessage(plugin.message("travel-unsafe"))
            return
        }
        if (player.uniqueId !in dane.domy && dane.domy.size >= MagazynPodrozy.MAX_DOMY) {
            player.sendMessage(plugin.message("data-limit"))
            return
        }
        val nowe = dane.copy(domy = dane.domy + (player.uniqueId to p))
        zapisz(player, nowe, "home-saved")
    }

    fun dom(player: Player) {
        val p = dane.domy[player.uniqueId]
        if (p == null) {
            player.sendMessage(plugin.message("home-missing"))
            return
        }
        teleportuj(player, p)
    }

    fun ustawWarp(player: Player, rawName: String) {
        val name = rawName.lowercase()
        if (!nazwaWarpa.matches(name)) {
            player.sendMessage(plugin.message("warp-invalid"))
            return
        }
        val p = punkt(player.location)
        if (bezpiecznyCel(p) == null) {
            player.sendMessage(plugin.message("travel-unsafe"))
            return
        }
        if (name !in dane.warpy && dane.warpy.size >= MagazynPodrozy.MAX_WARPY) {
            player.sendMessage(plugin.message("data-limit"))
            return
        }
        val nowe = dane.copy(warpy = dane.warpy + (name to p))
        zapisz(player, nowe, "warp-saved", mapOf("name" to name))
    }

    fun warp(player: Player, rawName: String) {
        val name = rawName.lowercase()
        if (!nazwaWarpa.matches(name)) {
            player.sendMessage(plugin.message("warp-invalid"))
            return
        }
        val p = dane.warpy[name]
        if (p == null) {
            player.sendMessage(plugin.message("warp-missing", mapOf("name" to name)))
            return
        }
        teleportuj(player, p)
    }

    fun podpowiedziWarpow(prefix: String): List<String> {
        return dane.warpy.keys
            .filter { it.startsWith(prefix, ignoreCase = true) }
            .sorted()
    }

    private fun zapisz(
        player: Player,
        nowe: DanePodrozy,
        klucz: String,
        placeholdery: Map<String, String> = emptyMap()
    ) {
        // Jeden zapis naraz; dane w pamieci zmieniamy dopiero po sukcesie.
        if (odbior != null) {
            player.sendMessage(plugin.message("data-busy"))
            return
        }

        val tekst = try {
            magazyn.serializuj(nowe)
        } catch (e: Exception) {
            plugin.logger.log(Level.WARNING, "Nie udalo sie przygotowac danych podrozy.", e)
            player.sendMessage(plugin.message("data-error"))
            return
        }

        val uuid = player.uniqueId
        val kolejka = ConcurrentLinkedQueue<Result<Unit>>()
        val zapisPliku = magazyn
        val scheduler = Bukkit.getScheduler()

        odbior = scheduler.runTaskTimer(plugin, Runnable {
            val wynik = kolejka.poll() ?: return@Runnable
            odbior?.cancel()
            odbior = null
            pracownik = null

            val blad = wynik.exceptionOrNull()
            if (blad == null) {
                dane = nowe
            } else {
                plugin.logger.log(Level.WARNING, "Nie udalo sie zapisac podroze.yml.", blad)
            }

            // Stan zapisujemy niezaleznie od tego, czy gracz jest jeszcze online.
            val online = Bukkit.getPlayer(uuid)
            if (online !== player) return@Runnable
            if (blad == null) {
                player.sendMessage(plugin.message(klucz, placeholdery))
            } else {
                player.sendMessage(plugin.message("data-error"))
            }
        }, 1L, 10L)

        pracownik = scheduler.runTaskAsynchronously(plugin, Runnable {
            val wynik = try {
                zapisPliku.zapiszAtomowo(tekst)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
            kolejka.add(wynik)
        })

        player.sendMessage(plugin.message("data-saving"))
    }

    fun zatrzymaj() {
        if (odbior != null) {
            plugin.logger.warning("Wylaczenie podczas zapisu podrozy. Wynik nie zostal potwierdzony.")
        }
        odbior?.cancel()
        odbior = null
        pracownik?.cancel()
        pracownik = null
    }
}
```

### Dlaczego nie zapisujemy dwóch wersji jednocześnie?

Załóżmy, że dwie osoby ustawiają dom w krótkim odstępie czasu. Obie mogłyby utworzyć migawkę na podstawie starego stanu. Jeżeli oba zapisy niezależnie podmieniłyby plik, ostatni z nich mógłby wymazać dom pierwszej osoby.

Dlatego w tej lekcji przyjmujemy prostą regułę: **tylko jeden zapis danych podróży naraz**. Gdy odbior nie jest nullem, drugi zapis otrzyma komunikat o trwającej operacji. Po ukończeniu może zostać powtórzony na podstawie nowej migawki. Odczyty i teleportacje pozostają dostępne; używają ostatnio zatwierdzonych danych. To limit wspólny dla domów i warpów, ponieważ są w tym samym pliku.

Przy zapisie nowego punktu sprawdzamy limit. Aktualizacja istniejącego punktu nie zwiększa liczby rekordów, więc jest możliwa nawet wtedy, gdy osiągnęliśmy limit. Nie zapisujemy miejsca, które nie przeszło sprawdzenia bezpieczeństwa.

### Co przechowuje kolejka?

ConcurrentLinkedQueue przekazuje Result<Unit>. Unit oznacza tutaj brak dodatkowej wartości potrzebnej do wykonania teleportacji, a Result informuje, czy operacja się powiodła. W sukcesie przekazujemy Result.success(Unit), w błędzie Result.failure(e).

Worker nie korzysta z obiektów Player, World, konfiguracji Bukkit ani aktywnych map. Dostaje tekst, magazyn z ustaloną ścieżką i kolejkę. Tylko zapiszAtomowo jest wywoływane na wątku roboczym. Klasa YamlConfiguration nie jest wtedy używana.

Timer synchroniczny sprawdza wynik po jednym ticku, potem co dziesięć ticków. Nie blokuje głównego wątku. Gdy wynik się pojawi, usuwa swoje zadanie i zwalnia uchwyty. Dopiero wtedy możemy zlecić następny zapis.

### Kiedy zmieniamy pamięć i co z graczem, który wyszedł?

Gdy zapis zakończył się sukcesem, przypisujemy nowe do dane. Następnie wysyłamy graczowi potwierdzenie. Jeśli zapis nie powiódł się, zachowujemy poprzednią migawkę i logujemy wyjątek. W grze wyświetlamy krótki komunikat, a szczegóły pozostają w konsoli.

Gracz może opuścić serwer przed zakończeniem operacji. Mimo to udany zapis zmienia dane i zostanie odczytany po restarcie. To nie jest przypomnienie przeznaczone tylko dla bieżącej sesji. Sprawdzamy tożsamość gracza, aby nie wysłać wiadomości do nieaktualnego połączenia, ale robimy to dopiero po zatwierdzeniu danych.

Podpowiedzi nazw warpów korzystają z zatwierdzonej mapy. Nazwa nowego warpa pojawi się w podpowiedziach dopiero po udanym zapisie.

## 12. Cykl życia pluginu — odczyt przy starcie i zatrzymanie

Klasa główna Powitanie.kt musi obsłużyć możliwy błąd podczas wczytywania danych. Nie zaczynamy rejestrowania komend, jeśli plik jest niepoprawny. Logujemy przyczynę i wyłączamy plugin.

```kotlin
package pl.nauka.powitanie

import org.bukkit.ChatColor
import org.bukkit.plugin.java.JavaPlugin
import java.util.logging.Level

class Powitanie : JavaPlugin() {
    private var podroze: Podroze? = null
    private var harmonogram: Harmonogram? = null
    private var raporty: Raporty? = null

    override fun onEnable() {
        saveDefaultConfig()
        val menu = PowitanieMenu(this)
        val podroze = try {
            Podroze(this)
        } catch (e: Exception) {
            logger.log(Level.SEVERE, "Nie mozna wczytac podroze.yml. Plugin wylaczony; plik zachowany.", e)
            server.pluginManager.disablePlugin(this)
            return
        }
        this.podroze = podroze
        val harmonogram = Harmonogram(this)
        val raporty = Raporty(this)
        this.harmonogram = harmonogram
        this.raporty = raporty

        val komenda = checkNotNull(getCommand("powitanie")) {
            "Brak komendy powitanie w plugin.yml"
        }
        val obsluga = PowitanieCommand(this, menu, podroze, harmonogram, raporty)
        komenda.setExecutor(obsluga)
        komenda.tabCompleter = obsluga

        server.pluginManager.registerEvents(GraczListener(this), this)
        server.pluginManager.registerEvents(OchronaListener(this), this)
        server.pluginManager.registerEvents(PowitanieMenuListener(this, menu), this)

        server.pluginManager.registerEvents(harmonogram, this)
        harmonogram.odswiezPorady()

        logger.info("Konfiguracja, listenery, komenda, menu i harmonogram zostaly zaladowane.")
    }

    override fun onDisable() {
        podroze?.zatrzymaj()
        podroze = null
        harmonogram?.zatrzymaj()
        raporty?.zatrzymaj()
        harmonogram = null
        raporty = null
        logger.info("Powitanie zostalo wylaczone.")
    }

    fun message(
        key: String,
        placeholders: Map<String, String> = emptyMap()
    ): String {
        var text = config.getString("messages.$key")
            ?: "&cBrak komunikatu: $key"

        text = text.replace("{prefix}", config.getString("prefix") ?: "")
        placeholders.forEach { (name, value) ->
            text = text.replace("{$name}", value)
        }
        return ChatColor.translateAlternateColorCodes('&', text)
    }
}
```

Przy błędnym odczycie konstruktor Podroze zgłasza wyjątek. Try i catch pozwalają przerwać włączenie przed utworzeniem dalszych elementów pluginu. Poprzedni plik pozostaje nietknięty. Brak pliku przy pierwszym uruchomieniu jest natomiast normalny.

onDisable wywołuje zatrzymaj na Podroze, Harmonogram i Raporty. Wiele zmiennych jest nullable właśnie dlatego, że inicjalizacja mogła zostać przerwana w połowie.

Nie zapisujemy wszystkiego po raz drugi w onDisable. Potwierdzone zmiany znajdują się już w pliku. Jeżeli zatrzymamy serwer w trakcie oczekującej operacji, nie ma gwarancji, czy ostatni niepotwierdzony zapis zakończy się przed wyłączeniem. Anulowanie zadania nie musi natychmiast zatrzymać rozpoczętego I/O. Plik może zawierać starą lub nową pełną wersję, zależnie od tego, czy atomowa podmiana zdążyła się wykonać. Po ponownym uruchomieniu to odczyt pliku rozstrzyga, który stan został zachowany.

Na początku projektu ustalamy ważne ograniczenie: używamy normalnych restartów procesu serwera, nie narzędzi do gorącego wyłączania i ponownego włączania pluginów (hot reload). Mogłyby one uruchomić nową instancję, zanim poprzedni pracownik zakończy zapis. Nie używamy tego samego katalogu danych z dwóch serwerów jednocześnie. Przy dłuższym I/O nie mamy jeszcze timeoutu — następne zapisy są blokowane, aż pracownik zwróci wynik. System produkcyjny potrzebuje bardziej rozbudowanego cyklu życia i mechanizmu synchronizacji.

## 13. Komendy, config.yml i wersja projektu

PowitanieCommand.kt nie wymaga zmiany. Wciąż wywołuje te same publiczne metody Podroze — dobra organizacja klas pozwala zmienić sposób przechowywania danych bez przebudowy wszystkich poleceń.

W src/main/resources/config.yml zastąp dotychczasowe komunikaty home-saved i warp-saved:

```yaml
  home-saved: "{prefix}&aZapisano dom do pliku."
  warp-saved: "{prefix}&aZapisano publiczny warp {name} do pliku."
```

W tej samej sekcji messages dopisz nowe klucze:

```yaml
  data-saving: "{prefix}&7Trwa zapis danych..."
  data-busy: "{prefix}&eInny zapis w toku. Sprobuj ponownie po jego zakonczeniu."
  data-error: "{prefix}&cNie udalo sie zapisac danych. Sprawdz log serwera."
  data-limit: "{prefix}&cOsiagnieto limit punktow podrozy."
```

Nie twórz drugiej sekcji messages. Zmiany w rzeczywistym config.yml na serwerze wykonaj po zrobieniu kopii: saveDefaultConfig nie nadpisze istniejącego pliku. Jeżeli masz starszą wiadomość home-saved w serwerowej konfiguracji, nadal może mówić o pamięci — dlatego zaktualizuj jej treść.

W plugin.yml zmieniamy wyłącznie wersję na 1.7.0. Zachowujemy uprawnienia powitanie.uzyj, powitanie.witaj, powitanie.reload, powitanie.ustawwarp oraz powitanie.raport. W build.gradle.kts również ustaw wersję 1.7.0. API pozostaje Spigot 1.21.11, a docelowy JDK — 21.

## 14. Kompletny projekt

```text
src/main/
├── kotlin/pl/nauka/powitanie/
│   ├── Powitanie.kt
│   ├── PowitanieCommand.kt
│   ├── Podroze.kt
│   ├── MagazynPodrozy.kt
│   ├── Harmonogram.kt
│   ├── Raporty.kt
│   ├── GraczListener.kt
│   ├── OchronaListener.kt
│   ├── PowitanieMenu.kt
│   ├── PowitanieMenuHolder.kt
│   └── PowitanieMenuListener.kt
└── resources/
    ├── plugin.yml
    └── config.yml
```

**Projekt do pobrania:** [23_powitanie.zip](../projekty/23_powitanie.zip).

Archiwum zawiera wszystkie źródła i zasoby Powitanie 1.7.0 do projektu Gradle z lekcji 15. Rozpakuj je i przenieś src do istniejącego projektu o tej samej strukturze. Zachowaj ustawienia Gradle, Kotlin runtime, Spigot API i Wrapper. Nie znajdziesz w ZIP wygenerowanego JAR-a ani przykładowego pliku podroze.yml z rzeczywistymi danymi graczy.

Aby zbudować plugin, w terminalu projektu wykonaj:

Linux/macOS:

```bash
./gradlew clean build
```

Windows (PowerShell):

```powershell
.\gradlew.bat clean build
```

Zatrzymaj serwer testowy, wykonaj kopię katalogu danych pluginu, zamień poprzedni JAR na wariant z Kotlin runtime (np. Powitanie-1.7.0-all.jar w build/libs) i uruchom serwer. Nie używaj dwóch wersji JAR jednocześnie.

## 15. Testujemy trwałość i obsługę błędów

Wszystkie próby wykonujemy na lokalnym serwerze testowym, nie na serwerze produkcyjnym. Nie zastępuj rzeczywistych danych przykładami z kursu.

### Próba A — pierwszy zapis

Uruchom plugin w środowisku testowym bez istniejącego podroze.yml (jeżeli już masz taki plik, nie usuwaj go; użyj oddzielnego testowego katalogu serwera). Stań na bezpiecznej powierzchni z lekcji 21, z wolnym miejscem na stopy i głowę. Wpisz /pw ustawdom.

Najpierw powinien pojawić się komunikat Trwa zapis danych, a potem Zapisano dom do pliku. Otwórz plik plugins/Powitanie/podroze.yml do odczytu. Powinien mieć version: 1, sekcję homes z UUID gracza oraz pustą sekcję warps.

### Próba B — warp i restart

Stań w innym bezpiecznym miejscu. Jako operator wpisz /pw ustawwarp rynek. Poczekaj na potwierdzenie. W pliku powinny istnieć zarówno zapisany dom, jak i warp. Wykonaj /pw dom i /pw warp rynek.

Zatrzymaj serwer komendą stop i uruchom go ponownie. Zaloguj się, odczekaj na załadowanie chunków zapisanych punktów (w razie potrzeby odwiedź ich okolice). Ponownie sprawdź obie komendy. Oczekujemy, że dom i warp nadal istnieją. Odmowa z powodu niezaładowanego chunku lub zmienionego terenu nie oznacza utraty rekordu.

### Próba C — aktualizacja i równoczesne żądania

Zapisz dom w nowym miejscu. Poczekaj na potwierdzenie, porównaj współrzędne w pliku i zrestartuj serwer. Powinien pozostać tylko jeden dom zaktualizowanego gracza.

Spróbuj szybko zlecić zapis domu i warpa. Jeżeli drugi zapis nadejdzie przed odbiorem wyniku pierwszego, otrzymasz komunikat o zajętości. Poczekaj i powtórz. Jeśli pierwszy zapis zakończył się już wcześniej, obie komendy mogą poprawnie się wykonać. Nie chcemy utracić żadnego potwierdzonego punktu. Dla czytelniejszego eksperymentu na kopii kodu zwiększ pierwsze opóźnienie i okres odbioru z 1L, 10L na 100L, 100L, a po próbie przywróć oryginał. Nie używaj sleep na głównym wątku.

### Próba D — nieudany zapis

Na oddzielnym serwerze testowym zapisz poprawny dom i zatrzymaj serwer. Zachowaj kopię podroze.yml. Uruchom serwer, a następnie na potrzeby testu zmień nazwę podroze.yml na podroze-test-kopia.yml i utwórz **katalog** o nazwie podroze.yml. Nie przeładowuj danych. Próba atomowej podmiany pliku na katalog powinna zakończyć się błędem.

Spróbuj zmienić dom. Oczekuj komunikatu o błędzie i wpisu w konsoli, bez potwierdzenia sukcesu. Poprzedni dom w pamięci pozostaje dostępny. Usuń wyłącznie pusty katalog testowy, przywróć plik podroze-test-kopia.yml do poprzedniej nazwy i ponów zapis. Upewnij się, że uzyskujesz sukces. Nie testuj uszkadzania rzeczywistych plików.

### Próba E — niepoprawny YAML przy uruchomieniu

Zatrzymaj serwer i wykonaj kopię działającego podroze.yml poza katalogiem danych. W testowej kopii zmień version z liczby 1 na 99. Uruchom serwer. Powitanie powinno zostać wyłączone, a plik zachowany. Odczytaj log z przyczyną. Zatrzymaj serwer, przywróć działający plik i uruchom ponownie.

Powtórz próbę z niepoprawną współrzędną x: "las" lub uszkodzoną składnią YAML. Zawsze najpierw zrób kopię i przywróć poprawny plik po teście. Plugin nie powinien automatycznie nadpisać tego, czego nie umie odczytać.

### Próba F — rozłączenie i przeładowanie konfiguracji

Zleć zapis, odczekaj na dyskową operację, ale wyjdź przed wysłaniem odpowiedzi (pomocne jest chwilowe zwiększenie opóźnienia odbioru z próby C). Wróć i sprawdź dom, gdy zakończy się odbiór wyniku. Udany zapis powinien zostać zachowany mimo nieobecności gracza. Przywróć oryginalny okres odbioru.

Wykonaj /pw reload po zmianie koloru komunikatu. Domy i warpy nie powinny zniknąć. Ta komenda nie wczytuje ręcznie edytowanego podroze.yml.

### Próba G — regresja

Sprawdź /pw pomoc, /pw menu, /pw przypomnij, /pw anuluj, /pw raport oraz ochronę bloków. Upewnij się, że zwykły gracz nie może tworzyć publicznych warpów bez uprawnienia. Sprawdź również teleportację do punktu, którego teren po zapisie został zmieniony. Projekt nadal ma odmawiać niebezpiecznego celu.

## 16. Kopie zapasowe i odzyskiwanie danych

Atomowy zapis nie pomoże, jeśli cały dysk zostanie utracony, administrator przypadkiem usunie folder, plik zostanie zastąpiony poprawnym, ale niechcianym plikiem albo kilka dni później odkryjemy błędną zmianę.

Najpierw poczekaj na zakończenie zapisów, następnie normalnie zatrzymaj serwer. Skopiuj katalog plugins/Powitanie do osobnego miejsca, najlepiej na inny nośnik, z oznaczeniem daty. Nie kopiuj pliku podczas ręcznej edycji ani nie przywracaj go podczas działania pluginu.

```text
kopie/
└── powitanie-przed-aktualizacja/
    ├── config.yml
    └── podroze.yml
```

Aby przywrócić kopię:

1. Zatrzymaj serwer i zachowaj kopię jego aktualnych danych (nawet jeśli są uszkodzone).
2. Przywróć sprawdzoną kopię podroze.yml o obsługiwanej wersji formatu.
3. Upewnij się, że wskazane światy nadal istnieją i zachowały właściwe UUID.
4. Uruchom serwer i sprawdź komendy na bezpiecznych punktach.

Kopia jest użyteczna wtedy, gdy potrafimy ją przywrócić. W większych systemach automatyzujemy wykonywanie i rotację kopii oraz regularnie sprawdzamy odtwarzanie. W tej lekcji stosujemy świadome, ręczne kopie, bez automatycznego usuwania starszych plików.

## 17. Typowe błędy

| Błąd | Skutek | Poprawa |
|---|---|---|
| Użycie config.yml jako bazy podróży | Ustawienia i dane zostają pomieszane. | Oddzielny podroze.yml. |
| Plik dodany do src/main/resources z danymi graczy | Dane mogą trafić do publicznego JAR-a/repo. | Tworzenie w dataFolder na serwerze. |
| Natychmiastowe nadpisanie pliku docelowego | Ryzyko niekompletnego pliku po błędzie. | Tymczasowy plik i atomowa podmiana. |
| Zamiana niepoprawnej współrzędnej na 0 | Powstaje błędny punkt. | Sprawdzanie wymaganych typów. |
| Zignorowanie błędu odczytu | Kolejny zapis może utracić dotychczasowe dane. | Przerwanie włączenia i zachowanie pliku. |
| Zapis z Bukkit API na wątku roboczym | Problem z bezpieczeństwem wątków. | Serializacja synchroniczna, I/O asynchroniczne. |
| Dwa zapisy różnych migawek jednocześnie | Nowsza zmiana może zostać nadpisana. | Jedna operacja na raz. |
| Komunikat sukcesu przed zakończeniem I/O | Gracz myśli, że nieudana zmiana została zapisana. | Potwierdzenie po sukcesie. |
| Ręczna edycja podroze.yml na żywo | Konflikt z danymi w pamięci. | Zatrzymanie procesu, kopia, edycja, start. |
| Brak kopii zapasowej | Utrata danych przy uszkodzeniu lub usunięciu. | Regularne kopie i test odtworzenia. |

## 18. Zadania do samodzielnego wykonania

Nie zaglądaj do odpowiedzi przed wykonaniem własnych prób.

### Zadanie 1 — plik tekstowy (łatwe)

Napisz samodzielny program, który tworzy katalog tymczasowy, zapisuje w pliku napis Dom: rynek, odczytuje go i wyświetla. Posprzątaj tylko utworzone przez program pliki.

### Zadanie 2 — rozpoznawanie struktury (łatwe)

Czy ten fragment danych spełnia nasz schemat? Wskaż wszystkie problemy widoczne w przykładzie.

```yaml
version: 2
homes:
  "Alicja":
    world-id: "las"
    x: 10
    y: "wysoko"
    z: -4
    yaw: 0.0
    pitch: 100.0
warps: {}
```

### Zadanie 3 — migawka danych (łatwe)

Utwórz mapę z parami "rynek" do 120 i "las" do 40. Stwórz nową mapę, zmieniając wartość rynek na 150, bez modyfikowania starej. Wyświetl obie wartości.

### Zadanie 4 — limity (średnie)

Zmień limit warpów na 2 w kopii projektu. Utwórz dwa warpy, spróbuj dodać trzeci, a potem zaktualizuj jeden z istniejących. Jak powinien zachować się plugin? Po ćwiczeniu wróć do domyślnego limitu.

### Zadanie 5 — wybór wątku (średnie)

Rozdziel operacje na główny wątek i pracownika: odczyt świata gracza, utworzenie YamlConfiguration i saveToString, Files.writeString, Files.move, przypisanie zatwierdzonych danych, wysłanie wiadomości do gracza. Wyjaśnij dlaczego.

### Zadanie 6 — usuwanie domu (średnie)

Dodaj do Podroze metodę usunDom, która zaplanuje zapis migawki bez domu danego gracza. Jeśli domu nie ma, zwróć odpowiedni komunikat. Użyj istniejącego mechanizmu zapisz i nowych kluczy wiadomości. Dodaj /pw usundom do obsługi komend, pomocy i podpowiedzi.

### Zadanie 7 — usuwanie warpa (trudniejsze)

Dodaj /pw usunwarp nazwa. Sprawdź gracza, liczbę argumentów, nazwę oraz dodatkowe uprawnienie powitanie.ustawwarp. Pamiętaj, że usunięcie ma być trwałe i zgłaszane dopiero po udanym zapisie. Podpowiadaj tylko istniejące nazwy.

### Zadanie 8 — zaliczenie: Powitanie 1.7.1

Połącz obie operacje usuwania z gotowym magazynem. Przeprowadź restarty, testy braku istniejącego rekordu, błędnej nazwy, uprawnień, równoczesnych żądań i awarii zapisu. Sprawdź, czy po nieudanym usunięciu stary punkt pozostaje dostępny, a udane usunięcie przetrwa normalny restart. Przygotuj krótką instrukcję kopii zapasowej.

## 19. Mini-test

1. Dlaczego mapa domów nie przetrwa restartu bez trwałego zapisu?
2. Do czego służy dataFolder?
3. Czym różnią się config.yml, plugin.yml oraz podroze.yml?
4. Co oznaczają serializacja i deserializacja?
5. Dlaczego w kluczu domu używamy UUID gracza?
6. Co oznacza version: 1 w pliku podróży?
7. Dlaczego braku pliku nie wolno mylić z błędem odczytu?
8. Po co najpierw zapisujemy plik tymczasowy?
9. Dlaczego dopuszczamy tylko jeden zapis na raz?
10. Co dzieje się ze stanem w pamięci, kiedy pracownik zgłosi błąd?
11. Czy potwierdzenie zapisu powinno pojawić się przed ukończeniem I/O?
12. Czy atomowy zapis zastępuje kopię zapasową?

## 20. Odpowiedzi i przykładowe rozwiązania

### Zadanie 1 — plik tekstowy

```kotlin-run
import java.nio.file.Files

fun main() {
    val katalog = Files.createTempDirectory("nauka-dom-")
    val plik = katalog.resolve("dom.txt")
    try {
        Files.writeString(plik, "Dom: rynek", Charsets.UTF_8)
        println(Files.readString(plik, Charsets.UTF_8))
    } finally {
        Files.deleteIfExists(plik)
        Files.deleteIfExists(katalog)
    }
}
```

Wynik: Dom: rynek.

### Zadanie 2 — struktura

Numer formatu 2 jest nieobsługiwany, Alicja nie jest UUID gracza, las nie jest UUID świata, y nie jest liczbą całkowitą, a pitch wynosi 100, poza dopuszczalnym zakresem. Plugin ma przerwać włączenie, zamiast zapisać pustą strukturę.

### Zadanie 3 — migawka

```kotlin-run
fun main() {
    val stare = mapOf("rynek" to 120, "las" to 40)
    val nowe = stare + ("rynek" to 150)
    println(stare["rynek"])
    println(nowe["rynek"])
}
```

Wynik: 120, następnie 150.

### Zadanie 4 — limit

Tymczasowo ustaw MAX_WARPY na 2. Dwa nowe warpy mogą zostać zapisane. Trzeci nie może zwiększyć mapy i otrzyma data-limit. Aktualizację istniejącego klucza dopuszczamy, o ile nie ma innego zapisu w toku i miejsce jest bezpieczne. Uwaga: zmniejszenie limitu także przy odczycie już większego pliku zablokuje uruchomienie. Test wykonuj na nowym środowisku.

### Zadanie 5 — wątki

Główny: świat gracza, YamlConfiguration i serializacja, zmiana dane oraz wiadomość. Roboczy: Files.writeString i Files.move. Pracownik ma tylko przygotowany tekst i ścieżkę, a wynik wraca przez kolejkę. Dzięki temu nie współdzielimy aktywnego stanu gry ani konfiguracji Bukkit.

### Zadanie 6 — usuwanie domu

W klasie Podroze dodaj metodę:

```kotlin
fun usunDom(player: Player) {
    if (player.uniqueId !in dane.domy) {
        player.sendMessage(plugin.message("home-missing"))
        return
    }
    val nowe = dane.copy(domy = dane.domy - player.uniqueId)
    zapisz(player, nowe, "home-removed")
}
```

Operator minus dla Map tworzy mapę bez wskazanego klucza. Dopóki plik nie zostanie zapisany, dane nie zostaną podmienione.

W PowitanieCommand.kt dopisz gałąź do when:

```kotlin
"usundom" -> {
    if (args.size != 1) return false
    if (sender !is Player) {
        sender.sendMessage(plugin.message("player-only"))
        return true
    }
    podroze.usunDom(sender)
    true
}
```

Dodaj do messages:

```yaml
  home-removed: "{prefix}&aUsunieto dom z pliku."
  help-delhome: "&7/{label} usundom &8- &fusuwanie domu"
```

Wyświetl help-delhome w pomocy dla gracza oraz dopisz usundom do podpowiedzi dla graczy. Główne uprawnienie powitanie.uzyj nadal jest sprawdzane na początku obsługi komendy.

### Zadanie 7 — usuwanie warpa

W Podroze:

```kotlin
fun usunWarp(player: Player, rawName: String) {
    val name = rawName.lowercase()
    if (!nazwaWarpa.matches(name)) {
        player.sendMessage(plugin.message("warp-invalid"))
        return
    }
    if (name !in dane.warpy) {
        player.sendMessage(plugin.message("warp-missing", mapOf("name" to name)))
        return
    }
    val nowe = dane.copy(warpy = dane.warpy - name)
    zapisz(player, nowe, "warp-removed", mapOf("name" to name))
}
```

W PowitanieCommand:

```kotlin
"usunwarp" -> {
    if (args.size != 2) return false
    if (sender !is Player) {
        sender.sendMessage(plugin.message("player-only"))
        return true
    }
    if (!sender.hasPermission("powitanie.ustawwarp")) {
        sender.sendMessage(plugin.message("no-permission"))
        return true
    }
    podroze.usunWarp(sender, args[1])
    true
}
```

Dodaj warp-removed i help-delwarp w config.yml, wyświetl pomoc dla usunwarp tylko przy uprawnieniu powitanie.ustawwarp, a do pierwszego argumentu TabCompleter dodaj tę opcję również wyłącznie dla uprawnionego gracza. Dla drugiego argumentu, przed końcowym return emptyList(), użyj:

```kotlin
if (args.size == 2 && sender is Player &&
    args[0].equals("usunwarp", ignoreCase = true) &&
    sender.hasPermission("powitanie.ustawwarp")
) {
    return podroze.podpowiedziWarpow(args[1])
}
```

Nie usuwaj warpa bez sprawdzenia uprawnienia. Nowa nazwa warpa pojawia się w podpowiedziach dopiero po zatwierdzeniu, a usunięta znika dopiero po udanym zapisie.

### Zadanie 8 — kryteria zaliczenia

Wersja 1.7.1 w plugin.yml i build.gradle.kts, obie komendy działają, a format pliku pozostaje 1 — nie zmieniliśmy jego struktury. Zaliczenie oznacza nie tylko działające komendy, lecz także zachowanie poprawnego stanu po błędzie, po restarcie i podczas równoczesnych prób zapisu.

### Mini-test — odpowiedzi

1. Jest przechowywana w pamięci działającego procesu.
2. Wskazuje katalog danych pluginu na serwerze.
3. Config przechowuje ustawienia, plugin.yml metadane pluginu, a podroze.yml dane robocze.
4. Zamiana obiektów na zapis i odtworzenie obiektów z zapisu.
5. UUID reprezentuje tożsamość gracza, a nick może się zmienić.
6. Wersję schematu danych, niezależną od wersji JAR-a.
7. Błędne uznanie pliku za pusty mogłoby doprowadzić do nadpisania dotychczasowych danych.
8. Aby nie modyfikować poprzedniego dokumentu podczas przygotowania nowej treści.
9. Aby nie dopuścić do nadpisania nowszych danych starszą migawką.
10. Zachowujemy ostatni zatwierdzony stan, a wyjątek trafia do logu.
11. Nie. Najpierw operacja na dysku, potem potwierdzenie.
12. Nie. Potrzebujemy osobnych kopii i sprawdzania możliwości odzyskiwania.

## 21. Podsumowanie

Dzisiaj nauczyłaś się rozdzielać ustawienia i dane, budować ścieżkę do katalogu pluginu, serializować i odtwarzać mapy, sprawdzać poprawność danych i unikać częściowego nadpisania pliku. Wykorzystałaś też scheduler z poprzedniej lekcji, aby wykonać zapis poza głównym wątkiem bez rezygnowania z bezpiecznego zarządzania stanem.

Powitanie **1.7.0** zachowuje domy oraz warpy po normalnym restarcie, jeśli zapis został wcześniej pomyślnie zakończony. Błędny plik zatrzymuje włączenie pluginu i pozostaje zachowany. Wszystkie starsze funkcje nadal działają według wcześniejszych zasad. Kod referencyjny: [23_powitanie.zip](../projekty/23_powitanie.zip).

Nie publikuj katalogu serwera, plików danych użytkowników, światów ani wygenerowanych JAR-ów. Archiwum zawiera tylko źródła i zasoby.

## Dokumentacja

- [Spigot API — YamlConfiguration](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/configuration/file/YamlConfiguration.html)
- [Spigot API — ConfigurationSection](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/configuration/ConfigurationSection.html)
- [Spigot API — BukkitScheduler](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/scheduler/BukkitScheduler.html)
- [JDK 21 — Files](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/file/Files.html)
- [JDK 21 — FileChannel](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/channels/FileChannel.html)

---

**Następna: Poziom IV — Lekcja 8 (24) — Projekt etapowy: kompletny plugin Spigot.** Zdobytą wiedzę wykorzystamy do stworzenia samodzielnego SimpleWarpX: komendy, uprawnienia, zdarzenia, konfiguracja, trwały zapis i testy po restarcie.
