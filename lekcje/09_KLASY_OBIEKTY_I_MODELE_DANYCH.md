# Poziom II — Lekcja 1 (9) — Klasy, obiekty i modele danych w Kotlinie

**Poziom:** II — Programowanie obiektowe  
**Lekcja:** 1 z 5 w Poziomie II (9 z 36 w całym kursie)  
**Temat:** klasy, instancje, właściwości, metody, konstruktory, `init`, `this` i `data class`  
**Czas:** około 90–120 minut (z ćwiczeniami i mini-projektem)  
**Potrzebujesz:** IntelliJ IDEA i działający projekt Kotlin/JVM lub edytor kursu  
**Wymagana wiedza:** Poziom I (lekcje 1–8) — zmienne, typy, warunki, pętle, funkcje, kolekcje i podstawy obsługi `null`

---

> Pełne programy i gotowe rozwiązania mają znacznik `kotlin-run`. Uruchamiaj je pojedynczo w edytorze kursu lub w IntelliJ IDEA. Fragmenty do omówienia, przewidywania wyniku i poprawienia błędów mają znacznik `kotlin`. Rozwiązania ćwiczeń są na końcu.
>
> Rozpoczynamy programowanie obiektowe od podstaw, nadal bez API Minecrafta. Do enkapsulacji, interfejsów oraz deklaracji `object` przejdziemy w lekcji 2 (10) tego poziomu.

## 1. Dlaczego potrzebujemy klas?

Witaj na drugim poziomie kursu! Wiesz już, jak przechowywać dane i pisać funkcje. Teraz nauczysz się łączyć powiązane dane i czynności w jedną całość.

Wyobraź sobie, że tworzysz program do przechowywania informacji o książkach. Każda książka ma tytuł, autora i informację o tym, czy została przeczytana.

Dotychczas moglibyśmy zapisać dane pierwszej książki w trzech osobnych wartościach:

```kotlin-run
fun main() {
    val tytul = "Tajemniczy ogród"
    val autor = "Frances Hodgson Burnett"
    val przeczytana = false

    println("$tytul — $autor")
    println("Przeczytana: $przeczytana")
}
```

Wynik:

```text
Tajemniczy ogród — Frances Hodgson Burnett
Przeczytana: false
```

A jeśli zechcesz zapisać dziesięć książek? Można utworzyć trzydzieści zmiennych, ale łatwo wtedy pomylić autora jednej książki z tytułem drugiej. Można też wykorzystać kilka list, jednak trzeba pilnować, aby wszystkie pozycje w nich zawsze do siebie pasowały.

Znacznie wygodniej będzie stworzyć własny typ danych opisujący książkę. Każda książka będzie miała swój tytuł, autora i stan przeczytania. Wszystkie te informacje będą należeć do jednego obiektu.

**Programowanie obiektowe** (w skrócie OOP) to sposób organizowania kodu wokół obiektów, które mogą przechowywać dane i udostępniać czynności wykonywane na tych danych. Nie oznacza to, że musimy teraz przestać używać zwykłych funkcji. Będziemy korzystać z obu sposobów.

Po tej lekcji będziesz potrafić:

- wyjaśnić różnicę między klasą a obiektem;
- utworzyć własny typ i kilka jego instancji;
- odczytywać oraz zmieniać właściwości;
- tworzyć metody wykonujące czynności lub zwracające wyniki;
- przekazywać dane podczas tworzenia obiektu za pomocą konstruktora;
- rozumieć podstawowe zastosowanie `init` i `this`;
- wykorzystać `data class` do modelowania danych i tworzenia kopii;
- przechowywać własne obiekty w kolekcji.

## 2. Klasa to opis, obiekt to konkretny egzemplarz

Wyobraź sobie instrukcję opisującą lampkę: każda lampka ma informację o tym, czy świeci. Z takiego opisu można stworzyć wiele niezależnych lampek.

**Klasa** określa, jakie dane i czynności mają obiekty danego typu. **Obiekt**, nazywany również instancją klasy, to konkretny egzemplarz utworzony na podstawie tego opisu.

```kotlin-run
class Lampka {
    var wlaczona = false
}

fun main() {
    val lampka = Lampka()
    println(lampka.wlaczona)
}
```

Wynik:

```text
false
```

Przeczytajmy kod krok po kroku:

1. `class` informuje Kotlin, że definiujemy klasę.
2. `Lampka` jest nazwą naszego nowego typu. Nazwy klas zwyczajowo rozpoczynamy wielką literą.
3. W nawiasach klamrowych opisujemy zawartość klasy. `wlaczona` to informacja o stanie lampki.
4. Zapis `Lampka()` tworzy nową instancję klasy. Nie potrzebujemy dodatkowego słowa przed nazwą klasy.
5. `val lampka` przechowuje odniesienie do tego konkretnego obiektu.
6. Kropka w `lampka.wlaczona` pozwala odczytać właściwość tej instancji.

Samo napisanie klasy nie tworzy jeszcze lampki. Dopiero wywołanie konstruktora, tutaj `Lampka()`, powoduje powstanie obiektu.

> Słowo „obiekt” oznacza tutaj instancję klasy. Nie myl go ze słowem kluczowym `object`, które w Kotlinie służy między innymi do deklarowania pojedynczych instancji. Poznamy je w następnej lekcji.

