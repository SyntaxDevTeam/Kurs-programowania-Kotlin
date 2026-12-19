# Poziom V — Lekcja 1 (25) — Migracja Spigot na Paper

**Poziom:** V — Przejście na Paper i bardziej zaawansowane pluginy  
**Lekcja:** 1 z 7 w Poziomie V (25 z 36 w całym kursie)  
**Temat:** przenoszenie SimpleWarpX na Paper, zależności, obsługa ruchu i testy regresji  
**Czas:** 120–180 minut, najlepiej w dwóch spotkaniach (90–120 minut przy gotowym środowisku testowym)  
**Potrzebujesz:** IntelliJ IDEA, JDK 21, Gradle 9.3.0 (Wrapper w gotowym projekcie), Minecraft 1.21.11, lokalny Spigot i Paper 1.21.11, dostęp do sieci przy pierwszym budowaniu, konta gracza i operatora do prób  
**Wymagana wiedza:** lekcje 14–24, zwłaszcza zdarzenia, zadania opóźnione, uprawnienia i zapis danych

## 1. Co dziś zbudujemy?

Wyobraź sobie, że po zmianie silnika serwera gracz pisze do Ciebie „Nie mogę dostać się na rynek. Wystarczy, że odrobinę się przesunę, i teleportacja znika”.

W poprzedniej lekcji ustaliłaś konkretną zasadę. Gracz może rozejrzeć się i przesunąć stopy w obrębie jednego bloku. Dopiero przejście na inny blok przerywa odliczanie. Jak sprawdzisz, czy po migracji ta zasada nadal obowiązuje?

Dziś przygotujesz **SimpleWarpX 1.1.0**. Najpierw uruchomisz dotychczasową wersję na drugim silniku. Później zmienisz projekt w IntelliJ IDEA. Na koniec wykorzystasz jedną metodę Paper i spróbujesz wykryć błąd, którego sama kompilacja nie ujawni.

Zachowaj własne rozwiązanie z lekcji 24. Jeżeli wprowadziłaś w nim dodatkowe funkcje, do pierwszej próby użyj wersji referencyjnej. Własne zmiany przeniesiesz po uzyskaniu porównywalnych wyników.

## 2. Co właściwie przenosimy?

Gdy wpisujesz `/swx list`, serwer odbiera komendę, odnajduje plugin i wywołuje jego kod. Podczas pisania tego kodu serwer w ogóle nie musi być uruchomiony. Skąd zatem IntelliJ wie, że obiekt gracza ma metodę `hasPermission`?

| Element | Jego rola | Kiedy go potrzebujesz |
|---|---|---|
| Silnik serwera | Uruchamia świat, obsługuje graczy i wywołuje pluginy | Podczas gry |
| API | Opisuje dostępne klasy, metody i ich zachowanie | Gdy piszesz kod i sprawdzasz jego poprawność |
| Gradle | Pobiera zależności i organizuje budowanie | Przy synchronizacji i budowaniu |
| JAR pluginu | Zawiera skompilowany program oraz zasoby | Przy instalacji |
| Katalog danych | Przechowuje ustawienia administratora i warpy | Między uruchomieniami |

Paper obsługuje wiele pluginów korzystających ze wspólnej części Bukkit i Spigot. Dlatego warto zacząć od uruchomienia istniejącego JAR-a. W drugą stronę łatwo napotkać ograniczenie. Klasa o tej samej nazwie może mieć na Paper dodatkowe metody.

Przyjrzyj się dwóm pytaniom, które możesz zadać w obsłudze zdarzenia ruchu.

```kotlin
val gracz = event.player
```

Zdarzenie udostępnia gracza na obu platformach. Teraz zapytaj o zmianę bloku.

```kotlin
val zmienionoBlok = event.hasChangedBlock()
```

W Paper 1.21.11 odpowiedź ma typ `Boolean`. W Spigot API używanym w lekcji 24 tej metody nie ma. Oba fragmenty zakładają parametr `event` typu `PlayerMoveEvent`. Zwróć uwagę, że nawet pakiet `org.bukkit.event.player` pozostał taki sam. O dostępności metody przekonasz się, sprawdzając dokumentację wybranej platformy i jej wersji.

## 3. Zaplanuj eksperyment

**Regresja** to sytuacja, w której po zmianie przestaje działać coś, co działało wcześniej. Aby ją rozpoznać, potrzebujesz wcześniejszego wyniku. Sama informacja „po zmianie jest błąd” jeszcze nie mówi, kiedy się pojawił.

| Próba | Serwer 1.21.11 | Zależność przy budowaniu | Warunek ruchu |
|---|---|---|---|
| A | Spigot | Spigot API | Porównanie świata i współrzędnych |
| B | Paper | Spigot API, dokładnie ten sam JAR co w A | Jak w A |
| C | Paper | Paper API | Nadal ręczne porównanie |
| D | Paper | Paper API | `hasChangedBlock()` |

Jeżeli A i B działają, a C nie, wróć do różnic w budowaniu i sprawdź, który plik zainstalowałaś. Jeżeli dopiero D zmienia reakcję na ruch, zacznij od metody obsługującej zdarzenie. To wskazówki do dalszej diagnozy. Nawet podczas starannej próby mogłaś stanąć w innym miejscu.

W archiwum znajdziesz `TESTY.md`. Uzupełniaj go na bieżąco. Puste pole oznacza brak pomiaru. Zapisuj również niepowodzenia.

## 4. Próba A — przygotuj powtarzalny przykład

