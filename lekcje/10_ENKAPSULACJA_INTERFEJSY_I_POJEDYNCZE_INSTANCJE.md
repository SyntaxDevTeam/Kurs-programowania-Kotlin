# Poziom II — Lekcja 2 (10) — Enkapsulacja, interfejsy i pojedyncze instancje

**Poziom:** II — Programowanie obiektowe  
**Lekcja:** 2 z 5 w Poziomie II (10 z 36 w całym kursie)  
**Temat:** enkapsulacja, widoczność, gettery i settery, `field`, `private set`, `interface`, `object`, `companion object`  
**Czas:** około 120–150 minut (z ćwiczeniami i mini-projektem; można podzielić na dwa spotkania)  
**Potrzebujesz:** IntelliJ IDEA i działający projekt Kotlin/JVM lub edytor kursu  
**Wymagana wiedza:** lekcje 1–9, szczególnie klasy, właściwości, konstruktory, metody, `Unit`, `Boolean` i `null`

---

> Pełne programy i samodzielne rozwiązania mają oznaczenie `kotlin-run`. Uruchamiaj je pojedynczo. Kod do analizy, uzupełnienia lub naprawy ma oznaczenie `kotlin`. Odpowiedzi są na końcu.
>
> Nadal uczymy się samego Kotlina. Nie potrzebujesz serwera Minecraft ani żadnych dodatkowych bibliotek. Dziedziczenie klas będzie tematem kolejnej lekcji. Słowo `override` poznamy dziś jedynie w zakresie potrzebnym do korzystania z interfejsów.

## 1. Dlaczego nie każda właściwość powinna być dostępna do zmiany?

W poprzedniej lekcji nauczyliśmy się tworzyć własne klasy. Dzięki nim możemy przechowywać dane i związane z nimi czynności w jednym miejscu. Wyobraź sobie teraz klasę opisującą zbiornik wody. Jego pojemność wynosi 100 litrów, a obecnie znajduje się w nim 40 litrów.

Co się stanie, jeżeli każdemu fragmentowi programu pozwolimy dowolnie zmieniać ilość wody?

```kotlin-run
class Zbiornik {
    var litry = 40
}

fun main() {
    val zbiornik = Zbiornik()
    zbiornik.litry = -10
    println(zbiornik.litry)
}
```

Wynik:

```text
-10
```

Program działa, ale wynik nie ma sensu. Kotlin nie wie, że ujemna ilość wody jest niedozwolona. Sami musimy określić zasady, które obiekt ma respektować.

**Enkapsulacja** (nazywana również hermetyzacją) polega na uporządkowaniu dostępu do danych i szczegółów działania obiektu. Zamiast pozwalać wszystkim zmieniać jego stan w dowolny sposób, udostępniamy takie operacje, które mają sens i mogą sprawdzić poprawność danych.

To nie jest sposób szyfrowania informacji ani mechanizm chroniący hasła przed odczytem. To sposób projektowania kodu, który pomaga zapobiegać przypadkowym błędom i ułatwia późniejsze zmiany.

Po lekcji będziesz potrafić:

- zdecydować, co udostępnić na zewnątrz klasy, a co pozostawić wewnątrz;
- rozróżnić odczyt właściwości od jej zmiany;
- napisać własny getter i setter;
- chronić stan obiektu przez `private set` i metody z walidacją;
- stworzyć interfejs i klasy realizujące wspólną umowę;
- odróżnić zwykłą instancję klasy od pojedynczego obiektu zadeklarowanego przez `object`;
- wykorzystać `companion object` do udostępniania funkcji i danych związanych z klasą.

## 2. Widoczność — public i private

**Widoczność** mówi, z jakich miejsc programu można korzystać z danej deklaracji.

Najpierw poznajmy dwa najczęściej potrzebne słowa:

- `public` — element jest publicznie dostępny tam, gdzie widoczna jest jego deklaracja nadrzędna;
- `private` — w przypadku właściwości lub metody klasy dostęp ograniczamy do wnętrza tej klasy.

W Kotlinie deklaracje są domyślnie publiczne, jeśli nie zaznaczymy innej widoczności. Zapis `public fun` jest poprawny, ale często wystarczy samo `fun`.

```kotlin-run
class Portfel {
    private var saldo = 50

    fun pokazSaldo() {
        println("Saldo: $saldo zł")
    }
}

fun main() {
    val portfel = Portfel()
    portfel.pokazSaldo()
}
```

Wynik:

```text
Saldo: 50 zł
```

Funkcja `pokazSaldo()` należy do klasy `Portfel`, więc może korzystać z prywatnej właściwości `saldo`. Z funkcji `main()` możemy wywołać publiczną metodę, lecz nie możemy bezpośrednio odczytać ani zmienić prywatnego salda.

Poniższy fragment jest celowo błędny, zakładając klasę z powyższego przykładu:

```kotlin
val portfel = Portfel()
portfel.saldo = 1000
```

Kompilator nie pozwoli na dostęp do `saldo`, ponieważ jest ono prywatne. Nie rozwiązuj takiego błędu automatycznie przez usunięcie słowa `private`. Zastanów się, jaką operację obiekt powinien udostępniać.

### Prywatna może być również metoda

```kotlin-run
class Drukarka {
    private fun przygotuj() {
        println("Przygotowuję drukarkę.")
    }

    fun drukuj(tekst: String) {
        przygotuj()
        println("Drukuję: $tekst")
    }
}

fun main() {
    val drukarka = Drukarka()
    drukarka.drukuj("Lista zakupów")
}
```

Wynik:

```text
Przygotowuję drukarkę.
Drukuję: Lista zakupów
```