## 3. Właściwości — dane należące do obiektu

Właściwość (ang. *property*) to informacja udostępniana przez obiekt. W naszej lampce jest to stan `wlaczona`.

```kotlin-run
class Lampka {
    var wlaczona = false
}

fun main() {
    val biurkowa = Lampka()
    val nocna = Lampka()

    biurkowa.wlaczona = true

    println("Biurkowa: ${biurkowa.wlaczona}")
    println("Nocna: ${nocna.wlaczona}")
}
```

Wynik:

```text
Biurkowa: true
Nocna: false
```

Utworzyliśmy dwa różne obiekty tej samej klasy. Każdy ma swój stan. Włączenie lampki biurkowej nie włącza lampki nocnej.

Zauważ, że obie nazwy zadeklarowaliśmy przez `val`, ale stan lampki biurkowej się zmienił. `val` nie pozwala zastąpić odniesienia do obiektu innym odniesieniem. Właściwość `wlaczona` jest jednak zadeklarowana przez `var`, więc można zmienić jej wartość.

Przypomnij sobie modyfikowalną listę z lekcji 7. Obowiązuje tu podobna zasada: zmieniamy zawartość tego samego obiektu, a nie przypisanie do nazwy.

### Dwie nazwy mogą wskazywać ten sam obiekt

```kotlin-run
class Lampka {
    var wlaczona = false
}

fun main() {
    val pierwsza = Lampka()
    val druga = pierwsza

    druga.wlaczona = true

    println(pierwsza.wlaczona)
    println(druga.wlaczona)
}
```

Wynik:

```text
true
true
```

Tym razem tylko raz wywołaliśmy `Lampka()`. Przypisanie `druga = pierwsza` nie utworzyło kopii lampki. Obie nazwy odnoszą się do tego samego obiektu. Zmiana widoczna jest więc przez obie nazwy.

To ważne rozróżnienie: dwukrotne utworzenie obiektu to nie to samo co przypisanie istniejącego obiektu do drugiej zmiennej.

## 4. Konstruktor — jak podać dane przy tworzeniu obiektu?

Nasze lampki zawsze zaczynały z takim samym stanem. Często chcemy od razu podać różne dane dla poszczególnych obiektów.

**Konstruktor** pozwala przygotować nową instancję klasy, przekazując jej dane potrzebne na początku.

```kotlin-run
class Osoba(val imie: String, var wiek: Int)

fun main() {
    val ola = Osoba("Ola", 20)
    val bartek = Osoba("Bartek", 25)

    println("${ola.imie} ma ${ola.wiek} lat.")
    println("${bartek.imie} ma ${bartek.wiek} lat.")

    ola.wiek = 21
    println("Po urodzinach: ${ola.wiek}")
}
```

Wynik:

```text
Ola ma 20 lat.
Bartek ma 25 lat.
Po urodzinach: 21
```

W nawiasach za nazwą klasy zapisaliśmy jej **konstruktor główny**. Przypomina listę parametrów funkcji. Gdy dodajemy `val` lub `var` przed parametrem, Kotlin tworzy z niego również właściwość obiektu.

- `val imie: String` — imię można odczytać, ale nie można go ponownie przypisać.
- `var wiek: Int` — wiek można odczytać i zmienić.
- `Osoba("Ola", 20)` — tworzy osobę o podanych danych.

W tym przykładzie celowo uznajemy imię za niezmieniane w programie, nie oznacza to oczywiście, że w rzeczywistym życiu nikt nie może zmienić imienia.

Jeżeli klasa nie zawiera dodatkowych instrukcji ani metod, jak w tym przykładzie, możemy pominąć nawiasy klamrowe po konstruktorze.

### Parametr konstruktora nie zawsze jest właściwością

```kotlin-run
class Prostokat(szerokosc: Int, wysokosc: Int) {
    val pole = szerokosc * wysokosc
}

fun main() {
    val prostokat = Prostokat(4, 3)
    println(prostokat.pole)
}
```

Wynik:

```text
12
```

Tutaj szerokość i wysokość są potrzebne tylko podczas przygotowania obiektu. Nie zapisaliśmy przed nimi `val` ani `var`, więc nie tworzą dostępnych właściwości obiektu. Nie możemy odczytać `prostokat.szerokosc`. Możemy natomiast odczytać `prostokat.pole`, ponieważ tę właściwość zdefiniowaliśmy w klasie.

`pole` zostało obliczone podczas tworzenia obiektu. Właściwości obliczane na bieżąco poznamy później przy getterach.

### Domyślne wartości i argumenty nazwane

Pamiętasz argumenty domyślne i nazwane z lekcji 6? Działają również w konstruktorach.

```kotlin-run
class Produkt(val nazwa: String, var ilosc: Int = 1)

fun main() {
    val zeszyt = Produkt("zeszyt")
    val olowek = Produkt(ilosc = 3, nazwa = "ołówek")

    println("${zeszyt.nazwa}: ${zeszyt.ilosc}")
    println("${olowek.nazwa}: ${olowek.ilosc}")
}
```

Wynik:

```text
zeszyt: 1
ołówek: 3
```

