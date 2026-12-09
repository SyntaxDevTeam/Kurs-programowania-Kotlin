# Poziom II — Lekcja 4 (12) — Przetwarzanie danych w Kotlinie

**Poziom:** II — Programowanie obiektowe  
**Lekcja:** 4 z 5 w Poziomie II (12 z 36 w całym kursie)  
**Temat:** lambdy, funkcje wyższego rzędu, `map`, `filter`, `find`, proste generyki, funkcje rozszerzające i funkcje zakresu `let`, `run`, `apply`, `also`, `with`  
**Czas:** około 120–150 minut (z ćwiczeniami i mini-projektem; materiał można podzielić na dwa spotkania)  
**Potrzebujesz:** IntelliJ IDEA i działający projekt Kotlin/JVM lub edytor kursu  
**Wymagana wiedza:** lekcje 1–11, szczególnie funkcje, kolekcje, `null`, klasy, `data class`, właściwości i metody

---

> Pełne programy i samodzielne rozwiązania mają oznaczenie `kotlin-run`. Uruchamiaj je pojedynczo. Kod do przewidywania wyniku, naprawy lub uzupełnienia oznaczamy jako `kotlin`. Odpowiedzi są na końcu.
>
> Dzisiaj nadal pracujemy bez API Minecrafta i dodatkowych bibliotek. Jeżeli liczba nowych nazw wydaje Ci się duża, najpierw przećwicz lambdy i operacje na listach, a dopiero później generyki, rozszerzenia i funkcje zakresu.

## 1. Po co nam nowe sposoby przetwarzania danych?

W lekcji 7 nauczyliśmy się przechowywać wiele danych w kolekcjach. Potrafisz też przejść przez wszystkie elementy za pomocą pętli `for`. W lekcji 9 nauczyliśmy się przechowywać w kolekcji własne obiekty.

Wyobraź sobie, że masz wyniki pięciu osób: 4, 9, 2, 8 i 6 punktów. Chcesz otrzymać osobną listę zawierającą tylko wyniki wynoszące co najmniej sześć. Potrafisz już zrobić to w taki sposób:

```kotlin-run
fun main() {
    val punkty = listOf(4, 9, 2, 8, 6)
    val wybrane = mutableListOf<Int>()

    for (wynik in punkty) {
        if (wynik >= 6) {
            wybrane.add(wynik)
        }
    }

    println(wybrane)
}
```

Wynik:

```text
[9, 8, 6]
```

Program działa prawidłowo. Ale gdy podobnych operacji jest dużo, często łatwiej skorzystać z gotowych funkcji Kotlina. Nie będziemy wyrzucać pętli z naszego warsztatu — nauczymy się rozpoznawać sytuacje, w których nowe narzędzia są wygodniejsze.

Po lekcji będziesz potrafić przekazać funkcji zachowanie w postaci lambdy, filtrować i przekształcać kolekcje, wyszukiwać obiekty, tworzyć prosty kod niezależny od konkretnego typu i korzystać z funkcji rozszerzających oraz funkcji zakresu.

## 2. Lambda — krótki fragment kodu, który można przekazać dalej

Dotychczas funkcję definiowaliśmy słowem `fun`, a następnie wywoływaliśmy ją po nazwie. **Lambda** to wyrażenie opisujące funkcję, której nie musimy nadawać osobnej nazwy. Możemy zapisać je w zmiennej lub przekazać jako argument innej funkcji.

```kotlin-run
fun main() {
    val podwoj: (Int) -> Int = { liczba -> liczba * 2 }

    println(podwoj(4))
    println(podwoj(7))
}
```

Wynik:

```text
8
14
```

Rozłóżmy ten zapis na części:

- `(Int) -> Int` to **typ funkcji**: przyjmuje jedną liczbę całkowitą i zwraca liczbę całkowitą.
- `{ ... }` zawiera lambdę.
- `liczba` to parametr lambdy.
- Strzałka `->` oddziela parametry od treści.
- `liczba * 2` jest ostatnim wyrażeniem i jednocześnie wynikiem lambdy.
- `podwoj(4)` wywołuje funkcję przechowywaną pod nazwą `podwoj`.

Samo utworzenie lambdy nie wykonuje jej instrukcji. Dopiero wywołanie sprawia, że kod zaczyna działać.

### Lambda z kilkoma parametrami

```kotlin-run
fun main() {
    val dodaj = { a: Int, b: Int -> a + b }

    println(dodaj(4, 6))
}
```

Wynik:

```text
10
```

Tym razem Kotlin rozpoznaje typ funkcji na podstawie dwóch parametrów i wyniku. Nie musimy zapisywać jawnie `(Int, Int) -> Int`.

### Lambda wykonująca czynność — Unit

```kotlin-run
fun main() {
    val powitaj: (String) -> Unit = { imie ->
        println("Cześć, $imie!")
    }

    powitaj("Ola")
    powitaj("Maja")
}
```

Wynik:

```text
Cześć, Ola!
Cześć, Maja!
```

Pamiętasz `Unit` z lekcji 6? Tutaj lambda wykonuje czynność, ale nie przekazuje użytecznego wyniku w rodzaju tekstu lub liczby. Nie oznacza to `null`.

## 3. Funkcja może otrzymać inną funkcję jako argument

Dotychczas przekazywaliśmy funkcjom liczby, teksty i obiekty. Możemy przekazać również instrukcję mówiącą, **jaką operację wykonać**.