Użytkownik klasy nie musi pamiętać, aby najpierw przygotować drukarkę. Wywołuje jedną publiczną metodę, która sama wykonuje potrzebne czynności w odpowiedniej kolejności. Szczegóły możemy zmieniać wewnątrz klasy bez zmuszania innych części programu do zmiany sposobu jej użycia.

### Inne rodzaje widoczności

| Modyfikator | Co oznacza w uproszczeniu? |
|---|---|
| `public` | Dostęp publiczny (domyślny). |
| `private` | W klasie: dostęp wewnątrz tej klasy. Na poziomie pliku: dostęp w tym pliku. |
| `internal` | Dostęp wewnątrz tego samego modułu kompilacji, np. modułu Gradle. |
| `protected` | Dostęp w klasie i klasach pochodnych. |

Nie musisz jeszcze znać szczegółów modułów ani klas pochodnych. Do `protected` wrócimy przy dziedziczeniu, a do modułów przy organizacji większych projektów. Na dziś najważniejsza jest różnica między `public` i `private`.

## 3. Getter i setter — odczyt to nie to samo co zapis

Kiedy używasz właściwości, Kotlin może wykonać specjalną operację odczytu lub zapisu.

**Getter** odpowiada za odczyt wartości właściwości. **Setter** odpowiada za przypisanie nowej wartości do właściwości.

```kotlin-run
class Lampka {
    var wlaczona = false
}

fun main() {
    val lampka = Lampka()
    println(lampka.wlaczona)
    lampka.wlaczona = true
    println(lampka.wlaczona)
}
```

Wynik:

```text
false
true
```

Pierwsze odczytanie właściwości korzysta z gettera, przypisanie nowej wartości korzysta z settera, a ostatni odczyt ponownie korzysta z gettera. Nie musimy ich pisać ręcznie — Kotlin zapewnia zwykłe akcesory dla takich właściwości.

- `val` posiada getter, ale nie posiada settera.
- `var` posiada getter i setter (możemy ograniczyć dostęp do settera).

Nie trzeba tworzyć funkcji o nazwach `getWlaczona()` i `setWlaczona()` samodzielnie. W Kotlinie najczęściej korzystamy z czytelnego zapisu z kropką.

## 4. Private set — odczyt dostępny, zapis kontrolowany

Czasami inne części programu powinny móc odczytać wartość, lecz nie powinny zmieniać jej bezpośrednio.

```kotlin-run
class Licznik {
    var wartosc = 0
        private set

    fun zwieksz() {
        wartosc++
    }

    fun wyzeruj() {
        wartosc = 0
    }
}

fun main() {
    val licznik = Licznik()
    licznik.zwieksz()
    licznik.zwieksz()
    println(licznik.wartosc)
    licznik.wyzeruj()
    println(licznik.wartosc)
}
```

Wynik:

```text
2
0
```

Dzięki `private set` getter pozostaje publiczny, a setter jest prywatny. Kod wewnątrz klasy może zmieniać właściwość. Kod poza klasą może ją odczytać, ale nie może przypisać nowej wartości.

Próba `licznik.wartosc = -100` poza klasą nie przejdzie kompilacji. Udostępniliśmy natomiast metody zwiększania i zerowania licznika.

To także dobre przypomnienie typu `Unit` z lekcji 6. Metody `zwieksz()` i `wyzeruj()` wykonują czynności i nie oddają konkretnego wyniku liczbowego. Odczyt aktualnego stanu odbywa się osobno przez właściwość `wartosc`.

Nie myl `private var` z `var` mającą `private set`. W pierwszym przypadku sama właściwość jest prywatna, czyli nie odczytamy jej bezpośrednio poza klasą. W drugim możemy ją odczytać, ale nie zmienić przez przypisanie.

## 5. Własny getter — właściwość może być obliczana

Nie każda właściwość musi przechowywać osobną wartość. Można obliczać ją w chwili odczytu.

```kotlin-run
class Prostokat(val szerokosc: Int, val wysokosc: Int) {
    val pole: Int
        get() = szerokosc * wysokosc
}

fun main() {
    val prostokat = Prostokat(4, 3)
    println("Pole: ${prostokat.pole}")
}
```

Wynik:

```text
Pole: 12
```

`get()` to własny getter właściwości `pole`. Gdy odczytujemy `prostokat.pole`, Kotlin mnoży szerokość przez wysokość. Nie musimy przechowywać drugiej kopii wyniku. Dla tego przykładu przyjmujemy niewielkie, dodatnie wymiary.

### Właściwość val może dawać różne wyniki

```kotlin-run
class Koszyk(var sztuki: Int, val cena: Int) {
    val razem: Int
        get() = sztuki * cena
}

fun main() {
    val koszyk = Koszyk(2, 5)
    println(koszyk.razem)
    koszyk.sztuki = 4
    println(koszyk.razem)
}
```

Wynik:

```text
10
20
```

`razem` jest właściwością typu `val`, więc nie możemy przypisać do niej nowej wartości. Jej getter za każdym razem oblicza jednak wynik z aktualnych danych. Gdy liczba sztuk wzrośnie z dwóch do czterech, kwota wzrośnie z dziesięciu do dwudziestu.

**Zapamiętaj:** `val` oznacza brak możliwości przypisania do właściwości, nie gwarantuje, że każdy kolejny odczyt obliczanej właściwości zwróci identyczną liczbę.

### Kiedy getter, a kiedy funkcja?

Jeżeli odczyt jest prosty, szybki i opisuje cechę obiektu, getter jest często naturalnym wyborem. Jeżeli operacja wymaga argumentów, wykonuje dodatkowe czynności lub może trwać długo, zwykle lepsza będzie metoda. Nie umieszczaj nieoczekiwanych zmian stanu w zwykłym getterze.

## 6. Własny setter — jak sprawdzać nową wartość?

