# Poziom VI — Lekcja 5 (36) — Projekt końcowy — od pomysłu do wydania

**Poziom:** VI — Jakość, utrzymanie i publikacja  
**Lekcja:** 5 z 5 w Poziomie VI (36 z 36 w całym kursie)  
**Temat:** Specyfikacja, implementacja wyszukiwarki, testy, dokumentacja, wydanie i plan rozwoju  
**Czas:** 3 spotkania po 90 minut i próby na serwerze  
**Potrzebujesz:** IntelliJ IDEA, JDK 21, Wrapper Gradle 9.3.0, internet przy pierwszym uruchomieniu, odizolowany Paper 1.21.11 i SimpleWarpX 1.10.0 oraz Git, PowerShell na Windows lub Bash na Linuksie i konto GitHub do próby CI  
**Wymagana wiedza:** Uprawnienia, walidacja, limit prób, pamięć, pomiary, logi i wsparcie platform

**Cel lekcji.** Zaprojektujesz, wdrożysz na kopii i ocenisz wyszukiwarkę. Uzasadnisz decyzję o wydaniu lub jego wstrzymaniu.

## 1. Ostatnie zgłoszenie

Ola pamięta, że nazwa miejsca zaczynała się na ry. Wśród ponad stu punktów trudno jej znaleźć tę jedną pozycję. Prosi cię o wyszukiwarkę. Mogłabyś od razu otworzyć edytor, ale po kilku minutach odkryłabyś, że w tej krótkiej prośbie brakuje kilku decyzji.

Czy fragment ma wystąpić gdziekolwiek w nazwie? Czy litery mogą być wielkie? Ile wierszy zmieści się na czacie? Czy wynik ma od razu przenieść gracza? Spróbuj odpowiedzieć, zanim poznasz nasze rozwiązanie. Twoje odpowiedzi tworzą pierwszą wersję specyfikacji, czyli opisu tego, co uznamy za działającą funkcję.

Umawiamy się z Olą na wyszukiwanie od początku nazwy. Wielkość liter przy wpisywaniu nie ma znaczenia. Pokażemy maksymalnie pięć nazw w kolejności alfabetycznej dla używanego zestawu znaków. Podróż pozostanie osobną decyzją. Dzięki temu Ola może spokojnie obejrzeć wyniki z konsoli lub czatu.

## 2. Próba, która odróżnia dwa rozwiązania

Przygotuj siedem nazw zaczynających się od litery er. Na końcu każdej umieść cyfrę od siedmiu do jednego, zaczynając od największej. Dodaj jeszcze port i nazwę z literą er dopiero na końcu. Zapytaj o wielką literę er.

Pierwsza wersja algorytmu zbiera pięć napotkanych dopasowań i porządkuje tylko tę piątkę. Których cyfr zabraknie? Jedynki i dwójki, bo pojawiły się za późno. Druga wersja porządkuje wszystkie dopasowania, a dopiero później wybiera pięć pierwszych. Teraz zobaczysz cyfry od jednego do pięciu.

Gdybyś wprowadziła dane od najmniejszej cyfry, oba rozwiązania dałyby identyczny wynik. Właśnie dlatego w teście celowo odwracamy kolejność. Zwróć też uwagę na nazwy z liczbą dziesięć. Porównujemy napisy znak po znaku. Po wspólnej literze jedynka występuje przed dwójką. Nazwa kończąca się dziesiątką może więc pojawić się przed tą z dwójką. Jeśli Ola oczekuje porządku liczbowego, trzeba to osobno uzgodnić.

### Zatrzymaj się przy wyniku

Najpierw zapisz przewidywany wynik. Uruchom program i porównaj go z notatką.

```kotlin-run
fun main() {
    val names = listOf("r7","r6","r5","r4","r3","r2","r1","port","ar")
    val matches = names.filter { it.startsWith("R".lowercase()) }
    println(matches.take(5).sorted())
    println(matches.sorted().take(5))
}
```

Pierwsza lista to `[r3, r4, r5, r6, r7]`, druga `[r1, r2, r3, r4, r5]`. Kontrola samej liczby wyników przepuściłaby oba warianty.

## 3. Trzy różne odpowiedzi

Rozważ trzy pytania. Pierwsze zawiera niedozwolony znak. Drugie jest poprawne, ale żadna nazwa nie pasuje. Trzecie prowadzi do kilku punktów. Jeśli dla dwóch pierwszych przypadków zwrócisz tę samą pustą listę, osoba obsługująca komendę nie będzie wiedziała, czy doradzić zmianę zapisu, czy wybór innego początku nazwy.