```kotlin-run
fun oblicz(a: Int, b: Int, dzialanie: (Int, Int) -> Int): Int {
    return dzialanie(a, b)
}

fun main() {
    println(oblicz(4, 6, { a, b -> a + b }))
    println(oblicz(4, 6) { a, b -> a * b })
}
```

Wynik:

```text
10
24
```

Funkcja `oblicz()` nie musi wiedzieć wcześniej, czy ma dodawać, czy mnożyć. Otrzymuje dwa argumenty liczbowe i trzeci argument, którym jest funkcja. Wywołuje przekazane działanie i zwraca wynik.

Funkcję przyjmującą inną funkcję jako argument lub zwracającą funkcję nazywamy **funkcją wyższego rzędu**.

Zauważ różnicę w dwóch wywołaniach. Jeśli lambda jest ostatnim argumentem, Kotlin pozwala zapisać ją za nawiasem okrągłym. Nazywa się to *trailing lambda*. Jeśli lambda jest jedynym argumentem, można nawet pominąć nawiasy okrągłe. Tak właśnie będą wyglądać kolejne przykłady.

### Skrót it

Gdy Kotlin zna typ lambdy przyjmującej jeden parametr, możemy pominąć jego nazwę i użyć słowa `it`.

```kotlin-run
fun przelicz(liczba: Int, dzialanie: (Int) -> Int): Int {
    return dzialanie(liczba)
}

fun main() {
    println(przelicz(5) { liczba -> liczba * 3 })
    println(przelicz(5) { it * 3 })
}
```

Wynik:

```text
15
15
```

Oba wywołania znaczą to samo. `it` oznacza przekazany element, a nie specjalną zmienną istniejącą w całym programie. Przy kilku parametrach lub zagnieżdżonych lambdach jawne nazwy często są czytelniejsze.

## 4. Filter — wybieramy elementy spełniające warunek

Wróćmy do wyników z pierwszej sekcji.

```kotlin-run
fun main() {
    val punkty = listOf(4, 9, 2, 8, 6)
    val wybrane = punkty.filter { wynik -> wynik >= 6 }

    println(wybrane)
    println(punkty)
}
```

Wynik:

```text
[9, 8, 6]
[4, 9, 2, 8, 6]
```

`filter()` przyjmuje lambdę zwracającą `Boolean`. Dla każdego elementu Kotlin sprawdza warunek. Jeśli wynik to `true`, element trafia do listy wynikowej. Jeśli `false`, nie trafia.

**Oryginalna lista pozostaje bez zmian.** Otrzymaliśmy nową listę z wybranymi wartościami, a nie zmodyfikowaliśmy wejściowej.

Możesz zapisać krócej `punkty.filter { it >= 6 }`. Jest to odpowiednik wcześniejszej pętli, warunku i dopisywania elementów do osobnej listy.

### Filtrowanie obiektów

```kotlin-run
data class Ksiazka(val tytul: String, val przeczytana: Boolean)

fun main() {
    val ksiazki = listOf(
        Ksiazka("Tajemniczy ogród", true),
        Ksiazka("Mały Książę", false),
        Ksiazka("Hobbit", true)
    )

    val przeczytane = ksiazki.filter { it.przeczytana }

    for (ksiazka in przeczytane) {
        println(ksiazka.tytul)
    }
}
```

Wynik:

```text
Tajemniczy ogród
Hobbit
```

Tutaj `it` jest obiektem `Ksiazka`. Jego właściwość `przeczytana` ma typ `Boolean`, więc nie potrzebujemy dodatkowego porównania z `true`. Filtr zachowuje całe pasujące obiekty, nie tylko tytuły.

## 5. Map — przekształcamy elementy

`map()` nie wybiera elementów na podstawie warunku. Przekształca każdy element w wynik wskazany przez lambdę.

```kotlin-run
fun main() {
    val liczby = listOf(2, 4, 6)
    val podwojone = liczby.map { it * 2 }

    println(podwojone)
    println(liczby)
}
```

Wynik:

```text
[4, 8, 12]
[2, 4, 6]
```

W przypadku listy `map()` tworzy listę wynikową zawierającą po jednym wyniku dla każdego elementu. Nie zmienia samej listy wejściowej.

### Możemy zmienić typ elementów

```kotlin-run
data class Produkt(val nazwa: String, val cena: Int)

fun main() {
    val produkty = listOf(
        Produkt("Chleb", 5),
        Produkt("Mleko", 4),
        Produkt("Jabłka", 6)
    )

    val nazwy: List<String> = produkty.map { it.nazwa }
    val ceny: List<Int> = produkty.map { it.cena }

    println(nazwy)
    println(ceny)
}
```

Wynik:

```text
[Chleb, Mleko, Jabłka]
[5, 4, 6]
```

Pierwsza operacja tworzy listę tekstów, druga listę liczb. Oryginalna lista zawiera nadal obiekty typu `Produkt`.

Nie myl funkcji `map()` z typem kolekcji `Map`, który poznaliśmy w lekcji 7. Typ `Map` służy do przechowywania par klucz–wartość. Funkcja `map()` służy do przekształcania elementów.

## 6. Find — wyszukujemy pierwszy pasujący element

Czasami nie potrzebujemy wszystkich pasujących wyników. Chcemy otrzymać tylko pierwszy.