Wróćmy do zbiornika. Tym razem chcemy pozwolić na ustawienie ilości wody, ale tylko w zakresie od zera do stu litrów.

```kotlin-run
class Zbiornik {
    var litry = 40
        set(nowaWartosc) {
            if (nowaWartosc in 0..100) {
                field = nowaWartosc
            } else {
                println("Niedozwolona ilość wody.")
            }
        }
}

fun main() {
    val zbiornik = Zbiornik()
    zbiornik.litry = 70
    println(zbiornik.litry)
    zbiornik.litry = -10
    println(zbiornik.litry)
    zbiornik.litry = 120
    println(zbiornik.litry)
}
```

Wynik:

```text
70
Niedozwolona ilość wody.
70
Niedozwolona ilość wody.
70
```

Prześledźmy setter:

1. `set(nowaWartosc)` — `nowaWartosc` to parametr otrzymujący wartość z prawej strony przypisania. Można używać popularnej nazwy `value`.
2. Sprawdzamy, czy liczba należy do zakresu `0..100`.
3. Jeśli tak, zapisujemy ją przez specjalne słowo `field`.
4. W przeciwnym przypadku wypisujemy komunikat i nie zmieniamy poprzedniej wartości.

`field` oznacza tutaj pole przechowujące wartość danej właściwości (tzw. backing field). Kotlin udostępnia je w akcesorach, gdy właściwość ma takie pole. Własny getter obliczający `pole` prostokąta nie potrzebuje osobnego pola do przechowywania wyniku.

### Dlaczego nie piszemy litry = nowaWartosc wewnątrz settera?

Ten fragment jest celowo błędny:

```kotlin
var litry = 40
    set(nowaWartosc) {
        litry = nowaWartosc
    }
```

Przypisanie do `litry` wywołuje setter, także gdy wykonamy je z wnętrza tego samego settera. Setter wywołałby więc sam siebie w kółko, aż program na JVM zgłosiłby `StackOverflowError`. Użycie `field = nowaWartosc` zapisuje wartość bez ponownego wywoływania settera.

**Ważne:** wartość początkowa właściwości nie przechodzi przez własny setter. W powyższym przykładzie początkowe 40 jest poprawne. Jeżeli wartość początkową przyjmujesz od użytkownika w konstruktorze, sprawdź ją oddzielnie, np. w `init`.

## 7. Metoda z kontrolą danych — kiedy jest lepsza od settera?

W poprzednim przykładzie błędne przypisanie pozostawiało starą wartość i wypisywało komunikat. Ale część programu korzystająca ze zbiornika może chcieć wiedzieć, czy operacja się udała.

Setter nie zwraca takiej odpowiedzi. Możemy zastosować metodę zwracającą `Boolean`.

```kotlin-run
class Zbiornik {
    val pojemnosc = 100
    var litry = 40
        private set

    fun dolej(ilosc: Int): Boolean {
        if (ilosc <= 0 || ilosc > pojemnosc - litry) {
            return false
        }
        litry += ilosc
        return true
    }
}

fun main() {
    val zbiornik = Zbiornik()
    println(zbiornik.dolej(30))
    println(zbiornik.litry)
    println(zbiornik.dolej(40))
    println(zbiornik.dolej(-5))
    println(zbiornik.litry)
}
```

Wynik:

```text
true
70
false
false
70
```

Pierwsza próba dodania 30 litrów się udaje. W zbiorniku znajduje się 70 litrów. Pozostało jedynie 30 litrów wolnego miejsca, więc próba dodania 40 zostaje odrzucona. Ujemna ilość również nie jest dopuszczalna.

Nie sprawdzamy `litry + ilosc > pojemnosc`, tylko `ilosc > pojemnosc - litry`. W ten sposób unikamy również ryzyka przekroczenia zakresu `Int` przy dodawaniu bardzo dużej liczby. To szczegół techniczny; najważniejsze jest sprawdzenie danych **przed zmianą stanu**.

Teraz kod wywołujący metodę może zareagować na `true` lub `false`, zamiast zgadywać, czy operacja się udała. To istotna różnica między metodą typu `Unit` a metodą zwracającą `Boolean`.

## 8. Interface — wspólna umowa dla różnych klas

Wyobraź sobie e-book i papierową książkę. Są różnymi rodzajami obiektów, ale oba można opisać. Program wyświetlający opis nie musi wiedzieć, jak każdy obiekt przygotowuje swój tekst. Wystarczy, że oba oferują tę samą operację.

**Interfejs** (`interface`) określa, jakie właściwości lub funkcje musi udostępniać klasa, która go realizuje. Możesz myśleć o nim jak o umowie: jeśli klasa deklaruje, że realizuje interfejs, musi spełnić jego wymagania.

```kotlin-run
interface Opisywalny {
    fun opis(): String
}

class Ksiazka(val tytul: String) : Opisywalny {
    override fun opis(): String {
        return "Książka: $tytul"
    }
}

class Ebook(val tytul: String, val format: String) : Opisywalny {
    override fun opis(): String {
        return "E-book: $tytul ($format)"
    }
}

fun main() {
    val ksiazka = Ksiazka("Tajemniczy ogród")
    val ebook = Ebook("Mały Książę", "EPUB")
    println(ksiazka.opis())
    println(ebook.opis())
}
```

Wynik:

```text
Książka: Tajemniczy ogród
E-book: Mały Książę (EPUB)
```

Zwróć uwagę na trzy nowe elementy:

- `interface Opisywalny` definiuje wspólną umowę. Funkcja `opis()` w tym miejscu ma nazwę i typ wyniku, lecz nie ma ciała.
- `: Opisywalny` po deklaracji klasy oznacza, że klasa realizuje interfejs. Nie dodajemy nawiasów `()` po nazwie interfejsu — nie wywołujemy jego konstruktora.
- `override` przed metodą oznacza, że dostarczamy realizację operacji zadeklarowanej w interfejsie.

