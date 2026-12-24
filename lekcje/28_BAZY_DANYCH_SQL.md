# Poziom V — Lekcja 4 (28) — Bazy danych SQL

**Poziom:** V — Przejście na Paper i bardziej zaawansowane pluginy  
**Lekcja:** 4 z 7 w Poziomie V (28 z 36 w całym kursie)  
**Temat:** JDBC, zapytania parametryzowane, HikariCP, SQLite, MySQL i MariaDB, operacje asynchroniczne oraz migracje schematu  
**Czas:** 3 spotkania po 60–90 minut. Dodatkowy czas na przygotowanie serwera MySQL lub MariaDB  
**Potrzebujesz:** IntelliJ IDEA, JDK 21, Wrapper Gradle 9.3.0, Paper 1.21.11, sieć przy pobieraniu bibliotek, kopia serwera testowego. Do części sieciowej przyda się oddzielna baza MySQL lub MariaDB i konto testowe  
**Wymagana wiedza:** mapy, pliki YAML, wyjątki, zadania w tle oraz SimpleWarpX 1.3.0 z poprzedniej lekcji

## 1. Kto przywrócił usunięty rynek?

W sobotę przeniosłaś dwa warpy z pliku do bazy. W niedzielę usunęłaś port, a później rynek. Lista jest pusta. Uruchamiasz serwer ponownie i widzisz oba punkty. W logu nie ma błędu. Co mogło się stać?

Ktoś zaprogramował import według jednej reguły. Jeżeli tabela jest pusta, odczytaj stary plik. W sobotę ta reguła zadziałała zgodnie z oczekiwaniami. W niedzielę program pomylił **pierwsze uruchomienie** z **prawidłowym stanem po usunięciu danych**.

W SimpleWarpX 1.4.0 zapamiętamy osobno punkty oraz informację, że etap importu już zakończono. Sprawdzisz to na własnej kopii serwera. Nauczysz się też zapisywać jeden punkt, wycofywać nieudaną operację i podpowiadać nazwy bez czekania na bazę po każdym naciśnięciu Tab.

- Na pierwszym spotkaniu przejdź przez punkty 2–6. Poznasz tabelę, SQL, JDBC i pulę połączeń.
- Na drugim otwórz samodzielny projekt z lekcji. Prześledź migracje, pracę w tle i wykonaj próby SQLite z punktów 7–11.
- Na trzecim porównaj silniki, przećwicz diagnostykę i rozwiąż zadania. Jeśli nie masz serwera bazodanowego, wykonaj lokalne próby i oznacz sieciowe jako pominięte.

## 2. Od mapy w Kotlinie do tabeli

W poprzedniej lekcji komenda `/swxinfo check rynek` pytała usługę o nazwę. W pamięci kluczem mapy było słowo `rynek`, a wartością obiekt `WarpPoint`. Spróbuj wypisać zawartość takiej mapy na kartce, po jednym miejscu w każdym wierszu.

| name | world_id | x | y | z | yaw | pitch |
|---|---|---:|---:|---:|---:|---:|
| rynek | świat A | -2 | 65 | 17 | 90 | -15 |
| port | świat A | 42 | 64 | 8 | 0 | 0 |

To nasza pierwsza **tabela**. Wiersz reprezentuje jeden rekord, czyli w tym przypadku jeden warp. Kolumna opisuje jedną cechę. Zamiast skrótu „świat A” zapisujemy pełny UUID świata. `yaw` i `pitch` opisują kierunek patrzenia.

**Klucz główny** pozwala jednoznacznie wskazać wiersz. Nazwy w naszym pluginie są globalne, więc wybieramy `name`. Przed zapisem `warpName` zamienia litery na małe. Gdy ponownie ustawisz `Rynek`, chcesz zaktualizować punkt `rynek`. Jeżeli kiedyś każdy gracz dostanie własne domy, jedna nazwa może przestać wystarczać. Wtedy rozważysz klucz złożony z UUID właściciela i nazwy.

### Pierwsza próba bez serwera

```kotlin-run
data class Punkt(val x: Int, val y: Int, val z: Int)

fun main() {
    val warpy = mutableMapOf("rynek" to Punkt(-2, 65, 17))
    warpy["port"] = Punkt(42, 64, 8)
    warpy["Rynek".lowercase()] = Punkt(10, 65, 17)
    println(warpy.size)
    println(warpy["rynek"])
    warpy.remove("port")
    println(warpy.keys.sorted())
}
```

```text
2
Punkt(x=10, y=65, z=17)
[rynek]
```

Po trzech przypisaniach masz dwa punkty. Drugie przypisanie do klucza `rynek` zastąpiło poprzednią wartość. W SQL zwykły `INSERT` z powtórzonym kluczem spowoduje błąd. Wkrótce zobaczysz, w jaki sposób usługa rozróżnia utworzenie i aktualizację.

## 3. Pierwsze polecenia SQL

SQL to język, w którym określasz między innymi strukturę tabel i operacje na danych. **Schemat** opisuje ich organizację. Poniższe ćwiczenie możesz wykonać w osobnej pustej bazie SQLite, na przykład w konsoli `sqlite3 cwiczenia.db`. Wybierz katalog poza serwerem. Przykładowe współrzędne i UUID służą wyłącznie do nauki.

```sql
CREATE TABLE swx_warps (
    name VARCHAR(24) PRIMARY KEY,
    world_id VARCHAR(36) NOT NULL,
    x INTEGER NOT NULL, y INTEGER NOT NULL, z INTEGER NOT NULL,
    yaw DOUBLE NOT NULL, pitch DOUBLE NOT NULL
);
```

`CREATE TABLE` tworzy tabelę. `INTEGER` służy do liczb całkowitych, a `DOUBLE` do wartości z częścią ułamkową. `NOT NULL` wyklucza brak wartości. Zero jest prawidłową liczbą, więc wysokość zero i nieznana wysokość to dwie różne sytuacje. W SQLite samo `VARCHAR(24)` nie wymusi długości 24 znaków. Zachowujemy walidację po stronie pluginu.