Jeśli nie podamy ilości, konstruktor wykorzysta wartość jeden. Dzięki nazwanym argumentom możemy też podać dane w innej kolejności.

## 5. Metody — co obiekt potrafi zrobić?

Do tej pory klasa zawierała dane. Możemy w niej także umieszczać funkcje. Funkcję należącą do klasy nazywamy potocznie **metodą**. W dokumentacji Kotlina spotkasz także określenie *member function*, czyli funkcja składowa.

```kotlin-run
class Lampka {
    var wlaczona = false

    fun wlacz() {
        wlaczona = true
    }

    fun wylacz() {
        wlaczona = false
    }
}

fun main() {
    val lampka = Lampka()

    lampka.wlacz()
    println(lampka.wlaczona)

    lampka.wylacz()
    println(lampka.wlaczona)
}
```

Wynik:

```text
true
false
```

Zapis `lampka.wlacz()` wywołuje metodę konkretnej lampki. Wewnątrz metody nie musimy podawać nazwy zmiennej `lampka`, ponieważ Kotlin wie, na którym obiekcie działa metoda.

Obie metody wykonują czynność: zmieniają stan obiektu. Mają typ wyniku `Unit`, który poznaliśmy w lekcji 6. Nie zwracają liczby ani tekstu do miejsca wywołania. `Unit` jest specjalnym typem z jedną wartością, również o nazwie `Unit`; nie jest to `null`.

### Metoda może przyjmować dane i zwracać wynik

```kotlin-run
class Licznik(var wartosc: Int = 0) {
    fun dodaj(ile: Int) {
        wartosc += ile
    }

    fun czyParzysty(): Boolean {
        return wartosc % 2 == 0
    }
}

fun main() {
    val licznik = Licznik()
    licznik.dodaj(3)
    println(licznik.wartosc)
    println(licznik.czyParzysty())

    licznik.dodaj(1)
    println(licznik.wartosc)
    println(licznik.czyParzysty())
}
```

Wynik:

```text
3
false
4
true
```

Metoda `dodaj()` przyjmuje liczbę i zmienia stan licznika. Jej typ wyniku to `Unit`. Metoda `czyParzysty()` nie zmienia stanu, tylko zwraca odpowiedź typu `Boolean` na pytanie o parzystość aktualnej wartości.

Zasady parametrów, argumentów i `return` są takie same jak w zwykłych funkcjach. Nowością jest to, że metoda może korzystać z właściwości obiektu, na którym ją wywołujemy.

### Metoda zwracająca tekst a metoda wyświetlająca tekst

```kotlin-run
class Osoba(val imie: String) {
    fun przygotujPowitanie(): String {
        return "Cześć, $imie!"
    }

    fun przywitaj() {
        println(przygotujPowitanie())
    }
}

fun main() {
    val osoba = Osoba("Ola")

    val wiadomosc = osoba.przygotujPowitanie()
    println("Zapisany tekst: $wiadomosc")
    osoba.przywitaj()
}
```

Wynik:

```text
Zapisany tekst: Cześć, Ola!
Cześć, Ola!
```

Pierwsza metoda zwraca tekst, który można zapisać i wykorzystać później. Druga sama wyświetla powitanie i ma typ wyniku `Unit`. Może przy tym wywołać inną metodę tego samego obiektu.

## 6. `this` — ten właśnie obiekt

Czasami parametr metody ma tę samą nazwę co właściwość klasy. Musimy wtedy wyjaśnić Kotlinowi, o którą wartość chodzi.

```kotlin-run
class Produkt(var nazwa: String) {
    fun zmienNazwe(nazwa: String) {
        this.nazwa = nazwa
    }
}

fun main() {
    val produkt = Produkt("zeszyt")
    produkt.zmienNazwe("notatnik")
    println(produkt.nazwa)
}
```

Wynik:

```text
notatnik
```

Słowo `this` oznacza bieżący obiekt — ten, na którym wywołano metodę. Po lewej stronie przypisania `this.nazwa` to właściwość produktu. Po prawej `nazwa` to parametr metody, czyli nowy tekst przekazany podczas wywołania.

Nie trzeba dopisywać `this` do każdej właściwości. W poprzednich przykładach nazwy nie były niejednoznaczne, więc Kotlin wiedział, do czego się odnosimy.

## 7. `init` — czynności podczas tworzenia obiektu

Czasami oprócz zapisania przekazanych danych chcemy coś wykonać w chwili tworzenia obiektu. Służy do tego blok `init`.

```kotlin-run
class Osoba(val imie: String) {
    init {
        println("Utworzono osobę: $imie")
    }
}

fun main() {
    println("Początek")
    val ola = Osoba("Ola")
    val bartek = Osoba("Bartek")
    println("${ola.imie} i ${bartek.imie}")
    println("Koniec")
}
```

Wynik:

```text
Początek
Utworzono osobę: Ola
Utworzono osobę: Bartek
Ola i Bartek
Koniec
```

Blok `init` wykonuje się podczas tworzenia każdej nowej instancji. Nie trzeba go wywoływać osobno. W przykładzie komunikat pojawia się dwa razy, ponieważ tworzymy dwie osoby.