Nie możemy utworzyć obiektu przez samo `Opisywalny()`. Interfejs określa umowę, a konkretna klasa zapewnia sposób jej wykonania.

### Jedna funkcja może obsłużyć różne klasy

```kotlin-run
interface Opisywalny {
    fun opis(): String
}

class Ksiazka(val tytul: String) : Opisywalny {
    override fun opis(): String = "Książka: $tytul"
}

class Ebook(val tytul: String) : Opisywalny {
    override fun opis(): String = "E-book: $tytul"
}

fun pokazOpis(element: Opisywalny) {
    println(element.opis())
}

fun main() {
    pokazOpis(Ksiazka("Tajemniczy ogród"))
    pokazOpis(Ebook("Mały Książę"))
}
```

Wynik:

```text
Książka: Tajemniczy ogród
E-book: Mały Książę
```

Funkcja `pokazOpis()` przyjmuje parametr typu `Opisywalny`. Można przekazać jej dowolny obiekt realizujący ten interfejs. Funkcja korzysta z obiecanej metody `opis()`, a konkretny obiekt decyduje, jak przygotować tekst.

To podstawowy przykład **polimorfizmu**: korzystamy ze wspólnego typu, a różne obiekty mogą wykonać tę samą operację na różne sposoby. Do tego pojęcia wrócimy w następnym spotkaniu.

## 9. Właściwości, domyślne metody i kilka interfejsów

Interfejs może wymagać nie tylko funkcji, ale również właściwości. Może też zawierać gotową implementację funkcji.

```kotlin-run
interface Nazwany {
    val nazwa: String

    fun powitanie(): String {
        return "Cześć, $nazwa!"
    }
}

class Osoba(override val nazwa: String) : Nazwany

fun main() {
    val osoba = Osoba("Ola")
    println(osoba.powitanie())
}
```

Wynik:

```text
Cześć, Ola!
```

Interfejs wymaga właściwości `nazwa`. Klasa `Osoba` zapewnia ją bezpośrednio w konstruktorze głównym, używając `override val`. Funkcja `powitanie()` ma już gotowe ciało w interfejsie, więc klasa nie musi jej pisać ponownie.

Interfejs nie przechowuje własnego stanu instancji w polach takich jak `field`. Określa wymagane właściwości lub zapewnia sposób ich obliczenia. W tym przykładzie to obiekt klasy `Osoba` przechowuje imię.

### Klasa może realizować kilka umów

```kotlin-run
interface Nazwany {
    val nazwa: String
}

interface Wlaczalny {
    fun wlacz()
}

class Radio(override val nazwa: String) : Nazwany, Wlaczalny {
    var wlaczone = false
        private set

    override fun wlacz() {
        wlaczone = true
    }
}

fun main() {
    val radio = Radio("Radio kuchenne")
    radio.wlacz()
    println("${radio.nazwa}: ${radio.wlaczone}")
}
```

Wynik:

```text
Radio kuchenne: true
```

Po dwukropku wpisujemy nazwy interfejsów, oddzielając je przecinkami. Radio spełnia dwie umowy: udostępnia nazwę oraz możliwość włączenia. Nie musimy tworzyć jednej ogromnej umowy dla wszystkich obiektów.

## 10. Object — jeden wspólny obiekt

W poprzedniej lekcji tworzyliśmy instancje przez wywołanie konstruktora klasy. Każde wywołanie `Lampka()` tworzyło nowy obiekt. Czasami jednak potrzebujemy jednego wspólnego miejsca, np. ustawień programu.

```kotlin-run
object Ustawienia {
    val nazwaAplikacji = "Moja biblioteka"
    var ciemnyMotyw = false
}

fun main() {
    println(Ustawienia.nazwaAplikacji)
    println(Ustawienia.ciemnyMotyw)
    Ustawienia.ciemnyMotyw = true
    println(Ustawienia.ciemnyMotyw)
}
```

Wynik:

```text
Moja biblioteka
false
true
```

`object Ustawienia` to **deklaracja obiektu**. Definiuje typ i zapewnia jedną instancję, z której korzystamy przez nazwę. Nie wywołujemy `Ustawienia()` i nie tworzymy kolejnych egzemplarzy konstruktorem.

Taki wzorzec nazywa się **singletonem**, czyli pojedynczą instancją. W tym kursie, w zwykłym programie konsolowym, wystarczy myśleć o niej jako o jednym wspólnym obiekcie w działającym programie. Obiekt jest inicjalizowany przy pierwszym dostępie. Nie oznacza to, że jego dane zostaną zapisane na dysku.

### Dwie nazwy, jeden obiekt

```kotlin-run
object LicznikOdwiedzin {
    var liczba = 0
        private set

    fun odwiedz() {
        liczba++
    }
}

fun main() {
    val pierwszy = LicznikOdwiedzin
    val drugi = LicznikOdwiedzin
    pierwszy.odwiedz()
    drugi.odwiedz()
    println(pierwszy === drugi)
    println(pierwszy.liczba)
    println(drugi.liczba)
}
```

Wynik:

```text
true
2
2
```

Operator `===` poznaliśmy w lekcji 9. Sprawdza, czy dwie nazwy wskazują dokładnie ten sam obiekt. Tutaj wynik jest prawdziwy. Obie metody zmieniają ten sam licznik.

Gdybyśmy potrzebowali osobnego licznika dla każdej osoby, lepsza byłaby zwykła klasa. Nie zamieniaj każdej klasy na `object`. Wspólny modyfikowalny stan może utrudniać testowanie i przewidywanie zachowania większego programu. W programach wielowątkowych potrzebne są dodatkowe zabezpieczenia; sam `object` nie zapewnia bezpiecznych modyfikacji danych z wielu wątków.