### Utwórz, odczytaj, zmień, usuń

Te cztery rodzaje operacji spotkasz pod skrótem **CRUD**. Wykonuj instrukcje po kolei i porównuj wyniki przed następnym krokiem.

```sql
INSERT INTO swx_warps (name, world_id, x, y, z, yaw, pitch)
VALUES ('rynek', '00000000-0000-0000-0000-000000000001', -2, 65, 17, 90, -15);

SELECT name, x, y, z FROM swx_warps WHERE name = 'rynek';
```

```text
rynek|-2|65|17
```

W konsoli SQLite w domyślnym trybie listy pionowa kreska oddziela kolumny. Inny program może pokazać tę samą odpowiedź w tabeli.

```sql
UPDATE swx_warps SET x = 10 WHERE name = 'rynek';
SELECT name, x FROM swx_warps ORDER BY name;
```

```text
rynek|10
```

`WHERE` wybiera pasujące rekordy. Przed zmianą warto uruchomić `SELECT` z tym samym warunkiem i sprawdzić, które wiersze zostaną objęte operacją. Bez warunku aktualizacja objęłaby wszystkie punkty.

```sql
DELETE FROM swx_warps WHERE name = 'rynek';
SELECT COUNT(*) FROM swx_warps;
```

```text
0
```

Usunęłaś rekord. Tabela nadal istnieje. Zapamiętaj tę różnicę na czas próby z importem.

## 4. Jak Kotlin rozmawia z bazą?

**JDBC** to zestaw interfejsów dostępnych na JVM. **Sterownik** tłumaczy operacje JDBC na sposób komunikacji z wybranym silnikiem. Dla SQLite otwiera plik, dla MySQL lub MariaDB nawiązuje połączenie z serwerem.

| Obiekt | Jaką pełni rolę? |
|---|---|
| `DataSource` | Udostępnia połączenia |
| `Connection` | Reprezentuje połączenie, w obrębie którego możesz przeprowadzić transakcję |
| `PreparedStatement` | Pozwala przekazać instrukcję i jej wartości oddzielnie |
| `ResultSet` | Pozwala przechodzić przez wiersze odpowiedzi |

Oto dodatkowa funkcja do analizy w projekcie. Przyjmuje otwarte połączenie. Wywołuj ją tylko w zadaniu bazodanowym.

```kotlin
fun odczytajX(c: java.sql.Connection, nazwa: String): Int? {
    val sql = "SELECT x FROM swx_warps WHERE name = ?"
    return c.prepareStatement(sql).use { ps ->
        ps.setString(1, nazwa)
        ps.executeQuery().use { rs ->
            if (rs.next()) rs.getInt("x") else null
        }
    }
}
```

1. Znak zapytania oznacza miejsce na wartość. Nie otaczamy go apostrofami.
2. Pierwszy parametr JDBC ma indeks **1**. Metoda `setString` przekazuje tekst.
3. `executeQuery()` zwraca wynik zapytania. Kursor początkowo znajduje się przed pierwszym wierszem. `next()` próbuje go przesunąć.
4. Jeśli wiersz istnieje, pobieramy X. W przeciwnym razie zwracamy `null`. W naszej tabeli kolumna X ma ograniczenie `NOT NULL`.
5. `use` zamyka kolejno wynik i instrukcję, również w przypadku wyjątku. Za zamknięcie przekazanego połączenia odpowiada kod, który je pobrał.

W przykładzie z konsolą sama wpisałaś znaną wartość. W pluginie tekst pochodzi także od gracza. Utrzymuj instrukcję SQL i dane osobno. Parametry chronią granicę między nimi. Walidator nazwy nadal ustala, jakie nazwy dopuszcza gra. Parametr nie służy do podstawiania nazwy tabeli lub kierunku sortowania. Takie elementy wybieraj z ustalonej listy w kodzie.

### Siedem parametrów, jeden porządek

W pliku `SqlStore.kt` wstawianie i aktualizacja korzystają z identycznej kolejności wartości. Otwórz funkcję `bind` i policz znaki zapytania.

```sql
INSERT INTO swx_warps (world_id,x,y,z,yaw,pitch,name) VALUES (?,?,?,?,?,?,?)
```

```sql
UPDATE swx_warps SET world_id=?,x=?,y=?,z=?,yaw=?,pitch=? WHERE name=?
```

W obu miejscach na pozycji siódmej znajduje się nazwa. W drugim poleceniu identyfikuje ona zmieniany rekord. Przy usuwaniu mamy już tylko jeden parametr. Dla zmian wywołujemy `executeUpdate()`, które informuje o liczbie zmienionych wierszy. Spodziewamy się jednego. Gdy cały punkt jest identyczny z poprzednim, pomijamy samą aktualizację.

## 5. HikariCP i czas życia połączenia

Wyobraź sobie bibliotekę z jednym egzemplarzem słownika. Wypożyczasz go, sprawdzasz hasło i oddajesz. Jeśli zabierzesz go na cały dzień, następna osoba będzie czekać. W podobny sposób **pula połączeń** zarządza zasobami udostępnianymi kolejnym operacjom.

W naszym projekcie pulą zarządza HikariCP. Budujemy jeden obiekt `HikariDataSource` dla uruchomionej usługi. Zapis `db().connection.use { c -> ... }` wypożycza połączenie i po zakończeniu bloku oddaje je do puli. Zamknięcie całej puli następuje dopiero przy zatrzymaniu usługi.

Wybieramy jedno połączenie, bo mamy jeden wątek obsługujący SQL i najwyżej jeden zapis w toku. Pozwala to łatwo prześledzić kolejność działań. Zwiększenie limitu puli do dziesięciu nie sprawi, że jeden wątek zacznie wykonywać dziesięć zadań jednocześnie.

