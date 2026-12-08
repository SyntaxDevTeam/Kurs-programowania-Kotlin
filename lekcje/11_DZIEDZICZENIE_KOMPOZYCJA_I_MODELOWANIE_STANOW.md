# Poziom II — Lekcja 3 (11) — Dziedziczenie, kompozycja i modelowanie stanów

**Poziom:** II — Programowanie obiektowe  
**Lekcja:** 3 z 5 w Poziomie II (11 z 36 w całym kursie)  
**Temat:** `open`, `override`, `super`, klasy abstrakcyjne, kompozycja, `enum class` i wprowadzenie do `sealed class`  
**Czas:** około 120–150 minut (z ćwiczeniami i mini-projektem; materiał można podzielić na dwa spotkania)  
**Potrzebujesz:** IntelliJ IDEA i działający projekt Kotlin/JVM lub edytor kursu  
**Wymagana wiedza:** lekcje 1–10, szczególnie klasy, konstruktory, metody, interfejsy, `private set`, `object`, `data class`, `when` i `null`

---

> Pełne programy i gotowe rozwiązania mają oznaczenie `kotlin-run`. Uruchamiaj je pojedynczo. Kod do przewidywania wyniku, naprawy lub uzupełnienia ma oznaczenie `kotlin`. Odpowiedzi są na końcu.
>
> Nadal uczymy się samego Kotlina, bez API Minecrafta. Nie potrzebujesz żadnych dodatkowych bibliotek. W tej lekcji poznajemy podstawy klas zamkniętych (`sealed`), bez zaawansowanego projektowania hierarchii.

## 1. Kiedy klasy mają ze sobą coś wspólnego?

Wiesz już, że klasa może przechowywać dane i udostępniać metody. W poprzedniej lekcji poznaliśmy także interfejsy, dzięki którym różne klasy mogą przestrzegać wspólnej umowy.

Wyobraź sobie teraz program opisujący środki transportu. Rower i autobus mają swoje nazwy, oba mogą się poruszać, ale każdy robi to trochę inaczej. Możemy napisać dwie niezależne klasy. Jeżeli jednak mają wspólne cechy, czasem warto wydzielić je do jednej klasy, z której pozostałe będą korzystać przez **dziedziczenie**.

Nie zawsze jednak dziedziczenie jest dobrym wyborem. Rower ma dzwonek, ale nie jest dzwonkiem. W takiej sytuacji użyjemy **kompozycji**, czyli łączenia obiektów.

Dowiemy się także, jak zapisywać ograniczony zestaw możliwości. Przesyłka może czekać na wysłanie, być w drodze albo zostać dostarczona. Nie chcemy przypadkowo wpisać stanu „w drdze”. Kotlin ma specjalne rodzaje klas ułatwiające modelowanie takich sytuacji.

Po tej lekcji potrafisz:

- utworzyć klasę dziedziczącą po innej klasie i przekazać dane do jej konstruktora;
- rozróżnić odziedziczoną metodę od metody nadpisanej przez `override`;
- wywołać implementację klasy bazowej za pomocą `super`;
- wyjaśnić, kiedy wykorzystać interfejs, dziedziczenie lub kompozycję;
- utworzyć typ wyliczeniowy `enum class` i użyć go w `when`;
- rozróżniać wyniki operacji z dodatkowymi danymi za pomocą `sealed class`;
- wykorzystać te konstrukcje w prostym systemie obsługi przesyłek.

## 2. Dziedziczenie — klasa bazowa i klasa pochodna

**Dziedziczenie** pozwala utworzyć klasę na podstawie innej klasy. Klasę, po której dziedziczymy, nazywamy klasą bazową (lub nadklasą). Nowa klasa jest klasą pochodną (lub podklasą).

```kotlin-run
open class Pojazd(val nazwa: String) {
    fun przedstawSie() {
        println("Pojazd: $nazwa")
    }
}

class Rower(nazwa: String) : Pojazd(nazwa)

fun main() {
    val rower = Rower("Miejski")
    rower.przedstawSie()
}
```

Wynik:

```text
Pojazd: Miejski
```

Przeczytajmy kod krok po kroku:

1. `open class Pojazd` tworzy klasę, po której można dziedziczyć. Zwykłe klasy Kotlina są domyślnie zamknięte na dziedziczenie (`final`).
2. `val nazwa: String` w konstruktorze klasy `Pojazd` tworzy właściwość należącą do każdego pojazdu.
3. Dwukropek w `class Rower(nazwa: String) : Pojazd(nazwa)` wskazuje klasę bazową. Zapis `Pojazd(nazwa)` przekazuje nazwę do jej konstruktora.
4. Konstruktor `Rower` przyjmuje parametr `nazwa`, ale nie tworzy drugiej właściwości o tej samej nazwie. Właściwość już istnieje w klasie `Pojazd`.
5. Obiekt `rower` może wywołać dostępną metodę `przedstawSie()`, chociaż nie zapisaliśmy jej ponownie w klasie `Rower`.

Nie tworzymy tutaj osobnego obiektu pojazdu obok roweru. Tworzymy jeden obiekt typu `Rower`, który jest również pojazdem i zawiera odziedziczoną część klasy bazowej.

### Dlaczego potrzebujemy open?

Poniższy fragment jest celowo błędny:

```kotlin
class Pojazd
class Rower : Pojazd()
```

Kompilator nie pozwoli dziedziczyć po zwykłej klasie `Pojazd`. Jeżeli świadomie projektujesz klasę przeznaczoną do rozszerzania, oznacz ją przez `open` (lub zastosuj odpowiedni rodzaj klasy, który poznamy później w tej lekcji).

Nie dodawaj `open` do wszystkich klas tylko na wszelki wypadek. Większość klas może pozostać zamknięta na dziedziczenie.

## 3. Własne właściwości i metody klasy pochodnej

Klasa pochodna może korzystać ze wspólnych elementów i jednocześnie dodawać własne.

```kotlin-run
open class Pojazd(val nazwa: String) {
    fun przedstawSie() {
        println("Pojazd: $nazwa")
    }
}

class Autobus(nazwa: String, val miejsca: Int) : Pojazd(nazwa) {
    fun pokazMiejsca() {
        println("Liczba miejsc: $miejsca")
    }
}

fun main() {
    val autobus = Autobus("Linia 12", 40)
    autobus.przedstawSie()
    autobus.pokazMiejsca()
}
```

Wynik:

```text
Pojazd: Linia 12
Liczba miejsc: 40
```