### Object również może realizować interfejs

```kotlin-run
interface Komunikator {
    fun wyslij(tresc: String)
}

object Konsola : Komunikator {
    override fun wyslij(tresc: String) {
        println("[INFO] $tresc")
    }
}

fun main() {
    val komunikator: Komunikator = Konsola
    komunikator.wyslij("Zapisano ustawienia")
}
```

Wynik:

```text
[INFO] Zapisano ustawienia
```

Konsola jest pojedynczym obiektem, ale jednocześnie spełnia umowę `Komunikator`. Kod korzystający z interfejsu nie musi wiedzieć, czy otrzymał obiekt utworzony przez konstruktor, czy pojedynczą instancję.

## 11. Companion object — elementy związane z klasą

Zwykła metoda klasy należy do konkretnej instancji. Aby wywołać metodę opisującą książkę, musimy mieć konkretną książkę. Czasami potrzebujemy jednak danych lub funkcji związanych z klasą jako całością, np. standardowego limitu wypożyczenia.

```kotlin-run
class Karta(val imie: String) {
    companion object {
        const val LIMIT = 3

        fun informacja(): String {
            return "Limit kart: $LIMIT"
        }
    }
}

fun main() {
    println(Karta.LIMIT)
    println(Karta.informacja())
    val karta = Karta("Ola")
    println(karta.imie)
}
```

Wynik:

```text
3
Limit kart: 3
Ola
```

`companion object` to obiekt towarzyszący klasie. Jest pojedynczym obiektem przypisanym do danej klasy. Możemy korzystać z jego elementów przez nazwę klasy, na przykład `Karta.LIMIT`, bez tworzenia karty.

`const val` deklaruje stałą o wartości znanej podczas kompilacji. W tym przykładzie jest to liczba 3. Takie stałe można deklarować m.in. w `object` i `companion object`; mają ograniczenia dotyczące typów i wartości. Nie każda właściwość `val` może być `const val`. Zwyczajowo nazwy stałych zapisujemy wielkimi literami, oddzielając słowa podkreśleniem.

Obiekt towarzyszący nie jest konkretną kartą Oli. Nie ma automatycznego dostępu do jej właściwości `imie`, ponieważ nie wie, o którą instancję chodzi.

### Funkcja tworząca obiekt — fabryka

W lekcji 9 tworzyliśmy obiekty za pomocą konstruktorów. Czasami przed utworzeniem obiektu chcemy sprawdzić dane. Możemy użyć funkcji w obiekcie towarzyszącym.

```kotlin-run
class Profil private constructor(val nick: String) {
    companion object {
        fun utworz(nick: String): Profil? {
            val czystyNick = nick.trim()
            if (czystyNick.isEmpty()) {
                return null
            }
            return Profil(czystyNick)
        }
    }
}

fun main() {
    val poprawny = Profil.utworz("  Ola  ")
    val bledny = Profil.utworz("   ")
    println(poprawny?.nick)
    println(bledny)
}
```

Wynik:

```text
Ola
null
```

Konstruktor oznaczyliśmy jako `private`, więc kod spoza klasy nie może go bezpośrednio wywołać. Funkcja `utworz()` w `companion object` może z niego korzystać. Najpierw usuwa zbędne spacje i sprawdza, czy nick nie jest pusty. Następnie tworzy profil albo zwraca `null`.

Taka funkcja jest często nazywana **fabryką** (factory function). Nie musisz znać jeszcze wzorców projektowych. Zapamiętaj, że jest to wygodny sposób udostępnienia kontrolowanego tworzenia obiektów.

### Class, object i companion object — porównanie

| Konstrukcja | Jak z niej korzystamy? | Przeznaczenie |
|---|---|---|
| `class Lampka` | `Lampka()` | Wiele niezależnych instancji. |
| `object Ustawienia` | `Ustawienia` | Jeden wspólny obiekt. |
| `companion object` w klasie `Profil` | `Profil.utworz(...)` | Funkcje i dane związane z klasą, nie z konkretną instancją. |

## 12. Mini-projekt — domowa wypożyczalnia książek

Rozbudujemy pomysł rejestru książek z poprzedniej lekcji. Tym razem chcemy kontrolować wypożyczanie i oddawanie książek, tak aby nie można było wypożyczyć tej samej książki dwa razy bez wcześniejszego zwrotu.

Wykorzystamy wszystkie najważniejsze zagadnienia z dzisiejszej lekcji:

- `interface Wypozyczalny` — umowa określająca dwie operacje: wypożyczenie i oddanie;
- `object ZasadyBiblioteki` — jedno miejsce z ustalonym okresem wypożyczenia: 14 dni;
- `class Ksiazka` — tytuł, kontrolowany stan i obliczana właściwość `status`;
- `companion object` — funkcja tworząca książkę po sprawdzeniu tytułu;
- `private set` — zabezpieczenie stanu przed bezpośrednią zmianą z zewnątrz.

Nie przechowujemy tutaj terminów w kalendarzu ani informacji o osobach wypożyczających. To model edukacyjny, działający wyłącznie w pamięci programu.