W `settings()` zobaczysz czas oczekiwania na pobranie połączenia równy 5000 milisekund i czas walidacji 2000 milisekund. Dla baz sieciowych ustawiamy również limity nawiązywania połączenia oraz odczytu z gniazda. Limit wypożyczenia z puli nie jest limitem wykonania zapytania.

## 6. Przygotuj projekt 1.4.0

Najłatwiej otworzyć załączony samodzielny projekt obok wersji 1.3.0. Otwórz katalog z `settings.gradle.kts`. Zachowujemy JDK 21, Kotlin 2.3.20, Wrapper Gradle 9.3.0, Shadow 9.3.0 oraz Paper API 1.21.11. W obu plikach opisujących wersję pluginu wpisujemy 1.4.0.

Jeżeli przenosisz zmiany ręcznie, w `build.gradle.kts` pozostaw dotychczasowe zależności i uzupełnij sekcję `dependencies`.

```kotlin
    compileOnly("com.zaxxer:HikariCP:7.0.2")
    testImplementation(kotlin("test-junit"))
    testImplementation("com.zaxxer:HikariCP:7.0.2")
    testRuntimeOnly("org.xerial:sqlite-jdbc:3.51.1.0")
    testRuntimeOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
```

Na głównym poziomie `src/main/resources/plugin.yml` dodaj biblioteki uruchomieniowe.

```yaml
libraries:
  - com.zaxxer:HikariCP:7.0.2
  - org.xerial:sqlite-jdbc:3.51.1.0
  - com.mysql:mysql-connector-j:9.6.0
  - org.mariadb.jdbc:mariadb-java-client:3.5.7
```

Kod importuje klasy HikariCP, dlatego kompilator musi je znać. Klasy sterowników wybieramy po nazwie. Serwer pobiera biblioteki zadeklarowane w manifeście, również sterowniki silników, których akurat nie używasz. Zadbaj o dostęp do repozytorium bibliotek przy pierwszym uruchomieniu. Testy Gradle działają poza Paper, więc potrzebują własnych zależności.

W `config.yml` dopisz na głównym poziomie wybór silnika.

```yaml
database:
  engine: sqlite
```

W istniejącej sekcji `messages-mm` umieść dodatkowe pole.

```yaml
  loading: '<prefix><yellow>Trwa wczytywanie danych. Spróbuj za chwilę.</yellow>'
```

Przenieś te zmiany także do istniejącego pliku na serwerze. Zachowaj ustawienia czasu i skoku. `/swx reload` odświeża konfigurację, ale wybór bazy następuje przy tworzeniu usługi. Po zmianie silnika wykonaj pełny restart.

### Mapa zmian w kodzie

Klasy główne znajdziesz w `src/main/kotlin/pl/nauka/simplewarpx/`. Zachowaj też strukturę katalogu testowego.

| Plik | Czego w nim szukać |
|---|---|
| `SqlStore.kt` | Nowa klasa. Pula, migracje, transakcje, odczyt i zapis jednego punktu |
| `WarpStore.kt` | Pozostał walidowany odczyt dawnego YAML oraz limit 128 punktów |
| `WarpService.kt` | Gotowość, wykonawca SQL i odbieranie wyników na głównym wątku |
| `SimpleWarpX.kt` | Po rejestracji komend i listenera uruchamia `loaded.start()` |
| `WarpCommand.kt` | Odrzuca pracę na niewczytanej mapie, wstrzymuje podpowiedzi |
| `WarpInfoCommand.kt` | Chroni licznik i sprawdzanie pojedynczej nazwy do czasu gotowości |
| `WarpPoint.kt`, `WarpListener.kt` | Zachowana reprezentacja punktu i obsługa zdarzeń |
| `src/test/kotlin/pl/nauka/simplewarpx/SqlStoreTest.kt` | Trzy testy z osobnymi tymczasowymi bazami |

Jeżeli budujesz na podstawie poprzedniej lekcji, przenieś sześć pierwszych plików z tabeli i klasę testową z archiwum. Własne modyfikacje porównaj przed zastąpieniem plików. W kolejnych punktach prześledzimy najważniejsze fragmenty tych klas.

## 7. Dwie migracje, dwa odrębne pytania

**Migracja schematu** zmienia organizację bazy. **Import** przenosi wartości z poprzedniego źródła. Możesz mieć aktualne tabele i wciąż czekać na poprawienie uszkodzonego pliku wejściowego.

### Co robi open?

| Etap | Zmiana | Jak ją rozpoznać? |
|---|---|---|
| Przygotowanie | Tworzymy tabelę `swx_schema`, jeśli jej brakuje | Brak wiersza o identyfikatorze 1 oznacza początek |
| 0 → 1 | Tworzymy `swx_warps` | W `swx_schema` zapisujemy wersję 1 |
| 1 → 2 | Dodajemy `swx_imports` | Po utworzeniu tabeli ustawiamy wersję 2 |
| 2 | Pozostawiamy obecne tabele | Sprawdzamy obecność wiersza 1 w `swx_imports` |

Numer wydania pluginu 1.4.0, numer schematu 2 i pole `version: 1` w starym YAML opisują trzy różne rzeczy. Przy wersji schematu wyższej od 2 nasza implementacja przerwie start. Starszy program nie powinien zgadywać znaczenia nowszych danych.

Każde polecenie tworzące tabelę używa `IF NOT EXISTS`. Po przerwaniu między utworzeniem tabeli i zapisaniem wersji można wrócić do tego kroku. Samo istnienie tabeli nie dowodzi poprawności jej kolumn. Pracuj w wydzielonej bazie. W MySQL i MariaDB operacje definiujące strukturę mogą powodować niejawne zatwierdzanie. Dlatego nie opieramy bezpieczeństwa migracji struktury na jednym wycofaniu całego skryptu.

### Kiedy czytamy warps.yml?

Prześledź ten program. Zmienna `importZakonczony` reprezentuje trwały wpis, który w rzeczywistym projekcie odczytujemy z tabeli.