Autobus otrzymuje nazwę i metodę `przedstawSie()` z klasy bazowej. Dodatkowo ma własną właściwość `miejsca` i metodę `pokazMiejsca()`.

W Kotlinie klasa może bezpośrednio dziedziczyć tylko po jednej klasie, ale może implementować wiele interfejsów, jak w poprzedniej lekcji.

### Widoczność w klasie pochodnej

W poprzedniej lekcji poznaliśmy słowo `protected`. W klasie oznacza ono, że element jest dostępny wewnątrz tej klasy i jej klas pochodnych, ale nie z dowolnego miejsca programu.

```kotlin-run
open class Pojazd(val nazwa: String) {
    private val numerSerwisowy = 123

    protected fun opis() = "Pojazd: $nazwa"

    fun pokazNumerSerwisowy() {
        println("Numer: $numerSerwisowy")
    }
}

class Rower(nazwa: String) : Pojazd(nazwa) {
    fun pokazOpis() {
        println(opis())
    }
}

fun main() {
    val rower = Rower("Miejski")
    rower.pokazOpis()
    rower.pokazNumerSerwisowy()
}
```

Wynik:

```text
Pojazd: Miejski
Numer: 123
```

`Rower` może wywołać chronioną metodę `opis()`, ale nie może bezpośrednio odczytać prywatnego `numerSerwisowy`. Funkcja `main()` nie może bezpośrednio wywołać `opis()`. Nadal może skorzystać z publicznych metod, które świadomie udostępniliśmy.

Dziedziczenie nie znosi enkapsulacji.

## 4. Override — zmieniamy sposób działania metody

Każdy pojazd może się poruszać, lecz rower i autobus robią to na swój sposób. W klasie bazowej możemy zapisać ogólne zachowanie, a w klasach pochodnych je dostosować.

```kotlin-run
open class Pojazd(val nazwa: String) {
    open fun rusz() {
        println("$nazwa rusza.")
    }
}

class Rower(nazwa: String) : Pojazd(nazwa) {
    override fun rusz() {
        println("$nazwa rusza dzięki pedałowaniu.")
    }
}

fun main() {
    val pojazd = Pojazd("Pojazd testowy")
    val rower = Rower("Rower miejski")

    pojazd.rusz()
    rower.rusz()
}
```

Wynik:

```text
Pojazd testowy rusza.
Rower miejski rusza dzięki pedałowaniu.
```

Słowo `open` przed funkcją oznacza, że jej implementację można nadpisać. Samo `open` przed nazwą klasy nie wystarcza — zwykła metoda tej klasy nadal nie pozwala na nadpisanie.

Słowo `override` informuje, że metoda zastępuje odpowiednią metodę odziedziczoną. Nie tworzymy niezależnej funkcji o przypadkowo podobnej nazwie.

Jeżeli klasa pochodna nie nadpisze metody, użyje odziedziczonej implementacji. Jeżeli ją nadpisze, wykonywana będzie nowa implementacja.

> Metoda oznaczona `override` może być dalej nadpisywana, o ile nie zamkniemy tej możliwości przez `final override`. Klasa pochodna również musi zezwalać na dalsze dziedziczenie. Na dziś wystarczy znać podstawowe znaczenie `override`.

### Właściwości też mogą być nadpisywane

```kotlin-run
open class Pojazd {
    open val liczbaKol = 0
}

class Rower : Pojazd() {
    override val liczbaKol = 2
}

fun main() {
    println(Rower().liczbaKol)
}
```

Wynik:

```text
2
```

Tutaj nadpisujemy właściwość, a nie metodę. W prostych modelach lepiej czasem przekazać liczbę kół do konstruktora zamiast nadpisywać właściwość. Nie każde zróżnicowanie danych wymaga `override`.

## 5. Super — korzystamy z zachowania klasy bazowej

Nadpisanie metody nie oznacza, że musimy rezygnować z jej poprzedniego zachowania. Za pomocą `super` możemy je wywołać i dodać własne instrukcje.

```kotlin-run
open class Pojazd(val nazwa: String) {
    open fun rusz() {
        println("$nazwa rusza.")
    }
}

class Autobus(nazwa: String) : Pojazd(nazwa) {
    override fun rusz() {
        println("Zamykam drzwi.")
        super.rusz()
        println("Rozpoczynam przejazd.")
    }
}

fun main() {
    val autobus = Autobus("Linia 12")
    autobus.rusz()
}
```

Wynik:

```text
Zamykam drzwi.
Linia 12 rusza.
Rozpoczynam przejazd.
```

`super.rusz()` wywołuje tutaj metodę klasy `Pojazd`. Zwróć uwagę na kolejność: najpierw instrukcja zamknięcia drzwi, potem wspólna instrukcja, a na końcu komunikat o przejeździe.

Jeżeli zamiast `super.rusz()` wywołasz wewnątrz tej metody samo `rusz()`, metoda zacznie ponownie wywoływać samą siebie. Bez warunku kończącego może to doprowadzić do błędu podczas działania programu.

`this` z lekcji 9 wskazuje bieżący obiekt. `super` umożliwia odwołanie się do odziedziczonej implementacji. Nie jest drugim obiektem.

## 6. Polimorfizm — jeden wspólny typ, różne zachowania

W poprzedniej lekcji widzieliśmy, że różne klasy mogą realizować ten sam interfejs. Podobnie możemy traktować obiekty klas pochodnych jako obiekty wspólnego typu bazowego.

```kotlin-run
open class Pojazd(val nazwa: String) {
    open fun rusz() {
        println("$nazwa rusza.")
    }
}

class Rower(nazwa: String) : Pojazd(nazwa) {
    override fun rusz() {
        println("$nazwa: pedałuję.")
    }
}

class Autobus(nazwa: String) : Pojazd(nazwa) {
    override fun rusz() {
        println("$nazwa: jadę z pasażerami.")
    }
}

fun main() {
    val pojazdy: List<Pojazd> = listOf(
        Rower("Miejski"),
        Autobus("Linia 12"),
        Pojazd("Testowy")
    )

    for (pojazd in pojazdy) {
        pojazd.rusz()
    }
}
```

Wynik:

```text
Miejski: pedałuję.
Linia 12: jadę z pasażerami.
Testowy rusza.
```

Każdy element listy jest pojazdem. Kotlin wykonuje metodę odpowiednią dla rzeczywistego obiektu. Nie potrzebujemy osobnego warunku dla każdego rodzaju pojazdu.

To przykład **polimorfizmu**: korzystamy ze wspólnego typu, a różne obiekty zachowują się zgodnie z własnymi implementacjami.

