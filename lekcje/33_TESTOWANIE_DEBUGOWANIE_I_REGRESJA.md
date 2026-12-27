# Poziom VI — Lekcja 2 (33) — Testowanie, debugowanie i kontrola regresji

**Poziom:** VI — Jakość, utrzymanie i publikacja  
**Lekcja:** 2 z 5 w Poziomie VI (33 z 36 w całym kursie)  
**Temat:** Testy jednostkowe i integracyjne, atrapy, diagnostyka wyjątków i przegląd zmian  
**Czas:** 2 spotkania po 60–90 minut  
**Potrzebujesz:** IntelliJ IDEA, JDK 21, Wrapper Gradle 9.3.0, internet przy pierwszym uruchomieniu, odizolowany Paper 1.21.11 i SimpleWarpX 1.8.1  
**Wymagana wiedza:** Podział odpowiedzialności, wstrzykiwanie zależności, moduły Gradle i wersjonowanie

**Cel lekcji.** Odtworzysz błąd na granicy 24 znaków i wykażesz, że test wykrywa celową regresję.

## 1. Za krótka nazwa czy za krótki test?

Ola zgłasza, że nazwa mająca dokładnie dwadzieścia cztery znaki przestała działać. Uruchamiasz serwer, wpisujesz rynek i wszystko wygląda dobrze. Próbujesz z portem. Też działa. Czy możesz już zamknąć zgłoszenie?

Sprawdź, co naprawdę różni te próby. Obie twoje nazwy są krótkie. Żadna nie dotyka granicy. Jeżeli ktoś przez pomyłkę zmniejszył maksymalną długość o jeden znak, oba sprawdzenia będą przechodziły bez względu na liczbę powtórzeń.

Zamiast wymyślać kolejną nazwę, powtórz tę samą literę dwadzieścia trzy, dwadzieścia cztery i dwadzieścia pięć razy. Teraz zmieniasz tylko długość. Na pierwszych dwóch wejściach oczekujesz poprawnej nazwy, na trzecim odrzucenia. Dopiero takie doświadczenie odpowiada na pytanie Oli.

## 2. Jak zbudować test, który coś wykryje?

Każdy test zacznij od przygotowania warunków. Potem wykonaj jedną badaną czynność. W ostatnim kroku porównaj rzeczywisty wynik z oczekiwaniem. Oczekiwanie powinno pochodzić z umowy. Jeżeli policzysz je przez wywołanie tej samej funkcji, którą sprawdzasz, funkcja może konsekwentnie mylić się po obu stronach porównania.

Zrób teraz coś pozornie przewrotnego. W kopii projektu celowo zmniejsz limit do dwudziestu trzech. Uruchom testy. Jeden z nich powinien się zatrzymać na porównaniu oczekiwanego napisu z brakiem wartości. Cofnij zmianę i sprawdź ponownie. Dzięki temu wiesz, że test potrafi wykryć tę konkretną regresję, czyli powrót błędu po zmianie programu.

Jeśli po celowej zmianie nadal masz zielony wynik, sprawdź liczbę uruchomionych testów i ścieżkę modułu. Czasem uruchomiłaś właściwe narzędzie w niewłaściwym miejscu.

### Zatrzymaj się przy wyniku

Najpierw zapisz przewidywany wynik. Uruchom program i porównaj go z notatką.

```kotlin-run
fun main() {
    fun valid(s: String) = s.length in 1..24
    for (n in listOf(0, 1, 23, 24, 25)) {
        println(n to valid("a".repeat(n)))
    }
}
```

Prawda pojawia się przy 1, 23 i 24. Ten model sprawdza wyłącznie długość. Dla `"!"` zwróci prawdę, więc nie zastępuje walidatora z projektu.

## 3. Kiedy potrzebujesz atrapy?

Dla niepoprawnej nazwy chcemy zwrócić odmowę jeszcze przed pobraniem listy. Zwykłe sprawdzenie wyniku nie wystarczy. Wyobraź sobie dwie wersje programu. Pierwsza odrzuca wykrzyknik od razu. Druga pobiera tysiąc nazw i dopiero potem odrzuca wykrzyknik. W obu przypadkach zobaczysz fałsz.

Podstaw pod źródło krótką funkcję, która przy każdym wywołaniu zwiększa licznik. Po pytaniu o wykrzyknik sprawdź, czy licznik nadal wynosi zero. Właśnie sprawdziłaś sposób współpracy obiektów. Prosta atrapa zwracająca gotową listę to stub. Obiekt rejestrujący wywołania pełni rolę szpiega. Mock może dodatkowo weryfikować ustalone wcześniej oczekiwania dotyczące wywołań.