```kotlin-run
fun decyzja(importZakonczony: Boolean, baza: Int, plik: Int): String = when {
    importZakonczony -> "czytaj SQL"
    baza > 0 && plik > 0 -> "przerwij i sprawdź kopie"
    plik > 0 -> "importuj YAML"
    else -> "zakończ etap bez kopiowania"
}

fun main() {
    println(decyzja(false, 0, 2))
    println(decyzja(true, 0, 2))
    println(decyzja(false, 1, 2))
    println(decyzja(false, 0, 0))
}
```

```text
importuj YAML
czytaj SQL
przerwij i sprawdź kopie
zakończ etap bez kopiowania
```

Pierwsza i druga próba różnią się jednym bitem informacji. Właśnie dzięki niemu niedzielny restart z początku lekcji pozostawi pustą listę.

**Przygotuj prawidłowy plik przed pierwszym uruchomieniem nowej bazy.** Brak pliku oznacza pusty import, który również kończy się zapisaniem znacznika. Jeżeli skopiujesz YAML dopiero później, plugin go pominie. W takiej sytuacji zachowaj kopie obu źródeł i wykonaj próbę na nowej, osobnej bazie. Nie usuwaj znacznika w używanej bazie.

## 8. Transakcja — kiedy zmiany stają się trwałe?

Wyobraź sobie import rynku i portu. Pierwszy zapis się udał, lecz drugi punkt ma niepoprawne dane. Co powinno pozostać w tabeli? Chcemy mieć możliwość powtórzenia importu bez ręcznego usuwania pierwszego rekordu.

W `SqlStore` metoda `transaction` przyjmuje funkcję wykonującą pracę na jednym połączeniu. Typ `T` pozwala zwrócić odczytaną mapę albo wynik operacji bez dodatkowej wartości.

```kotlin
    private fun <T> transaction(action: (Connection) -> T): T =
        db().connection.use { c ->
            c.autoCommit = false
            try {
                val result = action(c)
                c.commit()
                result
            } catch (e: Throwable) {
                try { c.rollback() } catch (other: Exception) { e.addSuppressed(other) }
                throw e
            }
        }
```

Przy domyślnym automatycznym zatwierdzaniu każda zmiana mogłaby zostać utrwalona osobno. Po ustawieniu `autoCommit = false` decydujemy, kiedy zatwierdzić grupę operacji. `commit()` zatwierdza, `rollback()` próbuje wycofać niezakończoną transakcję. Jeśli wycofanie zgłosi drugi wyjątek, dołączamy go do pierwszego przez `addSuppressed`, aby zachować pierwotną przyczynę.

Otwórz teraz `load`. W tym miejscu różnica między `null` a pustą mapą ma konkretne znaczenie.

- `null` oznacza, że w tej bazie etap importu już zakończono.
- Pusta mapa oznacza pierwszą próbę bez punktów do przeniesienia.
- Mapa z punktami oznacza, że trzeba najpierw sprawdzić, czy tabela docelowa jest pusta.

Import rekordów, zapis znacznika i kontrolny odczyt wykonujemy w jednej transakcji. Jeśli odczyt wykryje na przykład kąt pochylenia równy 200 stopni, zgłosi błąd przed zatwierdzeniem. W zwykłej ścieżce niepoprawne dane z YAML zatrzyma już wcześniejszy walidator. W teście celowo podamy błędny obiekt bezpośrednio do magazynu, żeby sprawdzić również drugą linię kontroli.

Skąd `LIMIT 129`, skoro dopuszczamy 128 warpów? Gdybyśmy pobrali tylko 128, moglibyśmy nie zauważyć dodatkowego wiersza. Odczyt jednego więcej pozwala przerwać wczytywanie zamiast zwrócić niepełną mapę.

W razie zerwania połączenia w trakcie zatwierdzania klient może nie wiedzieć, czy serwer utrwalił operację. Dlatego po poważnym błędzie plugin wyłącza się i wymaga sprawdzenia stanu. Nie powtarzaj w ciemno polecenia modyfikującego dane.

## 9. Gdzie pracuje baza, a gdzie gracz?

Na serwerze utrzymującym 20 ticków na sekundę na jeden tick przypada około 50 milisekund. Jeśli pojedyncze zapytanie zajmie 200 milisekund na głównym wątku, samo oczekiwanie pochłonie czas odpowiadający czterem takim przedziałom.

W projekcie mamy jednego wykonawcę zadań SQL utworzony przez `Executors.newSingleThreadExecutor`. Obsługuje otwarcie puli, migracje, pobranie rekordów, zapisy i zamknięcie puli. Wszystkie operacje na graczu, słowniku aktualnych warpów i świecie pozostają po stronie głównego wątku.

```text
Główny wątek             Wątek SQL               Główny wątek
sprawdź nazwę
odczytaj lokalizację
przygotuj WarpPoint  →   pobierz połączenie
                         zapisz rekord
                         zatwierdź             →  podmień mapę
                                                  potwierdź zapis
```

### Dlaczego nie wystarczy dopisać join?

```kotlin
    private fun <T> submit(work: () -> T, done: (T) -> Unit, failed: (Throwable) -> Unit) {
        check(receiver == null)
        val future = CompletableFuture.supplyAsync({ work() }, io)
        receiver = Bukkit.getScheduler().runTaskTimer(plugin, Runnable {
            if (!future.isDone) return@Runnable
            receiver?.cancel()
            receiver = null
            try {
                done(future.join())
            } catch (e: Exception) {
                failed(e)
            }
        }, 1L, 2L)
    }
```

`work` to funkcja wykonująca operację w tle. `done` odbiera jej wynik, a `failed` zajmuje się błędem. `CompletableFuture` jest uchwytem do wyniku, który może jeszcze nie być gotowy. Pierwszą próbę odbioru planujemy po jednym ticku, kolejne co dwa ticki.