```kotlin-run
fun main() {
    val punkty = listOf(4, 9, 2, 8, 6)

    val pierwszy = punkty.find { it >= 6 }
    val brak = punkty.find { it > 10 }

    println(pierwszy)
    println(brak)
}
```

Wynik:

```text
9
null
```

`find()` zwraca pierwszy pasujący element w kolejności przeglądania kolekcji, a gdy go nie znajdzie, zwraca `null`. Wynik w tym przykładzie ma typ `Int?`. Nie jest to indeks elementu ani lista.

### Wyszukiwanie obiektu i bezpieczny odczyt

```kotlin-run
data class Produkt(val nazwa: String, val cena: Int)

fun main() {
    val produkty = listOf(Produkt("Chleb", 5), Produkt("Mleko", 4))

    val mleko = produkty.find { it.nazwa == "Mleko" }
    val herbata = produkty.find { it.nazwa == "Herbata" }

    println(mleko?.cena ?: "Nie znaleziono produktu")
    println(herbata?.cena ?: "Nie znaleziono produktu")
}
```

Wynik:

```text
4
Nie znaleziono produktu
```

Łączymy nowe narzędzie z lekcją 8: bezpieczne wywołanie odczytuje cenę tylko wtedy, gdy produkt istnieje. Operator Elvisa dostarcza komunikat, gdy nie znaleziono produktu.

## 7. Łączenie operacji i podstawowe podsumowania

Każdą operację możesz zapisać w osobnej instrukcji lub połączyć kilka operacji. Czytaj je od lewej do prawej, a przy zapisie wieloliniowym — od góry do dołu.

```kotlin-run
fun main() {
    val punkty = listOf(4, 9, 2, 8, 6)

    val wynik = punkty
        .filter { it >= 6 }
        .map { it * 2 }

    println(wynik)
}
```

Wynik:

```text
[18, 16, 12]
```

Najpierw filtr pozostawia 9, 8 i 6. Potem `map()` podwaja każdą z tych liczb. Kolejność ma znaczenie. Gdyby najpierw podwoić wszystkie liczby, a dopiero później zastosować ten sam warunek, wynikiem byłoby `[8, 18, 16, 12]`.

### Kilka dodatkowych funkcji

```kotlin-run
fun main() {
    val punkty = listOf(4, 9, 2, 8, 6)

    println(punkty.count { it >= 6 })
    println(punkty.any { it > 8 })
    println(punkty.all { it >= 6 })
    println(punkty.sum())
    println(punkty.sortedDescending())
}
```

Wynik:

```text
3
true
false
29
[9, 8, 6, 4, 2]
```

| Funkcja | Znaczenie |
|---|---|
| `count { ... }` | Liczba elementów spełniających warunek. |
| `any { ... }` | Czy przynajmniej jeden element spełnia warunek? |
| `all { ... }` | Czy wszystkie elementy spełniają warunek? |
| `sum()` | Suma elementów listy liczb. |
| `sortedDescending()` | Nowa lista uporządkowana malejąco. |

Dla pustej listy `any` daje `false`, a `all` daje `true`, ponieważ nie ma żadnego elementu, który naruszałby warunek. Jeśli potrzebujesz potwierdzić istnienie przynajmniej jednego elementu, sprawdź też `isNotEmpty()`.

### ForEach — czynność dla każdego elementu

```kotlin-run
fun main() {
    val imiona = listOf("Ola", "Maja")

    imiona.forEach { imie ->
        println("Cześć, $imie!")
    }
}
```

Wynik:

```text
Cześć, Ola!
Cześć, Maja!
```

`forEach()` wykonuje przekazaną czynność dla każdego elementu i nie tworzy listy wynikowej. Do prostego wypisywania równie dobrze nadaje się zwykłe `for`. Nie używaj `map()` tylko po to, żeby coś wypisać — jego zadaniem jest tworzenie wyników.

### Uwaga: nowa lista nie zawsze oznacza nowe obiekty

`filter()` wybiera istniejące elementy. Jeśli element jest modyfikowalnym obiektem, zmiana jego właściwości może być widoczna również w liście wejściowej. Operacje te nie tworzą automatycznie głębokich kopii. W naszych przykładach z produktami właściwości są zapisane jako `val`, więc nie próbujemy ich zmieniać.

Wybieraj czytelność. Jeżeli łańcuch operacji robi się długi, nadaj nazwę wynikom pośrednim. Gdy potrzebujesz przerwać pętlę za pomocą `break` lub skomplikowanego sterowania, zwykła pętla może być wygodniejsza.

## 8. Generyki — kod dla różnych typów

Zapis `List<String>` już znamy. Informuje, że lista przechowuje teksty. `List<Int>` oznacza listę liczb całkowitych. Obie listy korzystają z tego samego pomysłu na przechowywanie elementów, ale mają różne typy elementów.

**Generyki** pozwalają tworzyć funkcje i klasy, które mogą pracować z różnymi typami danych, zachowując kontrolę typów.

```kotlin-run
fun <T> pierwszyLubBrak(elementy: List<T>): T? {
    if (elementy.isEmpty()) {
        return null
    }
    return elementy[0]
}

fun main() {
    println(pierwszyLubBrak(listOf("Ola", "Maja")))
    println(pierwszyLubBrak(listOf(10, 20)))
    println(pierwszyLubBrak(emptyList<String>()))
}
```

Wynik:

```text
Ola
10
null
```