Nie musisz jednak odtwarzać całego serwera przy pomocy atrap. Kiedy sprawdzasz, czy transakcja naprawdę wycofała wpis, użyj prawdziwej bazy testowej. Inaczej sprawdzisz tylko, czy twoja imitacja bazy zachowała się zgodnie z tym, co sama jej poleciłaś.

## 4. Od czerwonego wyniku do poprawki

Przy błędzie otwórz raport i znajdź nazwę testu. Przeczytaj typ wyjątku oraz wiadomość. Jeśli widzisz kolejne sekcje z przyczyną, prześledź je do najgłębszej przyczyny związanej ze zgłoszeniem. Następnie poszukaj pierwszej ramki prowadzącej do własnego kodu. Numer wiersza ma sens tylko dla dokładnie tej wersji, która została uruchomiona.

Gdy widzisz błąd porównania, sprawdź obie wartości. Gdy widzisz problem z otwarciem pliku, ustal, czy test w ogóle dotarł do porównania. To zupełnie inne sytuacje. W debuggerze ustaw punkt zatrzymania na wejściu do funkcji i obejrzyj długość tekstu przed ujednoliceniem oraz po nim. Do tej próby wystarczy proces testowy.

Zanim oddasz poprawkę, przejrzyj różnice tak, jakbyś dostała kod koleżanki. Czy razem z limitem nie zmienił się przypadkiem zbiór znaków? Czy test korzysta z osobnych danych? Czy usunięcie poprawki przywraca objaw? Na każde z tych pytań możesz odpowiedzieć konkretną próbą.

## Warsztat w SimpleWarpX 1.8.1

**Windows.** W poleceniach tej lekcji zamień `./gradlew` na `.\gradlew.bat`. Pozostałe argumenty zostaw bez zmian. Przykładowo `./gradlew :domain:test` w PowerShell zapiszesz jako `.\gradlew.bat :domain:test`.

Uruchom `./gradlew :domain:test --tests "*DirectoryTest" --rerun-tasks`. Zobacz `domain/build/reports/tests/test/index.html`. Osobno wykonaj `./gradlew :test --tests "*SqlStoreTest"` i otwórz `build/reports/tests/test/index.html`. W drugim przypadku używamy tymczasowego SQLite. Uruchom oba zestawy także po przywróceniu poprawnej reguły.

### Czytanie przykładowego śladu

```text
java.lang.AssertionError: expected:<aaaaaaaaaaaaaaaaaaaaaaaa> but was:<null>
    at pl.nauka.simplewarpx.DirectoryTest.lengthBoundary(DirectoryTest.kt:9)
```

To ilustracja po celowej zmianie. Wskazany wiersz zawiera asercję. Przejdź do funkcji wywołanej po prawej stronie porównania. Ustaw warunek breakpointu `raw.length == 24` w `warpName`. Jeżeli wynik pochodzi ze starego JAR, poprawka w otwartym edytorze niczego nie dowodzi.

**Przegląd przed połączeniem zmian.** Uruchom `git diff --check` i `git diff` we własnym repozytorium. Dopisz test dla 23 znaków do istniejącej klasy. Skontroluj też pusty napis, spację i zmianę danych po utworzeniu katalogu. Zostaw w zgłoszeniu polecenie odtwarzające błąd.

### DirectoryTest.kt

W pierwszym teście porównujemy rezultat, w drugim również liczbę wywołań. Trzeci test używa jednej instancji katalogu.

Plik `dotest/src/test/kotlin/pl/nauka/simplewarpx/DirectoryTest.kt`

```kotlin
package pl.nauka.simplewarpx

import kotlin.test.*

class DirectoryTest {
    @Test fun lengthBoundary() {
        assertNull(warpName(""))
        assertEquals("a".repeat(24), warpName("A".repeat(24)))
        assertNull(warpName("a".repeat(25)))
        assertNull(warpName("a b"))
    }

    @Test fun invalidInputSkipsLookup() {
        var calls = 0
        val directory = Directory(NameSource { calls++; emptyList() })
        assertFalse(directory.contains("!"))
        assertEquals(0, calls)
    }

    @Test fun seesChanges() {
        var names = listOf("rynek")
        val directory = Directory(NameSource { names })
        assertTrue(directory.contains("RyNeK"))
        names = emptyList()
        assertFalse(directory.contains("rynek"))
    }
}
```

### SqlStoreTest.kt

Znajdź granicę między przygotowaniem, wywołaniem i sprawdzeniem stanu po ponownym otwarciu bazy.

Plik `src/test/kotlin/pl/nauka/simplewarpx/SqlStoreTest.kt`