Najważniejsza jest kolejność. Gdy `isDone` jest fałszywe, kończymy bieżące sprawdzenie i pozwalamy serwerowi kontynuować pracę. Dopiero po zakończeniu operacji odczytujemy wynik przez `join()`. Wywołane wcześniej na głównym wątku mogłoby go zatrzymać. Zakończenie obejmuje również przypadek błędu, stąd obsługa wyjątku.

### Uruchomienie usługi krok po kroku

```kotlin
    fun start() {
        submit(store::open, { needsImport ->
            val legacy = if (needsImport) WarpStore(folder.resolve("warps.yml")).load() else null
            submit({ store.load(legacy) }, { loaded ->
                points = loaded
                ready = true
                plugin.logger.info("SimpleWarpX gotowy. Liczba warpow: ${points.size}")
            }, ::fail)
        }, ::fail)
    }
```

Pierwsza operacja tworzy pulę i przygotowuje strukturę bazy. Jeśli potrzebny jest import, stary czytnik wykonuje jednorazowy odczyt i analizę YAML na głównym wątku. To świadome ograniczenie przykładu. Plik jest ograniczony do 128 KiB i 128 punktów, ale wolny dysk nadal może wydłużyć start. Nie przenosimy obiektów konfiguracji Bukkit do wątku SQL.

Druga operacja przyjmuje już wartości punktów. Dopiero po zakończeniu kontrolnego odczytu ustawiamy `ready = true`. Wtedy pojawia się wpis o gotowości. Do tego czasu licznik i sprawdzanie nazwy zwracają informację o ładowaniu. Pusta mapa przed zakończeniem startu nie świadczy o braku punktów.

### Co się dzieje po zapisaniu portu?

W `WarpService.set` wciąż sprawdzamy nazwę, limit i miejsce. Tworzymy nową wersję mapy. Z obu wersji pobieramy wyłącznie rekord o podanej nazwie. Prześledź decyzje w `SqlStore.save`.

| Poprzedni punkt | Nowy punkt | Działanie |
|---|---|---|
| brak | istnieje | `INSERT` |
| istnieje | zmieniony | `UPDATE` |
| istnieje | brak | `DELETE` |
| istnieje | identyczny | Pomijamy zbędną zmianę |

Przećwicz najważniejsze przejście. Użyjemy wyniku logicznego, aby zasymulować potwierdzenie bazy w zwykłym programie.

```kotlin-run
fun poZapisie(stara: Map<String, Int>, nowa: Map<String, Int>,
             sukces: Boolean): Map<String, Int> =
    if (sukces) nowa else stara

fun main() {
    val stara = mapOf("rynek" to -2)
    val nowa = stara + ("rynek" to 10)
    println(stara["rynek"])
    println(poZapisie(stara, nowa, false)["rynek"])
    println(poZapisie(stara, nowa, true)["rynek"])
}
```

```text
-2
-2
10
```

W prawdziwym pluginie po błędzie wyłączamy usługę. Model pokazuje jedynie, której wersji mapy nie wolno ogłosić jako zatwierdzonej. Podczas zapisu kolejne polecenie modyfikujące dostanie odpowiedź `busy`. Zwykłe odczyty do czasu odebrania wyniku widzą ostatni potwierdzony stan. Przy szybkiej próbie zapis może już być zakończony, więc dwa kolejne sukcesy nie muszą oznaczać błędu.

Jeżeli gracz wyjdzie w trakcie zapisu, potwierdzony wynik nadal trafi do pamięci. Przed wysłaniem wiadomości sprawdzamy, czy obiekt gracza odpowiada tej samej sesji.

### Zatrzymanie serwera

Funkcja `stop` odwołuje teleportacje i zadanie odbierające wynik. Zleca zamknięcie puli temu samemu wykonawcy, za wcześniej przyjętą pracą. Następnie woła `shutdown()` i czeka maksymalnie trzy sekundy. To ograniczone oczekiwanie podczas wyłączania. Jeśli operacja trwa dłużej, w logu zobaczysz ostrzeżenie. Wymuszone zakończenie procesu może przerwać pracę. Przed planowanym restartem poczekaj na potwierdzenie i sprawdź stan po uruchomieniu.

Projekt zakłada **jedną działającą instancję pluginu na bazę**. Nie edytuj tabel równolegle. Przy dwóch serwerach zmiana na pierwszym nie odświeży automatycznie pamięci drugiego. Samo przeniesienie pliku na serwer SQL nie rozwiązuje synchronizacji.

## 10. Budowanie i trzy testy SQLite

W katalogu z `settings.gradle.kts` uruchom polecenia dla swojego systemu. Testy tworzą osobne katalogi tymczasowe. Nie korzystają z bazy pracującego serwera.

Linux i macOS

```bash
./gradlew --version
./gradlew clean build
jar tf build/libs/SimpleWarpX-1.4.0-all.jar
```

Windows PowerShell

```powershell
.\gradlew.bat --version
.\gradlew.bat clean build
jar tf build/libs/SimpleWarpX-1.4.0-all.jar
```

Jeśli po rozpakowaniu brakuje uprawnień, w systemie Linux lub macOS użyj `chmod +x gradlew`. Sprawdź raport `build/reports/tests/test/index.html`. Oto zachowania, które powinny potwierdzić testy.

1. `importUpdateAndRestart` przenosi rynek, dodaje port, zmienia jego X na 42, zamyka pulę i otwiera tę samą bazę. Następnie usuwa oba punkty i sprawdza jeszcze jeden start.
2. `rollbackIncludesMarker` wymusza błąd po próbie zapisu dwóch punktów. Następne otwarcie powinno ponownie wymagać importu i przyjąć poprawne dane.
3. `versionOneKeepsRowsAndRejectsMerge` odtwarza w tymczasowej bazie stan wersji 1. Sprawdza zachowanie portu po migracji oraz odmowę automatycznego połączenia z drugim, niepustym źródłem.

Po udanym budowaniu odszukaj w JAR-ze `plugin.yml`, `config.yml`, `pl/nauka/simplewarpx/SqlStore.class` i `kotlin/Unit.class`. HikariCP i sterowniki deklarujemy osobno w manifeście. Nie kopiuj na serwer klas testowych ani rozpakowanego projektu.

