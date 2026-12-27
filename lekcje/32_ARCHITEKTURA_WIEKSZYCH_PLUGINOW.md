# Poziom VI — Lekcja 1 (32) — Architektura większych pluginów

**Poziom:** VI — Jakość, utrzymanie i publikacja  
**Lekcja:** 1 z 5 w Poziomie VI (32 z 36 w całym kursie)  
**Temat:** Podział odpowiedzialności, wstrzykiwanie zależności, moduły Gradle i wersjonowanie  
**Czas:** 2 spotkania po 60–90 minut  
**Potrzebujesz:** IntelliJ IDEA, JDK 21, Wrapper Gradle 9.3.0, internet przy pierwszym uruchomieniu, odizolowany Paper 1.21.11 i SimpleWarpX 1.8.0  
**Wymagana wiedza:** Paper, Brigadier, trwałość SQL, diagnostyka i próby odbiorowe

**Cel lekcji.** Wydzielisz regułę nazwy, połączysz dwa moduły i sprawdzisz aktualność danych bez restartu.

## 1. Jedna nazwa, trzy odpowiedzi

Wyobraź sobie, że Ola wpisuje nazwę rynku wielkimi literami. Komenda podróży działa. Komenda informacyjna zgłasza brak punktu. Przy imporcie pliku powstaje jeszcze inna odpowiedź. Którą z tych funkcji naprawisz jako pierwszą?

Zanim otworzysz edytor, zapisz regułę po polsku. Nazwę sprowadzamy do małych liter. Po tej operacji dopuszczamy od jednego do dwudziestu czterech znaków. Mogą to być litery od a do zet bez znaków diakrytycznych, cyfry, podkreślenie i łącznik. Spacja oznacza błąd. Mamy właśnie fragment wiedzy o naszym programie, który przyda się niezależnie od tego, skąd dostaniemy napis.

Tę część nazywamy domeną. W przypadku naszego katalogu są to reguły dotyczące nazw i wyszukiwania. Wiedza o kolorze wiadomości, przycisku w menu albo wersji sterownika bazy może zostać poza nią.

## 2. Kto dostarcza listę?

Wyobraź sobie katalog, któremu podczas tworzenia wręczasz kartkę z nazwami. W chwili startu kartka jest pusta. Chwilę później kończy się odczyt bazy i serwis dostaje nową listę. Co zobaczy katalog? Jeśli nadal trzyma starą kartkę, będzie pokazywał pusty wynik aż do ponownego utworzenia.

Zmieńmy umowę. Zamiast gotowej kartki przekaż sposób pobrania aktualnych nazw. Za każdym razem, kiedy katalog dostanie poprawne pytanie, skorzysta z tego sposobu. W grze poprosi o dane serwis. Podczas ćwiczenia może to być funkcja odczytująca listę z pamięci.

To przykład wstrzykiwania zależności przez konstruktor. Brzmi poważnie, ale już to robiłaś. Kiedy przekazywałaś serwis do obsługi komendy, pozwalałaś, żeby ktoś z zewnątrz wybrał współpracownika. Teraz ograniczamy jeszcze zakres jego obowiązków. Potrafi tylko podać nazwy. Nie oferuje kasowania ani teleportacji.

### Zatrzymaj się przy wyniku

Najpierw zapisz przewidywany wynik. Uruchom program i porównaj go z notatką.

```kotlin-run
fun main() {
    var names = listOf("port")
    val old = names
    val current = { names }
    names = names + "rynek"
    println("rynek" in old)
    println("rynek" in current())
}
```

Otrzymasz `false` oraz `true`. Wyrażenie `names + "rynek"` tworzy nową listę. Funkcja odczytuje nowe przypisanie dopiero w chwili wywołania.

## 3. Sprawdź kierunek zależności

Narysuj trzy prostokąty. W pierwszym umieść obsługę komendy. W drugim katalog i regułę nazwy. W trzecim zapisz sposób przechowywania punktów. Prześledź pytanie od gracza. Komenda odbiera napis, katalog ocenia jego poprawność i pyta źródło o listę. Ostateczny komunikat znowu składa komenda.

Mogłoby się wydawać, że katalog musi w związku z tym znać cały serwis. Tymczasem w module domeny wystarczy umieścić opis źródła. Główny projekt dostarczy konkretną funkcję spełniającą ten opis. Dane mogą płynąć z serwera do katalogu, choć do skompilowania katalogu wcale nie potrzebujemy biblioteki serwera.