`init` przydaje się także do sprawdzania danych przekazanych do konstruktora. Na przykład produkt nie powinien powstać z ujemną ilością. Poznaliśmy wyjątki w lekcji 8, więc możemy zobaczyć prosty sposób takiego sprawdzenia.

```kotlin-run
class Produkt(val nazwa: String, val ilosc: Int) {
    init {
        require(ilosc >= 0) { "Ilość nie może być ujemna." }
    }
}

fun main() {
    val produkt = Produkt("zeszyt", 3)
    println("${produkt.nazwa}: ${produkt.ilosc}")

    try {
        Produkt("ołówek", -1)
    } catch (e: IllegalArgumentException) {
        println(e.message)
    }
}
```

Wynik:

```text
zeszyt: 3
Ilość nie może być ujemna.
```

Funkcja `require()` sprawdza warunek. Jeśli jest fałszywy, zgłasza `IllegalArgumentException` z podanym komunikatem. Zapis w klamrach przekazuje sposób przygotowania komunikatu; jego bardziej zaawansowaną składnię poznamy przy lambdach. Na razie możesz traktować tę formę jako gotowy wzorzec. Drugi produkt nie zostaje pomyślnie utworzony. W `main()` obsługujemy wyjątek tak, jak w poprzedniej lekcji.

Ponieważ ilość jest tutaj `val`, nie można jej później zmienić. Przy modyfikowalnych właściwościach samo sprawdzenie podczas tworzenia nie zabezpiecza wszystkich późniejszych zmian. Do ochrony stanu wrócimy w lekcji 2 (10).

## 8. Konstruktor dodatkowy — drugi sposób tworzenia obiektu

Zwykle konstruktor główny i wartości domyślne wystarczą. Kotlin pozwala jednak zdefiniować również konstruktor dodatkowy za pomocą słowa `constructor`.

```kotlin-run
class Prostokat(val szerokosc: Int, val wysokosc: Int) {
    constructor(bok: Int) : this(bok, bok)

    fun obliczPole(): Int {
        return szerokosc * wysokosc
    }
}

fun main() {
    val prostokat = Prostokat(4, 3)
    val kwadrat = Prostokat(5)

    println(prostokat.obliczPole())
    println(kwadrat.obliczPole())
}
```

Wynik:

```text
12
25
```

Konstruktor główny przyjmuje szerokość i wysokość. Konstruktor dodatkowy przyjmuje jeden bok i przekazuje go dwa razy do konstruktora głównego przez `this(bok, bok)`. W ten sposób tworzymy prostokąt o dwóch równych bokach.

Nie są to dwie różne klasy. To dwa sposoby utworzenia obiektu tej samej klasy. Jeśli klasa ma konstruktor główny, konstruktor dodatkowy musi się do niego odwołać bezpośrednio lub przez inny konstruktor dodatkowy.

Nie dodawaj konstruktorów tylko dlatego, że można. Wybierz najprostszy zapis, który dobrze opisuje potrzebne dane.

## 9. `data class` — wygodny model danych

Wróćmy do książek. Chcemy połączyć tytuł, autora i stan przeczytania. To przykład **modelu danych**, czyli własnego typu opisującego informacje, którymi posługuje się program.

Możemy użyć zwykłej klasy, ale Kotlin ma specjalny rodzaj klasy przeznaczony szczególnie do przechowywania danych: `data class`.

```kotlin-run
data class Ksiazka(
    val tytul: String,
    val autor: String,
    val przeczytana: Boolean = false
)

fun main() {
    val ksiazka = Ksiazka("Tajemniczy ogród", "Frances Hodgson Burnett")
    println(ksiazka)
}
```

Wynik:

```text
Ksiazka(tytul=Tajemniczy ogród, autor=Frances Hodgson Burnett, przeczytana=false)
```

Dzięki `data class` Kotlin automatycznie tworzy kilka przydatnych funkcji. Jedną z nich jest `toString()`, która przygotowuje czytelny opis obiektu. `println(ksiazka)` korzysta z tej funkcji.

W zwykłej klasie bez własnej implementacji `toString()` na JVM często zobaczysz techniczną nazwę klasy oraz identyfikator w postaci szesnastkowej, a nie zestaw wartości właściwości.

**Podstawowa zasada:** konstruktor główny klasy danych musi mieć co najmniej jeden parametr, a każdy jego parametr musi być właściwością zadeklarowaną przez `val` lub `var`. Automatycznie generowane funkcje uwzględniają właśnie właściwości z konstruktora głównego, nie wszystkie dodatkowe właściwości w ciele klasy.

### Porównywanie danych: `==` i `===`

```kotlin-run
data class Punkt(val x: Int, val y: Int)

fun main() {
    val pierwszy = Punkt(2, 3)
    val drugi = Punkt(2, 3)
    val trzeci = Punkt(4, 3)

    println(pierwszy == drugi)
    println(pierwszy == trzeci)
    println(pierwszy === drugi)
}
```

Wynik:

```text
true
false
false
```

`==` porównuje wartości przy użyciu mechanizmu równości (`equals()`). W klasie danych Kotlin generuje porównanie właściwości z konstruktora głównego. Dwa różne punkty o współrzędnych 2 i 3 są więc równe pod względem danych. Punkt o współrzędnych 4 i 3 nie jest równy pierwszemu.