## 11. Próba generalna — od YAML do SQLite

1. Na kopii 1.3.0 przygotuj bezpieczne punkty `rynek` i `port`. Poczekaj na każdy zapis. Zapisz listę i współrzędne, następnie zatrzymaj kopię.
2. Zachowaj kopię JAR-a, konfiguracji, światów z identyfikatorami i pliku `warps.yml`. Sprawdź, że pracujesz w osobnym katalogu i nie ma w nim bazy z wcześniejszych prób. Jeśli już jest, utwórz inną kopię testową.
3. Zainstaluj tylko `SimpleWarpX-1.4.0-all.jar`. Uzupełnij konfigurację według punktu 6. W folderze `plugins/SimpleWarpX/` musi już znajdować się właściwy `warps.yml`.
4. Uruchom Paper. W `logs/latest.log` poszukaj wersji pluginu i komunikatu `SimpleWarpX gotowy. Liczba warpow: 2`. Sam komunikat startowy serwera nie wystarczy. Sprawdź `/swx list`, `/swxinfo check rynek` i podpowiedzi.
5. Ustaw port w nowym bezpiecznym miejscu. Po potwierdzeniu uruchom serwer ponownie. Zadbaj o załadowanie docelowego chunku. Wykonaj `/swx go port`. Powinnaś znaleźć się w nowej lokalizacji. Powtórz próbę z przekroczeniem granicy bloku podczas oczekiwania.
6. Wyłącznie na kopii z dwoma testowymi punktami usuń port i rynek. Po każdej operacji poczekaj na sukces. Zostaw dawny YAML w katalogu. Zatrzymaj serwer i otwórz istniejącą bazę tylko do odczytu.

```bash
sqlite3 -readonly plugins/SimpleWarpX/warps.db
```

```sql
SELECT version FROM swx_schema WHERE id = 1;
SELECT id FROM swx_imports WHERE id = 1;
SELECT COUNT(*) FROM swx_warps;
```

```text
2
1
0
```

Zakończ konsolę przez `.quit`. Uruchom serwer i ponów `/swx list`. Oczekujesz pustej listy. Zwróć uwagę, że w bazie nadal jest wiersz znacznika. To rozwiązanie zagadki z początku lekcji.

Na osobnej, świeżej kopii sprawdź błędny UUID w pliku wejściowym. Oczekujesz wyłączenia pluginu bez oznaczenia importu jako zakończonego. Przywróć poprawny plik i powtórz próbę. Nie uszkadzaj jedynej kopii danych.

**Powrót do 1.3.0** wymaga poprzedniego JAR-a i pasującego katalogu danych przy zatrzymanym serwerze. Stary YAML nie zawiera późniejszych zmian SQL. Jeśli chcesz je zachować, najpierw zachowaj bazę i przygotuj kontrolowany eksport. Projekt nie wykonuje eksportu wstecznego.

## 12. MySQL i MariaDB

SQLite przechowuje dane w lokalnym pliku. W dwóch pozostałych wariantach sterownik łączy się z działającą usługą. Zacznij od pustej bazy testowej i użytkownika z uprawnieniami `CREATE`, `SELECT`, `INSERT`, `UPDATE`, `DELETE` tylko do tej bazy. W projekcie dla tabel sieciowych wybieramy silnik InnoDB, który obsługuje transakcje.

| Wartość `database.engine` | Adres w lokalnym środowisku testowym | Sterownik |
|---|---|---|
| `sqlite` | Tworzony przez plugin z lokalnej ścieżki | `org.sqlite.JDBC` |
| `mysql` | `jdbc:mysql://127.0.0.1:3306/swx_test` | `com.mysql.cj.jdbc.Driver` |
| `mariadb` | `jdbc:mariadb://127.0.0.1:3306/swx_test` | `org.mariadb.jdbc.Driver` |

Poniższy przykład zakłada lokalny MySQL, powłokę Bash i przygotowaną bazę. W `config.yml` ustaw `database.engine` na `mysql`. Uruchom serwer z tej samej sesji, w której ustawisz zmienne. Zmień nazwę JAR-a serwera, jeśli masz inną.

```bash
export SWX_DB_URL='jdbc:mysql://127.0.0.1:3306/swx_test'
export SWX_DB_USER='swx_test'
read -r -s -p 'Hasło bazy: ' SWX_DB_PASSWORD
echo
export SWX_DB_PASSWORD
java -Xms1G -Xmx2G -jar paper.jar --nogui
unset SWX_DB_PASSWORD
```

Dla MariaDB zmień jednocześnie silnik na `mariadb` i początek adresu na `jdbc:mariadb://`. W panelu hostingu lub usłudze systemowej ustaw zmienne dla właściwego procesu. Nie umieszczaj hasła w repozytorium, w adresie JDBC ani na zrzutach ekranu. Dla zdalnej bazy skonfiguruj certyfikat, zaufany urząd i sprawdzanie nazwy serwera zgodnie z dokumentacją sterownika. Adres pętli lokalnej działa tylko wtedy, gdy proces ma pod tym adresem dostęp do bazy.

Zmiana silnika wybiera osobne źródło danych. Nie przenosi rekordów między bazami. Każda nowa baza niezależnie sprawdza znacznik importu. Przed próbą odłóż stary YAML poza aktywny katalog, jeżeli nie chcesz go użyć ponownie. Na każdym silniku osobno powtórz zapis, zmianę, restart, odczyt i usunięcie portu. W karcie prób zapisz faktyczne wyniki.

## 13. Jak czytać błędy?