Jeśli zmienna ma typ `Pojazd`, możemy bez dodatkowych sprawdzeń wywoływać elementy udostępnione przez ten typ. Nie mamy od razu dostępu do metod istniejących wyłącznie w `Autobus`. Takie ograniczenie pozwala funkcjom korzystać ze wspólnej umowy bez znajomości szczegółów każdego rodzaju obiektu.

## 7. Klasa abstrakcyjna — wspólny opis, niegotowy egzemplarz

Czasami klasa bazowa jest tylko ogólnym opisem. Nie chcemy tworzyć zwykłego obiektu typu „figura”, ponieważ nie wiemy, jaki kształt i pole miałaby taka figura.

Służy do tego `abstract class`.

```kotlin-run
abstract class Figura(val nazwa: String) {
    abstract fun pole(): Int

    fun pokazPole() {
        println("$nazwa: ${pole()}")
    }
}

class Prostokat(val szerokosc: Int, val wysokosc: Int) : Figura("Prostokąt") {
    override fun pole(): Int {
        return szerokosc * wysokosc
    }
}

class Kwadrat(val bok: Int) : Figura("Kwadrat") {
    override fun pole(): Int {
        return bok * bok
    }
}

fun main() {
    val figury: List<Figura> = listOf(Prostokat(3, 5), Kwadrat(4))
    for (figura in figury) {
        figura.pokazPole()
    }
}
```

Wynik:

```text
Prostokąt: 15
Kwadrat: 16
```

- Nie można bezpośrednio utworzyć `Figura("Dowolna")`.
- `abstract fun pole(): Int` nie ma ciała. Konkretne klasy muszą zapewnić implementację tej metody, jeśli nie jest już odziedziczona.
- `pokazPole()` jest gotową metodą, wspólną dla figur.
- Klasa abstrakcyjna może mieć konstruktor, właściwości, gotowe metody i metody abstrakcyjne. Nie trzeba dodatkowo oznaczać jej przez `open`.

To uproszczone modele figur o dodatnich, całkowitych wymiarach. W prawdziwym programie należałoby również sprawdzać poprawność wymiarów i zakres wyników.

### Kolejność tworzenia obiektu

```kotlin-run
open class Urzadzenie(val nazwa: String) {
    init {
        println("Tworzę urządzenie: $nazwa")
    }
}

class Drukarka(nazwa: String) : Urzadzenie(nazwa) {
    init {
        println("Przygotowuję drukarkę.")
    }
}

fun main() {
    Drukarka("Biurkowa")
}
```

Wynik:

```text
Tworzę urządzenie: Biurkowa
Przygotowuję drukarkę.
```

Klasa bazowa jest inicjalizowana przed częścią klasy pochodnej. Dlatego nie wywołuj nadpisywalnych metod i getterów z konstruktora lub bloku `init` klasy bazowej. Ich implementacja w klasie pochodnej może próbować skorzystać z właściwości, które nie zostały jeszcze przygotowane.

## 8. Kompozycja — obiekt składa się z innych obiektów

Rower jest pojazdem. Ale czy rower jest dzwonkiem? Nie — rower **ma** dzwonek.

Nie musimy dziedziczyć po klasie `Dzwonek`, żeby rower mógł dzwonić. Możemy przechowywać obiekt dzwonka wewnątrz roweru i korzystać z jego metod.

```kotlin-run
class Dzwonek {
    fun zadzwon() {
        println("Dzyń, dzyń!")
    }
}

class Rower(val nazwa: String) {
    private val dzwonek = Dzwonek()

    fun ostrzez() {
        println("$nazwa ostrzega:")
        dzwonek.zadzwon()
    }
}

fun main() {
    val rower = Rower("Miejski")
    rower.ostrzez()
}
```

Wynik:

```text
Miejski ostrzega:
Dzyń, dzyń!
```

W tym przykładzie `Rower` posiada prywatny obiekt `Dzwonek`. Metoda roweru korzysta z jego funkcji. Nie ma potrzeby dziedziczenia.

Kompozycja pozwala budować większe obiekty z mniejszych części, które mają własne zadania. Dzięki temu klasa roweru nie musi znać szczegółów działania dzwonka.

### Przekazujemy część do konstruktora

W poprzednim przykładzie rower sam tworzył dzwonek. Możemy też przekazać gotową część do konstruktora. W szerszym znaczeniu nadal jest to budowanie zachowania przez łączenie obiektów, choć przekazana część może być współdzielona i mieć własny cykl życia.

```kotlin-run
interface Powiadamiacz {
    fun wyslij(tresc: String)
}

class PowiadomienieKonsolowe : Powiadamiacz {
    override fun wyslij(tresc: String) {
        println("Konsola: $tresc")
    }
}

class PowiadomienieTestowe : Powiadamiacz {
    override fun wyslij(tresc: String) {
        println("Test: $tresc")
    }
}

class Przypomnienie(private val powiadamiacz: Powiadamiacz) {
    fun przypomnij() {
        powiadamiacz.wyslij("Czas na naukę!")
    }
}

fun main() {
    val zwykle = Przypomnienie(PowiadomienieKonsolowe())
    val testowe = Przypomnienie(PowiadomienieTestowe())

    zwykle.przypomnij()
    testowe.przypomnij()
}
```

Wynik:

```text
Konsola: Czas na naukę!
Test: Czas na naukę!
```

`Przypomnienie` korzysta z interfejsu poznanego w lekcji 10. Nie musi dziedziczyć po powiadamiaczu. Nie musi też wiedzieć, jak konkretnie wiadomość zostanie obsłużona. Obie implementacje tylko wypisują tekst — nie wysyłają rzeczywistych powiadomień.

### Jak dokonać wyboru?

| Pytanie | Zwykle odpowiedni wybór |
|---|---|
| Czy obiekt naprawdę jest rodzajem innego obiektu i może go zastąpić bez łamania jego zasad? | Dziedziczenie |
| Czy obiekt ma inną część lub korzysta z jej pracy? | Kompozycja / współpraca obiektów |
| Czy różne klasy mają spełniać wspólną umowę, mimo że nie muszą mieć wspólnej klasy bazowej? | Interfejs |

Nie używaj dziedziczenia tylko dlatego, że chcesz skopiować jedną metodę. Jeżeli wystarczy przekazać inny obiekt albo wywołać funkcję, prostsze rozwiązanie jest często lepsze.

## 9. Enum class — ograniczony zestaw możliwości

Wyobraź sobie przesyłkę. Przewidujemy trzy stany: oczekuje, w drodze i dostarczona. Moglibyśmy używać tekstu, ale wtedy literówka lub dowolny inny napis nadal byłby poprawnym `String`.