1. Uruchom lokalny serwer testowy z lekcji 24 z `SimpleWarpX-1.0.0-all.jar`. Zapisz wynik `/version` i `/version SimpleWarpX`. Użyj świata przeznaczonego do ćwiczeń.
2. Przygotuj płaski plac z kamienia. Nad nim pozostaw co najmniej dwa bloki powietrza. Stań na środku i jako operator wpisz `/swx set rynek`. Poczekaj na potwierdzenie zapisu. Komunikat o trwającym zapisie to dopiero początek operacji.
3. Odejdź kilka bloków, pozostając w pobliżu. Wpisz `/swx list`, a potem `/swx go rynek`. Przy ustawieniu domyślnym poczekasz około trzech sekund przy 20 TPS. Sprawdź, czy znalazłaś się na środku zapisanego bloku.
4. Wróć na miejsce startu. Powtórz próbę z obrotem głowy, a następnie z przejściem o cały blok. Zapisz komunikat i końcową pozycję osobno.
5. Zatrzymaj serwer poleceniem `stop` w konsoli. Poczekaj na zakończenie procesu. Zachowaj osobną kopię całego katalogu testowego, w tym światów i `plugins/SimpleWarpX/`. Oznacz ją jako stan A. Do kolejnych prób używaj kopii roboczej.

Dlaczego kopiujesz również świat? Otwórz `WarpPoint.kt`. Pole `worldId` przechowuje UUID świata. Świat utworzony od nowa pod nazwą `world` może mieć inny identyfikator. Wtedy nazwa warpa nadal pojawi się na liście, a `Bukkit.getWorld(p.worldId)` nie odnajdzie celu. Zachowaj pliki `uid.dat`. Nie wczytuj dwóch kopii tego samego świata do jednej instancji.

## 5. Próba B — ten sam plik na Paper