Gradle potrafi pilnować tej granicy. Tworzymy osobny moduł i nie dodajemy do niego zależności od Paper. Jeżeli przez pomyłkę spróbujesz odczytać pozycję gracza w regule nazwy, kompilator nie znajdzie odpowiedniego typu. Właśnie po to wprowadzamy granicę widoczną dla narzędzi.

Czy przenosić teraz każdą klasę? Otwórz opis punktu. Przyjmuje lokalizację z gry i sprawdza, czy gracz stoi na tym samym bloku. Przeniesienie klasy w całości wymagałoby biblioteki serwera. Na razie zostaw ją na miejscu. W przyszłości możesz wydzielić same liczby i identyfikator świata, a przeliczanie pozycji pozostawić w adapterze.

## 4. Co obiecujesz numerem wersji?

Załóżmy, że dwa inne pluginy korzystają z twojego interfejsu reguł. Dodajesz nową funkcję wyszukiwania, a dotychczasowe wywołania zachowują się tak samo. W wersjonowaniu semantycznym to zgodne rozszerzenie. Zwiększasz środkową liczbę i zerujesz ostatnią.

Jeśli tylko naprawiasz odchylenie od opisanej umowy, zmieniasz ostatnią liczbę. Jeżeli usuniesz metodę wymaganą przez partnerów, zwiększasz pierwszą. Wielkość zmian w kodzie nie przesądza o tym, którą liczbę zmienić. Jeden usunięty parametr może być dla odbiorcy ważniejszy niż przeniesienie setek wierszy między plikami.

Dla naszego ćwiczenia najważniejszy będzie eksperyment z pustą listą. Uruchom serwer, dodaj rynek już po starcie i sprawdź nazwę bez ponownego uruchamiania. W ten sposób dowiesz się, czy wstrzyknęłaś aktualne źródło, czy zatrzymałaś przypadkową kopię danych.

## Warsztat w SimpleWarpX 1.8.0

1. W `settings.gradle.kts` zachowaj `rootProject.name = "SimpleWarpX"` i dodaj `include(":domain")`. Katalog `domain` znajduje się obok `src`.
2. Utwórz `domain/build.gradle.kts`. Wersja wtyczki Kotlin jest zadeklarowana w głównym projekcie. Moduł potrzebuje własnego repozytorium i testów.

```kotlin
plugins { kotlin("jvm") }
repositories { mavenCentral() }
dependencies { testImplementation(kotlin("test-junit")) }
kotlin { jvmToolchain(21) }
```

3. W głównym `dependencies` dopisz `implementation(project(":domain"))`. Odwrotna zależność stworzyłaby cykl. Usuń starą funkcję `warpName` i wzorzec z `WarpPoint.kt`. Zachowaj pakiet i udostępnij funkcję publicznie, bo `internal` ogranicza dostęp do modułu.
4. W `WarpInfoCommand` dodaj `private val directory = Directory(NameSource { service.names() })`. W `checkWarp` użyj `if (!directory.contains(name))`. Pierwsza walidacja w komendzie rozróżnia błędny format i brak wyniku. Druga chroni sam katalog przy wywołaniu z innego miejsca.

**Windows.** W poleceniach tej lekcji zamień `./gradlew` na `.\gradlew.bat`. Pozostałe argumenty zostaw bez zmian. Przykładowo `./gradlew :domain:test` w PowerShell zapiszesz jako `.\gradlew.bat :domain:test`.

**Eksperyment.** Na kopii dodaj w Names.kt import `org.bukkit.Location` i wykonaj `./gradlew :domain:compileKotlin`. Oczekuj błędu rozpoznania Bukkit po poprawnym skonfigurowaniu Gradle. Usuń import. Nie rozwiązuj tego błędu przez dołożenie Paper do domeny.

### Names.kt

`matches` sprawdza cały napis. `?: return false` kończy pytanie przed odczytem źródła. Jedyna metoda abstrakcyjna pozwala utworzyć NameSource za pomocą lambdy.

Plik `domain/src/main/kotlin/pl/nauka/simplewarpx/Names.kt`

```kotlin
package pl.nauka.simplewarpx

private val pattern = Regex("[a-z0-9_-]{1,24}")

fun warpName(raw: String): String? =
    raw.lowercase().takeIf { pattern.matches(it) }

fun interface NameSource {
    fun names(): List<String>
}

class Directory(private val source: NameSource) {
    fun contains(input: String): Boolean {
        val key = warpName(input) ?: return false
        return key in source.names()
    }
}
```

### build.gradle.kts

Znajdź dwa rodzaje zależności. Moduł domeny musi trafić do JAR all. Klasy serwera zapewnia Paper.