Kotlin oferuje `enum class`, czyli typ wyliczeniowy. Pozwala określić skończony zestaw nazwanych wartości.

```kotlin-run
enum class StatusPrzesylki {
    OCZEKUJE,
    W_DRODZE,
    DOSTARCZONA
}

fun main() {
    var status = StatusPrzesylki.OCZEKUJE
    println(status)

    status = StatusPrzesylki.W_DRODZE
    println(status)
}
```

Wynik:

```text
OCZEKUJE
W_DRODZE
```

Każda pozycja jest jedną z nazwanych wartości typu `StatusPrzesylki`. Przyjęto zwyczaj zapisywania nazw wartości wielkimi literami. Nie są to napisy. Nie można przypisać do zmiennej `status` tekstu `"w drdze"` ani nieistniejącej wartości `StatusPrzesylki.ZGUBIONA`.

Właściwość typu wyliczeniowego nadal może być `val` lub `var`. Samo `enum class` ogranicza możliwe wartości, ale nie ustala zasad przechodzenia pomiędzy nimi. Do tego potrzebna będzie logika w klasie przesyłki.

### Czytelne wyświetlanie stanów przez when

```kotlin-run
enum class StatusPrzesylki {
    OCZEKUJE, W_DRODZE, DOSTARCZONA
}

fun opisStatusu(status: StatusPrzesylki): String {
    return when (status) {
        StatusPrzesylki.OCZEKUJE -> "Czeka na wysłanie"
        StatusPrzesylki.W_DRODZE -> "Jest w drodze"
        StatusPrzesylki.DOSTARCZONA -> "Dotarła do odbiorcy"
    }
}

fun main() {
    println(opisStatusu(StatusPrzesylki.W_DRODZE))
}
```

Wynik:

```text
Jest w drodze
```

Używamy `when` jako wyrażenia zwracającego tekst. Kotlin zna wszystkie wartości tego typu, dlatego nie trzeba dopisywać `else`, gdy uwzględnimy każdą z nich. Jeżeli dodamy kolejny status, kompilator przypomni nam o uzupełnieniu tego wyrażenia.

### Enum może przechowywać dodatkową informację

```kotlin-run
enum class Priorytet(val opis: String) {
    NISKI("Może poczekać"),
    NORMALNY("Zwykła kolejność"),
    WYSOKI("Zrób najpierw")
}

fun main() {
    for (priorytet in Priorytet.entries) {
        println("${priorytet.name}: ${priorytet.opis}")
    }
}
```

Wynik:

```text
NISKI: Może poczekać
NORMALNY: Zwykła kolejność
WYSOKI: Zrób najpierw
```

Każda wartość ma opis przekazany do konstruktora. Właściwość `name` udostępnia jej nazwę, a `entries` wszystkie wartości danego typu (dostępne od Kotlina 1.9). Możesz przejść przez nie zwykłą pętlą `for`.

Nie opieraj zasad programu na kolejności deklaracji wartości ani na ich numerach. Używaj konkretnych nazw, ponieważ kolejność może się później zmienić.

## 10. Sealed class — znane rodzaje wyników z różnymi danymi

Typ wyliczeniowy sprawdza się, gdy potrzebujemy określonej listy wartości. Ale co, gdy wynik operacji może mieć różny kształt?

Wyobraź sobie wyszukiwanie przesyłki. Możemy ją znaleźć — wtedy chcemy podać jej numer. Możemy nie znaleźć żadnej przesyłki. Możemy również otrzymać niepoprawne dane i chcieć podać przyczynę.

Jedna wartość `Boolean` nie wystarczy do opisania tych trzech sytuacji. `String` pozwoliłby zapisać dowolny komunikat, ale nie rozróżniałby w czytelny sposób rodzajów wyniku.

W Kotlinie można zastosować `sealed class`, czyli klasę zamkniętą, której bezpośrednie podtypy są kontrolowane przez język.

```kotlin-run
sealed class WynikWyszukiwania {
    data class Znaleziono(val numer: String) : WynikWyszukiwania()
    object Brak : WynikWyszukiwania()
    data class Blad(val powod: String) : WynikWyszukiwania()
}

fun opisz(wynik: WynikWyszukiwania): String {
    return when (wynik) {
        is WynikWyszukiwania.Znaleziono -> "Znaleziono: ${wynik.numer}"
        WynikWyszukiwania.Brak -> "Nie znaleziono przesyłki"
        is WynikWyszukiwania.Blad -> "Błąd: ${wynik.powod}"
    }
}

fun main() {
    println(opisz(WynikWyszukiwania.Znaleziono("P101")))
    println(opisz(WynikWyszukiwania.Brak))
    println(opisz(WynikWyszukiwania.Blad("Pusty numer")))
}
```

Wynik:

```text
Znaleziono: P101
Nie znaleziono przesyłki
Błąd: Pusty numer
```

Przeanalizujmy tę nową konstrukcję powoli.

1. `WynikWyszukiwania` to wspólny typ. Nie tworzymy jego bezpośredniej instancji.
2. `Znaleziono` i `Blad` to klasy danych. Każda instancja może przechowywać własny numer lub powód.
3. `Brak` to pojedynczy obiekt — nie potrzebuje dodatkowych informacji. Pamiętasz deklarację `object` z poprzedniej lekcji? Tutaj ją wykorzystujemy.
4. Wszystkie trzy rodzaje należą do wspólnego typu `WynikWyszukiwania`.
5. `is` sprawdza, czy obiekt należy do danego typu. Po tym sprawdzeniu Kotlin rozpoznaje właściwy typ i pozwala odczytać jego właściwości (smart cast).
6. W przypadku `Brak` porównujemy wynik z konkretnym pojedynczym obiektem, więc nie potrzebujemy `is`.

W naszym przykładzie `when` uwzględnia wszystkie możliwe rodzaje wyniku. Nie potrzeba `else`.

> Dokładniej: bezpośrednie podklasy `sealed class` muszą być deklarowane w tym samym module i pakiecie oraz mieć odpowiednią nazwę. Nie muszą być zapisane wewnątrz jednej klasy ani jednego pliku. Tu umieszczamy je razem, żeby kod był czytelny. Wszystkie nasze warianty są zamknięte na dalsze dziedziczenie, więc zestaw przypadków jest jasny.

### Funkcja, która faktycznie zwraca różne wyniki