- `<T>` deklaruje parametr typu o nazwie `T`. To nie jest zwykła zmienna ani wartość podawana podczas działania programu.
- `List<T>` oznacza listę elementów tego typu.
- `T?` oznacza wynik tego samego typu lub `null`.

Przy pierwszym wywołaniu Kotlin rozpoznaje `T` jako `String`, przy drugim jako `Int`. Przy pustej liście podaliśmy typ jawnie, bo nie ma elementów, z których można go wywnioskować.

Istnieje gotowa funkcja `firstOrNull()`, która w tym przypadku wykona to samo zadanie. Własną funkcję stworzyliśmy po to, by zrozumieć generyki.

### Generyczna klasa

```kotlin-run
class Pudelko<T>(val zawartosc: T)

fun main() {
    val tekst: Pudelko<String> = Pudelko("Książka")
    val liczba = Pudelko(25)

    println(tekst.zawartosc.uppercase())
    println(liczba.zawartosc + 5)
}
```

Wynik:

```text
KSIĄŻKA
30
```

Klasa `Pudelko` przechowuje jedną wartość. Dla pudełka tekstowego Kotlin wie, że zawartość jest tekstem. Dla pudełka z liczbą wie, że zawartość jest liczbą całkowitą. Nie musimy pisać dwóch klas.

Generyki nie pozwalają automatycznie wykonywać dowolnych operacji na `T`. Na przykład wewnątrz ogólnej klasy `Pudelko<T>` nie można po prostu dodać pięciu do `zawartosc`, bo `T` może być tekstem. Ograniczenia typów i bardziej zaawansowane generyki zostawiamy na później.

## 9. Funkcje rozszerzające — wygodne operacje na istniejących typach

Wyobraź sobie, że często potrzebujesz sprawdzić, czy tekst ma co najmniej trzy znaki po usunięciu spacji z początku i końca. Możesz napisać zwykłą funkcję przyjmującą napis. Kotlin pozwala również zapisać ją w postaci **funkcji rozszerzającej**.

```kotlin-run
fun String.czyPoprawnaNazwa(): Boolean {
    return this.trim().length >= 3
}

fun main() {
    println(" Ola ".czyPoprawnaNazwa())
    println(" A ".czyPoprawnaNazwa())
}
```

Wynik:

```text
true
false
```

`String.` przed nazwą funkcji oznacza typ odbiorcy. `this` wewnątrz funkcji oznacza tekst, na którym ją wywołaliśmy. Z zewnątrz używamy jej podobnie do metody.

**Nie zmieniamy klasy `String` i nie dodajemy do niej prawdziwej metody.** Tworzymy osobną funkcję, która korzysta z jej dostępnych właściwości i metod. Funkcja rozszerzająca nie uzyskuje dostępu do prywatnego stanu klasy tylko dlatego, że rozszerza jej typ.

### Rozszerzenie własnej klasy

```kotlin-run
data class Produkt(val nazwa: String, val cena: Int)

fun Produkt.opis(): String {
    return "${this.nazwa}: ${this.cena} zł"
}

fun main() {
    val produkt = Produkt("Zeszyt", 8)
    println(produkt.opis())
}
```

Wynik:

```text
Zeszyt: 8 zł
```

Taką funkcję można umieścić poza klasą. Przydaje się szczególnie do dodatkowych obliczeń lub formatowania tekstu. Gdy klasa sama powinna pilnować poprawności swojego stanu, ważne operacje nadal warto umieszczać w jej wnętrzu, tak jak w lekcji 10.

Jeśli klasa ma własną dostępną metodę o tej samej nazwie i pasującej sygnaturze, metoda klasy ma pierwszeństwo. Rozszerzenie nie służy do nadpisywania metod przez `override`.

## 10. Funkcje zakresu — pracujemy wygodnie z jednym obiektem

Kotlin oferuje pięć często spotykanych funkcji: `let`, `run`, `apply`, `also` i `with`. Nazywamy je **funkcjami zakresu** (*scope functions*). Pozwalają wykonać grupę instrukcji związanych z jednym obiektem.

Nie mają magicznych właściwości. Nie tworzą kopii obiektu, nie naprawiają błędnych danych i nie zastępują enkapsulacji. Najważniejsze pytania to: jak odnosimy się do obiektu wewnątrz lambdy i co otrzymujemy na końcu?

### 10.1. Let — użyj obiektu jako argumentu i zwróć wynik

```kotlin-run
fun main() {
    val imie: String? = "Ola"
    val powitanie = imie?.let { "Witaj, $it!" } ?: "Witaj, Gość!"

    println(powitanie)
}
```

Wynik:

```text
Witaj, Ola!
```

`let` przekazuje obiekt do lambdy jako parametr, domyślnie nazwany `it`. Zwraca wynik lambdy. W przykładzie tym wynikiem jest tekst. Bezpieczne wywołanie `?.let` uruchamia blok tylko wtedy, gdy imię nie jest nullem. Gdy zmienisz imię na `null`, otrzymasz „Witaj, Gość!”.

Samo `let` bez `?.` nie jest zabezpieczeniem przed nullem. To operator bezpiecznego wywołania decyduje, czy blok zostanie pominięty.

### 10.2. Run — pracuj z obiektem przez this i zwróć wynik

```kotlin-run
data class Prostokat(val szerokosc: Int, val wysokosc: Int)

fun main() {
    val prostokat = Prostokat(4, 3)

    val pole = prostokat.run {
        szerokosc * wysokosc
    }

    println(pole)
}
```