`===` sprawdza, czy dwie nazwy odnoszą się do tego samego obiektu. W przykładzie pierwszy i drugi punkt utworzyliśmy osobno, więc nie są tą samą instancją.

W zwykłej klasie, jeśli nie zmienimy domyślnej implementacji równości, osobno utworzone obiekty nie będą równe tylko dlatego, że mają identyczne właściwości. Szczegóły samodzielnego definiowania równości nie są teraz potrzebne.

### `copy()` — nowy obiekt na podstawie istniejącego

```kotlin-run
data class Ksiazka(
    val tytul: String,
    val autor: String,
    val przeczytana: Boolean = false
)

fun main() {
    val przed = Ksiazka("Tajemniczy ogród", "Frances Hodgson Burnett")
    val po = przed.copy(przeczytana = true)

    println("Przed: ${przed.przeczytana}")
    println("Po: ${po.przeczytana}")
    println(po.tytul)
}
```

Wynik:

```text
Przed: false
Po: true
Tajemniczy ogród
```

Metoda `copy()` tworzy nową instancję klasy danych. W tym przypadku zmieniamy tylko informację o przeczytaniu, a tytuł i autor pozostają takie same. Pierwotny obiekt nadal ma `przeczytana = false`.

Uważaj: `copy()` wykonuje **płytką kopię**. Oznacza to, że jeśli właściwość zawiera odniesienie do innego modyfikowalnego obiektu, np. listy, oba egzemplarze mogą nadal wskazywać tę samą listę. Nie musisz jeszcze tworzyć złożonych kopii, ale nie zakładaj, że `copy()` kopiuje automatycznie wszystko w środku.

> Klasa danych może mieć też własne metody i modyfikowalne właściwości. Nie jest automatycznie niemodyfikowalna. W przykładzie z książkami świadomie wybieramy `val` i `copy()`.

## 10. Kolekcje własnych obiektów

Listy z lekcji 7 nie muszą zawierać tylko tekstów lub liczb. Możemy w nich przechowywać obiekty własnych klas.

```kotlin-run
data class Produkt(val nazwa: String, val ilosc: Int)

fun main() {
    val produkty: List<Produkt> = listOf(
        Produkt("zeszyt", 2),
        Produkt("ołówek", 3)
    )

    var suma = 0
    for (produkt in produkty) {
        println("${produkt.nazwa}: ${produkt.ilosc}")
        suma += produkt.ilosc
    }

    println("Łączna liczba sztuk: $suma")
}
```

Wynik:

```text
zeszyt: 2
ołówek: 3
Łączna liczba sztuk: 5
```

`List<Produkt>` oznacza listę obiektów typu `Produkt`. Każdy element przechowuje razem nazwę i ilość. Pętla odczytuje kolejny obiekt, a przez kropkę możemy dostać się do jego właściwości. Nie potrzebujemy osobnej listy nazw i osobnej listy ilości.

### Funkcja może otrzymać obiekt jako parametr

```kotlin-run
data class Produkt(val nazwa: String, val cena: Int, val ilosc: Int)

fun obliczKoszt(produkt: Produkt): Long {
    return produkt.cena.toLong() * produkt.ilosc
}

fun main() {
    val produkt = Produkt("zeszyt", 8, 3)
    println("Do zapłaty: ${obliczKoszt(produkt)} zł")
}
```

Wynik:

```text
Do zapłaty: 24 zł
```

Funkcja oczekuje jednego obiektu typu `Produkt`. Nie musimy przekazywać ceny i ilości osobno. Wykorzystujemy `Long` przy mnożeniu, tak jak w kasie biletowej z lekcji 6. Typy własnych klas mogą występować w parametrach i typach zwracanych funkcji, dokładnie tak jak `String` czy `Int`.

## 11. Mini-projekt — domowy rejestr książek

Zbudujemy prosty program przechowujący książki i informację o tym, które z nich przeczytaliśmy. Tym razem program nie wymaga wpisywania danych z klawiatury. Dzięki temu łatwiej skupić się na nowych zagadnieniach i uruchomić cały projekt również w interpreterze kursu.

**Plan:**

1. Stworzymy model `Ksiazka` jako `data class` z trzema właściwościami: tytułem, autorem i stanem przeczytania.
2. Umieścimy w nim metodę przygotowującą czytelny opis książki.
3. Utworzymy modyfikowalną listę dwóch książek, dodamy trzecią i wyświetlimy cały rejestr.
4. Zastąpimy drugą książkę kopią oznaczoną jako przeczytana.
5. Za pomocą funkcji zliczymy przeczytane książki i wyświetlimy aktualny stan.