```kotlin-run
sealed class WynikWyszukiwania {
    data class Znaleziono(val numer: String) : WynikWyszukiwania()
    object Brak : WynikWyszukiwania()
    data class Blad(val powod: String) : WynikWyszukiwania()
}

fun szukaj(numer: String, numery: List<String>): WynikWyszukiwania {
    if (numer.isBlank()) {
        return WynikWyszukiwania.Blad("Pusty numer")
    }
    if (numer in numery) {
        return WynikWyszukiwania.Znaleziono(numer)
    }
    return WynikWyszukiwania.Brak
}

fun main() {
    val numery = listOf("P101", "P102")

    for (numer in listOf("P101", "P999", "")) {
        when (val wynik = szukaj(numer, numery)) {
            is WynikWyszukiwania.Znaleziono -> println("Znaleziono: ${wynik.numer}")
            WynikWyszukiwania.Brak -> println("Brak przesyłki")
            is WynikWyszukiwania.Blad -> println("Błąd: ${wynik.powod}")
        }
    }
}
```

Wynik:

```text
Znaleziono: P101
Brak przesyłki
Błąd: Pusty numer
```

Funkcja `isBlank()` zwraca `true` dla pustego tekstu lub tekstu składającego się wyłącznie z białych znaków. Funkcja `szukaj()` ma jeden typ zwracany, ale może zwrócić różne należące do niego obiekty.

Zapis `when (val wynik = ...)` tworzy lokalną wartość, której można używać w gałęziach `when`. Równie dobrze możemy wcześniej zapisać `val wynik = szukaj(...)`, a następnie użyć `when (wynik)`.

### Enum czy sealed?

| Sytuacja | Wybór |
|---|---|
| Trzy z góry znane statusy przesyłki | `enum class` |
| Wynik z numerem przesyłki, brak wyniku lub błąd z powodem | `sealed class` |
| Kilka ustalonych priorytetów z przypisanymi opisami | `enum class` |
| Różne rodzaje odpowiedzi, z których każdy może mieć własne dane | `sealed class` |

Enum może mieć właściwości, ale każda jego wartość jest z góry ustaloną instancją. Nie tworzymy nowej wartości typu `Priorytet` z innym opisem w trakcie działania programu. Klasy danych wewnątrz `sealed class` możemy tworzyć wielokrotnie, z różnymi danymi.

Jeżeli potrzebujesz wyłącznie odpowiedzi „udało się” lub „nie udało się”, `Boolean` może być całkowicie wystarczający. Nie komplikuj kodu bez powodu.

## 11. Mini-projekt — obsługa przesyłek

Zbudujemy niewielki program, który przygotowuje przesyłki zwykłe i ekspresowe, oblicza ich koszt oraz kontroluje zmianę statusu. To wyłącznie przykład edukacyjny, nie rzeczywisty cennik przewoźnika.

Przyjmujemy następujące zasady:

- przesyłka zwykła kosztuje 12 zł;
- przesyłka ekspresowa kosztuje 20 zł;
- każda przesyłka początkowo oczekuje na wysłanie;
- wysyłka jest możliwa tylko ze stanu `OCZEKUJE`;
- dostarczenie jest możliwe tylko ze stanu `W_DRODZE`;
- nie wolno dostarczyć przesyłki przed wysłaniem ani wysłać jej ponownie;
- wynik operacji zawiera komunikat o sukcesie lub przyczynę odmowy;
- osobny powiadamiacz wyświetla wynik operacji w konsoli.

Najpierw zastanówmy się, jak podzielić zadania:

| Element | Odpowiedzialność |
|---|---|
| `StatusPrzesylki` | Ograniczony zestaw stanów. |
| `WynikOperacji` | Sukces albo odmowa z własnym opisem. |
| `Przesylka` | Wspólny numer, stan, zasady wysyłki i dostarczenia. |
| `PrzesylkaZwykla`, `PrzesylkaEkspresowa` | Różne koszty, wspólne zasady. |
| `Powiadamiacz` | Umowa dotycząca komunikatów. |
| `ObslugaPrzesylek` | Łączy przesyłkę z powiadamiaczem. |

### Kompletny program

```kotlin-run
enum class StatusPrzesylki {
    OCZEKUJE, W_DRODZE, DOSTARCZONA
}

sealed class WynikOperacji {
    data class Sukces(val komunikat: String) : WynikOperacji()
    data class Odmowa(val powod: String) : WynikOperacji()
}

abstract class Przesylka(val numer: String) {
    var status = StatusPrzesylki.OCZEKUJE
        private set

    abstract fun koszt(): Int

    fun wyslij(): WynikOperacji {
        if (status != StatusPrzesylki.OCZEKUJE) {
            return WynikOperacji.Odmowa("$numer: nie można wysłać ponownie.")
        }
        status = StatusPrzesylki.W_DRODZE
        return WynikOperacji.Sukces("$numer: wysłano.")
    }

    fun dostarcz(): WynikOperacji {
        if (status != StatusPrzesylki.W_DRODZE) {
            return WynikOperacji.Odmowa("$numer: przesyłka nie jest w drodze.")
        }
        status = StatusPrzesylki.DOSTARCZONA
        return WynikOperacji.Sukces("$numer: dostarczono.")
    }
}

class PrzesylkaZwykla(numer: String) : Przesylka(numer) {
    override fun koszt() = 12
}

class PrzesylkaEkspresowa(numer: String) : Przesylka(numer) {
    override fun koszt() = 20
}

interface Powiadamiacz {
    fun wyslij(tresc: String)
}

class PowiadamiaczKonsolowy : Powiadamiacz {
    override fun wyslij(tresc: String) {
        println(tresc)
    }
}

class ObslugaPrzesylek(private val powiadamiacz: Powiadamiacz) {
    fun pokazWynik(wynik: WynikOperacji) {
        val komunikat = when (wynik) {
            is WynikOperacji.Sukces -> "OK: ${wynik.komunikat}"
            is WynikOperacji.Odmowa -> "ODMOWA: ${wynik.powod}"
        }
        powiadamiacz.wyslij(komunikat)
    }

    fun wyslij(przesylka: Przesylka) {
        pokazWynik(przesylka.wyslij())
    }

    fun dostarcz(przesylka: Przesylka) {
        pokazWynik(przesylka.dostarcz())
    }
}

fun main() {
    val zwykla = PrzesylkaZwykla("P101")
    val ekspresowa = PrzesylkaEkspresowa("P102")
    val przesylki: List<Przesylka> = listOf(zwykla, ekspresowa)
    val obsluga = ObslugaPrzesylek(PowiadamiaczKonsolowy())

    var suma = 0
    for (przesylka in przesylki) {
        println("${przesylka.numer}: ${przesylka.koszt()} zł")
        suma += przesylka.koszt()
    }
    println("Łączny koszt: $suma zł")

    obsluga.dostarcz(zwykla)
    obsluga.wyslij(zwykla)
    obsluga.wyslij(zwykla)
    obsluga.dostarcz(zwykla)
    obsluga.wyslij(ekspresowa)

    for (przesylka in przesylki) {
        println("${przesylka.numer}: ${przesylka.status}")
    }
}
```