Wynik:

```text
12
```

Wewnątrz `run` obiekt jest odbiorcą lambdy. Możemy napisać `this.szerokosc`, ale zazwyczaj wystarczy `szerokosc`. Wynikiem jest ostatnie wyrażenie, tutaj liczba dwanaście. Istnieje też osobna forma `run { ... }` bez odbiorcy, której dziś nie potrzebujemy.

### 10.3. Apply — skonfiguruj obiekt i zwróć ten sam obiekt

```kotlin-run
class Ustawienia {
    var jezyk = "polski"
    var powiadomienia = true
}

fun main() {
    val ustawienia = Ustawienia().apply {
        jezyk = "angielski"
        powiadomienia = false
    }

    println(ustawienia.jezyk)
    println(ustawienia.powiadomienia)
}
```

Wynik:

```text
angielski
false
```

`apply` udostępnia obiekt przez `this` i zwraca ten sam obiekt, a nie ostatnie wyrażenie bloku. Jest wygodne do ustawienia kilku właściwości zaraz po utworzeniu obiektu. Nie omija jednak `private set`: dostępne są tylko operacje, do których kod ma uprawnienia.

### 10.4. Also — wykonaj dodatkową czynność i zwróć obiekt

```kotlin-run
fun main() {
    val liczby = mutableListOf(2, 4).also {
        println("Przed dodaniem: $it")
        it.add(6)
    }

    println(liczby)
}
```

Wynik:

```text
Przed dodaniem: [2, 4]
[2, 4, 6]
```

`also` przekazuje obiekt jako `it`, lecz zwraca ten sam obiekt. Wynik `add()`, czyli `Boolean`, nie staje się wynikiem `also`. Funkcja jest przydatna np. do wyświetlenia komunikatu diagnostycznego podczas tworzenia lub przetwarzania danych. Tutaj celowo pokazaliśmy też, że czynność wewnątrz bloku może zmienić obiekt.

### 10.5. With — wykonaj kilka instrukcji dla wskazanego obiektu

```kotlin-run
data class Ksiazka(val tytul: String, val autor: String)

fun main() {
    val ksiazka = Ksiazka("Hobbit", "J.R.R. Tolkien")

    val opis = with(ksiazka) {
        "$tytul — $autor"
    }

    println(opis)
}
```

Wynik:

```text
Hobbit — J.R.R. Tolkien
```

`with()` przyjmuje obiekt jako argument, udostępnia go w bloku przez `this` i zwraca wynik bloku. W przeciwieństwie do pozostałych przedstawionych funkcji nie wywołujemy jej po kropce na obiekcie.

### Którą funkcję wybrać?

| Funkcja | Obiekt wewnątrz bloku | Co zwraca? | Typowe zastosowanie |
|---|---|---|---|
| `let` | `it` (lub własna nazwa parametru) | Wynik lambdy | Przetworzenie wartości, często z `?.let` |
| `run` (z odbiorcą) | `this` | Wynik lambdy | Obliczenie na podstawie właściwości obiektu |
| `apply` | `this` | Ten sam obiekt | Konfiguracja obiektu |
| `also` | `it` (lub własna nazwa parametru) | Ten sam obiekt | Dodatkowa czynność, np. logowanie |
| `with` | `this` | Wynik lambdy | Kilka operacji na wskazanym obiekcie |

Nie musisz używać wszystkich pięciu funkcji. W prostym programie zwykłe przypisania i wywołania bywają bardziej przejrzyste. Unikaj zagnieżdżania wielu bloków `it` i `this`, jeśli nie widać od razu, którego obiektu dotyczą.

## 11. Mini-projekt — raport katalogu produktów

Połączymy najważniejsze zagadnienia lekcji z wcześniejszą wiedzą o klasach danych, enumach, kolekcjach i `null`.

Tworzymy niewielki katalog produktów sklepu. Każdy produkt ma nazwę, cenę jednej sztuki w pełnych złotych, liczbę sztuk oraz kategorię. Dane są przykładowe i poprawne; nie pobieramy ich ze sklepu ani z klawiatury. Nie budujemy jeszcze systemu płatności ani zapisu do pliku.

| Produkt | Cena jednostkowa | Liczba sztuk | Kategoria |
|---|---:|---:|---|
| Zeszyt | 8 zł | 3 | PAPIERNICZE |
| Długopis | 4 zł | 5 | PAPIERNICZE |
| Herbata | 12 zł | 0 | SPOZYWCZE |
| Sok | 6 zł | 2 | SPOZYWCZE |

Chcemy wypisać tylko dostępne produkty papiernicze, obliczyć wartość całego dostępnego zapasu i wyszukać konkretny produkt po nazwie. Wyszukiwanie ma rozróżniać produkt niedostępny od nieistniejącego.