Zwrócimy brak wartości dla niepoprawnego zapisu. Pusta lista oznaczy poprawne wyszukiwanie bez trafień. Lista z elementami pozwoli ułożyć wiadomość. W projekcie o większej liczbie możliwych błędów możesz wprowadzić osobne typy wyników. Tutaj trzy sytuacje potrafimy rozpoznać bez dodatkowych klas.

Skąd pobrać dane? Mamy już mapę punktów potwierdzonych przez bazę. Pytanie o kilka nazw nie wymaga kolejnej operacji na dysku. Zyskujemy też spójność z listą. Gdy administrator usunie pierwszy punkt, po potwierdzeniu zapisu ponowne pytanie powinno pokazać w jego miejsce szósty.

## 4. Próba wydania

Przygotuj dwa katalogi. W pierwszym uruchom czysty serwer. W drugim odtwórz kopię poprzedniej wersji wraz z danymi. Zapisz, z jakim dokładnie plikiem pracujesz. Na obu serwerach sprawdź wyszukiwanie, brak uprawnienia, podróż, anulowanie i ponowny start. Jeżeli deklarujesz obsługę drugiego silnika albo innej bazy, dołóż oddzielne wyniki.

Wyobraź sobie, że na czystym serwerze wszystko działa. Po aktualizacji stare punkty znikają. Czy zgadzasz się na wydanie? Zatrzymaj publikację. Zachowaj kopię do diagnozy. Sprawdź wybrany silnik bazy, położenie katalogu danych i dziennik uruchomienia. Dopiero po ustaleniu przyczyny oraz powtórzeniu próby możesz zmienić decyzję.

Przetestuj także powrót. Odtwórz na kopii stary plik i dane z tego samego momentu. Zobacz, które zmiany wykonane później zostałyby utracone. To ważna informacja dla osoby planującej przerwę techniczną.

## 5. Co zostawiasz po sobie?

Napisz dwie krótkie instrukcje. Pierwszą przeczyta Ola. Potrzebuje przykładu wyszukiwania i informacji, jak przejść do znalezionego miejsca. Drugą przeczyta administratorka, która jutro będzie aktualizować serwer. Potrzebuje wersji środowiska, sposobu instalacji, kontroli po starcie i drogi powrotnej.

Ola prosi już o kolejną stronę wyników. Zapisz tę prośbę w planie rozwoju. Zanim dodasz numer strony, rozstrzygnij, co się stanie, gdy między pierwszą i drugą stroną ktoś usunie punkt. Widzisz, jak daleko zaszłaś od pierwszego programu? Potrafisz przewidzieć problem, ułożyć doświadczenie i ustalić warunek, po którym rozpoznasz poprawne rozwiązanie.

Zachowaj swój projekt, wyniki prób i krótką notatkę o jednej decyzji, którą dziś podjęłabyś inaczej. To będzie dobry punkt wyjścia do twojego pierwszego samodzielnego pluginu.

## Warsztat w SimpleWarpX 1.10.0

**Najpierw własna próba.** Otwórz kopię wersji 1.9.0. Na osobnej gałęzi dodaj `/swx find <prefiks>`. Zapisz własny test jeszcze przed implementacją. Wersję 1.10.0 potraktuj jako rozwiązanie referencyjne.

| Wejście lub warunek | Oczekiwany rezultat |
|---|---|
| `/swx find` lub dodatkowy argument | Wskazówka użycia |
| `/swx find !` | Nieprawidłowa nazwa |
| `/swx find x` przy braku x | Brak trafień |
| `/swx find R` na danych z przykładu | r1 do r5, bez zmiany położenia |
| Po usunięciu r1 i potwierdzeniu | r2 do r6, także po restarcie |
| Brak `simplewarpx.use` | Odmowa bez listy |

W `WarpCommand` sprawdź liczbę argumentów przed dostępem do `args[1]`. Obsłuż także konsolę, pomoc i podpowiedź pierwszego argumentu. W katalogu ogranicz długość wejścia regułą `warpName`. Obecny limit 128 punktów pozwala na proste sortowanie w pamięci. Przy większym zbiorze zmierz koszt i przemyśl indeks.