Wynik:

```text
P101: 12 zł
P102: 20 zł
Łączny koszt: 32 zł
ODMOWA: P101: przesyłka nie jest w drodze.
OK: P101: wysłano.
ODMOWA: P101: nie można wysłać ponownie.
OK: P101: dostarczono.
OK: P102: wysłano.
P101: DOSTARCZONA
P102: W_DRODZE
```

### Prześledź działanie programu

Najpierw tworzymy dwie przesyłki: zwykłą P101 i ekspresową P102. Obie są typu `Przesylka`, więc możemy umieścić je w jednej liście. Wywołanie `koszt()` wybiera implementację odpowiednią dla konkretnego obiektu. Otrzymujemy 12 i 20 zł, czyli łącznie 32 zł.

Właściwość `status` ma `private set` (lekcja 10). Kod poza klasą może ją odczytać, ale nie może dowolnie zmienić. Zmiana następuje wyłącznie przez metody `wyslij()` lub `dostarcz()`, które sprawdzają stan.

Pierwsza próba dostarczenia P101 zostaje odrzucona, bo przesyłka jeszcze oczekuje. Następnie wysyłamy ją poprawnie. Druga próba wysłania zostaje odrzucona i nie zmienia statusu. Dostarczenie jest teraz możliwe. P102 zostaje wysłana, lecz nie dostarczona.

Funkcja `pokazWynik()` rozpoznaje przez `when` sukces lub odmowę. Powiadamiacz konsolowy wypisuje gotowy tekst. Dzięki kompozycji można później wymienić powiadamiacz bez zmieniania klasy `Przesylka`.

**Zauważ:** dziedziczenie nie służy tutaj do przekazywania statusu między różnymi przesyłkami. Każda instancja ma własny stan. Zmiana P101 nie zmienia P102.

To program z gotowymi danymi, bez menu i zapisu do pliku. Celem jest zrozumienie współpracy obiektów. Na końcu kursu będziemy rozwijać większe projekty, ale nie musisz teraz znać ich architektury.

### Samodzielna modyfikacja

Dodaj `obsluga.dostarcz(ekspresowa)` przed ostatnią pętlą i uruchom program ponownie. Obie przesyłki powinny być dostarczone. Spróbuj następnie dostarczyć P102 ponownie: powinna pojawić się odmowa, a stan pozostać bez zmian.

## 12. Typowe błędy początkujących

| Problem | Jak go rozpoznać i naprawić? |
|---|---|
| Nie można dziedziczyć po klasie | Sprawdź, czy klasa bazowa została świadomie oznaczona `open` lub `abstract`. |
| Nie można nadpisać metody | Sprawdź `open` / `abstract` w bazie oraz `override` w podklasie. |
| Brak argumentu konstruktora | Sprawdź, jakie dane trzeba przekazać w zapisie `: KlasaBazowa(...)`. |
| Niedostępny element `private` | Nie próbuj omijać enkapsulacji; użyj właściwej publicznej lub chronionej metody. |
| Metoda wywołuje samą siebie bez końca | Jeżeli zamierzasz wywołać implementację bazową, użyj `super`. |
| `when` nie uwzględnia wszystkich wariantów | Dodaj brakującą gałąź odpowiadającą wartości `enum` lub podtypowi `sealed`. |
| Próba wpisania tekstu do zmiennej typu `enum` | Użyj konkretnej wartości tego typu, nie napisu. |
| Nie można odczytać właściwości konkretnego wariantu wyniku | Sprawdź typ przez `is`, np. w `when`. |
| Stan jednej instancji nie zmienił się po zmianie drugiej | To normalne: różne obiekty mają własne właściwości. |

Jeśli nie wiesz, czy zastosować dziedziczenie, zacznij od pytania „czy to naprawdę jest rodzaj tej klasy?”. Jeżeli odpowiedź brzmi „nie, ale korzysta z niej”, rozważ kompozycję.

## 13. Zadania do samodzielnego wykonania

Wykonuj zadania pojedynczo. Nie musisz odtwarzać przykładów z pamięci — możesz wracać do teorii, ale postaraj się samodzielnie napisać rozwiązanie.

### Zadanie 1 — Pracownik (łatwe)

Utwórz otwartą klasę `Pracownik` z właściwością `imie` i metodą `przedstawSie()`, która wypisuje „Pracownik: ” oraz imię. Utwórz klasę `Sprzedawca` dziedziczącą po `Pracownik`. Przekaż imię „Ola” i wywołaj odziedziczoną metodę.

### Zadanie 2 — Powitanie (łatwe)

Utwórz klasę `Powitanie` z otwartą metodą `pokaz()`, która wypisuje „Dzień dobry”. Klasa `PowitanieWieczorne` ma nadpisać metodę tak, by wyświetlać „Dobry wieczór”. Wywołaj obie metody na dwóch różnych obiektach.

### Zadanie 3 — Przewidź kolejność (łatwe)

Bez uruchamiania programu przewidź wszystkie linie wyniku.

```kotlin
open class Start {
    open fun pokaz() {
        println("B")
    }
}

class StartRozszerzony : Start() {
    override fun pokaz() {
        println("A")
        super.pokaz()
        println("C")
    }
}

fun main() {
    StartRozszerzony().pokaz()
}
```

### Zadanie 4 — Napraw dziedziczenie (średnie)

Poniższy program ma wypisać „Miau”. Popraw deklarację klasy i metod tak, aby można było nadpisać zachowanie.

```kotlin
class Zwierze {
    fun dzwiek() {
        println("Dźwięk")
    }
}

class Kot : Zwierze() {
    fun dzwiek() {
        println("Miau")
    }
}

fun main() {
    Kot().dzwiek()
}
```

### Zadanie 5 — Kompozycja (średnie)

Utwórz klasę `Lampka` z metodą `wlacz()`, która wypisuje „Lampka włączona”. Utwórz klasę `Biurko`, która posiada prywatny obiekt `Lampka`. Metoda `rozpocznijNauke()` ma włączyć lampkę i wypisać „Zaczynam naukę”. Nie używaj dziedziczenia.

### Zadanie 6 — Stan zadania (średnie)