```kotlin-run
enum class Kategoria {
    PAPIERNICZE, SPOZYWCZE
}

data class Produkt(
    val nazwa: String,
    val cena: Int,
    val sztuki: Int,
    val kategoria: Kategoria
)

fun Produkt.opis(): String = "$nazwa — $cena zł/szt., dostępne: $sztuki"

fun pokazRaport(produkty: List<Produkt>) {
    val dostepnePapiernicze = produkty
        .filter { it.sztuki > 0 && it.kategoria == Kategoria.PAPIERNICZE }
        .map { it.opis() }

    println("Dostępne artykuły papiernicze:")
    dostepnePapiernicze.forEach { println(it) }

    val dostepne = produkty.filter { it.sztuki > 0 }
    val wartosc = dostepne.map { it.cena.toLong() * it.sztuki }.sum()

    println("Liczba dostępnych produktów: ${dostepne.size}")
    println("Wartość zapasu: $wartosc zł")
}

fun pokazProdukt(produkty: List<Produkt>, nazwa: String) {
    val znaleziony = produkty.find { it.nazwa == nazwa }
    val opis = znaleziony?.let { produkt ->
        if (produkt.sztuki > 0) {
            produkt.opis()
        } else {
            "${produkt.nazwa} — niedostępny"
        }
    } ?: "$nazwa — nie znaleziono"

    println(opis)
}

fun main() {
    val produkty = listOf(
        Produkt("Zeszyt", 8, 3, Kategoria.PAPIERNICZE),
        Produkt("Długopis", 4, 5, Kategoria.PAPIERNICZE),
        Produkt("Herbata", 12, 0, Kategoria.SPOZYWCZE),
        Produkt("Sok", 6, 2, Kategoria.SPOZYWCZE)
    )

    pokazRaport(produkty)
    pokazProdukt(produkty, "Sok")
    pokazProdukt(produkty, "Herbata")
    pokazProdukt(produkty, "Kawa")
}
```

Wynik:

```text
Dostępne artykuły papiernicze:
Zeszyt — 8 zł/szt., dostępne: 3
Długopis — 4 zł/szt., dostępne: 5
Liczba dostępnych produktów: 3
Wartość zapasu: 56 zł
Sok — 6 zł/szt., dostępne: 2
Herbata — niedostępny
Kawa — nie znaleziono
```

### Jak działa program?

1. `enum class` ogranicza kategorię do dwóch ustalonych wartości. `data class` przechowuje informacje o każdym produkcie.
2. Rozszerzenie `opis()` pozwala formatować produkt bez powtarzania szablonu tekstu.
3. Pierwszy `filter()` zachowuje tylko dostępne artykuły papiernicze. `map()` zamienia je na teksty, a `forEach()` je wypisuje.
4. Drugi filtr pozostawia wszystkie dostępne produkty, także sok. Są trzy różne produkty, nie trzy sztuki.
5. Kolejne `map()` oblicza wartość zapasu każdego dostępnego produktu: 8 razy 3 daje 24, 4 razy 5 daje 20, a 6 razy 2 daje 12. `sum()` daje 56 zł. Przed mnożeniem zamieniamy cenę na `Long`, aby zwiększyć zakres obliczeń.
6. `find()` szuka dokładnego dopasowania nazwy, także pod względem wielkości liter. `?.let` uruchamia się tylko po znalezieniu obiektu. Sok ma dwie sztuki. Herbata istnieje, lecz ma zero sztuk. Kawy nie ma w katalogu, dlatego dopiero dla niej wybieramy tekst za operatorem Elvisa.

Nie ma potrzeby wciskać do projektu własnej generycznej klasy ani wszystkich funkcji zakresu. Wykorzystujemy narzędzia odpowiednie do zadania.

**Mały eksperyment:** zmień liczbę sztuk soku z 2 na 4. Uruchom program ponownie. Wartość zapasu powinna wynosić 68 zł, liczba dostępnych produktów nadal 3, a artykuły papiernicze pozostać bez zmian.

## 12. Typowe błędy początkujących

| Problem | Co sprawdzić? |
|---|---|
| `filter` nie chce przyjąć lambdy | Czy jej ostatnie wyrażenie ma typ `Boolean`? |
| Wynik `map` zawiera `Unit` | Czy lambda tylko wyświetla coś przez `println`, zamiast zwracać potrzebną wartość? |
| Wywołanie `find` zwróciło `null` | Czy element istnieje i warunek dokładnie do niego pasuje? |
| Oryginalna lista nadal zawiera wszystkie elementy | `filter` tworzy listę wynikową. Trzeba skorzystać ze zwróconego wyniku. |
| `it` jest nierozpoznane | Czy znajdujesz się w lambdzie z jednym parametrem o znanym typie? |
| Nie można wykonać obliczenia na `T` | Parametr typu nie gwarantuje, że wartość jest liczbą. |
| Rozszerzenie nie widzi prywatnej właściwości | Rozszerzenie nie otrzymuje dodatkowych uprawnień do klasy. |
| `apply` zwraca obiekt zamiast obliczonej liczby | Do zwracania wyniku obliczenia wybierz np. `run`. |

Zamiast zgadywać, rozbij operację na etapy. Wyświetl listę po filtrowaniu, a później po przekształceniu. Sprawdź typ wyniku w IntelliJ IDEA. Korzystaj z debugowania poznanego w lekcji 8.

## 13. Zadania do samodzielnego wykonania

Spróbuj rozwiązać zadania bez zaglądania do końcowej sekcji. Każde rozwiązanie jest osobnym programem.

### Zadanie 1 — Lambda (łatwe)

Utwórz lambdę przyjmującą `Int` i zwracającą kwadrat tej liczby. Wywołaj ją dla 3 i 5.

### Zadanie 2 — Wybieramy liczby (łatwe)

Z listy 2, 5, 8, 11, 14 wybierz za pomocą `filter()` tylko liczby parzyste. Użyj operatora reszty z dzielenia poznanego w lekcji 3.

### Zadanie 3 — Przewidź wynik (średnie)