**Przygotowanie wydania.** Sprawdź, czy wersje w Gradle i `plugin.yml` są identyczne. Opisz zmiany w `CHANGELOG.md`.

W terminalu IntelliJ IDEA wybierz **PowerShell** i otwórz katalog, w którym są `gradlew.bat` i `verify.ps1`. Wykonuj polecenia pojedynczo. Jeśli zobaczysz błąd, zatrzymaj się na tym kroku.

```powershell
.\gradlew.bat --no-daemon clean :domain:test test build
.\verify.ps1
.\verify.ps1 -Check
```

Po komunikacie `BUILD SUCCESSFUL` pierwsze wywołanie skryptu sprawdza zawartość JAR i zapisuje jego sumę kontrolną w pliku `SHA256SUMS`. Drugie liczy sumę ponownie i porównuje ją z zapisaną wartością. Oczekiwany wynik to `OK - suma SHA-256 jest zgodna.` Przy sprawdzaniu pobranej paczki użyj wyłącznie `-Check`, aby zachować oryginalną sumę.

Na Linuksie wykonaj kolejno `bash gradlew clean :domain:test test build` i `bash verify.sh`.

W repozytorium pluginu znajdź przebieg GitHub Actions dla wybranego commitu. Pobierz artefakt i rozpakuj do pustego katalogu. W PowerShell skopiuj do niego `verify.ps1` z projektu i obok `SHA256SUMS` uruchom `.\verify.ps1 -Check`. Na Linuksie użyj `sha256sum -c SHA256SUMS`. Zachowaj układ katalogów. Wpisz wyniki do `WYDANIE.md`. Jeśli brakuje wyniku, wpisz „wstrzymane” i nazwij brakującą próbę. Po udanych testach przygotuj szkic wydania.

**Ocena projektu, 40 punktów.** Po 8 za kontrakt komendy, algorytm, testy automatyczne, dowody z serwera oraz dokumentację z planem powrotu. W każdym obszarze przyznaj 0 za brak, 4 za częściową realizację, 8 za komplet z dowodem. Utrata danych lub obejście uprawnień blokuje wydanie niezależnie od punktów.

### Names.kt

Zacznij od interfejsu źródła. Porównaj zachowanie contains i find przy niepoprawnym wejściu.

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
    fun find(raw: String): List<String>? {
        val prefix = warpName(raw) ?: return null
        return source.names().filter { it.startsWith(prefix) }.sorted().take(5)
    }

    fun contains(input: String): Boolean {
        val key = warpName(input) ?: return false
        return key in source.names()
    }
}
```

### WarpService.kt

Serwis odczytuje klucze z bieżącej mapy dopiero na żądanie. Wiadomość składa już warstwa Paper.

Plik `src/main/kotlin/pl/nauka/simplewarpx/WarpService.kt`

```kotlin
private val directory = Directory(NameSource { points.keys.toList() })
    fun find(sender: CommandSender, prefix: String) {
        val results = directory.find(prefix)
        when {
            results == null -> plugin.tell(sender, "invalid-name")
            results.isEmpty() -> sender.sendMessage("Brak pasujących punktów.")
            else -> sender.sendMessage(results.joinToString(", "))
        }
    }
```

### FindTest.kt

Przypadek ar pomaga zauważyć różnicę między contains a startsWith. Dodaj jeszcze osobne pytanie, w którym fragment ze środka byłby jedynym możliwym trafieniem.

Plik `dotest/src/test/kotlin/pl/nauka/simplewarpx/FindTest.kt`

```kotlin
package pl.nauka.simplewarpx

import kotlin.test.*