| Objaw | Gdzie zacząć |
|---|---|
| Gradle nie odnalazł wtyczki Kotlin | Sprawdź dostęp do repozytorium wtyczek, wersję Gradle i tryb offline. SQL jeszcze się nie uruchomił. |
| Paper nie załadował biblioteki | Porównaj `libraries` w zbudowanym JAR-ze, sprawdź pierwszy błąd pobierania w logu |
| `No suitable driver` | Sprawdź zgodność prefiksu adresu, klasy sterownika i załadowanych bibliotek |
| `Access denied` | Sprawdź konto, host i uprawnienia do wskazanej bazy bez ujawniania hasła |
| `database is locked` | Zamknij edytor z aktywnym zapisem, sprawdź, czy inna instancja nie używa pliku |
| Plugin odmawia połączenia danych | Zabezpiecz oba źródła i porównaj zawartość na kopii. Nie kasuj tabeli w celu obejścia kontroli. |
| Podpowiedź wskazuje punkt, ale teleportacja się nie udaje | Zweryfikuj UUID świata, załadowanie chunku i wolną przestrzeń w celu |
| Po restarcie nie ma punktów | Sprawdź wybrany silnik, katalog roboczy, nazwę bazy i wcześniejsze potwierdzenie zapisu |

W raporcie oddziel błąd przed startem, błąd importu i błąd późniejszego zapisu. Zanotuj pierwszą przyczynę wyjątku i nazwę operacji. Zanim udostępnisz log, usuń poufne dane.

## 14. Zadania do samodzielnego wykonania

### Zadanie 1. Który rekord zmieniasz?

Wyjaśnij, dlaczego ponowne ustawienie punktu `RYNEK` nie powinno dać drugiego rekordu `rynek`. Wskaż rolę normalizacji oraz klucza głównego.

### Zadanie 2. Lista na kartce

Napisz zapytanie odczytujące nazwę i wysokość punktów położonych od poziomu 65 włącznie. Uporządkuj wynik rosnąco po nazwie. Przewidź wynik dla dwóch wierszy z początku lekcji.

### Zadanie 3. Miejsce na wartość

Napisz funkcję JDBC przyjmującą otwarte połączenie i nazwę. Zwróć prawdę, gdy punkt istnieje. Nie pobieraj wszystkich kolumn. Wyjaśnij, kto zamyka połączenie.

### Zadanie 4. Co zapisać?

Napisz samodzielny program z funkcją przyjmującą stare i nowe X typu `Int?`. Brak wartości oznacza, że nie ma rekordu. Obsłuż dodanie, zmianę, usunięcie, identyczną wartość i brak obu wartości. Zero jest prawidłową współrzędną.

### Zadanie 5. Zatrzymany import

Pierwszy wiersz i znacznik trafiły do otwartej transakcji. Odczyt kontrolny wykrył nieprawidłowy kąt przed zatwierdzeniem. Co powinien zobaczyć następny start po udanym wycofaniu? Który test to sprawdza?

### Zadanie 6. Zbyt powolny Tab

Ktoś postanowił przy każdym wywołaniu `suggests` pobierać listę z serwera SQL i natychmiast wywołać `join()`. Opisz problem i napisz samodzielny program filtrujący ostatnią potwierdzoną listę `rynek`, `port`, `rzeka` dla początku `R`.

### Zadanie 7. Nowa wersja schematu

Zaprojektuj na papierze wersję 3 z osobną tabelą `swx_visits` przechowującą nazwę i licznik odwiedzin. Opisz kolejność działań po przerwaniu aktualizacji między utworzeniem tabeli i zapisaniem wersji. Nie modyfikuj działającej bazy z lekcji.

### Zadanie 8. Miniprojekt — próba odzyskania danych

Na odizolowanej kopii wykonaj migrację dwóch punktów, aktualizację jednego, restart i usunięcie obu. Zapisz wyniki trzech kontrolnych zapytań z punktu 11. Sprawdź również błąd importu na drugiej kopii. Przygotuj krótką instrukcję odtworzenia serwera. Opcjonalnie powtórz próbę na wydzielonej bazie sieciowej.

## 15. Mini-test

1. Jaką rolę pełni klucz główny?
2. Czy `NULL` i zero oznaczają to samo?
3. Co ogranicza zakres aktualizacji `UPDATE`?
4. Od jakiego indeksu zaczynają się parametry JDBC?
5. Kiedy wywołasz `executeQuery()`, a kiedy `executeUpdate()`?
6. Co robi pierwsze `rs.next()`?
7. Co dzieje się z połączeniem z HikariCP po zakończeniu `use`?
8. Dlaczego rekord znacznika powinien być objęty tą samą transakcją co import?
9. Dlaczego pobieramy maksymalnie 129 rekordów?
10. Co sprawdzamy przed `join()` w zadaniu głównego wątku?
11. Czy `database.engine: mysql` skopiuje zawartość SQLite?
12. Co stanie się ze starym YAML po udanym usunięciu wszystkich punktów w SQL?

## 16. Odpowiedzi i przykładowe rozwiązania

### Zadanie 1

`warpName` normalizuje obie pisownie do `rynek`. Klucz główny uniemożliwia drugi wiersz z tym samym kluczem. W naszym kodzie obecność poprzedniego punktu decyduje o użyciu aktualizacji zamiast próby ponownego wstawienia.

### Zadanie 2

```sql
SELECT name, y FROM swx_warps WHERE y >= 65 ORDER BY name;
```

Dla tabeli z punktu 2 otrzymasz jeden wiersz.

```text
rynek|65
```

Port ma wysokość 64. Jeśli używasz bazy ćwiczeniowej po wykonaniu wszystkich operacji z punktu 3, tabela jest już pusta. Najpierw przygotuj dane.

### Zadanie 3

```kotlin
fun istnieje(c: java.sql.Connection, nazwa: String): Boolean {
    return c.prepareStatement("SELECT 1 FROM swx_warps WHERE name = ?").use { ps ->
        ps.setString(1, nazwa)
        ps.executeQuery().use { rs -> rs.next() }
    }
}
```

Wystarczy sprawdzić, czy istnieje pierwszy wiersz. Kod wywołujący zamyka wypożyczone połączenie. W bieżącej komendzie `check` pozostaw odczyt z pamięci. Funkcja służy do ćwiczenia pracy w warstwie SQL.