```kotlin-run
data class Ksiazka(
    val tytul: String,
    val autor: String,
    val przeczytana: Boolean = false
) {
    fun opis(): String {
        val status = if (przeczytana) "przeczytana" else "do przeczytania"
        return "$tytul — $autor — $status"
    }
}

fun pokazRejestr(ksiazki: List<Ksiazka>) {
    println("===== REJESTR KSIĄŻEK =====")
    for (ksiazka in ksiazki) {
        println(ksiazka.opis())
    }
}

fun policzPrzeczytane(ksiazki: List<Ksiazka>): Int {
    var licznik = 0
    for (ksiazka in ksiazki) {
        if (ksiazka.przeczytana) {
            licznik++
        }
    }
    return licznik
}

fun main() {
    val ksiazki = mutableListOf(
        Ksiazka("Tajemniczy ogród", "Frances Hodgson Burnett", true),
        Ksiazka("Mały Książę", "Antoine de Saint-Exupéry")
    )

    ksiazki.add(Ksiazka("Hobbit", "J.R.R. Tolkien"))
    pokazRejestr(ksiazki)

    println("Przeczytane przed zmianą: ${policzPrzeczytane(ksiazki)}")

    ksiazki[1] = ksiazki[1].copy(przeczytana = true)

    println()
    pokazRejestr(ksiazki)
    println("Przeczytane po zmianie: ${policzPrzeczytane(ksiazki)}")
}
```

Wynik:

```text
===== REJESTR KSIĄŻEK =====
Tajemniczy ogród — Frances Hodgson Burnett — przeczytana
Mały Książę — Antoine de Saint-Exupéry — do przeczytania
Hobbit — J.R.R. Tolkien — do przeczytania
Przeczytane przed zmianą: 1

===== REJESTR KSIĄŻEK =====
Tajemniczy ogród — Frances Hodgson Burnett — przeczytana
Mały Książę — Antoine de Saint-Exupéry — przeczytana
Hobbit — J.R.R. Tolkien — do przeczytania
Przeczytane po zmianie: 2
```

Co tutaj jest nowe?

- Każda książka jest jednym obiektem zamiast trzech osobnych zmiennych.
- Metoda `opis()` zwraca tekst opisujący konkretną książkę, a funkcja `pokazRejestr()` decyduje, kiedy ten tekst wyświetlić.
- Właściwości książek są `val`. Aby zmienić stan przeczytania, tworzymy kopię i zastępujemy element listy o indeksie jeden. Nie zmieniamy oryginalnego obiektu.
- Funkcja `policzPrzeczytane()` korzysta z właściwości `przeczytana` jako warunku i zwraca liczbę przeczytanych książek. Nie potrzebujemy specjalnych funkcji kolekcji ani lambd.

**Mały eksperyment:** oznacz również Hobbita jako przeczytanego. Jego indeks to dwa. Po tej zmianie licznik powinien pokazać trzy. Pamiętaj, aby operację wykonać przed drugim wyświetleniem rejestru.

To nadal program działający w pamięci, bez zapisu do pliku. Zapis danych i większą organizację projektu poznamy później.

## 12. Jak wybrać zwykłą klasę lub klasę danych?

Zwykła klasa świetnie nadaje się do opisania obiektu, który ma własny stan i wykonuje związane z nim czynności, np. lampki lub licznika. Klasa danych szczególnie dobrze nadaje się do przechowywania i porównywania informacji, np. punktu, produktu lub książki.

To wskazówka, a nie sztywny zakaz. Klasa danych również może mieć metody, a zwykła klasa może przechowywać dane. Wybór zależy od tego, jaką rolę ma pełnić typ oraz czy automatyczna równość, opis i kopiowanie są potrzebne.

## 13. Typowe błędy początkujących

| Problem | Co sprawdzić? |
|---|---|
| Próba wywołania `Lampka.wlacz()` | Najpierw utwórz instancję klasy i wywołaj metodę na niej. |
| `No value passed for parameter` | Konstruktor lub metoda wymaga argumentu, którego nie podano. |
| `Val cannot be reassigned` | Właściwość jest zadeklarowana jako `val`, więc nie można jej ponownie przypisać. |
| Dwie nazwy zmieniają ten sam obiekt | Przypisanie istniejącego obiektu nie utworzyło nowej instancji. |
| Właściwości z konstruktora nie widać przez kropkę | Sprawdź, czy parametr został oznaczony jako `val` lub `var`. |
| Metoda ma podać liczbę, lecz tylko ją wypisuje | Wybierz typ zwracany i użyj `return`. `println()` nie zastępuje zwracania wartości. |
| `copy()` nie istnieje | Sprawdź, czy typ jest klasą danych. Zwykła klasa nie dostaje tej metody automatycznie. |
| Kopia zawiera wspólną modyfikowalną listę | `copy()` nie wykonuje głębokiej kopii. |

Pamiętaj również, aby każdy przykład uruchamiać osobno. W tej lekcji wielokrotnie tworzymy klasę `Produkt`, `Osoba` lub `Ksiazka`, ale są to niezależne programy. Wklejenie wszystkich do jednego pliku spowoduje konflikty nazw.

## 14. Zadania do samodzielnego wykonania

### Zadanie 1 — Pierwsza klasa (łatwe)

Stwórz klasę `Pies` z właściwością `var glodny = true`. Utwórz dwa psy. Zmień stan pierwszego na `false` i wypisz stan obu. Sprawdź, czy drugi pies nadal jest głodny.

### Zadanie 2 — Konstruktor (łatwe)

Stwórz klasę `Film` z tytułem typu `String` i rokiem wydania typu `Int`. Obie właściwości powinny być `val`. Utwórz filmy „Toy Story” z 1995 roku i „Shrek” z 2001 roku. Wyświetl ich dane.

### Zadanie 3 — Przewidź wynik (łatwe)