```kotlin-run
interface Wypozyczalny {
    fun wypozycz(): Boolean
    fun oddaj(): Boolean
}

object ZasadyBiblioteki {
    const val OKRES_DNI = 14
}

class Ksiazka private constructor(val tytul: String) : Wypozyczalny {
    var wypozyczona = false
        private set

    val status: String
        get() = if (wypozyczona) "wypożyczona" else "dostępna"

    override fun wypozycz(): Boolean {
        if (wypozyczona) {
            return false
        }
        wypozyczona = true
        return true
    }

    override fun oddaj(): Boolean {
        if (!wypozyczona) {
            return false
        }
        wypozyczona = false
        return true
    }

    companion object {
        fun utworz(tytul: String): Ksiazka? {
            val czystyTytul = tytul.trim()
            if (czystyTytul.isEmpty()) {
                return null
            }
            return Ksiazka(czystyTytul)
        }
    }
}

fun pokazBiblioteke(ksiazki: List<Ksiazka>) {
    for (ksiazka in ksiazki) {
        println("${ksiazka.tytul} — ${ksiazka.status}")
    }
}

fun main() {
    val pierwsza = Ksiazka.utworz("Tajemniczy ogród") ?: return
    val druga = Ksiazka.utworz("Mały Książę") ?: return
    val ksiazki = listOf(pierwsza, druga)

    println("Okres wypożyczenia: ${ZasadyBiblioteki.OKRES_DNI} dni")
    pokazBiblioteke(ksiazki)

    println("Pierwsze wypożyczenie: ${pierwsza.wypozycz()}")
    println("Ponowne wypożyczenie: ${pierwsza.wypozycz()}")
    pokazBiblioteke(ksiazki)

    println("Zwrot: ${pierwsza.oddaj()}")
    println("Ponowny zwrot: ${pierwsza.oddaj()}")
    println("Pusty tytuł: ${Ksiazka.utworz("   ")}")
    pokazBiblioteke(ksiazki)
}
```

Wynik:

```text
Okres wypożyczenia: 14 dni
Tajemniczy ogród — dostępna
Mały Książę — dostępna
Pierwsze wypożyczenie: true
Ponowne wypożyczenie: false
Tajemniczy ogród — wypożyczona
Mały Książę — dostępna
Zwrot: true
Ponowny zwrot: false
Pusty tytuł: null
Tajemniczy ogród — dostępna
Mały Książę — dostępna
```

### Prześledźmy działanie projektu

1. Dwie książki powstają przez funkcję `utworz()`. Operator `?: return` poznaliśmy w lekcji 8: w przypadku braku wyniku kończymy bieżącą funkcję.
2. Obie książki są początkowo dostępne. Funkcja `pokazBiblioteke()` odczytuje ich tytuł oraz status obliczany przez getter.
3. Pierwsze wypożyczenie Tajemniczego ogrodu udaje się. Kolejna próba zwraca `false`, ponieważ książka jest już wypożyczona.
4. Mały Książę pozostaje dostępny — to osobny obiekt.
5. Pierwszy zwrot zmienia stan na dostępny. Ponowny zwrot nie ma sensu i zwraca `false`.
6. Próba utworzenia książki z pustym tytułem kończy się wynikiem `null`. Nie powstaje niepoprawny obiekt.

Klasa sama pilnuje swoich zasad. Nie musimy w `main()` pamiętać o ręcznym ustawianiu `wypozyczona`. Co więcej, bezpośrednia próba przypisania do tej właściwości poza klasą nie przejdzie kompilacji.

**Mały eksperyment:** przed ostatnim wywołaniem `pokazBiblioteke()` wypożycz drugą książkę. Sprawdź, czy tylko jej status się zmienił. Spróbuj też utworzyć książkę o tytule otoczonym spacjami i sprawdź, jaki tytuł otrzymasz.

## 13. Typowe błędy początkujących

| Objaw | Co sprawdzić? |
|---|---|
| Nie można odczytać właściwości oznaczonej `private` | Czy odczyt powinien być udostępniony przez getter lub metodę? |
| Nie można przypisać wartości do `private set` | Skorzystaj z publicznej metody, która odpowiada za zmianę. |
| Setter wywołuje sam siebie | Zapisz wartość przez `field`, a nie nazwę właściwości. |
| Błędna wartość początkowa pomimo własnego settera | Inicjalizacja nie wywołuje settera. Sprawdź dane w konstruktorze lub `init`. |
| Klasa nie realizuje wymaganej funkcji interfejsu | Sprawdź `override`, nazwę, parametry i typ wyniku. |
| Próba `Ustawienia()` nie działa | Deklaracja `object` zapewnia gotową instancję, użyj jej nazwy bez nawiasów. |
| Dwie nazwy odnoszą się do jednego licznika | `object` jest współdzielony; do niezależnych liczników użyj klasy. |
| Nie można odczytać zwykłej właściwości w `companion object` | Potrzebujesz konkretnej instancji klasy. |

## 14. Zadania do samodzielnego wykonania

Każde zadanie wykonaj jako osobny program. Nie zaglądaj do rozwiązań przed własną próbą. Korzystanie z teorii powyżej jest dozwolone.

### Zadanie 1 — Prywatna informacja (łatwe)

Stwórz klasę `Skarbonka` z prywatną właściwością `monety` o wartości 10. Dodaj publiczną metodę `pokazMonety()`, która wyświetli `Monety: 10`. Wywołaj ją w `main()`.

### Zadanie 2 — Kontrolowana temperatura (łatwe)

Stwórz klasę `Termometr` z właściwością `temperatura` początkowo równą 20 i prywatnym setterem. Metoda `podnies()` zwiększa ją o jeden. Wywołaj metodę dwa razy i odczytaj temperaturę.

### Zadanie 3 — Obliczana właściwość (łatwe)

Stwórz klasę `Zamowienie` z modyfikowalną liczbą sztuk i ceną 6 zł przekazywaną przy tworzeniu obiektu. Dodaj właściwość `razem` z getterem. Utwórz zamówienie na trzy sztuki, wyświetl kwotę, zmień liczbę sztuk na pięć i wyświetl kwotę ponownie.

### Zadanie 4 — Napraw setter (średnie)

Poniższy kod ma ograniczać głośność do zakresu od zera do dziesięciu. W przypadku niepoprawnej wartości powinien zachować dotychczasową głośność. Popraw błąd. Sprawdź próbę ustawienia wartości 8, a następnie 15.