Nie uruchamiaj programu przed zapisaniem odpowiedzi.

```kotlin
fun main() {
    val liczby = listOf(2, 5, 8)
    val wynik = liczby.filter { it > 3 }.map { it + 1 }
    println(wynik)
    println(liczby)
}
```

### Zadanie 4 — Wyszukiwanie (średnie)

Utwórz `data class Osoba(val imie: String, val wiek: Int)`. Zapisz Olę (17 lat) i Maję (21 lat) na liście. Za pomocą `find()` wyszukaj pierwszą osobę pełnoletnią. Wyświetl jej imię albo komunikat „Brak osoby”. Sprawdź wariant, w którym Maja ma 16 lat.

### Zadanie 5 — Generyczne pudełko (średnie)

Utwórz klasę `ParaDanych<T>` przechowującą dwie wartości tego samego typu `T`. Utwórz egzemplarz dla tekstów „lewo” i „prawo” oraz egzemplarz dla liczb 10 i 20. Wyświetl zawartość obu.

### Zadanie 6 — Rozszerzenie (średnie)

Napisz funkcję rozszerzającą `Int.czyParzysta()`, zwracającą `Boolean`. Sprawdź 7 i 12. Następnie użyj rozszerzenia wewnątrz `filter()` dla listy 1, 2, 3, 4.

### Zadanie 7 — Napraw program (średnie)

Program ma otrzymać listę podwojonych liczb oraz pole prostokąta. Zastanów się, dlaczego wyniki nie będą zgodne z zamierzeniem.

```kotlin
data class Prostokat(val szerokosc: Int, val wysokosc: Int)

fun main() {
    val liczby = listOf(2, 4, 6)
    val podwojone = liczby.map { println(it * 2) }
    val pole = Prostokat(4, 3).apply { szerokosc * wysokosc }

    println(podwojone)
    println(pole)
}
```

Popraw oba fragmenty. Oczekiwane wyniki to `[4, 8, 12]` oraz `12`.

### Zadanie 8 — Projekt zaliczeniowy: raport wyników kursu (trudniejsze)

Utwórz `data class Uczestnik(val imie: String, val punkty: Int)` i listę z Olą (8), Bartkiem (4), Mają (10) i Leną (6).

1. Utwórz rozszerzenie `Uczestnik.opis()` zwracające tekst w formacie `Ola: 8 pkt`.
2. W osobnej funkcji wybierz uczestników z co najmniej 6 punktami. Przekształć ich w opisy i wypisz je w kolejności z listy.
3. Wyświetl liczbę osób, które zaliczyły, oraz sumę ich punktów.
4. Za pomocą `find()` i `?.let` wyszukaj Bartka oraz Kasię. Dla znalezionego obiektu wyświetl opis, a dla brakującego komunikat „Kasia — nie znaleziono”.
5. Sprawdź działanie po zmianie punktów Bartka na 6.

Początkowo zaliczają trzy osoby, a suma ich punktów wynosi 24. Po zmianie punktów Bartka zaliczają cztery osoby, suma wynosi 30.

## 14. Mini-test — sprawdź, czy rozumiesz materiał

1. Co oznacza typ funkcji `(Int) -> String`?
2. Co oznacza `it` w lambdzie przyjmującej jeden parametr?
3. Jaki typ wyniku musi dać warunek przekazany do `filter()`?
4. Czy `filter()` zmienia oryginalną listę?
5. Czym `map()` różni się od `filter()`?
6. Co zwróci `find()`, jeśli nie znajdzie elementu?
7. Co oznacza `<T>` w definicji funkcji generycznej?
8. Czy funkcja rozszerzająca modyfikuje definicję rozszerzanej klasy?
9. Co zwracają `apply` i `also`?
10. Dlaczego `?.let` nie wykonuje bloku, jeśli wartość jest nullem?

## 15. Podsumowanie

Lambdy pozwalają przekazywać operacje do innych funkcji. Dzięki `filter`, `map` i `find` możemy jasno opisać, co chcemy uzyskać z kolekcji. Generyki pozwalają wykorzystywać wspólny kod dla różnych typów. Funkcje rozszerzające umożliwiają wygodny zapis dodatkowych operacji, a funkcje zakresu porządkują pracę z obiektem.

Nie chodzi o zastępowanie każdego `for` lambdą. Wybieraj rozwiązanie, które będzie czytelne także wtedy, gdy wrócisz do kodu po tygodniu.

Przed przejściem dalej spróbuj samodzielnie połączyć filtr z przekształceniem obiektów, obsłużyć brak wyniku wyszukiwania i wyjaśnić różnicę między `apply` a `run`.

---

## 16. Odpowiedzi i przykładowe rozwiązania

### Zadanie 1 — kwadrat

```kotlin-run
fun main() {
    val kwadrat: (Int) -> Int = { it * it }
    println(kwadrat(3))
    println(kwadrat(5))
}
```

Wynik:

```text
9
25
```

### Zadanie 2 — liczby parzyste

```kotlin-run
fun main() {
    val liczby = listOf(2, 5, 8, 11, 14)
    println(liczby.filter { it % 2 == 0 })
}
```

Wynik:

```text
[2, 8, 14]
```

### Zadanie 3 — przewidywanie wyniku

```text
[6, 9]
[2, 5, 8]
```

Filtr pozostawia 5 i 8. Przekształcenie dodaje jeden do obu liczb. Oryginalna lista nie zmienia się.