Przeczytaj program i odpowiedz, co wyświetli, bez jego uruchamiania. Czy istnieją dwa niezależne obiekty?

```kotlin
class Licznik(var wartosc: Int)

fun main() {
    val a = Licznik(5)
    val b = a
    b.wartosc += 2

    println(a.wartosc)
    println(b.wartosc)
}
```

### Zadanie 4 — Metody (średnie)

Stwórz klasę `Prostokat` z szerokością i wysokością. Dodaj metodę `obliczPole()` zwracającą pole typu `Int` i metodę `obliczObwod()` zwracającą obwód typu `Int`. Sprawdź prostokąt o bokach 6 i 4.

### Zadanie 5 — Parametry i this (średnie)

Stwórz klasę `Profil` z modyfikowalną właściwością `nick`. Dodaj metodę `zmienNick(nick: String)` używającą `this`. Utwórz profil o nicku Ola, zmień nick na Maja i wypisz rezultat.

### Zadanie 6 — Model danych i kopia (średnie)

Stwórz klasę danych `Adres` z właściwościami `miasto` i `ulica`, obie typu `String`. Utwórz adres „Kraków”, „Długa”. Wykonaj kopię, w której ulica to „Krótka”. Wypisz oba obiekty i sprawdź ich równość przez `==`.

### Zadanie 7 — Napraw program (średnie)

Program ma pozwalać na zmianę wyniku. Znajdź i popraw błąd. Wyjaśnij, dlaczego samo zamienienie `val gracz` na `var gracz` nie rozwiąże problemu.

```kotlin
class Gracz(val punkty: Int)

fun main() {
    val gracz = Gracz(10)
    gracz.punkty = 15
    println(gracz.punkty)
}
```

### Zadanie 8 — Projekt zaliczeniowy: lista zadań (trudniejsze)

Zbuduj własny mały program do przechowywania zadań do wykonania, na wzór rejestru książek.

- Utwórz `data class Zadanie` z właściwościami `val nazwa: String` i `val wykonane: Boolean = false`.
- Dodaj metodę `opis()` zwracającą nazwę oraz tekst „gotowe” lub „do zrobienia”.
- Utwórz modyfikowalną listę trzech zadań: nauka, zakupy i spacer. Wszystkie początkowo niewykonane.
- Zastąp pierwsze zadanie kopią, w której `wykonane` ma wartość `true`.
- Za pomocą osobnej funkcji wypisz wszystkie zadania oraz liczbę wykonanych.

Oczekujemy, że nauka będzie gotowa, pozostałe dwa zadania będą do zrobienia, a licznik pokaże 1. Następnie oznacz zakupy jako gotowe i sprawdź, czy licznik wzrośnie do 2.

## 15. Mini-test — czy rozumiesz materiał?

1. Czym różni się klasa od instancji klasy?
2. Co robi zapis `Lampka()`?
3. Czy dwie niezależnie utworzone lampki zawsze mają wspólny stan?
4. Dlaczego można zmieniać właściwość `var` obiektu zapisanego w `val`?
5. Czym różni się metoda zwracająca `Int` od metody o typie wyniku `Unit`?
6. Co oznacza `this.nazwa` wewnątrz metody?
7. Kiedy wykonuje się blok `init`?
8. Do czego służy konstruktor główny?
9. Co sprawdza `==`, a co `===` w przykładzie z dwiema niezależnymi instancjami klasy danych `Punkt`?
10. Czy `copy()` automatycznie tworzy niezależne kopie wszystkich modyfikowalnych obiektów przechowywanych we właściwościach?

## 16. Podsumowanie

Klasa pozwala zdefiniować własny typ danych. Obiekt to jego konkretny egzemplarz. Właściwości przechowują lub udostępniają informacje, metody wykonują czynności lub zwracają wyniki, a konstruktor przygotowuje nową instancję. `data class` jest szczególnie przydatna przy modelowaniu danych. Możemy przechowywać obiekty własnych klas w kolekcjach i przekazywać je do funkcji.

Nie musisz od razu wymyślać całej architektury programu. Na początek wystarczy umieć odpowiedzieć na pytanie: jakie informacje należą do jednego obiektu i co chcemy z nimi zrobić?

Przed następną lekcją spróbuj samodzielnie wykonać zadania 1–5 i projekt z listą zadań. Jeżeli mylisz klasę z instancją, wróć do przykładu z dwiema lampkami. Jeżeli nadal nie widzisz różnicy między zwracaniem i wyświetlaniem wartości, wróć do lekcji 6.

---

## 17. Odpowiedzi i przykładowe rozwiązania

### Zadanie 1 — pierwsza klasa

```kotlin-run
class Pies {
    var glodny = true
}

fun main() {
    val pierwszy = Pies()
    val drugi = Pies()
    pierwszy.glodny = false

    println(pierwszy.glodny)
    println(drugi.glodny)
}
```

Wynik:

```text
false
true
```

Każdy pies ma własną właściwość `glodny`.

### Zadanie 2 — konstruktor

```kotlin-run
class Film(val tytul: String, val rok: Int)

fun main() {
    val pierwszy = Film("Toy Story", 1995)
    val drugi = Film("Shrek", 2001)

    println("${pierwszy.tytul} (${pierwszy.rok})")
    println("${drugi.tytul} (${drugi.rok})")
}
```