Plik `build.gradle.kts`

```kotlin
dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
    compileOnly("com.zaxxer:HikariCP:7.0.2")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:1.10.2")
    implementation(project(":domain"))
    implementation(kotlin("stdlib"))
    testImplementation(kotlin("test-junit"))
    testImplementation("com.zaxxer:HikariCP:7.0.2")
    testRuntimeOnly("org.xerial:sqlite-jdbc:3.51.1.0")
    testRuntimeOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
}
```

## Uruchomienie i próba odbiorowa

1. Rozpakuj projekt do nowego katalogu. Otwórz w nim PowerShell i wykonaj `.\gradlew.bat clean build`. Na Linuksie użyj `./gradlew clean build`. Przy błędzie zatrzymaj się na pierwszym nieudanym zadaniu i odczytaj jego przyczynę.
2. Zatrzymaj serwer testowy, skopiuj katalog danych i poprzedni JAR poza `plugins`. Zostaw w `plugins` tylko jedną wersję SimpleWarpX, plik `build/libs/SimpleWarpX-1.8.0-all.jar`. Uruchom serwer i poczekaj na log gotowości.
3. Jeżeli potrzebujesz punktu, stań na kamieniu z dwoma blokami powietrza nad nim i jako operator użyj `/swx set rynek`. Zaczekaj na potwierdzenie zapisu. Podczas prób trzymaj docelowy chunk załadowany.
4. Uruchom ./gradlew :domain:build build. Sprawdź obecność pl/nauka/simplewarpx/Directory.class w JAR all. Utwórz rynek po starcie i wykonaj /swxinfo check RYNEK bez restartu.

Zapisz konkretny build serwera, użyte konto, wynik i jeden dowód. Jeśli czegoś nie uruchomiłaś, wpisz „nie sprawdzono”.

## Zadania do samodzielnego wykonania

1. Przypisz kolor wiadomości do warstwy.
2. Wyjaśnij różnicę między źródłem a listą.
3. Przetestuj zmianę nazwy po starcie.
4. Znajdź zależność blokującą przeniesienie WarpPoint.
5. Zaprojektuj minimalny interfejs do liczenia punktów.
6. Wybierz wersję po poprawce zgodnej z umową 1.8.0.
7. Wybierz wersję po usunięciu WarpPolicy z publicznego API 1.8.0.
8. Wstrzyknij źródło do klasy liczącej nazwy i sprawdź zmianę.

## Mini-test

1. Co opisuje domena?
2. Który moduł zależy od domain?
3. Co robi include?
4. Czy pakiet zapewnia dostęp do internal poza modułem?
5. Co odrzuca spację?
6. Gdzie umieścić JDBC?
7. Co oznacza PATCH?
8. Co sprawdzić w JAR all?

## Odpowiedzi i przykładowe rozwiązania

### Ćwiczenia

1. Adapter prezentacji, ponieważ zmiana koloru nie zmienia ważności nazwy.
2. Lista opisuje konkretny stan. Źródło można zapytać po podmianie stanu.
3. Utwórz port i sprawdź PORT, następnie usuń i sprawdź ponownie po potwierdzeniu.
4. Metody używają org.bukkit.Location. Wydziel tłumaczenie współrzędnych.
5. Wystarczy metoda count zwracająca Int, o ile nie potrzebujesz nazw.
6. 1.8.1. Zachowujesz publiczny kontrakt.
7. 2.0.0 i instrukcja migracji partnerów.
8. Przekaż funkcję do konstruktora i odczytuj listę wewnątrz count.

### Uruchamialne rozwiązanie zadania 8


```kotlin-run
class Counter(private val source: () -> List<String>) {
    fun count() = source().size
}
fun main() {
    var names = emptyList<String>()
    val counter = Counter { names }
    check(counter.count() == 0)
    names = listOf("rynek")
    println(counter.count())
}
```

### Mini-test

1. Reguły problemu.
2. Główny projekt SimpleWarpX.
3. Rejestruje podprojekt w kompilacji Gradle.
4. Nie.
5. Wzorzec dopuszczalnych znaków.
6. Poza domeną, w adapterze danych.
7. Poprawkę zgodną z publiczną umową.
8. Obecność Directory.class i brak klas serwera.

## Podsumowanie

Wydzieliłaś katalog z wymiennym źródłem nazw. Teraz wykorzystasz tę granicę do sprawdzania błędów bez uruchamiania gry.

## Dokumentacja

- <https://docs.gradle.org/current/userguide/multi_project_builds.html>
- <https://semver.org/lang/pl/>