Pobierz [Paper dla wersji 1.21.11](https://papermc.io/downloads/paper) z archiwum wersji. Zanotuj numer buildu. W roboczej kopii zatrzymanego serwera umieść JAR silnika w głównym katalogu, obok `server.properties`. Nadaj mu nazwę `paper.jar`. Dotychczasowy JAR silnika odłóż poza katalog roboczy. W `plugins/` zostaw wersję 1.0.0 pluginu.

W terminalu otwartym w katalogu kopii wykonaj kolejno polecenia.

```bash
java -version
java -Xms1G -Xmx2G -jar paper.jar --nogui
```

Pierwsze sprawdza środowisko uruchomieniowe. Do Paper 1.21.11 używamy JDK 21. Drugie uruchamia serwer z przykładowym przydziałem pamięci. Przy pierwszym starcie potrzebny jest dostęp do sieci. Jeśli serwer wymaga akceptacji EULA, przeczytaj ją i kontynuuj tylko wtedy, gdy zgadzasz się na jej warunki.

Po zakończeniu startu poszukaj w logu komunikatu z `onEnable()`. Przy jednym zapisanym punkcie interesuje nas taki fragment.

```text
SimpleWarpX gotowy. Liczba warpow: 1
```

To oczekiwany przykład. Jeśli miałaś już inne punkty, porównaj liczbę z własnym wynikiem. Sprawdź silnik poleceniem `/version`. Powtórz próby z placu, zanim zaczniesz edytować projekt.

**Punkt kontrolny.** Gdybyś zakończyła pracę w tym miejscu, korzystałabyś już z serwera Paper, ale nadal rozwijałabyś plugin w oparciu o Spigot API. Możesz teraz zrobić przerwę.

## 6. Próba C — zmieniamy zależność

Rozpakuj ZIP z lekcji 24 do osobnego katalogu. Otwórz folder zawierający `settings.gradle.kts`. Jeśli chcesz tylko sprawdzić wynik końcowy, użyj ZIP z lekcji 25 i przejdź od razu do próby D. W raporcie oznacz pominięte próby.

W `build.gradle.kts` odszukaj dwie linie z poprzedniego projektu.

```kotlin
    maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
```

```kotlin
    compileOnly("org.spigotmc:spigot-api:1.21.11-R0.1-SNAPSHOT")
```

Pierwsza wskazuje miejsce pobierania bibliotek. Druga określa, czego szukamy. Usuń obie i wstaw odpowiedniki Paper w tych samych sekcjach. Zmienimy też numer wydania na 1.1.0. Oto cały plik po zmianach.

```kotlin
plugins {
    kotlin("jvm") version "2.3.20"
    id("com.gradleup.shadow") version "9.3.0"
}

group = "pl.nauka"
version = "1.1.0"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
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

Przeczytaj nową zależność od lewej do prawej.

- `io.papermc.paper` to grupa publikująca bibliotekę.
- `paper-api` to nazwa artefaktu, czyli konkretnej biblioteki w tej grupie.
- `1.21.11-R0.1-SNAPSHOT` identyfikuje linię API. Dla tej wersji Minecraft kolejne aktualizacje biblioteki mogą mieć ten sam zapis wersji. Numer buildu uruchomionego serwera zapisuj oddzielnie.

`compileOnly` udostępnia API kompilatorowi. Implementację podczas gry dostarcza serwer. Nie dopisuj drugiego API „na wszelki wypadek”. Obie biblioteki zawierają klasy o tych samych nazwach i trudno będzie ustalić, którą widzi kompilator.

`implementation(kotlin("stdlib"))` zapewnia bibliotekę standardową Kotlina. Shadow umieszcza ją w pliku z końcówką `-all.jar`. Powiązanie `dependsOn` sprawia, że zadanie `build` uruchamia również `shadowJar`.

Kotlin 2.3.20 współpracuje z Gradle 9.3.0. Wersja Shadow 9.3.0 jest numerem osobnego narzędzia. Zbieżność numerów nie oznacza, że zawsze muszą być jednakowe. `jvmToolchain(21)` wskazuje narzędzia kompilacji. Sprawdź osobno JVM uruchamiającą Gradle w ustawieniach IDE oraz wynik `java -version` w terminalu serwera.

## 7. Manifest i sposób ładowania

W `src/main/resources/plugin.yml` zmień jedynie `version`. Porównaj cały wynik.

```yaml
name: SimpleWarpX
version: '1.1.0'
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

| Pole | Co z niego wynika |
|---|---|
| `name` | Plugin nadal nazywa się SimpleWarpX i korzysta z dotychczasowego katalogu danych |
| `version` | Administrator rozpoznaje wydanie 1.1.0 |
| `main` | Serwer ma odnaleźć wskazaną klasę dziedziczącą po `JavaPlugin` |
| `api-version` | Deklarujemy wersję API serwera, dla której przygotowaliśmy plugin |
| `commands` | `getCommand("simplewarpx")` może odszukać komendę zadeklarowaną w manifeście |

Numer wydania występuje w dwóch miejscach. Gradle użyje go w nazwie pliku, a serwer odczyta wartość z manifestu. W naszym projekcie nic ich automatycznie nie synchronizuje.

Nadal korzystamy z klasycznego mechanizmu pluginów Bukkit obsługiwanego przez Paper. Paper oferuje też odrębny format `paper-plugin.yml` i możliwość użycia własnego `PluginLoader` do przygotowania środowiska ładowania, na przykład dodatkowych bibliotek. Samo korzystanie z Paper API tego nie wymaga. Zmiana nazwy manifestu naruszyłaby założenia obecnej rejestracji komend. Zostaw jeden `plugin.yml`.

## 8. Budowanie i wymiana JAR-a

W IntelliJ IDEA odśwież projekt Gradle. Teraz pozostaw jeszcze stary `WarpListener.kt`. Wrapper to zestaw skryptów pozwalający uruchamiać ustaloną wersję Gradle bez osobnej instalacji. W gotowym archiwum lekcji 25 znajduje się kompletny Wrapper 9.3.0. Jeżeli wykonujesz migrację na podstawie projektu z lekcji 24, który go nie zawiera, skopiuj z archiwum lekcji 25 pliki `gradlew`, `gradlew.bat` i cały katalog `gradle/wrapper/`. Nie kopiuj kodu listenera z nowej wersji — przed próbą C powinien pozostać bez zmian.

Jeżeli chcesz zamiast tego wygenerować Wrapper samodzielnie, możesz użyć zainstalowanego Gradle 9.3.0:

```bash
gradle --version
gradle wrapper --gradle-version 9.3.0
```

W IntelliJ IDEA w ustawieniach Gradle wybierz dystrybucję z pliku `gradle-wrapper.properties` i JVM w wersji 21. Pierwsze uruchomienie Wrappera może pobrać dystrybucję Gradle i zależności projektu; dołączony Wrapper sprawdza sumę SHA-256 pobieranej dystrybucji. W następnych krokach korzystamy już z jego skryptów.

Linux i macOS (jeżeli program rozpakowujący nie zachował prawa do wykonania, jednorazowo użyj `chmod +x gradlew`):

```bash
./gradlew --version
./gradlew clean build
```

Windows PowerShell

```powershell
.\gradlew.bat --version
.\gradlew.bat clean build
```

`clean` usuwa poprzednie wyniki budowania w projekcie. Pliki zainstalowane na serwerze pozostają na swoim miejscu. Po `BUILD SUCCESSFUL` odszukaj `build/libs/SimpleWarpX-1.1.0-all.jar`. Sprawdź zawartość narzędziem z JDK.

```bash
jar tf build/libs/SimpleWarpX-1.1.0-all.jar
```

Na liście poszukaj `plugin.yml` i `config.yml` w katalogu głównym, `pl/nauka/simplewarpx/SimpleWarpX.class` oraz `kotlin/Unit.class`. Klasy serwera, takie jak `org/bukkit/Bukkit.class`, nie powinny trafić do archiwum.

Zatrzymaj Paper, odłóż dotychczasowy JAR pluginu poza `plugins/`, skopiuj nowy plik i uruchom serwer. Powtórz próby A. **Wersje C i D będą miały tę samą nazwę pliku.** Odłóż kopię pośrednią do katalogu C poza serwerem, zanim ponownie użyjesz `clean`. Po każdej zmianie kodu ponów budowanie, zatrzymanie, wymianę i start. `/swx reload` odczytuje ustawienia, nie wymienia klas w pamięci.

## 9. Próba D — jak dokładnie rozumiesz ruch?

Otwórz `WarpListener.kt`. W wersji 1.0.0 po sprawdzeniu, czy gracz czeka na teleportację, wykonywałaś następujący fragment.

```kotlin
        val to = event.to ?: return
        val from = event.from
        if (from.world != to.world || from.blockX != to.blockX ||
            from.blockY != to.blockY || from.blockZ != to.blockZ
        ) {
            service.cancel(event.player, "moved")
        }
```

`from` oznacza lokalizację przed ruchem, a `to` proponowaną lokalizację docelową zdarzenia. Operator `||` łączy alternatywy. Wystarczy inny świat albo zmiana choć jednej współrzędnej bloku. Zastanów się, dlaczego wcześniej użyłaś `blockX` zamiast `x`.

Wyobraź sobie przejście wzdłuż osi X. Świat, Y i Z pozostają bez zmian.

| X przed | X po | Blok przed i po | Zmieniła się pozycja? | Zmienił się blok? |
|---|---|---|---|---|
| 10,20 | 10,20 (obrót) | 10 → 10 | nie | nie |
| 10,20 | 10,95 | 10 → 10 | tak | nie |
| 10,95 | 11,01 | 10 → 11 | tak | tak |
| −0,01 | 0,01 | −1 → 0 | tak | tak |

Odległość w drugim wierszu jest większa niż w trzecim. Mimo to dopiero w trzecim przekraczasz granicę. Dla liczb ujemnych obowiązuje zaokrąglenie w dół. Blok −1 obejmuje wartości od −1 włącznie do zera bez zera. Zamiana przez `toInt()` obcięłaby część ułamkową i dla −0,01 dałaby błędne zero.

### Przykład samodzielny — kiedy naprawdę przekraczasz granicę bloku?

Uruchom poniższy program bez serwera Minecraft. Funkcja `floor` z biblioteki standardowej Kotlina zaokrągla liczbę w dół, a `toInt()` zamienia wynik na liczbę całkowitą. Dzięki temu możemy odtworzyć sposób wyznaczania indeksu bloku dla jednej osi.

```kotlin-run
import kotlin.math.floor

fun indeksBloku(x: Double): Int = floor(x).toInt()

fun porownajBloki(przed: Double, po: Double) {
    val pierwszy = indeksBloku(przed)
    val drugi = indeksBloku(po)
    println("$pierwszy -> $drugi: ${pierwszy != drugi}")
}

fun main() {
    porownajBloki(10.20, 10.20)
    porownajBloki(10.20, 10.95)
    porownajBloki(10.95, 11.01)
    porownajBloki(-0.01, 0.01)
}
```

Wynik:

```text
10 -> 10: false
10 -> 10: false
10 -> 11: true
-1 -> 0: true
```

Obserwujesz różnicę między zmianą współrzędnej a zmianą bloku. Pierwsze dwa przejścia nie przerywają odliczania, dwa następne powinny je przerwać. Zmień wartości w wywołaniach i sprawdź zachowanie wokół innych granic, np. 20 i −1. To uproszczony model jednej osi; rzeczywisty serwer uwzględnia trzy osie oraz świat.

### Wykorzystanie Paper API w projekcie

W Paper możesz wybrać `hasChangedPosition()` lub `hasChangedBlock()`. Pierwsza metoda reaguje także na zmianę pozycji w obrębie bloku. Druga odpowiada dotychczasowej regule. Wariant `hasExplicitlyChangedBlock()` pomija ewentualną zmianę świata. Chcemy zachować sprawdzenie świata.

Zastąp zawartość `src/main/kotlin/pl/nauka/simplewarpx/WarpListener.kt` poniższym kodem.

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
        if (event.hasChangedBlock()) {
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

Prześledź przebieg od góry.

1. `MONITOR` pozwala obserwować wynik zdarzenia po standardowych etapach obsługi. `ignoreCancelled = true` pomija zdarzenia już anulowane. Nie modyfikujemy przebiegu ruchu gracza.
2. `isWaiting` sprawdza obecność zadania przypisanego do UUID. Jeśli gracz nie czeka, od razu wychodzimy z metody.
3. Po zmianie bloku `service.cancel` usuwa zadanie z mapy i zatrzymuje odliczanie. Klucz `moved` wybiera komunikat z konfiguracji. Gracz nadal może chodzić.
4. Inna teleportacja ma własną obsługę. Nawet przeniesienie w obrębie jednego bloku kończy oczekiwanie. Wyjście i śmierć również usuwają zadanie, bez wysyłania komunikatu o ruchu.

### Dlaczego nie usuwamy drugiego sprawdzenia?

W `WarpService.go` wciąż znajduje się taki fragment zadania opóźnionego.

```kotlin
            if (!origin.sameBlock(online.location)) {
                plugin.tell(online, "moved")
                return@Runnable
            }
```

Zdarzenie porównuje początek i koniec **jednego ruchu**. Zadanie porównuje pozycję z chwili wpisania komendy z pozycją **na końcu odliczania**. Wyjdź na sąsiedni blok i wróć przed upływem trzech sekund. Sam końcowy warunek uznałby, że gracz stoi we właściwym miejscu. Listener zdążył jednak anulować zadanie już przy pierwszym przejściu. Właśnie dlatego w testach uwzględnimy powrót.

#### Przykład samodzielny — powrót na początkowy blok

Lista zawiera indeksy bloku zajmowanego przez gracza w kolejnych chwilach. Porównamy dwa sposoby wykrywania ruchu. Pierwszy bierze pod uwagę tylko pozycje skrajne, drugi każdy kolejny krok.

```kotlin-run
fun main() {
    val bloki = listOf(10, 11, 10)

    val innyBlokNaKoncu = bloki.first() != bloki.last()
    var przekroczonoGranice = false

    for (i in 1 until bloki.size) {
        if (bloki[i - 1] != bloki[i]) {
            przekroczonoGranice = true
            break
        }
    }

    println("Inny blok na koncu: $innyBlokNaKoncu")
    println("Przekroczono granice: $przekroczonoGranice")
}
```

Wynik:

```text
Inny blok na koncu: false
Przekroczono granice: true
```

Pętla wykryła pierwsze przejście z bloku 10 na 11, nawet jeśli gracz wrócił na blok 10. Działa to podobnie do listenera, który reaguje w chwili ruchu. Nie zastępuj jednak listenera taką listą: na serwerze wystarczy od razu anulować oczekujące zadanie.

A co z własną teleportacją? Na początku zadania `pending.remove(uuid)` usuwa wpis. Gdy `online.teleport(...)` wywoła zdarzenie teleportacji, `cancel` nie znajdzie już zadania tego gracza. Wynik teleportacji decyduje o wysłaniu wiadomości o sukcesie lub niepowodzeniu.

Zbuduj projekt ponownie i zainstaluj wynik jak w punkcie 8. Dopiero teraz kod wywołuje metodę charakterystyczną dla Paper. Uruchomienie pluginu bez błędu nie wystarcza do potwierdzenia obecności tej metody. Aby do niej dojść, musisz rozpocząć odliczanie i wywołać ruch.

## 10. Co zawiera gotowy projekt?

Pobierz załączony do lekcji samodzielny projekt Gradle SimpleWarpX 1.1.0. Rozpakuj całe archiwum w pustym folderze i otwórz go w IntelliJ IDEA. Wszystkie klasy znajdują się w `src/main/kotlin/pl/nauka/simplewarpx/`.

| Plik | Odpowiedzialność |
|---|---|
| `settings.gradle.kts` | Ustala nazwę projektu SimpleWarpX |
| `build.gradle.kts` | Dobiera narzędzia, zależności i buduje JAR |
| `gradlew`, `gradlew.bat`, `gradle/wrapper/` | Pozwalają uruchomić Gradle 9.3.0 i zweryfikować pobieraną dystrybucję |
| `SimpleWarpX.kt` | Wczytuje dane, rejestruje komendę i listener, wysyła komunikaty, zatrzymuje usługę |
| `WarpCommand.kt` | Sprawdza nadawcę, uprawnienia, argumenty i podpowiada nazwy |
| `WarpPoint.kt` | Opisuje cel, porównuje bloki i zawiera funkcję walidacji nazwy |
| `WarpStore.kt` | Odczytuje i sprawdza YAML, przygotowuje tekst i zapisuje plik atomowo |
| `WarpService.kt` | Przechowuje punkty i zadania, sprawdza cel oraz koordynuje zapis |
| `WarpListener.kt` | Reaguje na ruch, teleportację, śmierć i wyjście |
| `src/main/resources/plugin.yml` | Opisuje plugin, komendę, alias i uprawnienia |
| `src/main/resources/config.yml` | Zawiera ustawienia początkowe i teksty wiadomości |
| `README.md`, `TESTY.md`, `.gitignore` | Instrukcja, karta prób i reguły pomijania plików roboczych |

Dla przykładu prześledź `/swx set Rynek`. Po kontroli uprawnień komenda przekazuje nazwę do usługi. Funkcja `warpName` normalizuje ją do `rynek`. Usługa pobiera położenie gracza i sprawdza cel. Przygotowuje nowy zestaw punktów. Dopiero po udanym zapisie otrzymujesz potwierdzenie. Zachowujemy mechanizm z lekcji 24, łącznie z ograniczeniem do jednego zapisu jednocześnie.

W `config.yml` pozostaje ten fragment.

```yaml
# Czas w sekundach przy 20 TPS. Zakres: 1-30.
teleport-delay-seconds: 3
```

Żeby ułatwić próby, możesz tymczasowo ustawić 8 w serwerowym `plugins/SimpleWarpX/config.yml` i jako operator wykonać `/swx reload`. Nowe odliczanie przy 20 TPS potrwa około ośmiu sekund, czyli 160 ticków. Już zaplanowane zadanie ma własny termin. Po próbach przywróć poprzednią wartość.

`saveDefaultConfig()` przygotowuje plik przy pierwszym uruchomieniu. Wymiana JAR-a pozostawia istniejące ustawienia administratora. `warps.yml` powstaje przy zapisie i jest odczytywany przy starcie. Nie edytuj go w trakcie pracy serwera.

## 11. Sprawdź najważniejsze zachowania

Najpierw wykonaj ten sam zestaw na każdym etapie. Do prób ruchu stań kilka bloków od rynku. Zacznij od `/swx go rynek`, poczekaj na komunikat o odliczaniu i dopiero wtedy wykonaj czynność. Każdy wiersz to oddzielna próba. W ekranie F3 porównuj współrzędne bloku stóp, a nie bloku wskazanego celownikiem.

| Czynność | Oczekiwany wynik |
|---|---|
| Stój nieruchomo | Po odliczaniu trafiasz na rynek |
| Obróć głowę | Odliczanie trwa |
| Przesuń się ze środka odrobinę, bez zmiany bloku | Docierasz do celu |
| Przejdź na sąsiedni blok i wróć | Natychmiastowe anulowanie przy wyjściu, brak późniejszej teleportacji |
| Wskocz na wyższy blok | Zmiana wysokości bloku też przerywa oczekiwanie |
| Wykonaj `/swx cancel` dwukrotnie | Najpierw anulowanie, następnie informacja o braku zadania |
| Wpisz ponownie `/swx go rynek` | Drugie zadanie nie powstaje, pierwsze nadal działa |
| Poproś operatora o teleportację w inne miejsce | Po pierwotnym terminie pozostajesz tam, gdzie przeniósł Cię operator |
| Wyjdź i wejdź ponownie albo sprawdź śmierć na pustej postaci testowej | Po powrocie lub odrodzeniu stare zadanie nie działa |

### Komendy, uprawnienia i dane

- Zwykła graczka z domyślnymi uprawnieniami może używać `/swx list` i `/swx go rynek`. Sprawdź, czy `/swx set sklep`, `/swx delete rynek` i `/swx reload` zostają odrzucone. Potwierdź, że lista się nie zmieniła.
- Wpisz `/swx go ry` i naciśnij Tab. Przy istniejącym rynku powinnaś zobaczyć `rynek`. Porównaj propozycje po `/swx ` dla operatora i zwykłej graczki. Ukrycie podpowiedzi samo w sobie nie chroni komendy, dlatego wpisz ją także ręcznie.
- W konsoli użyj `swx list` oraz `swx go rynek`. Lista jest dostępna, a próba przeniesienia konsoli daje informację o wymaganym graczu.
- Porównaj `/swx go`, `/swx go !!!` i `/swx go brak123` przy braku takiego punktu. Oczekuj kolejno wskazówki o składni, odrzucenia nazwy i informacji o nieistniejącym punkcie.
- Jako operator zapisz `/swx set Sklep`. Po potwierdzeniu sprawdź `/swx go sklep`. Zatrzymaj serwer, uruchom go ponownie i sprawdź oba punkty. Usuń tylko testowy sklep, poczekaj na potwierdzenie i po kolejnym restarcie sprawdź, czy rynek pozostał.
- W dodatkowej kopii zatrzymanego serwera zabezpiecz `warps.yml`, a następnie zastąp jego zawartość niepoprawnym YAML, na przykład `warps: [`. Oczekuj błędu odczytu i wyłączenia pluginu bez nadpisania pliku. Zatrzymaj kopię i przywróć oryginał. Nigdy nie wykonuj tej próby na jedynym egzemplarzu danych.

### Cel dostępny na początku może przestać być dostępny

Ustaw osiem sekund. Poproś drugą osobę, aby po rozpoczęciu odliczania wstawiła kamień dokładnie tam, gdzie po teleportacji znalazłyby się stopy gracza. Punkt powinien zostać odrzucony przy końcowej kontroli. Usuń przeszkodę i powtórz próbę. Zapisz oba wyniki.

Usługa wymaga załadowanego chunku, odpowiedniej wysokości, miejsca wewnątrz granicy świata, powietrza na stopy i głowę oraz podłoża z krótkiej listy. Dopuszcza kamień, bruk, blok trawy, ziemię i dębowe deski. Nie wczytuje odległego chunku na żądanie. Gdy punkt istnieje, a jest niedostępny, poproś drugą osobę o podejście do celu i ponów próbę. Te kontrole ograniczają ryzyko, ale nie opisują wszystkich zagrożeń w świecie gry.

## 12. Jak czytać błędy po migracji?

Zacznij od ustalenia momentu wystąpienia błędu. W logu znajdź pierwszą informację o niepowodzeniu, przeczytaj przyczynę po `Caused by`, jeśli występuje, i poszukaj pierwszego wiersza zawierającego `pl.nauka.simplewarpx`. Poniższe fragmenty to przykłady diagnostyczne.

| Objaw | Co sprawdzić w pierwszej kolejności |
|---|---|
| `Could not resolve io.papermc.paper:paper-api` | Adres repozytorium, wersję, tryb offline i dalszy komunikat o sieci |
| `Unresolved reference: hasChangedBlock` | Zależność na ścieżce kompilacji, typ parametru oraz synchronizację Gradle |
| `NoClassDefFoundError: kotlin/...` | Czy na serwer skopiowałaś wariant `-all.jar` i czy zawiera bibliotekę standardową |
| `NoSuchMethodError` przy ruchu | Porównaj klasę i metodę w błędzie z API działającego silnika, sprawdź `/version` |
| `Brak komendy w plugin.yml` | Nazwę `simplewarpx` pod `commands` i zawartość manifestu w zainstalowanym JAR-ze |
| Po starcie jest zero warpów | Sprawdź katalog roboczy serwera oraz kopię danych, zanim utworzysz nowe punkty |
| Plugin działa, ale kolorowanie wywołuje ostrzeżenie o przestarzałym API | Odszukaj użycie `ChatColor`. Zachowujemy je do lekcji 26 |

Gdy IDE i terminal pokazują różne wyniki, sprawdź zależności faktycznie wybrane przez Gradle.

```bash
./gradlew dependencyInsight --dependency paper-api --configuration compileClasspath
./gradlew dependencyInsight --dependency spigot-api --configuration compileClasspath
```

W PowerShell użyj `.\gradlew.bat` zamiast `./gradlew`. Pierwszy raport powinien zawierać Paper API 1.21.11. W drugim oczekujemy braku pasującej zależności. Raport dotyczy kompilacji, więc wciąż trzeba sprawdzić wersję uruchomionego serwera.

## 13. Jak opisać zgodność i wrócić do poprzedniego stanu?

Rozróżniaj **platformę docelową** i **sprawdzoną konfigurację**. Pierwsza wynika z decyzji w projekcie. Drugą możesz wpisać dopiero po wykonaniu testów, wraz z numerem buildu, wersją środowiska i zakresem prób.

- SimpleWarpX 1.0.0 był przygotowany dla Spigot 1.21.11. Wynik próby B dotyczy konkretnego buildu Paper.
- SimpleWarpX 1.1.0 wymaga metody Paper. Nie deklaruj obsługi Spigot dla tego wydania.
- Folia wymaga osobnej analizy sposobu planowania zadań i dostępu do świata. Klasyczny scheduler w `WarpService` nie daje podstaw do deklarowania zgodności z Folia.

W razie niepowodzenia zatrzymaj kopię roboczą i zachowaj jej logi. Przywróć pełny stan A do osobnego pustego katalogu. Uruchom poprzedni silnik z poprzednim pluginem i sprawdź listę oraz teleportację. Cofnięcie kopii usuwa z przywróconego stanu zmiany wykonane po jej utworzeniu. Samo podmienienie JAR-a nie odwróci ewentualnych zmian w plikach świata.

## 14. Zadania do samodzielnego wykonania

### Zadanie 1. Cztery numery

Wyjaśnij własnymi słowami, co w projekcie oznaczają 1.1.0, 1.21.11, 21 i 9.3.0. Który numer zmienisz, wydając poprawkę samego pluginu?

### Zadanie 2. Podejrzana konfiguracja

Oceń poniższy fragment. Przygotuj poprawną sekcję dla wersji 1.1.0 i wyjaśnij, gdzie po instalacji znajdzie się implementacja API.

```kotlin
dependencies {
    compileOnly("org.spigotmc:spigot-api:1.21.11-R0.1-SNAPSHOT")
    implementation("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    implementation(kotlin("stdlib"))
}
```

### Zadanie 3. Granica bloku

Dla stałych Y, Z i świata przewidź decyzję listenera przy przejściach X z −1,10 na −1,01, z −1,01 na −1,00 i z 0,80 na 0,15. Następnie rozważ zmianę wyłącznie Y z 64,99 na 65,00. W każdym przypadku gracz czeka na teleportację.

### Zadanie 4. Własna funkcja

Napisz funkcję `powinnaAnulowac(czeka: Boolean, zmianaBloku: Boolean): Boolean`. Wypisz wyniki dla wszystkich czterech kombinacji. Uzasadnij, dlaczego dwie osobne instrukcje w listenerze też są dobrym rozwiązaniem.

### Zadanie 5. Komunikat startowy

W roboczej kopii dopisz w `onEnable` po udanej rejestracji zdarzeń jeden komunikat zawierający nazwę silnika, wersję serwera i liczbę warpów. Skąd odczytasz te wartości? Jak sprawdzisz wynik po restarcie?

### Zadanie 6. Wykryj zbyt czuły warunek

W osobnej kopii zmień `hasChangedBlock()` na `hasChangedPosition()`. Wybierz dwie próby, z których tylko jedna ujawni różnicę. Zbuduj, sprawdź i przywróć wersję referencyjną. Zapisz oczekiwane oraz rzeczywiste zachowanie.

### Zadanie 7. Zaginiony rynek

Po przejściu na Paper lista zawiera `rynek`. Po `/swx go rynek` od razu pojawia się informacja o niedostępnym celu. Przygotuj plan diagnozy bez usuwania warpa i bez ręcznego przepisywania UUID. Uwzględnij test rozróżniający problem chunku i przeszkody.

### Zadanie 8. Zaliczenie migracji

Przeprowadź próby A–D na kopiach, uzupełnij kartę wyników i zbuduj finalny JAR. Sprawdź co najmniej ruch wewnątrz bloku, wyjście i powrót, uprawnienia, błędne argumenty, inną teleportację, trwałość danych i blokadę celu podczas oczekiwania. Dołącz krótki opis zgodności oraz przećwicz przywrócenie kopii. Jeśli etap się nie powiedzie, podaj pierwszy objaw i sposób jego odtworzenia.

## 15. Mini-test

1. Dlaczego próba B wymaga dokładnie tego samego pliku co A?
2. Czy działanie wersji 1.0.0 na Paper dowodzi, że skompilowano ją z Paper API?
3. Co może się stać, gdy zachowasz oba API na ścieżce kompilacji?
4. Dlaczego zmiana `api-version` na `1.1.0` byłaby pomyłką?
5. Czy do wywołania `hasChangedBlock()` trzeba dodać `paper-plugin.yml`?
6. Co stanie się po przesunięciu z X równym 5,99 na 6,01 w trakcie odliczania?
7. Dlaczego końcowe porównanie pozycji nie wykrywa każdego niedozwolonego ruchu?
8. Co odróżnia anulowanie zadania od anulowania zdarzenia ruchu?
9. Dlaczego gracz po własnej teleportacji nie dostaje komunikatu o jej anulowaniu przez listener?
10. Co sprawdzisz, jeśli serwer pokazuje 1.0.0, choć skopiowałaś plik nazwany 1.1.0?
11. Dlaczego po zmianie `warps.yml` samo `/swx reload` nie jest testem odczytu danych?
12. Jak opiszesz zgodność z Folia po udanych próbach na Paper?

## 16. Odpowiedzi i przykładowe rozwiązania

### Zadanie 1

1.1.0 to wydanie pluginu, 1.21.11 określa wybraną wersję Minecraft i linię API, 21 to wersja JDK. Gradle oraz Shadow mają tu niezależnie numer 9.3.0. Dla drobnej poprawki wybrałabym 1.1.1 w skrypcie i manifeście, zachowując pozostałe wersje.

### Zadanie 2

```kotlin
dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    implementation(kotlin("stdlib"))
}
```

Usuwamy drugą bibliotekę z pokrywającymi się klasami. Zakres `implementation` mógłby wciągnąć Paper API i jego zależności do archiwum Shadow. Serwer udostępnia implementację po uruchomieniu, plugin dostarcza własną bibliotekę standardową Kotlina.

### Zadanie 3

Kolejne pary indeksów bloków to −2 → −2, −2 → −1, 0 → 0 oraz 64 → 65. Odliczanie zostanie przerwane w drugiej i czwartej próbie. Wartość dokładnie równa −1 należy już do bloku −1.

### Zadanie 4

```kotlin-run
fun powinnaAnulowac(czeka: Boolean, zmianaBloku: Boolean): Boolean {
    return czeka && zmianaBloku
}

fun main() {
    println(powinnaAnulowac(false, false))
    println(powinnaAnulowac(false, true))
    println(powinnaAnulowac(true, false))
    println(powinnaAnulowac(true, true))
}
```

```text
false
false
false
true
```

Oba warunki muszą być spełnione jednocześnie. W kodzie projektu wczesny powrót pozwala ominąć sprawdzanie bloku, gdy gracz nie czeka. Przy przekazaniu dwóch wywołań jako argumentów funkcji Kotlin obliczyłby oba argumenty przed wejściem do funkcji.

### Zadanie 5

W klasie `SimpleWarpX`, w miejscu, w którym zmienna `loaded` jest już dostępna, możesz użyć takiego zapisu.

```kotlin
logger.info("Silnik ${server.name}, wersja ${server.version}, warpy ${loaded.names().size}")
```

Serwer podaje nazwę i opis wersji, a usługa zwraca nazwy wczytanych punktów. Po przebudowaniu i wymianie JAR-a porównaj wpis z `/version` oraz `/swx list`. Pełny tekst zależy od buildu.

### Zadanie 6

Obrót bez zmiany współrzędnych nie przerywa odliczania w obu wariantach. Przesunięcie stóp z X równym 4,25 na 4,75 przy tych samych Y i Z zmienia pozycję wewnątrz jednego bloku. Wariant z `hasChangedPosition()` anuluje oczekiwanie. Po przywróceniu `hasChangedBlock()` powtórz tę samą próbę. Test przejścia na sąsiedni blok sam nie wykryłby pomyłki.

### Zadanie 7

Lista potwierdza wczytanie wpisu. Najpierw porównaj kopię świata i dane punktu z kopią A. Upewnij się, że właściwy świat jest załadowany. Wyślij drugą osobę w pobliże celu i ponów próbę bez zmiany bloków. Jeżeli pomogło, prawdopodobną przyczyną był wyładowany chunk. Niech druga osoba pozostanie na miejscu. Sprawdź wysokość, granicę, podłoże i oba bloki powietrza. Jeśli jest przeszkoda, usuń ją w kopii i spróbuj ponownie. Zmieniaj jedną rzecz naraz.

### Zadanie 8

Przykładowy wpis do raportu przed przeprowadzeniem próby wygląda tak.

| Pole | Treść |
|---|---|
| Próba | D, SimpleWarpX 1.1.0, Paper 1.21.11, numer buildu do wpisania |
| Stan początkowy | Zapisany rynek, załadowany cel, gracz z `simplewarpx.use`, osiem sekund |
| Kroki | `/swx go rynek`, wyjście na sąsiedni blok, powrót przed końcem odliczania |
| Oczekiwanie | Jedno anulowanie i brak przeniesienia po ośmiu sekundach przy 20 TPS |
| Obserwacja | Do uzupełnienia po próbie |
| Wynik | Niewykonano |

Przygotuj analogiczne wpisy dla pozostałych przypadków. Za zakończoną migrację możesz uznać taką, w której potrafisz odtworzyć budowanie, wyjaśnić różnice i wykazać zachowanie funkcji na podstawie obserwacji. Po przywróceniu stanu A potwierdź wersję 1.0.0, obecność rynku oraz działanie teleportacji. W opisie wydania podaj dokładnie te konfiguracje, które sprawdziłaś.

### Odpowiedzi do mini-testu

1. Pozwala ocenić wpływ samej zmiany silnika.
2. Nie. Plugin może korzystać ze wspólnej części API.
3. Kompilator może odnaleźć klasę z innej biblioteki niż zamierzona, a dodatkowa metoda może stać się niewidoczna.
4. To numer wydania pluginu. Pole dotyczy wersji API serwera.
5. Nie. Obsługę zdarzenia można zachować w klasycznym pluginie Bukkit na Paper.
6. Zmieni się indeks bloku z 5 na 6, więc odliczanie zostanie anulowane.
7. Gracz mógł wyjść i wrócić między początkiem a końcem odliczania.
8. Zatrzymanie zadania usuwa przyszłą teleportację. Anulowanie ruchu ingerowałoby w przemieszczanie się gracza.
9. Zadanie usuwa swój wpis przed wywołaniem teleportacji.
10. Sprawdzę `version` w manifeście wewnątrz JAR-a, katalog uruchomionej instancji, obecność starego pliku i pełny restart.
11. Podkomenda odświeża konfigurację. Punkty są wczytywane przy starcie usługi.
12. Zgodność z Folia pozostaje niepotwierdzona. Trzeba osobno przeanalizować scheduler i operacje na świecie.

## 17. Podsumowanie

Potrafisz teraz rozdzielić zmianę silnika, zmianę biblioteki i zmianę zachowania programu. Wiesz, dlaczego mały krok w poprzek granicy bloku jest lepszym testem tej funkcji niż długa wędrówka. Potrafisz też wskazać, które dane zachować i jak udokumentować wynik.

W **lekcji 2 (26) — Komunikaty nowej generacji** wrócimy do `SimpleWarpX.tell`. Przyjrzymy się Adventure, obiektom `Component` i MiniMessage. Sprawdzimy, jak oddzielić formatowanie przygotowane przez administratora od danych pochodzących od gracza.

## Dokumentacja

- [Paper — środowisko projektu i format wersji](https://docs.papermc.io/paper/dev/project-setup/)
- [Paper — uruchamianie i wersje JDK](https://docs.papermc.io/paper/getting-started/)
- [Paper 1.21.11 — PlayerMoveEvent](https://jd.papermc.io/paper/1.21.11/org/bukkit/event/player/PlayerMoveEvent.html)
- [Paper — plugin.yml](https://docs.papermc.io/paper/dev/plugin-yml/) · [Paper Plugins i loader](https://docs.papermc.io/paper/dev/getting-started/paper-plugins/)
- [Kotlin — zgodność z Gradle](https://kotlinlang.org/docs/gradle-configure-project.html) · [Gradle Wrapper](https://docs.gradle.org/9.3.0/userguide/gradle_wrapper.html)