Wynik:

```text
Toy Story (1995)
Shrek (2001)
```

### Zadanie 3 — przewidywanie wyniku

```text
7
7
```

Istnieje jeden obiekt `Licznik`. Nazwy `a` i `b` odnoszą się do tego samego obiektu. Zmiana dokonana przez `b` jest widoczna przez `a`.

### Zadanie 4 — pole i obwód

```kotlin-run
class Prostokat(val szerokosc: Int, val wysokosc: Int) {
    fun obliczPole(): Int {
        return szerokosc * wysokosc
    }

    fun obliczObwod(): Int {
        return 2 * (szerokosc + wysokosc)
    }
}

fun main() {
    val prostokat = Prostokat(6, 4)
    println("Pole: ${prostokat.obliczPole()}")
    println("Obwód: ${prostokat.obliczObwod()}")
}
```

Wynik:

```text
Pole: 24
Obwód: 20
```

### Zadanie 5 — this

```kotlin-run
class Profil(var nick: String) {
    fun zmienNick(nick: String) {
        this.nick = nick
    }
}

fun main() {
    val profil = Profil("Ola")
    profil.zmienNick("Maja")
    println(profil.nick)
}
```

Wynik: `Maja`. `this.nick` wskazuje właściwość obiektu, a `nick` po prawej — argument przekazany do metody.

### Zadanie 6 — klasa danych i kopia

```kotlin-run
data class Adres(val miasto: String, val ulica: String)

fun main() {
    val przed = Adres("Kraków", "Długa")
    val po = przed.copy(ulica = "Krótka")

    println(przed)
    println(po)
    println(przed == po)
}
```

Wynik:

```text
Adres(miasto=Kraków, ulica=Długa)
Adres(miasto=Kraków, ulica=Krótka)
false
```

Kopia ma inną ulicę, więc obie instancje nie są równe pod względem danych.

### Zadanie 7 — poprawiony program

```kotlin-run
class Gracz(var punkty: Int)

fun main() {
    val gracz = Gracz(10)
    gracz.punkty = 15
    println(gracz.punkty)
}
```

Wynik: `15`. Zmieniamy właściwość `punkty`, więc to ona powinna być `var`. Nazwa `gracz` nadal wskazuje ten sam obiekt i może pozostać `val`.

### Zadanie 8 — projekt: lista zadań

```kotlin-run
data class Zadanie(val nazwa: String, val wykonane: Boolean = false) {
    fun opis(): String {
        val status = if (wykonane) "gotowe" else "do zrobienia"
        return "$nazwa — $status"
    }
}

fun pokazZadania(zadania: List<Zadanie>) {
    var licznik = 0
    for (zadanie in zadania) {
        println(zadanie.opis())
        if (zadanie.wykonane) {
            licznik++
        }
    }
    println("Wykonane: $licznik")
}

fun main() {
    val zadania = mutableListOf(
        Zadanie("nauka"),
        Zadanie("zakupy"),
        Zadanie("spacer")
    )

    zadania[0] = zadania[0].copy(wykonane = true)
    pokazZadania(zadania)
}
```

Wynik:

```text
nauka — gotowe
zakupy — do zrobienia
spacer — do zrobienia
Wykonane: 1
```

Dodaj `zadania[1] = zadania[1].copy(wykonane = true)` przed wywołaniem `pokazZadania()`, aby licznik pokazał 2. Możesz także ponownie wywołać funkcję po zmianie, aby porównać oba stany.

### Mini-test — odpowiedzi

1. Klasa jest opisem typu, instancja konkretnym obiektem tego typu.
2. Tworzy nową instancję klasy `Lampka`.
3. Nie. Każda ma własny stan, jeśli właściwość jest właściwością instancji tak jak w przykładzie.
4. `val` chroni przed ponownym przypisaniem odniesienia do innego obiektu, nie przed zmianą jego modyfikowalnych właściwości.
5. `Int` to zwracana liczba całkowita. `Unit` oznacza brak użytecznego wyniku, choć metoda może wykonać czynność.
6. Właściwość `nazwa` bieżącego obiektu.
7. Podczas tworzenia każdej instancji, bez osobnego wywołania.
8. Do przekazania danych potrzebnych przy tworzeniu obiektu. Parametry z `val` lub `var` tworzą również właściwości.
9. `==` sprawdza równość danych klasy `Punkt`, a `===` tożsamość obiektu (czy to ta sama instancja).
10. Nie. `copy()` tworzy płytką kopię, a odniesienia do zagnieżdżonych obiektów mogą być wspólne.

---

## Dodatkowe źródła (dla chętnych)

- [Kotlin — klasy i konstruktory](https://kotlinlang.org/docs/classes.html)
- [Kotlin — właściwości](https://kotlinlang.org/docs/properties.html)
- [Kotlin — klasy danych](https://kotlinlang.org/docs/data-classes.html)
- [Kotlin — równość](https://kotlinlang.org/docs/equality.html)

**Koniec Poziomu II, lekcji 1 (9/36). Następna: Poziom II, lekcja 2 (10) — Enkapsulacja, interfejsy i pojedyncze instancje.**