### Zadanie 4 — wyszukiwanie osoby

```kotlin-run
data class Osoba(val imie: String, val wiek: Int)

fun main() {
    val osoby = listOf(Osoba("Ola", 17), Osoba("Maja", 21))
    val osoba = osoby.find { it.wiek >= 18 }

    println(osoba?.imie ?: "Brak osoby")
}
```

Wynik:

```text
Maja
```

Gdy Maja ma 16 lat, wynik to „Brak osoby”.

### Zadanie 5 — para danych

```kotlin-run
class ParaDanych<T>(val pierwsza: T, val druga: T)

fun main() {
    val teksty = ParaDanych("lewo", "prawo")
    val liczby = ParaDanych(10, 20)

    println("${teksty.pierwsza}, ${teksty.druga}")
    println("${liczby.pierwsza}, ${liczby.druga}")
}
```

Wynik:

```text
lewo, prawo
10, 20
```

### Zadanie 6 — rozszerzenie Int

```kotlin-run
fun Int.czyParzysta(): Boolean = this % 2 == 0

fun main() {
    println(7.czyParzysta())
    println(12.czyParzysta())
    println(listOf(1, 2, 3, 4).filter { it.czyParzysta() })
}
```

Wynik:

```text
false
true
[2, 4]
```

### Zadanie 7 — poprawione operacje

```kotlin-run
data class Prostokat(val szerokosc: Int, val wysokosc: Int)

fun main() {
    val liczby = listOf(2, 4, 6)
    val podwojone = liczby.map { it * 2 }
    val pole = Prostokat(4, 3).run { szerokosc * wysokosc }

    println(podwojone)
    println(pole)
}
```

Wynik:

```text
[4, 8, 12]
12
```

`println` zwraca `Unit`, dlatego poprzednia lambda tworzyła listę wartości `Unit`. `apply` zwracał prostokąt, a nie jego pole.

### Zadanie 8 — raport wyników

```kotlin-run
data class Uczestnik(val imie: String, val punkty: Int)

fun Uczestnik.opis(): String = "$imie: $punkty pkt"

fun pokazZaliczenia(uczestnicy: List<Uczestnik>) {
    val zaliczyli = uczestnicy.filter { it.punkty >= 6 }
    zaliczyli.map { it.opis() }.forEach { println(it) }

    println("Zaliczyło: ${zaliczyli.size}")
    println("Suma punktów: ${zaliczyli.map { it.punkty }.sum()}")
}

fun wyszukaj(uczestnicy: List<Uczestnik>, imie: String) {
    val opis = uczestnicy.find { it.imie == imie }
        ?.let { it.opis() } ?: "$imie — nie znaleziono"
    println(opis)
}

fun main() {
    val uczestnicy = listOf(
        Uczestnik("Ola", 8),
        Uczestnik("Bartek", 4),
        Uczestnik("Maja", 10),
        Uczestnik("Lena", 6)
    )

    pokazZaliczenia(uczestnicy)
    wyszukaj(uczestnicy, "Bartek")
    wyszukaj(uczestnicy, "Kasia")
}
```

Wynik:

```text
Ola: 8 pkt
Maja: 10 pkt
Lena: 6 pkt
Zaliczyło: 3
Suma punktów: 24
Bartek: 4 pkt
Kasia — nie znaleziono
```

Po zmianie punktów Bartka na 6 pojawi się on także wśród osób, które zaliczyły; liczba wzrośnie do 4, suma do 30. Wyszukiwanie działa niezależnie od zaliczenia, ponieważ przegląda pełną listę.

### Mini-test — odpowiedzi

1. Funkcja przyjmuje liczbę całkowitą i zwraca tekst.
2. Domyślna nazwa pojedynczego parametru lambdy, jeśli jego typ jest znany i nie zapisaliśmy własnej nazwy.
3. `Boolean`.
4. Nie; w przykładach tworzy listę wybranych elementów, zachowując listę wejściową.
5. `map` przekształca każdy element; `filter` pozostawia elementy spełniające warunek.
6. `null`.
7. Deklaruje parametr typu wykorzystywany przez funkcję.
8. Nie. Udostępnia osobną funkcję wywoływaną w podobny sposób jak metoda.
9. Ten sam obiekt, z którym pracują, nie wynik ostatniego wyrażenia lambdy.
10. Ponieważ operator `?.` pomija wywołanie funkcji, jeśli jej odbiorca jest nullem.

---

## Dodatkowe źródła (dla chętnych)

- [Kotlin — funkcje wyższego rzędu i lambdy](https://kotlinlang.org/docs/lambdas.html)
- [Kotlin — filtrowanie kolekcji](https://kotlinlang.org/docs/collection-filtering.html)
- [Kotlin — przekształcanie kolekcji](https://kotlinlang.org/docs/collection-transformations.html)
- [Kotlin — odczytywanie pojedynczych elementów](https://kotlinlang.org/docs/collection-elements.html)
- [Kotlin — generyki](https://kotlinlang.org/docs/generics.html)
- [Kotlin — rozszerzenia](https://kotlinlang.org/docs/extensions.html)
- [Kotlin — funkcje zakresu](https://kotlinlang.org/docs/scope-functions.html)

**Koniec lekcji 4 (12). Następna: Poziom II — Lekcja 5 (13) — Projekt obiektowy: konsolowy system graczy z zapisem i odczytem danych.**