Utwórz `enum class StanZadania` z wartościami `NOWE`, `W_TRAKCIE`, `GOTOWE`. Napisz funkcję zwracającą opisy „Do zrobienia”, „W trakcie pracy” oraz „Zakończone”. Użyj `when` bez `else`, a następnie wypisz opisy wszystkich wartości w pętli.

### Zadanie 7 — Wynik sprawdzania hasła (średnie)

Utwórz `sealed class WynikSprawdzenia` z pojedynczym obiektem `Poprawne` i klasą danych `Niepoprawne(val powod: String)`. Funkcja sprawdzająca ma zwracać sukces, gdy podany tekst ma co najmniej 8 znaków, a w przeciwnym razie odmowę z powodem „Za krótkie hasło”. Wypisz rezultat dla tekstów `"abc"` i `"abcdefgh"` przy użyciu `when`.

To ćwiczenie dotyczące modelowania wyniku, nie kompletny system bezpieczeństwa haseł.

### Zadanie 8 — Projekt zaliczeniowy: wypożyczalnia sprzętu (trudniejsze)

Przygotuj prosty model wypożyczania sprzętu. Połącz wszystkie najważniejsze konstrukcje z tej lekcji.

1. Utwórz `enum class StanSprzetu` z wartościami `DOSTEPNY` i `WYPOZYCZONY`.
2. Utwórz `sealed class WynikWypozyczenia` z klasami danych `Sukces(val komunikat: String)` i `Odmowa(val powod: String)`.
3. Zdefiniuj klasę abstrakcyjną `Sprzet` z nazwą, stanem chronionym przez `private set`, abstrakcyjną metodą `cenaZaDzien()` i metodami `wypozycz()` oraz `oddaj()`. Obie operacje mają kontrolować stan i zwracać wynik odpowiedniego typu.
4. Utwórz `Rower` kosztujący 15 zł dziennie i `Hulajnoga` kosztującą 10 zł dziennie.
5. Dodaj klasę `Raport` z metodą wyświetlającą wynik operacji przez `when`. Klasa `Wypozyczalnia` ma otrzymać obiekt raportu przez konstruktor i używać go do prezentacji wyników, bez dziedziczenia po raporcie.
6. Wypisz ceny sprzętu z listy `List<Sprzet>`. Wypożycz rower, spróbuj wypożyczyć go drugi raz, oddaj rower, spróbuj oddać go ponownie. Na końcu wypożycz hulajnogę i sprawdź stan obu obiektów.

Oczekiwane zachowanie: pierwsze wypożyczenie i pierwszy zwrot roweru się powiodą, powtórne operacje zostaną odrzucone. Rower będzie dostępny, hulajnoga wypożyczona. Program ma działać na gotowych danych, bez menu i zewnętrznych bibliotek.

## 14. Mini-test — sprawdź, czy rozumiesz materiał

1. Czy zwykła klasa Kotlina jest domyślnie otwarta na dziedziczenie?
2. Po co przekazujemy argument w zapisie `class Rower(nazwa: String) : Pojazd(nazwa)`?
3. Czy `open` przy klasie automatycznie pozwala nadpisać każdą jej metodę?
4. Do czego służy `override`?
5. Co robi `super.rusz()` wewnątrz nadpisanej metody?
6. Czy można bezpośrednio utworzyć instancję klasy abstrakcyjnej?
7. Którą relację wybrać, jeżeli rower ma dzwonek, ale nie jest dzwonkiem?
8. Czy zmienna typu `StatusPrzesylki` może przyjąć dowolny napis?
9. Kiedy `when` użyte jako wyrażenie dla `enum class` może nie zawierać `else`?
10. Dlaczego `sealed class` może być wygodniejsze od `enum class`, gdy różne wyniki mają własne dane?

## 15. Podsumowanie

Dziedziczenie pozwala utworzyć bardziej szczegółowy rodzaj istniejącej klasy. `open` umożliwia rozszerzanie, `override` nadpisywanie, a `super` wywołanie odziedziczonej implementacji. Klasa abstrakcyjna może określać wspólne zachowanie bez możliwości tworzenia jej bezpośredniej instancji.

Kompozycja umożliwia współpracę obiektów bez konieczności budowania hierarchii. `enum class` ogranicza zbiór wartości, a `sealed class` pozwala modelować kilka znanych rodzajów wyników, w tym takich, które zawierają różne dane.

Przejdź do kolejnej lekcji, gdy potrafisz samodzielnie wyjaśnić, dlaczego rower jest pojazdem, ale ma dzwonek, oraz kiedy warto użyć `enum` albo `sealed`. Spróbuj też wykonać projekt zaliczeniowy i przewidzieć jego wyniki.

---

## 16. Odpowiedzi i przykładowe rozwiązania

### Zadanie 1 — pracownik

```kotlin-run
open class Pracownik(val imie: String) {
    fun przedstawSie() {
        println("Pracownik: $imie")
    }
}

class Sprzedawca(imie: String) : Pracownik(imie)

fun main() {
    Sprzedawca("Ola").przedstawSie()
}
```

Wynik:

```text
Pracownik: Ola
```

### Zadanie 2 — powitanie

```kotlin-run
open class Powitanie {
    open fun pokaz() {
        println("Dzień dobry")
    }
}

class PowitanieWieczorne : Powitanie() {
    override fun pokaz() {
        println("Dobry wieczór")
    }
}

fun main() {
    Powitanie().pokaz()
    PowitanieWieczorne().pokaz()
}
```

Wynik:

```text
Dzień dobry
Dobry wieczór
```

### Zadanie 3 — kolejność

```text
A
B
C
```

Najpierw wykonuje się instrukcja klasy pochodnej, potem `super.pokaz()` uruchamia metodę bazową. Na końcu kontynuujemy instrukcje klasy pochodnej.

### Zadanie 4 — poprawione dziedziczenie

```kotlin-run
open class Zwierze {
    open fun dzwiek() {
        println("Dźwięk")
    }
}

class Kot : Zwierze() {
    override fun dzwiek() {
        println("Miau")
    }
}

fun main() {
    Kot().dzwiek()
}
```

Wynik:

```text
Miau
```

### Zadanie 5 — kompozycja

```kotlin-run
class Lampka {
    fun wlacz() {
        println("Lampka włączona")
    }
}

class Biurko {
    private val lampka = Lampka()

    fun rozpocznijNauke() {
        lampka.wlacz()
        println("Zaczynam naukę")
    }
}

fun main() {
    Biurko().rozpocznijNauke()
}
```

Wynik:

```text
Lampka włączona
Zaczynam naukę
```