```kotlin
class Glosnik {
    var glosnosc = 5
        set(nowa) {
            if (nowa in 0..10) {
                glosnosc = nowa
            }
        }
}
```

### Zadanie 5 — Wspólna umowa (średnie)

Zdefiniuj interfejs `Powiadomienie` z funkcją `tresc(): String`. Utwórz klasy `Email` i `Sms` przyjmujące tekst wiadomości. Każda ma zwracać opis zaczynający się odpowiednio od `E-mail: ` i `SMS: `. Stwórz funkcję `pokaz(p: Powiadomienie)`, która wypisze treść. Sprawdź oba obiekty z tekstem `Witaj`.

### Zadanie 6 — Przewidź wynik (średnie)

Nie uruchamiaj od razu. Zapisz trzy wyniki i wyjaśnij, dlaczego otrzymujemy właśnie takie wartości.

```kotlin
object Punkty {
    var liczba = 0
        private set

    fun dodaj() {
        liczba++
    }
}

fun main() {
    val a = Punkty
    val b = Punkty
    a.dodaj()
    b.dodaj()
    println(a === b)
    println(a.liczba)
    println(b.liczba)
}
```

### Zadanie 7 — Tworzenie obiektów z kontrolą (średnie)

Stwórz klasę `Kod` z prywatnym konstruktorem, przechowującą tekst. W `companion object` napisz funkcję `utworz(tekst: String): Kod?`, która usuwa zbędne spacje i dopuszcza wyłącznie napis o długości dokładnie czterech znaków. Sprawdź `ABCD`, `AB` oraz `  WXYZ  `. Nie wymagamy sprawdzania konkretnych dozwolonych liter — ćwiczymy tylko długość.

### Zadanie 8 — Projekt zaliczeniowy: szafki na basenie (trudniejsze)

Stwórz program zarządzający dwiema szafkami. Wykorzystaj wiedzę z całej lekcji:

1. Interfejs `Rezerwowalny` wymaga metod `zarezerwuj(): Boolean` oraz `zwolnij(): Boolean`.
2. Obiekt `ZasadyBasenu` ma stałą `MAX_NUMER` równą 20.
3. Klasa `Szafka` posiada prywatny konstruktor i publiczny numer typu `Int`. Funkcja `utworz(numer: Int): Szafka?` w `companion object` pozwala tworzyć szafki o numerach od 1 do 20.
4. Właściwość `zajeta` jest początkowo `false` i ma `private set`. Getter właściwości `status` zwraca tekst `zajęta` lub `wolna`.
5. Rezerwacja wolnej szafki i zwolnienie zajętej szafki zwracają `true`. Powtórzenie niepoprawnej operacji zwraca `false` i nie zmienia stanu.
6. Utwórz szafki numer 3 i 7. Zarezerwuj pierwszą dwa razy, wypisz status obu, zwolnij pierwszą dwa razy. Sprawdź również próbę utworzenia szafki numer 21.

Program działa w pamięci. Fabryka sprawdza numer, ale w tym zadaniu nie musi pilnować globalnej unikalności numerów — tworzymy dwie różne szafki o różnych numerach.

## 15. Mini-test — sprawdź, czy rozumiesz materiał

1. Co daje enkapsulacja i dlaczego warto ją stosować?
2. Czym różni się prywatna właściwość od publicznej właściwości z `private set`?
3. Czy właściwość `val` ma setter?
4. Dlaczego getter właściwości `val` może zwrócić różne wyniki przy kolejnych odczytach?
5. Co oznacza `field` we własnym setterze i dlaczego nie zastępujemy go nazwą właściwości?
6. Do czego służy `interface`?
7. Co oznacza `override` podczas realizacji wymaganej funkcji interfejsu?
8. Czy klasa może realizować więcej niż jeden interfejs?
9. Ile wspólnych instancji otrzymamy, korzystając wielokrotnie z tej samej deklaracji `object` w naszym programie konsolowym?
10. Dlaczego funkcję `Profil.utworz()` możemy wywołać bez wcześniejszego tworzenia profilu?

## 16. Podsumowanie

Dzisiaj nauczyłaś się projektować obiekty tak, aby same pilnowały poprawności swojego stanu. `private` ogranicza dostęp, `private set` oddziela odczyt od zmiany, a własne gettery i settery pozwalają kontrolować sposób pracy z właściwościami. Interfejsy opisują wspólne umowy dla różnych klas. `object` zapewnia pojedynczy wspólny obiekt, zaś `companion object` udostępnia elementy związane z klasą.

Przed kolejną lekcją spróbuj samodzielnie wyjaśnić działanie wypożyczalni i wykonać zadanie z szafkami. Nie musisz zapamiętać całej składni na pamięć. Ważne, żeby rozumieć, dlaczego ograniczamy dostęp i jakie korzyści daje wspólna umowa.

---

## 17. Odpowiedzi i przykładowe rozwiązania

### Zadanie 1 — skarbonka

```kotlin-run
class Skarbonka {
    private val monety = 10

    fun pokazMonety() {
        println("Monety: $monety")
    }
}

fun main() {
    val skarbonka = Skarbonka()
    skarbonka.pokazMonety()
}
```

Wynik:

```text
Monety: 10
```

### Zadanie 2 — termometr

```kotlin-run
class Termometr {
    var temperatura = 20
        private set

    fun podnies() {
        temperatura++
    }
}

fun main() {
    val termometr = Termometr()
    termometr.podnies()
    termometr.podnies()
    println(termometr.temperatura)
}
```

Wynik:

```text
22
```

### Zadanie 3 — zamówienie

```kotlin-run
class Zamowienie(var sztuki: Int, val cena: Int) {
    val razem: Int
        get() = sztuki * cena
}

fun main() {
    val zamowienie = Zamowienie(3, 6)
    println(zamowienie.razem)
    zamowienie.sztuki = 5
    println(zamowienie.razem)
}
```