### Zadanie 4

```kotlin-run
fun operacja(stare: Int?, nowe: Int?): String = when {
    stare == nowe -> "bez zmian"
    stare == null -> "INSERT"
    nowe == null -> "DELETE"
    else -> "UPDATE"
}

fun main() {
    println(operacja(null, 0))
    println(operacja(0, 10))
    println(operacja(10, null))
    println(operacja(10, 10))
    println(operacja(null, null))
}
```

```text
INSERT
UPDATE
DELETE
bez zmian
bez zmian
```

Pierwsza gałąź obsługuje również dwa brakujące punkty. W pluginie porównujemy cały obiekt, bo gracz może zmienić sam kierunek patrzenia.

### Zadanie 5

Po udanym `rollback` nie zobaczysz ani wierszy tej transakcji, ani znacznika. Struktura tabel przygotowana wcześniej może już istnieć. W teście `rollbackIncludesMarker` kolejne otwarcie nadal wymaga importu. Poprawna próba z samym portem kończy się dokładnie jednym punktem.

### Zadanie 6

Natychmiastowe oczekiwanie może zatrzymać wątek obsługujący polecenie na cały czas operacji sieciowej. Korzystaj z listy potwierdzonej po ostatnim odczycie lub zapisie.

```kotlin-run
fun main() {
    val potwierdzone = listOf("rynek", "port", "rzeka")
    val wpis = "R"
    println(potwierdzone.filter { it.startsWith(wpis, ignoreCase = true) }.sorted())
}
```

```text
[rynek, rzeka]
```

### Zadanie 7

Przykładowy szkic dla SQLite na osobnej bazie laboratoryjnej.

```sql
CREATE TABLE IF NOT EXISTS swx_visits (
    name VARCHAR(24) PRIMARY KEY,
    visits INTEGER NOT NULL DEFAULT 0
);
```

W przyszłej wersji kodu najpierw rozszerz zakres obsługiwanych wersji. Dla wersji 2 utwórz tabelę, sprawdź jej kolumny i dopiero wtedy ustaw wersję 3 pod warunkiem, że poprzednią była 2. Po przerwaniu ponów krok. Oddzielnie zdecyduj, czy usunięcie i ponowne utworzenie warpa ma zachować licznik. Obecny plugin 1.4.0 odrzuci schemat 3.

### Zadanie 8

Przykładowy plan raportu dla czystej instalacji z dwoma punktami w starym pliku. Zapisz obok faktyczne obserwacje ze swojego środowiska.

| Etap | Schemat | Znacznik | Liczba punktów |
|---|---:|---:|---:|
| Po imporcie | 2 | 1 | 2 |
| Po zmianie położenia portu i restarcie | 2 | 1 | 2 |
| Po usunięciu obu i restarcie | 2 | 1 | 0 |

Sam licznik nie wykrywa pomyłki przy aktualizacji współrzędnych. Dopisz pozycję portu przed zmianą i po niej. Na osobnej próbie z błędnym UUID wiersza znacznika nie powinno być. Sprawdź ponowienie po naprawie. Instrukcja odtworzenia powinna wymieniać zatrzymanie procesu, zabezpieczenie aktualnej bazy, przywrócenie spójnej kopii JAR-a, konfiguracji, światów i danych oraz sprawdzenie listy i teleportacji po starcie.

### Klucz do mini-testu

1. Jednoznacznie identyfikuje rekord.
2. Nie. `NULL` oznacza brak wartości, zero jest liczbą.
3. Warunek `WHERE`.
4. Od 1.
5. Pierwszą metodę stosujemy do otrzymania wierszy, drugą między innymi przy dodawaniu, aktualizacji i usuwaniu.
6. Przesuwa kursor na pierwszy wiersz, jeśli istnieje, i zwraca informację o powodzeniu.
7. Połączenie wraca do puli, o ile nadaje się do ponownego użycia.
8. Wycofany import nie może zostać oznaczony jako ukończony.
9. Dodatkowy wiersz wykrywa przekroczenie limitu 128.
10. Czy operacja jest zakończona, przez `isDone`.
11. Nie. Wybiera inne źródło danych przy starcie.
12. Plik pozostanie bez zmian. Znacznik zapobiegnie powtórnemu importowi w tej bazie.

## 17. Podsumowanie

Na początku lekcji pusta tabela wydawała się wystarczającą wskazówką do rozpoczęcia importu. Teraz potrafisz pokazać dwie sytuacje z identyczną liczbą rekordów, które wymagają różnych decyzji. Umiesz też wskazać chwilę, w której zapis jest już zatwierdzony, oraz chwilę, w której gracz otrzymuje potwierdzenie.

W lekcji 29 przejdziemy do współbieżności, Folii i schedulerów. Zachowaj schemat przekazywania wyniku z wątku SQL. Przy modelu regionowym trzeba będzie jeszcze ustalić, który wątek może w danej chwili pracować z konkretnym graczem lub miejscem.

## Dokumentacja

- [JDBC — PreparedStatement](https://docs.oracle.com/en/java/javase/21/docs/api/java.sql/java/sql/PreparedStatement.html)
- [JDBC — Connection](https://docs.oracle.com/en/java/javase/21/docs/api/java.sql/java/sql/Connection.html)
- [HikariCP — konfiguracja puli](https://github.com/brettwooldridge/HikariCP)
- [SQLite — transakcje](https://www.sqlite.org/lang_transaction.html)
- [SQLite JDBC](https://github.com/xerial/sqlite-jdbc)
- [MySQL Connector/J — adresy JDBC](https://dev.mysql.com/doc/connector-j/en/connector-j-reference-jdbc-url-format.html)
- [MariaDB Connector/J](https://mariadb.com/docs/connectors/mariadb-connector-j/about-mariadb-connector-j)
- [Paper — biblioteki w plugin.yml](https://docs.papermc.io/paper/dev/plugin-yml/)