### Zadanie 6 — stan zadania

```kotlin-run
enum class StanZadania {
    NOWE, W_TRAKCIE, GOTOWE
}

fun opisz(stan: StanZadania): String {
    return when (stan) {
        StanZadania.NOWE -> "Do zrobienia"
        StanZadania.W_TRAKCIE -> "W trakcie pracy"
        StanZadania.GOTOWE -> "Zakończone"
    }
}

fun main() {
    for (stan in StanZadania.entries) {
        println(opisz(stan))
    }
}
```

Wynik:

```text
Do zrobienia
W trakcie pracy
Zakończone
```

### Zadanie 7 — wynik sprawdzania

```kotlin-run
sealed class WynikSprawdzenia {
    object Poprawne : WynikSprawdzenia()
    data class Niepoprawne(val powod: String) : WynikSprawdzenia()
}

fun sprawdz(tekst: String): WynikSprawdzenia {
    return if (tekst.length >= 8) {
        WynikSprawdzenia.Poprawne
    } else {
        WynikSprawdzenia.Niepoprawne("Za krótkie hasło")
    }
}

fun main() {
    for (tekst in listOf("abc", "abcdefgh")) {
        when (val wynik = sprawdz(tekst)) {
            WynikSprawdzenia.Poprawne -> println("Poprawne")
            is WynikSprawdzenia.Niepoprawne -> println(wynik.powod)
        }
    }
}
```

Wynik:

```text
Za krótkie hasło
Poprawne
```

### Zadanie 8 — projekt: wypożyczalnia sprzętu

```kotlin-run
enum class StanSprzetu {
    DOSTEPNY, WYPOZYCZONY
}

sealed class WynikWypozyczenia {
    data class Sukces(val komunikat: String) : WynikWypozyczenia()
    data class Odmowa(val powod: String) : WynikWypozyczenia()
}

abstract class Sprzet(val nazwa: String) {
    var stan = StanSprzetu.DOSTEPNY
        private set

    abstract fun cenaZaDzien(): Int

    fun wypozycz(): WynikWypozyczenia {
        if (stan != StanSprzetu.DOSTEPNY) {
            return WynikWypozyczenia.Odmowa("$nazwa: już wypożyczony.")
        }
        stan = StanSprzetu.WYPOZYCZONY
        return WynikWypozyczenia.Sukces("$nazwa: wypożyczono.")
    }

    fun oddaj(): WynikWypozyczenia {
        if (stan != StanSprzetu.WYPOZYCZONY) {
            return WynikWypozyczenia.Odmowa("$nazwa: nie jest wypożyczony.")
        }
        stan = StanSprzetu.DOSTEPNY
        return WynikWypozyczenia.Sukces("$nazwa: oddano.")
    }
}

class Rower : Sprzet("Rower") {
    override fun cenaZaDzien() = 15
}

class Hulajnoga : Sprzet("Hulajnoga") {
    override fun cenaZaDzien() = 10
}

class Raport {
    fun pokaz(wynik: WynikWypozyczenia) {
        when (wynik) {
            is WynikWypozyczenia.Sukces -> println("OK: ${wynik.komunikat}")
            is WynikWypozyczenia.Odmowa -> println("ODMOWA: ${wynik.powod}")
        }
    }
}

class Wypozyczalnia(private val raport: Raport) {
    fun wypozycz(sprzet: Sprzet) {
        raport.pokaz(sprzet.wypozycz())
    }

    fun oddaj(sprzet: Sprzet) {
        raport.pokaz(sprzet.oddaj())
    }
}

fun main() {
    val rower = Rower()
    val hulajnoga = Hulajnoga()
    val sprzety: List<Sprzet> = listOf(rower, hulajnoga)
    val wypozyczalnia = Wypozyczalnia(Raport())

    for (sprzet in sprzety) {
        println("${sprzet.nazwa}: ${sprzet.cenaZaDzien()} zł/dzień")
    }
    wypozyczalnia.wypozycz(rower)
    wypozyczalnia.wypozycz(rower)
    wypozyczalnia.oddaj(rower)
    wypozyczalnia.oddaj(rower)
    wypozyczalnia.wypozycz(hulajnoga)

    for (sprzet in sprzety) {
        println("${sprzet.nazwa}: ${sprzet.stan}")
    }
}
```

Wynik:

```text
Rower: 15 zł/dzień
Hulajnoga: 10 zł/dzień
OK: Rower: wypożyczono.
ODMOWA: Rower: już wypożyczony.
OK: Rower: oddano.
ODMOWA: Rower: nie jest wypożyczony.
OK: Hulajnoga: wypożyczono.
Rower: DOSTEPNY
Hulajnoga: WYPOZYCZONY
```

Klasa `Sprzet` kontroluje stan, podklasy określają cenę, a `Wypozyczalnia` współpracuje z raportem. To ta sama zasada projektowania co w mini-projekcie, wykorzystana w innym zadaniu.

### Mini-test — odpowiedzi

1. Nie. Zwykła klasa jest domyślnie `final`.
2. Aby przekazać dane wymagane przez konstruktor klasy bazowej.
3. Nie. Konkretna metoda musi pozwalać na nadpisanie, np. przez `open` lub `abstract`.
4. Do nadpisywania odziedziczonej deklaracji, np. metody lub właściwości.
5. Wywołuje implementację metody z klasy bazowej.
6. Nie. Tworzymy instancje konkretnych podklas.
7. Kompozycję: rower przechowuje dzwonek i korzysta z niego.
8. Nie. Może przyjąć wyłącznie wartości danego typu wyliczeniowego.
9. Gdy uwzględnia wszystkie wartości tego typu.
10. Ponieważ różne podtypy mogą posiadać różne właściwości, a ich instancje mogą przenosić różne dane, np. numer lub powód błędu.

---

## Dodatkowe źródła (dla chętnych)

- [Kotlin — dziedziczenie](https://kotlinlang.org/docs/inheritance.html)
- [Kotlin — klasy](https://kotlinlang.org/docs/classes.html)
- [Kotlin — interfejsy](https://kotlinlang.org/docs/interfaces.html)
- [Kotlin — klasy wyliczeniowe](https://kotlinlang.org/docs/enum-classes.html)
- [Kotlin — klasy i interfejsy sealed](https://kotlinlang.org/docs/sealed-classes.html)

**Koniec lekcji 3 (11). Następna: Poziom II — Lekcja 4 (12) — Przetwarzanie danych w Kotlinie: lambdy, operacje na kolekcjach, proste generyki, funkcje rozszerzające i wybrane scope functions.**