Wynik:

```text
18
30
```

### Zadanie 4 — poprawiony setter

```kotlin-run
class Glosnik {
    var glosnosc = 5
        set(nowa) {
            if (nowa in 0..10) {
                field = nowa
            }
        }
}

fun main() {
    val glosnik = Glosnik()
    glosnik.glosnosc = 8
    println(glosnik.glosnosc)
    glosnik.glosnosc = 15
    println(glosnik.glosnosc)
}
```

Wynik:

```text
8
8
```

Przypisanie do `field` nie wywołuje ponownie settera. Liczba 15 jest poza dozwolonym zakresem.

### Zadanie 5 — powiadomienia

```kotlin-run
interface Powiadomienie {
    fun tresc(): String
}

class Email(val tekst: String) : Powiadomienie {
    override fun tresc(): String = "E-mail: $tekst"
}

class Sms(val tekst: String) : Powiadomienie {
    override fun tresc(): String = "SMS: $tekst"
}

fun pokaz(p: Powiadomienie) {
    println(p.tresc())
}

fun main() {
    pokaz(Email("Witaj"))
    pokaz(Sms("Witaj"))
}
```

Wynik:

```text
E-mail: Witaj
SMS: Witaj
```

### Zadanie 6 — przewidywanie wyniku

```text
true
2
2
```

Obie nazwy wskazują tę samą instancję `Punkty`. Dwa wywołania `dodaj()` zmieniają wspólny licznik.

### Zadanie 7 — kontrolowane tworzenie kodu

```kotlin-run
class Kod private constructor(val tekst: String) {
    companion object {
        fun utworz(tekst: String): Kod? {
            val czysty = tekst.trim()
            if (czysty.length != 4) {
                return null
            }
            return Kod(czysty)
        }
    }
}

fun main() {
    println(Kod.utworz("ABCD")?.tekst)
    println(Kod.utworz("AB")?.tekst)
    println(Kod.utworz("  WXYZ  ")?.tekst)
}
```

Wynik:

```text
ABCD
null
WXYZ
```

### Zadanie 8 — projekt: szafki na basenie

```kotlin-run
interface Rezerwowalny {
    fun zarezerwuj(): Boolean
    fun zwolnij(): Boolean
}

object ZasadyBasenu {
    const val MAX_NUMER = 20
}

class Szafka private constructor(val numer: Int) : Rezerwowalny {
    var zajeta = false
        private set

    val status: String
        get() = if (zajeta) "zajęta" else "wolna"

    override fun zarezerwuj(): Boolean {
        if (zajeta) {
            return false
        }
        zajeta = true
        return true
    }

    override fun zwolnij(): Boolean {
        if (!zajeta) {
            return false
        }
        zajeta = false
        return true
    }

    companion object {
        fun utworz(numer: Int): Szafka? {
            if (numer !in 1..ZasadyBasenu.MAX_NUMER) {
                return null
            }
            return Szafka(numer)
        }
    }
}

fun main() {
    val pierwsza = Szafka.utworz(3) ?: return
    val druga = Szafka.utworz(7) ?: return

    println(pierwsza.zarezerwuj())
    println(pierwsza.zarezerwuj())
    println("${pierwsza.numer}: ${pierwsza.status}")
    println("${druga.numer}: ${druga.status}")
    println(pierwsza.zwolnij())
    println(pierwsza.zwolnij())
    println(Szafka.utworz(21))
}
```

Wynik:

```text
true
false
3: zajęta
7: wolna
true
false
null
```

Wyniki pokazują, że obie szafki mają niezależny stan, powtórzone operacje są odrzucane, a niepoprawny numer nie prowadzi do utworzenia obiektu. Jeżeli chcesz sprawdzić końcowy status pierwszej szafki, odczytaj go po dwóch próbach zwolnienia — powinna być wolna.

### Mini-test — odpowiedzi

1. Pozwala uporządkować dostęp do wnętrza obiektu i chronić jego stan przed niepoprawnymi zmianami.
2. Prywatnej właściwości nie odczytamy ani nie zmienimy bezpośrednio poza klasą. Przy publicznej właściwości z `private set` odczyt jest dostępny, a bezpośrednia zmiana nie.
3. Nie. `val` udostępnia odczyt, nie posiada settera.
4. Getter może obliczać wynik na podstawie innych, zmieniających się danych.
5. `field` to pole przechowujące wartość właściwości. Przypisanie przez nazwę właściwości wywołałoby setter ponownie.
6. Określa wspólną umowę dotyczącą dostępnych właściwości lub funkcji. Może też dostarczać domyślne implementacje.
7. Informuje, że metoda realizuje lub zastępuje deklarację odziedziczoną z interfejsu.
8. Tak. Nazwy interfejsów rozdzielamy przecinkami.
9. Jedną. Kolejne odwołania wskazują tę samą instancję deklaracji `object` w tym programie.
10. Ponieważ funkcja należy do obiektu towarzyszącego klasy `Profil`, a nie do konkretnego profilu.

---

## Dodatkowe źródła (dla chętnych)

- [Kotlin — właściwości, gettery i settery](https://kotlinlang.org/docs/properties.html)
- [Kotlin — modyfikatory widoczności](https://kotlinlang.org/docs/visibility-modifiers.html)
- [Kotlin — interfejsy](https://kotlinlang.org/docs/interfaces.html)
- [Kotlin — deklaracje obiektów i obiekty towarzyszące](https://kotlinlang.org/docs/object-declarations.html)

**Koniec lekcji 2 (10). Następna: Poziom II — Lekcja 3 (11) — Dziedziczenie, kompozycja i modelowanie stanów.**