```kotlin
@Test fun rollbackIncludesMarker() = trial { dir ->
        withStore(dir) { db ->
            assertTrue(db.open())
            assertFails { db.load(linkedMapOf("rynek" to point, "port" to point.copy(pitch = 200f))) }
        }
        withStore(dir) { db ->
            assertTrue(db.open())
            assertEquals(mapOf("port" to point), db.load(mapOf("port" to point)))
        }
    }
```

## Uruchomienie i próba odbiorowa

1. Rozpakuj projekt do nowego katalogu. Otwórz w nim PowerShell i wykonaj `.\gradlew.bat clean build`. Na Linuksie użyj `./gradlew clean build`. Przy błędzie zatrzymaj się na pierwszym nieudanym zadaniu i odczytaj jego przyczynę.
2. Zatrzymaj serwer testowy, skopiuj katalog danych i poprzedni JAR poza `plugins`. Zostaw w `plugins` tylko jedną wersję SimpleWarpX, plik `build/libs/SimpleWarpX-1.8.1-all.jar`. Uruchom serwer i poczekaj na log gotowości.
3. Jeżeli potrzebujesz punktu, stań na kamieniu z dwoma blokami powietrza nad nim i jako operator użyj `/swx set rynek`. Zaczekaj na potwierdzenie zapisu. Podczas prób trzymaj docelowy chunk załadowany.
4. Uruchom ./gradlew :domain:test test --rerun-tasks. Zmień lokalnie limit na 23. Oczekuj porażki lengthBoundary. Przywróć 24 i powtórz. Zachowaj oba raporty poza katalogiem build.

Zapisz konkretny build serwera, użyte konto, wynik i jeden dowód. Jeśli czegoś nie uruchomiłaś, wpisz „nie sprawdzono”.

## Zadania do samodzielnego wykonania

1. Dodaj brakującego sąsiada granicy 24.
2. Udowodnij wykrywalność regresji.
3. Przygotuj stub z portem.
4. Sprawdź brak odczytów dla pustej nazwy.
5. Dobierz poziom testu do wycofania zapisu.
6. Odróżnij awarię pobierania wtyczki od regresji.
7. Dodaj przypadek błędnej nazwy o poprawnej długości.
8. Napisz samodzielny test liczący odczyty dla pustego i poprawnego wejścia.

## Mini-test

1. Co to regresja?
2. Co oznacza expected?
3. Czy stub potrzebuje sieci?
4. Czym zajmuje się mock?
5. Dlaczego osobny katalog bazy?
6. Gdzie szukać miejsca wywołania?
7. Czy SQLite potwierdza zgodność z MariaDB?
8. Co zrobić po poprawce?

## Odpowiedzi i przykładowe rozwiązania

### Ćwiczenia

1. W lengthBoundary dopisz assertEquals("a".repeat(23), warpName("a".repeat(23))).
2. Zmień limit na 23 i zachowaj raport porażki. Przywróć 24 i powtórz.
3. NameSource { listOf("port") } pozwala sprawdzić contains("PORT").
4. Podstaw licznik i po contains("") wymagaj zera odczytów.
5. Test integracyjny z tymczasową bazą i ponownym odczytem.
6. Błąd konfiguracji przed wykonaniem testów nie daje wyniku asercji.
7. Dla a!b oczekuj null, choć długość mieści się w limicie.
8. Dla pustego oczekuj zera, dla poprawnego jednego odczytu.

### Uruchamialne rozwiązanie zadania 8


```kotlin-run
fun main() {
    var calls = 0
    fun load(): List<String> {
        calls++
        return listOf("port")
    }
    fun has(s: String) = s.isNotEmpty() && s in load()
    check(!has("") && calls == 0)
    check(has("port") && calls == 1)
    println("Próby zaliczone")
}
```

### Mini-test

1. Ponowne pojawienie się błędu lub zepsucie działającego zachowania.
2. Wartość oczekiwaną na podstawie umowy.
3. Nie, może zwrócić ustalone dane.
4. Pozwala sprawdzać oczekiwane interakcje.
5. Izoluje próby i chroni dane graczy.
6. W ramce stosu powiązanej z własnym kodem.
7. Nie, potrzebna jest oddzielna próba z jej sterownikiem i serwerem.
8. Powtórzyć przypadek i cały zestaw regresji.

## Podsumowanie

Masz już sposób na powtarzalne wywołanie błędu. W kolejnym kroku uruchomimy te same kontrole przy zmianie kodu w repozytorium.

## Dokumentacja

- <https://kotlinlang.org/api/core/kotlin-test/>
- <https://docs.gradle.org/current/userguide/java_testing.html>