class FindTest {
    @Test fun sortBeforeLimit() {
        val d = Directory(NameSource { listOf("r7","r6","r5","r4","r3","r2","r1","port","ar") })
        assertEquals(listOf("r1","r2","r3","r4","r5"), d.find("R"))
        assertEquals(emptyList<String>(), d.find("x"))
        assertNull(d.find("!"))
    }
}
```

## Uruchomienie i próba odbiorowa

1. Rozpakuj projekt do nowego katalogu. Otwórz w nim PowerShell i wykonaj `.\gradlew.bat clean build`. Na Linuksie użyj `./gradlew clean build`. Przy błędzie zatrzymaj się na pierwszym nieudanym zadaniu i odczytaj jego przyczynę.
2. Zatrzymaj serwer testowy, skopiuj katalog danych i poprzedni JAR poza `plugins`. Zostaw w `plugins` tylko jedną wersję SimpleWarpX, plik `build/libs/SimpleWarpX-1.10.0-all.jar`. Uruchom serwer i poczekaj na log gotowości.
3. Jeżeli potrzebujesz punktu, stań na kamieniu z dwoma blokami powietrza nad nim i jako operator użyj `/swx set rynek`. Zaczekaj na potwierdzenie zapisu. Podczas prób trzymaj docelowy chunk załadowany.
4. Dodaj r7 do r1 w odwrotnej kolejności i port. /swx find R ma zwrócić r1, r2, r3, r4, r5. Sprawdź brak dopasowań, niepoprawne znaki, odebrane uprawnienie, usunięcie r1 i restart. Po zbudowaniu projektu uruchom `.\verify.ps1` w PowerShell lub `bash verify.sh` na Linuksie.

Zapisz konkretny build serwera, użyte konto, wynik i jeden dowód. Jeśli czegoś nie uruchomiłaś, wpisz „nie sprawdzono”.

## Zadania do samodzielnego wykonania

1. Napisz kryterium przyjęcia dla ry.
2. Przygotuj przypadek odróżniający wyszukiwanie fragmentu.
3. Sprawdź kolejność r10 i r2.
4. Odtwórz zmianę listy podczas zapisu.
5. Zaplanuj próbę dla konsoli.
6. Oceń wydanie z nieudaną migracją.
7. Zaproponuj kolejny etap rozwoju.
8. Napisz samodzielną wyszukiwarkę z trzema rodzajami wyniku.

## Mini-test

1. Co oznacza null?
2. Co oznacza pusta lista?
3. Dlaczego najpierw sortujemy?
4. Czy find teleportuje?
5. Skąd bierzemy nazwy?
6. Jak sprawdzić aktualizację?
7. Co zrobić z niepotwierdzoną zgodnością?
8. Co trzeba zachować do wycofania?

## Odpowiedzi i przykładowe rozwiązania

### Ćwiczenia

1. Dla rynek, ryba i stary wynik to ryba, rynek. Pozycja gracza pozostaje bez zmian.
2. Dla listy port zapytanie or ma dać pustą listę.
3. Przy zwykłym sortowaniu tekstowym r10 poprzedza r2.
4. Zaczekaj na potwierdzenie usunięcia r1, potem ponów pytanie i oczekuj r2 do r6.
5. Wpisz swx find ry bez ukośnika. Uprawniona konsola ma otrzymać nazwy bez wymogu Player.
6. Wstrzymaj, zabezpiecz dane i log, odtwórz poprzedni stan oraz powtórz migrację na kopii.
7. Stronicowanie ze stabilną migawką albo sygnałem zmiany listy. Zapisz sposób wygaszania migawki.
8. Waliduj, odfiltruj, posortuj i ogranicz. Przetestuj błąd, pustą listę i pełną piątkę.

### Uruchamialne rozwiązanie zadania 8


```kotlin-run
fun main() {
    val names = listOf("r7","r6","r5","r4","r3","r2","r1","ar")
    fun find(raw: String): List<String>? {
        val key = raw.lowercase()
        if (!Regex("[a-z0-9_-]{1,24}").matches(key)) return null
        return names.filter { it.startsWith(key) }.sorted().take(5)
    }
    check(find("!") == null)
    check(find("x") == emptyList<String>())
    check(find("R") == listOf("r1","r2","r3","r4","r5"))
    println(find("R"))
}
```

### Mini-test

1. Niepoprawny prefiks.
2. Poprawny prefiks bez trafień.
3. Żeby wybrać pierwsze pięć z całego uporządkowanego zbioru.
4. Nie.
5. Z aktualnej mapy potwierdzonych punktów.
6. Na kopii poprzedniej wersji z rzeczywistym układem danych i pełnym restartem.
7. Oznaczyć jako niesprawdzoną.
8. Poprzedni JAR, konfigurację i spójną kopię danych wraz z planem przywrócenia.

## Podsumowanie

To ostatnia z trzydziestu sześciu lekcji. Odłóż rozwiązanie referencyjne, wykonaj test końcowy i porównaj swoje decyzje z kluczem dopiero po zapisaniu odpowiedzi.

## Dokumentacja

- <https://docs.github.com/en/repositories/releasing-projects-on-github>
- <https://kotlinlang.org/docs/collection-ordering.html>
