# Poziom II — Lekcja 5 (13) — Projekt obiektowy: konsolowy system graczy z zapisem danych

**Poziom:** II — Programowanie obiektowe  
**Lekcja:** 5 z 5 w Poziomie II (13 z 36 w całym kursie)  
**Temat:** projekt aplikacji, modele danych, podział odpowiedzialności, interfejs magazynu danych, walidacja, zapis i odczyt pliku, bezpieczna obsługa błędów oraz testowanie  
**Czas:** około 150–180 minut (teorię i projekt warto podzielić na dwa lub trzy spotkania)  
**Potrzebujesz:** IntelliJ IDEA, działający projekt Kotlin/JVM z wcześniejszych lekcji, osobny katalog testowy z prawem zapisu  
**Wymagana wiedza:** lekcje 1–12, zwłaszcza funkcje, kolekcje, null, wyjątki, klasy, interfejsy, klasy danych, sealed oraz lambdy

---

> Dzisiaj kończymy Poziom II. Nie tworzymy jeszcze pluginu Minecraft ani nie potrzebujemy serwera, bazy SQL lub dodatkowej biblioteki.
>
> Pełne programy i samodzielne rozwiązania oznaczamy jako `kotlin-run`; fragmenty do analizy lub do włączenia do projektu jako `kotlin`. Rozwiązania są na końcu. Uruchamiaj przykłady osobno.
>
> **Ważne:** projekt korzysta z konsoli i systemu plików JVM. Uruchom go w IntelliJ IDEA, w osobnym katalogu. Edytor przeglądarkowy może nie mieć trwałego systemu plików, uprawnień lub obsługi standardowego wejścia. Nie testuj na pliku zawierającym ważne dane. Pełny kod projektu znajdziesz również w [Main.kt](../projekty/13_rejestr_graczy/Main.kt).

## 1. Od małych przykładów do całej aplikacji

Pamiętasz rejestr graczy z lekcji 8? Udało nam się dodawać, wyświetlać, wyszukiwać, aktualizować i usuwać graczy. Przechowywaliśmy ich nicki i punkty w mapie. Wszystko działało, dopóki program był uruchomiony. Po jego zamknięciu rejestr znikał.

Teraz chcemy go rozbudować w dwóch kierunkach. Po pierwsze, zastąpimy prostą parę nick–punkty własnym modelem danych. Po drugie, sprawimy, aby dane można było odczytać po ponownym uruchomieniu programu.

Nie chodzi jednak wyłącznie o dopisanie zapisu do pliku. Zastanowimy się, kto w programie powinien odpowiadać za poszczególne czynności. To właśnie sens ostatnich czterech lekcji: obiekty nie tylko przechowują informacje, lecz współpracują ze sobą zgodnie z określonymi zasadami.

Po ukończeniu tej lekcji będziesz potrafiła:

- opisać małą aplikację przed rozpoczęciem pisania kodu;
- wydzielić klasy odpowiedzialne za dane, operacje, pliki i interakcję z użytkownikiem;
- wykorzystać interfejs, aby logika programu nie zależała bezpośrednio od pliku;
- odczytać i zapisać prosty plik tekstowy w UTF-8;
- walidować dane z konsoli i z pliku;
- wykryć błędny zapis oraz nie nadpisać uszkodzonych danych;
- sprawdzić, czy program zachowuje dane po restarcie;
- samodzielnie rozszerzyć projekt i przetestować nowe funkcje.

Nie próbuj zapamiętać całego końcowego kodu. Najpierw zrozum każdą część osobno, potem połącz je w całość.

## 2. Najpierw wymagania: co ma robić rejestr?

Nasza aplikacja będzie obsługiwać następujące opcje:

| Opcja | Działanie |
|---|---|
| 1 | Dodaj gracza z nickiem i liczbą punktów. |
| 2 | Pokaż wszystkich graczy w kolejności nicków. |
| 3 | Wyszukaj gracza po nicku. |
| 4 | Ustaw nową liczbę punktów istniejącego gracza. |
| 5 | Usuń istniejącego gracza. |
| 6 | Wyświetl łączną liczbę punktów. |
| 0 | Zakończ program. |

Ustalamy także zasady, które obowiązują niezależnie od sposobu wprowadzenia danych:

- Nick ma od 3 do 16 znaków: litery A–Z i a–z, cyfry 0–9 oraz podkreślenie.
- Nicki rozróżniają wielkość liter, podobnie jak w naszym poprzednim rejestrze. To umowne zasady projektu, a nie pełny system tożsamości Minecraft.
- Nie wolno dodać dwóch graczy z identycznym nickiem.
- Punkty są liczbą całkowitą typu `Int` od zera wzwyż.
- Aktualizacja zastępuje punkty, nie dodaje ich do starej wartości.
- Nie można zmienić ani usunąć gracza, którego nie ma.
- Każda udana zmiana zostaje zapisana w pliku `gracze.txt`.
- Brak pliku przy pierwszym uruchomieniu oznacza pusty rejestr. Uszkodzony lub nieczytelny plik nie oznacza pustego rejestru.

**Dlaczego zapisujemy takie zasady przed kodowaniem?** Dzięki nim wiemy, co oznacza poprawny wynik. Jeżeli ktoś ma zero punktów, nie jest to błąd. Jeżeli wpisze minus pięć, powinien otrzymać komunikat i móc kontynuować pracę.

## 3. Model danych — opis jednego gracza

W lekcji 9 poznaliśmy `data class`. Dzisiaj wykorzystamy klasę danych z dwiema właściwościami.

```kotlin-run
data class Gracz(val nick: String, val punkty: Int = 0)

fun main() {
    val alex = Gracz("Alex")
    val nowyAlex = alex.copy(punkty = 20)

    println(alex)
    println(nowyAlex)
}
```

Wynik:

```text
Gracz(nick=Alex, punkty=0)
Gracz(nick=Alex, punkty=20)
```

Obie właściwości są zadeklarowane przez `val`. Nie zmieniamy punktów przez `alex.punkty = 20`. Tworzymy nowy obiekt za pomocą `copy()`. Stary obiekt nadal ma zero punktów. W rejestrze zastąpimy go nowym dopiero po udanym zapisie.

Dzięki temu łatwiej będzie uniknąć sytuacji, w której plik nie został zapisany, ale dane w pamięci zdążyły się zmienić.

## 4. Walidacja — sprawdzamy, czy dane spełniają zasady

Walidacja to sprawdzanie poprawności informacji. Znamy już warunki i funkcję `all()` z lekcji 12. Możemy użyć ich do sprawdzania nicku.

```kotlin-run
fun poprawnyNick(nick: String): Boolean {
    return nick.length in 3..16 && nick.all { znak ->
        znak in 'a'..'z' || znak in 'A'..'Z' || znak in '0'..'9' || znak == '_'
    }
}

fun main() {
    println(poprawnyNick("Alex"))
    println(poprawnyNick("A_1"))
    println(poprawnyNick("Al"))
    println(poprawnyNick("A;B"))
    println(poprawnyNick("Łukasz"))
}
```

Wynik:

```text
true
true
false
false
false
```

Najpierw sprawdzamy długość tekstu. Następnie `all` sprawdza każdy znak. Wyrażenie po strzałce musi być prawdziwe dla wszystkich znaków. Litera Ł nie należy do wybranego przez nas zakresu znaków, dlatego ostatni nick nie przechodzi walidacji. To celowe ograniczenie formatu w tym ćwiczeniu, a nie ogólna zasada Kotlina.

Nawet jeśli poprawność danych sprawdzi menu, inna część programu nadal mogłaby utworzyć niepoprawnego gracza. W klasie możemy więc wymagać poprawnego stanu początkowego.

Poznajemy `require()`. Jeżeli podany warunek jest fałszywy, funkcja zgłasza `IllegalArgumentException` z przekazanym komunikatem.

```kotlin-run
data class Gracz(val nick: String, val punkty: Int = 0) {
    init {
        require(punkty >= 0) { "Punkty nie mogą być ujemne." }
    }
}

fun main() {
    println(Gracz("Alex", 0))
    try {
        println(Gracz("Maja", -5))
    } catch (e: IllegalArgumentException) {
        println(e.message)
    }
}
```

Wynik:

```text
Gracz(nick=Alex, punkty=0)
Punkty nie mogą być ujemne.
```

Blok `init` działa również przy tworzeniu kopii przez `copy()`, ponieważ powstaje nowy egzemplarz klasy. W docelowym modelu dodamy sprawdzenie nicku i punktów.

W praktyce rozdzielimy dwie sytuacje:

- spodziewane błędne dane użytkownika: funkcja zwraca czytelny wynik odmowy;
- próba utworzenia modelu w niedozwolonym stanie: `require` uniemożliwia utworzenie takiego obiektu.

Nie oznacza to, że każdy błąd musi być wyjątkiem. W menu błędne dane są normalnym zdarzeniem.

## 5. Operacje na kolekcji — nie zmieniaj starego stanu przedwcześnie

Z lekcji 12 znamy `find`, `map` i `filter`. Zastosujemy je do obiektów graczy.

```kotlin-run
data class Gracz(val nick: String, val punkty: Int)

fun main() {
    val gracze = listOf(Gracz("Alex", 0), Gracz("Maja", 15))
    val znaleziony = gracze.find { it.nick == "Alex" }
    val zmienieni = gracze.map {
        if (it.nick == "Alex") it.copy(punkty = 20) else it
    }
    val pozostali = zmienieni.filter { it.nick != "Maja" }

    println(znaleziony)
    println(gracze)
    println(zmienieni)
    println(pozostali)
}
```

Wynik:

```text
Gracz(nick=Alex, punkty=0)
[Gracz(nick=Alex, punkty=0), Gracz(nick=Maja, punkty=15)]
[Gracz(nick=Alex, punkty=20), Gracz(nick=Maja, punkty=15)]
[Gracz(nick=Alex, punkty=20)]
```

`find` zwraca pierwszego pasującego gracza lub null. `map` tworzy nową listę; podmieniamy wyłącznie obiekt Alexa. `filter` tworzy listę bez Mai. W tym przykładzie oryginalna kolekcja pozostaje bez zmian, a model zawiera wyłącznie niemodyfikowalne właściwości.

Dodanie nowego gracza można zapisać jako `gracze + Gracz("Lena", 5)`. Operator plus tworzy nową listę zawierającą dotychczasowe elementy oraz nowy obiekt.

Do raportowania przyda się także sortowanie i sumowanie.

```kotlin-run
data class Gracz(val nick: String, val punkty: Int)

fun main() {
    val gracze = listOf(Gracz("Maja", 15), Gracz("Alex", 20))

    println(gracze.sortedBy { it.nick }.map { it.nick })
    println(gracze.sumOf { it.punkty.toLong() })
}
```

Wynik:

```text
[Alex, Maja]
35
```

`sortedBy` tworzy posortowaną listę według wybranej wartości. `sumOf` przekształca elementy w liczby i sumuje je. Każde punkty zamieniamy na `Long` przed sumowaniem, aby suma dwóch dużych wartości Int nie przepełniła się już przy dodawaniu.

## 6. Podział odpowiedzialności — kto czym się zajmuje?

W małym projekcie nadal moglibyśmy umieścić wszystko w `main()`. Jednak im więcej funkcji, tym trudniej znaleźć miejsce odpowiedzialne za konkretny problem.

Ustalmy cztery główne odpowiedzialności:

| Element | Odpowiedzialność |
|---|---|
| `Gracz` | Przechowuje nick i punkty oraz kontroluje poprawność własnego stanu. |
| `RejestrGraczy` | Wyszukuje, dodaje, zmienia i usuwa graczy; pilnuje reguł rejestru. |
| `MagazynGraczy` i `PlikGraczy` | Określają sposób pobierania i zapisywania danych; implementacja korzysta z pliku. |
| `Menu` | Pobiera wpisy z konsoli, wybiera operację i prezentuje komunikaty. |

Funkcja `main()` tworzy potrzebne obiekty i uruchamia menu.

```text
main()
  └─ Menu
       └─ RejestrGraczy
            ├─ Gracz (model danych)
            └─ MagazynGraczy (interfejs)
                 └─ PlikGraczy (implementacja)
```

Menu nie musi znać formatu pliku. Magazyn nie powinien wyświetlać menu. Rejestr nie powinien pobierać danych przez `readln()` — otrzymuje je przez parametry.

To nie są sztywne reguły dotyczące każdego programu. To świadomy podział, który w naszym projekcie pozwala łatwiej zmieniać i testować poszczególne elementy.

## 7. Interfejs magazynu danych — umowa zamiast jednej implementacji

W lekcji 10 poznaliśmy interfejsy. Rejestr będzie potrzebował dwóch funkcji: odczytania listy graczy i zapisania listy.

```kotlin
interface MagazynGraczy {
    fun odczytaj(): List<Gracz>
    fun zapisz(gracze: List<Gracz>)
}
```

Interfejs nie wymaga korzystania z pliku. Mówi tylko, czego potrzebuje rejestr. Później możemy stworzyć inne implementacje, na przykład na potrzeby testów.

Najpierw wykonajmy uproszczony przykład magazynu działającego w pamięci.

```kotlin-run
data class Gracz(val nick: String, val punkty: Int)

interface MagazynGraczy {
    fun odczytaj(): List<Gracz>
    fun zapisz(gracze: List<Gracz>)
}

class MagazynPamieci : MagazynGraczy {
    private var dane = emptyList<Gracz>()

    override fun odczytaj(): List<Gracz> = dane.toList()

    override fun zapisz(gracze: List<Gracz>) {
        dane = gracze.toList()
    }
}

fun main() {
    val magazyn: MagazynGraczy = MagazynPamieci()
    magazyn.zapisz(listOf(Gracz("Alex", 20)))
    println(magazyn.odczytaj())
}
```

Wynik:

```text
[Gracz(nick=Alex, punkty=20)]
```

Ten magazyn nie zachowuje informacji po zakończeniu programu. Jest jednak przydatny do testowania logiki bez pracy na dysku.

W docelowym rejestrze przekażemy magazyn w konstruktorze:

```kotlin
class RejestrGraczy(private val magazyn: MagazynGraczy)
```

To przykład kompozycji poznanej w lekcji 11. Rejestr ma magazyn. Nie dziedziczy po magazynie. Przez parametr konstruktora przekazujemy mu obiekt, z którego ma korzystać.

## 8. Trwały zapis — najpierw prosty plik tekstowy

Dane w zmiennych i kolekcjach nie przeżyją zakończenia procesu. Żeby zachować rejestr między uruchomieniami, potrzebujemy trwałego zapisu.

Na potrzeby tej lekcji użyjemy pliku UTF-8, w którym każdy gracz znajduje się w osobnym wierszu:

```text
Alex;20
Maja;15
```

Średnik oddziela nick od punktów. Nasza walidacja zabrania średnika w nicku, więc nie pomylimy separatora z częścią danych. Nie jest to uniwersalny format CSV obsługujący cudzysłowy i dowolne pola. Jest to prosty, własny format tekstowy przeznaczony dla dwóch konkretnych wartości.

### Pierwszy zapis i odczyt

Przykład korzysta z katalogu tymczasowego utworzonego specjalnie dla tej demonstracji. Nie dotyka pliku projektu.

```kotlin-run
import java.nio.file.Files

fun main() {
    val katalog = Files.createTempDirectory("lekcja13-")
    val plik = katalog.resolve("demo.txt")

    try {
        Files.write(plik, listOf("Alex;20", "Maja;15"), Charsets.UTF_8)
        val linie = Files.readAllLines(plik, Charsets.UTF_8)

        for (linia in linie) {
            println(linia)
        }
    } finally {
        Files.deleteIfExists(plik)
        Files.deleteIfExists(katalog)
    }
}
```

Wynik:

```text
Alex;20
Maja;15
```

Nowe pojęcia:

- `import` pozwala użyć klasy z biblioteki dostępnej na platformie JVM. Nie instalujemy dodatkowej zależności.
- `Files.createTempDirectory` tworzy nowy katalog tymczasowy.
- `resolve` wyznacza ścieżkę pliku wewnątrz katalogu.
- `Files.write` zapisuje listę wierszy tekstu, a `readAllLines` wczytuje wszystkie wiersze jako listę napisów.
- `Charsets.UTF_8` określa kodowanie tekstu po obu stronach.
- `finally` służy tutaj do posprzątania utworzonego pliku i katalogu po zakończeniu demonstracji.

Przykład wymaga uprawnień do tworzenia plików. Jeśli edytor kursu ich nie udostępnia, uruchom przykład lokalnie.

## 9. Zamieniamy wiersz tekstu na obiekt

Przy zapisie mamy obiekty graczy, a w pliku potrzebujemy napisów. Przy odczycie robimy odwrotnie.

```kotlin-run
data class Gracz(val nick: String, val punkty: Int)

fun main() {
    val gracz = Gracz("Alex", 20)
    val linia = "${gracz.nick};${gracz.punkty}"
    println(linia)

    val czesci = linia.split(';')
    val punkty = czesci.getOrNull(1)?.toIntOrNull()

    if (czesci.size == 2 && punkty != null) {
        val odczytany = Gracz(czesci[0], punkty)
        println(odczytany)
    } else {
        println("Błędny wiersz.")
    }
}
```

Wynik:

```text
Alex;20
Gracz(nick=Alex, punkty=20)
```

`split(';')` dzieli tekst według średników. Otrzymujemy listę dwóch tekstów. Pozycja zero zawiera Alex, a pozycja jeden napis 20.

`getOrNull(1)` zwraca element o indeksie jeden, jeśli istnieje, albo null. Dzięki `?.toIntOrNull()` nie próbujemy konwertować brakującego elementu.

W tym krótkim przykładzie sprawdzamy format i konwersję. W pełnym projekcie będziemy sprawdzać także poprawność nicku, nieujemność punktów i powtórzenia nicków. W pliku nie może być błędnego wiersza, który zostałby cicho pominięty.

### Dlaczego nie pomijamy niepoprawnych wierszy?

Wyobraź sobie plik:

```text
Alex;20
Maja;kot
```

Jeżeli wczytamy tylko Alexa, a następnie zapiszemy listę, utracimy wpis Mai. Dlatego nasz program zgłosi problem w wierszu drugim i **nie uruchomi rejestru**. Nie zmieni też zawartości pliku. Możemy go skopiować, poprawić świadomie i dopiero wtedy uruchomić program ponownie.

Ważna różnica: brak pliku przy pierwszym uruchomieniu jest przewidywalną sytuacją. Błąd odczytu istniejącego pliku to zupełnie inny problem. Nie stosujemy tutaj ogólnego `catch` zwracającego pustą listę.

## 10. Wynik operacji — informacja dla menu, nie tylko true lub false

W lekcji 11 poznaliśmy klasy zamknięte. Użyjemy ich do odróżniania udanej operacji od odmowy.

```kotlin-run
sealed class Wynik {
    data class Sukces(val komunikat: String) : Wynik()
    data class Blad(val komunikat: String) : Wynik()
}

fun sprawdzPunkty(punkty: Int): Wynik {
    return if (punkty >= 0) {
        Wynik.Sukces("Punkty są poprawne.")
    } else {
        Wynik.Blad("Punkty nie mogą być ujemne.")
    }
}

fun main() {
    val wyniki = listOf(sprawdzPunkty(0), sprawdzPunkty(-5))
    for (wynik in wyniki) {
        when (wynik) {
            is Wynik.Sukces -> println(wynik.komunikat)
            is Wynik.Blad -> println("Błąd: ${wynik.komunikat}")
        }
    }
}
```

Wynik:

```text
Punkty są poprawne.
Błąd: Punkty nie mogą być ujemne.
```

Obie klasy mają komunikat, ale reprezentują różne rodzaje wyniku. Menu może wyświetlić je w odpowiedni sposób. Rejestr nie musi niczego wypisywać do konsoli.

## 11. Jak bezpiecznie zapisać zmianę?

Załóżmy, że w rejestrze są Alex z zerem punktów i Maja z piętnastoma. Chcemy ustawić Alexowi dwadzieścia punktów.

Najpierw przygotowujemy nową listę zawierającą zmieniony obiekt. Następnie prosimy magazyn o zapisanie tej listy. Dopiero gdy zapis się powiedzie, ustawiamy nową listę jako bieżący stan rejestru i zwracamy sukces.

Jeśli podczas zapisu wystąpi `IOException`, zwracamy informację o błędzie. Nie podmieniamy listy w pamięci.

Ważna jest też kolejność działań na dysku. Bezpośrednie nadpisanie jedynego pliku może usunąć poprzednią zawartość, zanim zakończy się zapisywanie nowej.

W docelowym programie:

1. Tworzymy plik tymczasowy w tym samym katalogu, w którym znajduje się plik docelowy.
2. Zapisujemy w nim pełną nową listę graczy.
3. Próbujemy zastąpić plik docelowy gotowym plikiem przez `Files.move` z opcjami `REPLACE_EXISTING` i `ATOMIC_MOVE`.
4. Usuwamy ewentualny pozostały plik tymczasowy w `finally`.

`ATOMIC_MOVE` żąda operacji atomowej: inne odczyty nie powinny obserwować częściowo podmienionego pliku. Nie każdy system plików obsługuje taką operację albo atomowe zastąpienie istniejącego celu. Wtedy zapis może zakończyć się błędem — celowo nie przechodzimy automatycznie na nieatomowy zapis.

To **projekt edukacyjny dla jednej uruchomionej instancji**, nie pełny system bazodanowy. Nie zapewniamy blokad między procesami, ochrony przed wszystkimi rodzajami awarii sprzętu, synchronizacji danych na dysk po utracie zasilania ani automatycznych kopii zapasowych. Nie uruchamiaj dwóch kopii korzystających z tego samego pliku. Przed eksperymentami wykonaj kopię danych.

Nie musisz jeszcze pamiętać całego API Files. Ważniejsze jest zrozumienie, dlaczego nie zastępujemy poprawnych danych na początku operacji.

## 12. Projekt końcowy — kompletny program

Utwórz osobny projekt Kotlin/JVM lub skorzystaj z poprzedniego, ale pracuj w nowym katalogu testowym. Wklej cały poniższy kod do jednego pliku `Main.kt`. To kompletny program; nie doklejaj wcześniejszych przykładów z klasą Gracz lub funkcją main.

```kotlin-run
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.StandardCopyOption

fun poprawnyNick(nick: String): Boolean {
    return nick.length in 3..16 && nick.all { znak ->
        znak in 'a'..'z' || znak in 'A'..'Z' || znak in '0'..'9' || znak == '_'
    }
}

data class Gracz(val nick: String, val punkty: Int = 0) {
    init {
        require(poprawnyNick(nick)) { "Niepoprawny nick: $nick" }
        require(punkty >= 0) { "Punkty nie mogą być ujemne." }
    }
}

interface MagazynGraczy {
    fun odczytaj(): List<Gracz>
    fun zapisz(gracze: List<Gracz>)
}

class PlikGraczy(private val plik: File) : MagazynGraczy {
    override fun odczytaj(): List<Gracz> {
        val linie = try {
            Files.readAllLines(plik.toPath(), Charsets.UTF_8)
        } catch (e: NoSuchFileException) {
            return emptyList()
        }

        val gracze = mutableListOf<Gracz>()
        val nicki = mutableSetOf<String>()

        for ((indeks, linia) in linie.withIndex()) {
            val czesci = linia.split(';')
            val punkty = czesci.getOrNull(1)?.toIntOrNull()
            require(czesci.size == 2 && poprawnyNick(czesci[0]) &&
                    punkty != null && punkty >= 0) {
                "Niepoprawne dane w wierszu ${indeks + 1}."
            }
            require(nicki.add(czesci[0])) {
                "Powtórzony nick w wierszu ${indeks + 1}."
            }
            gracze.add(Gracz(czesci[0], punkty))
        }
        return gracze
    }

    override fun zapisz(gracze: List<Gracz>) {
        val cel = plik.absoluteFile.toPath()
        val tymczasowy = Files.createTempFile(cel.parent, "gracze-", ".tmp")
        try {
            val linie = gracze.map { "${it.nick};${it.punkty}" }
            Files.write(tymczasowy, linie, Charsets.UTF_8)
            Files.move(tymczasowy, cel,
                StandardCopyOption.REPLACE_EXISTING,
                StandardCopyOption.ATOMIC_MOVE)
        } finally {
            Files.deleteIfExists(tymczasowy)
        }
    }
}

sealed class Wynik {
    data class Sukces(val komunikat: String) : Wynik()
    data class Blad(val komunikat: String) : Wynik()
}

class RejestrGraczy(private val magazyn: MagazynGraczy) {
    private var gracze = magazyn.odczytaj().toList()

    fun lista(): List<Gracz> = gracze.sortedBy { it.nick }

    fun znajdz(nick: String): Gracz? = gracze.find { it.nick == nick }

    fun dodaj(nick: String, punkty: Int): Wynik {
        if (!poprawnyNick(nick)) return Wynik.Blad("Niepoprawny nick.")
        if (punkty < 0) return Wynik.Blad("Punkty nie mogą być ujemne.")
        if (znajdz(nick) != null) return Wynik.Blad("Gracz już istnieje.")
        return zapiszZmiane(gracze + Gracz(nick, punkty), "Dodano: $nick")
    }

    fun ustawPunkty(nick: String, punkty: Int): Wynik {
        val gracz = znajdz(nick) ?: return Wynik.Blad("Nie znaleziono gracza.")
        if (punkty < 0) return Wynik.Blad("Punkty nie mogą być ujemne.")
        val nowaLista = gracze.map {
            if (it.nick == nick) gracz.copy(punkty = punkty) else it
        }
        return zapiszZmiane(nowaLista, "Zmieniono punkty: $nick")
    }

    fun usun(nick: String): Wynik {
        if (znajdz(nick) == null) return Wynik.Blad("Nie znaleziono gracza.")
        val nowaLista = gracze.filter { it.nick != nick }
        return zapiszZmiane(nowaLista, "Usunięto: $nick")
    }

    fun sumaPunktow(): Long = gracze.sumOf { it.punkty.toLong() }

    private fun zapiszZmiane(nowaLista: List<Gracz>, komunikat: String): Wynik {
        return try {
            magazyn.zapisz(nowaLista)
            gracze = nowaLista
            Wynik.Sukces(komunikat)
        } catch (e: IOException) {
            Wynik.Blad("Nie udało się zapisać danych: ${e.message}")
        }
    }
}

class Menu(private val rejestr: RejestrGraczy) {
    private fun nick(): String? {
        print("Podaj nick: ")
        return readlnOrNull()?.trim()
    }

    private fun punkty(): Int? {
        print("Podaj punkty: ")
        val liczba = readlnOrNull()?.trim()?.toIntOrNull()
        if (liczba == null) println("Niepoprawna liczba całkowita.")
        return liczba
    }

    private fun pokazWynik(wynik: Wynik) {
        when (wynik) {
            is Wynik.Sukces -> println(wynik.komunikat)
            is Wynik.Blad -> println("Błąd: ${wynik.komunikat}")
        }
    }

    private fun dodaj() {
        val n = nick() ?: return
        val p = punkty() ?: return
        pokazWynik(rejestr.dodaj(n, p))
    }

    private fun pokazListe() {
        val gracze = rejestr.lista()
        if (gracze.isEmpty()) println("Rejestr jest pusty.")
        for (gracz in gracze) println("${gracz.nick} — ${gracz.punkty} pkt.")
        println("Liczba graczy: ${gracze.size}")
    }

    private fun wyszukaj() {
        val n = nick() ?: return
        val gracz = rejestr.znajdz(n)
        if (gracz == null) println("Nie znaleziono gracza.")
        else println("${gracz.nick} — ${gracz.punkty} pkt.")
    }

    private fun zmienPunkty() {
        val n = nick() ?: return
        val p = punkty() ?: return
        pokazWynik(rejestr.ustawPunkty(n, p))
    }

    private fun usun() {
        val n = nick() ?: return
        pokazWynik(rejestr.usun(n))
    }

    fun uruchom() {
        while (true) {
            println("\n===== REJESTR GRACZY =====")
            println("1. Dodaj gracza")
            println("2. Pokaż graczy")
            println("3. Wyszukaj gracza")
            println("4. Zmień punkty")
            println("5. Usuń gracza")
            println("6. Suma punktów")
            println("0. Zakończ")
            print("Wybierz opcję: ")
            when (readlnOrNull()?.trim()) {
                "1" -> dodaj()
                "2" -> pokazListe()
                "3" -> wyszukaj()
                "4" -> zmienPunkty()
                "5" -> usun()
                "6" -> println("Suma punktów: ${rejestr.sumaPunktow()}")
                "0", null -> break
                else -> println("Nieznana opcja.")
            }
        }
        println("Do zobaczenia!")
    }
}

fun main() {
    val plik = File("gracze.txt")
    val rejestr = try {
        RejestrGraczy(PlikGraczy(plik))
    } catch (e: IOException) {
        println("Nie uruchomiono rejestru: ${e.message}")
        return
    } catch (e: IllegalArgumentException) {
        println("Nie uruchomiono rejestru: ${e.message}")
        return
    }
    println("Plik danych: ${plik.absolutePath}")
    Menu(rejestr).uruchom()
}
```

### Jak prześledzić program bez czytania wszystkiego naraz?

Zacznij od `main()`. Jest ostatnią funkcją w pliku, ale to od niej zaczyna się wykonanie.

1. `File("gracze.txt")` wskazuje plik w katalogu roboczym procesu. Sama konstrukcja File nie tworzy jeszcze pliku.
2. Tworzymy `PlikGraczy`, a następnie przekazujemy go do `RejestrGraczy`.
3. Podczas inicjalizacji rejestru magazyn próbuje odczytać listę. Brak pliku (`NoSuchFileException`) daje pustą listę. Inny błąd odczytu lub walidacji przerywa start programu.
4. Jeżeli inicjalizacja się powiedzie, wyświetlamy absolutną ścieżkę pliku i uruchamiamy menu.
5. `Menu` przechodzi do pętli i czeka na wybór użytkownika.

Wczytywanie danych nie dzieje się po wybraniu opcji 2. Dane są wczytane podczas tworzenia rejestru, a opcja 2 wyświetla bieżący stan.

### Prześledź funkcję dodawania

Wpisujesz 1 w menu, potem nick Alex, potem 0 punktów. Menu odczytuje tekst i konwertuje punkty. Jeżeli konwersja się nie uda, kończy bieżącą operację.

W rejestrze metoda `dodaj` sprawdza nick, punkty i powtórzenia. Jeżeli wszystkie warunki są spełnione, przygotowuje nową listę. Metoda `zapiszZmiane` wywołuje zapis magazynu. Po sukcesie podmienia listę w pamięci i zwraca `Wynik.Sukces`.

Menu nie zapisuje pliku samodzielnie. Otrzymuje wynik i pokazuje jego komunikat.

### Prześledź aktualizację i usuwanie

`ustawPunkty` najpierw znajduje gracza, a potem przygotowuje nową listę przez `map`. Kopiuje wyłącznie właściwy obiekt, zmieniając jego punkty.

`usun` sprawdza, czy gracz istnieje. `filter` tworzy listę bez tego nicku. Obie operacje korzystają z tej samej funkcji `zapiszZmiane`. Nie powtarzamy kodu zapisu dla każdej komendy.

### Prześledź odczyt pliku

`withIndex()` pozwala otrzymać indeks wiersza i sam wiersz. Zapis `(indeks, linia)` rozdziela te dwie informacje. Indeks zaczyna się od zera, dlatego w komunikacie dodajemy jeden.

Każdy wiersz musi zawierać dokładnie dwie części. Punkty muszą być liczbą i nie mogą być ujemne. Nick przechodzi tę samą walidację, co dane z menu.

Zbiór nicków wykorzystuje `add`, które zwraca false, gdy element już istnieje. Dzięki temu wykrywamy duplikaty również podczas odczytu pliku.

`require` powoduje przerwanie odczytu, gdy reguły nie zostały spełnione. Funkcja main przechwytuje `IllegalArgumentException` i informuje o problemie. Nie tworzy wtedy menu.

### Gdzie znajduje się plik?

Program wypisuje jego ścieżkę bezwzględną przy uruchomieniu. Otwórz wskazany plik po wykonaniu pierwszej poprawnej zmiany. W IntelliJ IDEA katalog roboczy można sprawdzić w konfiguracji Run/Debug. Nie zawsze jest to katalog, w którym znajduje się Main.kt.

Nie zmieniaj ręcznie pliku, gdy program działa — rejestr przechowuje stan w pamięci i przy następnym zapisie mógłby nadpisać ręczne zmiany.

## 13. Testujemy aplikację krok po kroku

### Test A — od pustego rejestru do dwóch graczy

Rozpocznij w nowym katalogu, w którym nie ma pliku gracze.txt.

| Opcja | Wpisy | Oczekiwany rezultat |
|---|---|---|
| 2 | — | Rejestr jest pusty, liczba graczy: 0. |
| 1 | Alex, 0 | Dodano: Alex. |
| 1 | Maja, 15 | Dodano: Maja. |
| 3 | Alex | Alex — 0 pkt. |
| 4 | Alex, 20 | Zmieniono punkty: Alex. |
| 6 | — | Suma punktów: 35. |
| 2 | — | Alex — 20 pkt.; Maja — 15 pkt.; liczba graczy: 2. |
| 0 | — | Do zobaczenia! |

Po zakończeniu plik powinien zawierać dwa wiersze:

```text
Alex;20
Maja;15
```

Menu pojawia się po każdej operacji. W tabeli pokazujemy najważniejsze rezultaty, bez powtarzania całego menu.

### Test B — restart i usuwanie

Uruchom aplikację ponownie w tym samym katalogu roboczym. Wybierz 2 i 6. Obie informacje muszą być takie same, jak przed zamknięciem: dwóch graczy i 35 punktów.

Wybierz 5, wpisz Maja. Następnie ponownie wybierz 5 i wpisz Maja. Pierwsze usuwanie powinno się udać, drugie powinno zwrócić błąd. Wybierz 2 i sprawdź, czy pozostał wyłącznie Alex z 20 punktami. W pliku pozostanie:

```text
Alex;20
```

### Test C — nieprawidłowe dane

Wykonuj te próby pojedynczo, gdy istnieje Alex.

| Próba | Oczekiwany rezultat |
|---|---|
| 1, Alex, 99 | Błąd: Gracz już istnieje. |
| 1, A;B, 5 | Błąd: Niepoprawny nick. |
| 1, Lena, -5 | Błąd: Punkty nie mogą być ujemne. |
| 1, Lena, kot | Niepoprawna liczba całkowita. |
| 1, Lena, 2147483648 | Niepoprawna liczba całkowita (poza zakresem Int). |
| 4, Lena, 7 | Błąd: Nie znaleziono gracza. |
| 3, Lena | Nie znaleziono gracza. |
| 9 | Nieznana opcja. |

Plik i stan rejestru powinny pozostać bez zmian. Przy dodawaniu program najpierw pobiera oba pola, a dopiero później sprawdza reguły rejestru.

### Test D — duże wartości

Dodaj Lenę z 2147483647 punktami, gdy Alex ma 20 punktów. Wybierz 6.

```text
Suma punktów: 2147483667
```

Suma jest większa niż maksymalna dodatnia wartość Int. Dzięki konwersji składników na Long otrzymujemy poprawny wynik.

### Test E — uszkodzony plik

Zakończ program i wykonaj kopię pliku. Zastąp **wyłącznie testowy** plik gracze.txt następującą zawartością:

```text
Alex;20
Maja;kot
```

Po uruchomieniu programu oczekujemy:

```text
Nie uruchomiono rejestru: Niepoprawne dane w wierszu 2.
```

Menu nie powinno się pojawić. Sprawdź, czy oba wiersze nadal znajdują się w pliku.

Wypróbuj również powtórzony nick:

```text
Alex;20
Alex;12
```

Oczekujemy komunikatu o powtórzonym nicku w wierszu 2. Po teście przywróć kopię prawidłowych danych.

### Test F — co jeśli magazyn nie może zapisać danych?

Nie musimy specjalnie psuć uprawnień do katalogu. Interfejs pozwala stworzyć implementację, która celowo zgłasza wyjątek.

W projekcie, poza istniejącymi klasami, możesz dodać następujący fragment. Na czas próby **zastąp** funkcję main z projektu poniższą funkcją, a potem przywróć ją.

```kotlin
class NiedostepnyMagazyn : MagazynGraczy {
    override fun odczytaj(): List<Gracz> =
        listOf(Gracz("Alex", 20))

    override fun zapisz(gracze: List<Gracz>) {
        throw IOException("Testowy błąd zapisu")
    }
}

fun main() {
    val rejestr = RejestrGraczy(NiedostepnyMagazyn())
    val wynik = rejestr.ustawPunkty("Alex", 99)

    println(wynik)
    println(rejestr.znajdz("Alex"))
}
```

Wynik:

```text
Blad(komunikat=Nie udało się zapisać danych: Testowy błąd zapisu)
Gracz(nick=Alex, punkty=20)
```

To celowo wywołany wyjątek przez `throw`. Nie zmieniamy prawdziwych plików. Sprawdzamy, czy rejestr właściwie reaguje na błąd magazynu. Punkty nadal wynoszą dwadzieścia, a operacja zwraca odmowę.

To prosta forma sprawdzania zachowania programu z zastępczym obiektem. Do automatycznych testów jednostkowych wrócimy na dalszym etapie kursu.

## 14. Rozdzielanie klas na pliki

Dotychczas wszystkie klasy były w Main.kt, ponieważ dzięki temu można łatwo uruchomić pojedynczy przykład. W rzeczywistym projekcie wiele klas w jednym dużym pliku utrudnia nawigację.

Gdy program działa, wykonaj porządkowanie bez zmiany zachowania:

```text
src/main/kotlin/
├── Main.kt
├── Gracz.kt
├── MagazynGraczy.kt
├── PlikGraczy.kt
├── Wynik.kt
├── RejestrGraczy.kt
└── Menu.kt
```

Przenieś do Gracz.kt klasę Gracz oraz funkcję poprawnyNick. Do pozostałych plików przenieś odpowiadające im deklaracje. W Main.kt pozostaw funkcję main i importy File oraz IOException. PlikGraczy.kt potrzebuje importów File, Files, NoSuchFileException i StandardCopyOption. RejestrGraczy.kt potrzebuje IOException.

Zachowaj wszystkie pliki w tym samym pakiecie. Jeśli projekt nie ma deklaracji `package`, nie dodawaj jej tylko do części plików. Jeśli już jej używasz, zachowaj wspólną nazwę.

Usuń przeniesione definicje z Main.kt — w przeciwnym razie pojawi się konflikt deklaracji. Po rozdzieleniu uruchom program i powtórz test A i B w osobnym katalogu. Taką zmianę struktury bez zmiany zachowania nazywamy refaktoryzacją.

Na razie nie dzielimy projektu na moduły Gradle i nie budujemy dodatkowych warstw. Tematy warsztatu i budowania aplikacji są przewidziane w lekcji 14.

## 15. Typowe problemy i debugowanie

| Objaw | Co sprawdzić? |
|---|---|
| Rejestr po restarcie jest pusty | Sprawdź wypisaną absolutną ścieżkę pliku i katalog roboczy. |
| Menu nie pojawia się | Przeczytaj komunikat startowy; nie zastępuj uszkodzonych danych pustą listą. |
| Plik nie powstaje po samym uruchomieniu | W projekcie plik powstaje przy pierwszej udanej zmianie. |
| Zapis zwraca błąd | Sprawdź uprawnienia, wolne miejsce i obsługę atomowej podmiany przez system plików. |
| Nowy nick nie przechodzi walidacji | Sprawdź długość i dozwolone znaki. |
| Usunięcie nie zmienia listy | Sprawdź dokładną pisownię nicku oraz wynik zapisu. |
| Suma staje się ujemna przy dużych liczbach | Sprawdź, czy konwertujesz każdą liczbę na Long przed sumowaniem. |
| Kompilator zgłasza konflikt deklaracji | Nie wklejaj obok siebie kilku kompletnych przykładów z własnym main. |
| Po rozdzieleniu plików pojawia się Unresolved reference | Sprawdź importy, pakiety i czy przeniosłaś wszystkie definicje. |

Jeżeli aktualizacja daje inny wynik, ustaw breakpoint na początku `zapiszZmiane`. Sprawdź aktualną listę `gracze` i przygotowaną `nowaLista`. Przejdź do zapisu, a następnie do instrukcji przypisania. Jeśli magazyn zgłosi błąd, wykonanie przejdzie do catch i przypisanie nie nastąpi.

Nie używaj debuggera tylko po to, aby obserwować program linia po linii. Najpierw określ, jakie zachowanie chcesz sprawdzić.

## 16. Zadania do samodzielnego wykonania

Nie musisz wykonywać całego projektu od nowa. Zadania 1–3 to krótkie osobne programy, zadania 4–8 rozszerzają kompletny projekt z sekcji 12. Zrób kopię działającej wersji i testowych danych przed wprowadzaniem zmian.

### Zadanie 1 — Walidacja nicku (łatwe)

Napisz funkcję sprawdzającą, czy nick ma od 3 do 16 znaków i składa się tylko z liter ASCII, cyfr i podkreślenia. Sprawdź „Alex”, „ab”, „Maja_1” oraz „A B”.

### Zadanie 2 — Kopia obiektu (łatwe)

Utwórz data class Gracz z nickiem i punktami. Stwórz Alexa z 10 punktami oraz jego kopię z 25 punktami. Wypisz oba obiekty i wyjaśnij różnicę między nimi.

### Zadanie 3 — Przewidź wynik (średnie)

Nie uruchamiaj programu przed zapisaniem odpowiedzi.

```kotlin
data class Gracz(val nick: String, val punkty: Int)

fun main() {
    val gracze = listOf(Gracz("Alex", 0), Gracz("Maja", 15))
    println(gracze.find { it.nick == "Alex" }?.punkty)
    println(gracze.find { it.nick == "Lena" }?.punkty)
    println(gracze.filter { it.punkty > 0 }.size)
}
```

### Zadanie 4 — Tylko aktywni gracze (średnie)

Dodaj metodę rejestru `aktywni()`, zwracającą listę graczy mających więcej niż zero punktów, uporządkowaną według nicku. Sprawdź z Alexem (0), Mają (15) i Leną (5). Nie usuwaj żadnych wpisów.

### Zadanie 5 — Ranking punktów (średnie)

Dodaj metodę `ranking()` zwracającą listę od największej do najmniejszej liczby punktów. Użyj `sortedByDescending`. Sprawdź Alexa (20), Maję (15) i Lenę (25). Dodaj opcję 7 do menu, która wypisze ranking.

### Zadanie 6 — Magazyn w pamięci (średnie)

Zaimplementuj MagazynPamieci. Utwórz rejestr z tym magazynem i dodaj Alexa z 10 punktami. Utwórz drugi rejestr z **tym samym egzemplarzem** magazynu i odczytaj Alexa. Wyjaśnij, dlaczego utworzenie zupełnie nowego magazynu nie zachowa danych.

### Zadanie 7 — Test uszkodzonych danych (średnie)

W osobnym katalogu testowym zapisz plik z prawidłowym Alexem i błędną Mają. Sprawdź, czy program odmówi startu i nie nadpisze pliku. Następnie spróbuj z duplikatem nicku. Udokumentuj oba rezultaty.

### Zadanie 8 — Rozbudowa projektu: dodawanie punktów (zaliczeniowe)

Dodaj opcję 8: zwiększenie punktów istniejącego gracza o dodatnią liczbę całkowitą.

Wymagania:

1. Dodaj metodę `dodajPunkty(nick: String, ile: Int): Wynik` w RejestrGraczy.
2. Odrzuć brak gracza oraz wartości mniejsze lub równe zero.
3. Oblicz nową liczbę punktów jako Long, sprawdź, czy nie przekracza Int.MAX_VALUE, a dopiero potem zamień na Int.
4. Skorzystaj z istniejącej metody ustawPunkty, aby nie powielać zapisu.
5. Dodaj obsługę opcji 8 w menu.
6. Sprawdź: Alex ma 20 punktów, dodanie 5 daje 25; dodanie 0 i minus 3 nie zmienia danych; dodanie Int.MAX_VALUE do istniejących 25 punktów jest odrzucane.
7. Zamknij program, uruchom go ponownie i sprawdź, czy Alex nadal ma 25 punktów.

## 17. Mini-test — sprawdź, czy rozumiesz

1. Dlaczego model Gracz ma właściwości val i korzystamy z copy?
2. Która klasa odpowiada za pobieranie danych z konsoli?
3. Po co przekazujemy MagazynGraczy do konstruktora RejestrGraczy?
4. Dlaczego nickname musi być unikalny w tym projekcie?
5. Czym różni się brak pliku przy pierwszym starcie od niepoprawnego wiersza w pliku?
6. Co zwróci wyszukiwanie brakującego gracza?
7. Dlaczego nową listę przygotowujemy przed zapisem i podmieniamy stan dopiero po jego udanym zakończeniu?
8. Co oznacza Wynik.Blad i czy zawsze musi być wyjątkiem?
9. Dlaczego łączna suma punktów ma typ Long?
10. Co należy sprawdzić po rozdzieleniu klas na osobne pliki?

## 18. Zaliczenie Poziomu II

Na zakończenie drugiego poziomu spróbuj bez podglądania całego rozwiązania opowiedzieć, jak działa aplikacja od uruchomienia do zapisania danych.

Sprawdź, czy potrafisz:

- utworzyć własny model danych oraz odróżnić klasę od instancji (lekcja 9);
- wyjaśnić enkapsulację, interfejs i dostęp do stanu (lekcja 10);
- wybrać kompozycję zamiast dziedziczenia, gdy obiekt korzysta z innego obiektu, oraz modelować wyniki operacji (lekcja 11);
- przetwarzać kolekcje, korzystając z lambd, i rozumieć podstawowe generyki (lekcja 12);
- zbudować, uruchomić, przetestować i rozszerzyć aplikację z zapisem danych (lekcja 13).

Zaliczenie polega na wykonaniu projektu, przeprowadzeniu testów A–F i samodzielnym wykonaniu zadania 8. Nie musisz odtwarzać wszystkich metod Files z pamięci. Musisz natomiast umieć wyjaśnić, co jest zapisywane, kiedy i co się stanie przy błędzie.

---

## 19. Odpowiedzi i przykładowe rozwiązania

### Zadanie 1 — walidacja nicku

```kotlin-run
fun poprawnyNick(nick: String): Boolean {
    return nick.length in 3..16 && nick.all { znak ->
        znak in 'a'..'z' || znak in 'A'..'Z' || znak in '0'..'9' || znak == '_'
    }
}

fun main() {
    for (nick in listOf("Alex", "ab", "Maja_1", "A B")) {
        println("$nick: ${poprawnyNick(nick)}")
    }
}
```

Wynik:

```text
Alex: true
ab: false
Maja_1: true
A B: false
```

### Zadanie 2 — kopia obiektu

```kotlin-run
data class Gracz(val nick: String, val punkty: Int)

fun main() {
    val alex = Gracz("Alex", 10)
    val kopia = alex.copy(punkty = 25)

    println(alex)
    println(kopia)
}
```

Wynik:

```text
Gracz(nick=Alex, punkty=10)
Gracz(nick=Alex, punkty=25)
```

Oryginalny obiekt nie zmienił się. Kopia zawiera tę samą nazwę i nową liczbę punktów.

### Zadanie 3 — przewidywanie wyniku

```text
0
null
1
```

Alex istnieje i ma zero punktów, Lena nie istnieje, a tylko Maja ma dodatnią liczbę punktów.

### Zadanie 4 — aktywni gracze

Dodaj do klasy RejestrGraczy:

```kotlin
fun aktywni(): List<Gracz> =
    gracze.filter { it.punkty > 0 }.sortedBy { it.nick }
```

Wywołanie dla danych z zadania zwróci Lenę z 5 punktami oraz Maję z 15 punktami. Alex pozostanie w głównym rejestrze, ale nie będzie widoczny na liście aktywnych. Nie zapisujemy nowego stanu, ponieważ jest to wyłącznie raport.

### Zadanie 5 — ranking

W klasie RejestrGraczy dodaj:

```kotlin
fun ranking(): List<Gracz> =
    gracze.sortedByDescending { it.punkty }
```

W klasie Menu dodaj:

```kotlin
private fun pokazRanking() {
    for ((indeks, gracz) in rejestr.ranking().withIndex()) {
        println("${indeks + 1}. ${gracz.nick} — ${gracz.punkty} pkt.")
    }
}
```

Dopisz `println("7. Pokaż ranking")` do menu oraz `"7" -> pokazRanking()` do when. Dla danych z zadania otrzymasz:

```text
1. Lena — 25 pkt.
2. Alex — 20 pkt.
3. Maja — 15 pkt.
```

Przy równych punktach nie ustaliliśmy dodatkowej reguły rozstrzygania kolejności. Można ją dodać później.

### Zadanie 6 — magazyn w pamięci

Dodaj klasę z sekcji 7 do projektu (nie dodawaj drugi raz Gracz ani MagazynGraczy), a na czas próby zastąp istniejący main:

```kotlin
fun main() {
    val magazyn = MagazynPamieci()
    val pierwszy = RejestrGraczy(magazyn)
    println(pierwszy.dodaj("Alex", 10))

    val drugi = RejestrGraczy(magazyn)
    println(drugi.znajdz("Alex"))

    val trzeci = RejestrGraczy(MagazynPamieci())
    println(trzeci.znajdz("Alex"))
}
```

Wynik:

```text
Sukces(komunikat=Dodano: Alex)
Gracz(nick=Alex, punkty=10)
null
```

Dwa pierwsze rejestry korzystają z tego samego obiektu magazynu, trzeci otrzymał nowy pusty magazyn. Każdy rejestr wczytuje stan podczas konstrukcji; nie synchronizują się automatycznie.

### Zadanie 7 — uszkodzony plik

Dla pliku z wierszami Alex;20 i Maja;kot oczekujemy komunikatu o niepoprawnych danych w wierszu 2. Dla pliku z Alex;20 i Alex;12 oczekujemy informacji o powtórzonym nicku w wierszu 2. W obu przypadkach menu nie powinno się pojawić, a plik powinien zachować swoją treść. Przywróć kopię pliku po testach.

### Zadanie 8 — dodawanie punktów

Dodaj do klasy RejestrGraczy:

```kotlin
fun dodajPunkty(nick: String, ile: Int): Wynik {
    val gracz = znajdz(nick) ?: return Wynik.Blad("Nie znaleziono gracza.")
    if (ile <= 0) return Wynik.Blad("Dodawana liczba musi być dodatnia.")

    val razem = gracz.punkty.toLong() + ile.toLong()
    if (razem > Int.MAX_VALUE.toLong()) {
        return Wynik.Blad("Zbyt duża liczba punktów.")
    }

    return ustawPunkty(nick, razem.toInt())
}
```

Dodaj do Menu:

```kotlin
private fun dodajPunkty() {
    val n = nick() ?: return
    val p = punkty() ?: return
    pokazWynik(rejestr.dodajPunkty(n, p))
}
```

W metodzie uruchom dodaj `println("8. Dodaj punkty")` przed opcją 0 oraz `"8" -> dodajPunkty()` w when.

Dla Alexa z 20 punktami dodanie 5 daje komunikat Zmieniono punkty: Alex, a odczyt gracza pokazuje 25. Dla zera lub minus trzech dostaniemy błąd Dodawana liczba musi być dodatnia. Przy próbie dodania 2147483647 do 25 otrzymamy błąd Zbyt duża liczba punktów. Po restarcie odczyt nadal pokaże 25.

Nie obliczamy najpierw sumy w Int, ponieważ mogłaby już być nieprawidłowa przed sprawdzeniem granicy.

### Mini-test — odpowiedzi

1. Chcemy tworzyć poprawny, niezmienny model i przygotować jego nową wersję bez przedwczesnej zmiany stanu.
2. Menu.
3. Rejestr zna umowę dotyczącą zapisu i odczytu, a nie konkretną implementację. Możemy podać np. magazyn plikowy lub testowy.
4. Używamy nicku jako identyfikatora gracza; duplikat powodowałby niejednoznaczność operacji.
5. Brak pliku oznacza rozpoczęcie od pustej listy. Niepoprawny wiersz jest błędem danych i przerywa start, bez nadpisywania zawartości.
6. Null.
7. Żeby po nieudanym zapisie nie informować o sukcesie ani nie zmieniać bieżącego stanu w pamięci.
8. Oznacza nieudaną operację z komunikatem. Może być normalnym wynikiem walidacji, nie wyjątkiem.
9. Suma wielu wartości Int może przekroczyć zakres pojedynczego Int.
10. Kompilację, uruchomienie, importy, pakiety i te same zachowania co przed zmianą, w tym zapis i odczyt po restarcie.

---

## Dodatkowe źródła (dla chętnych)

- [Kotlin — klasy danych](https://kotlinlang.org/docs/data-classes.html)
- [Kotlin — interfejsy](https://kotlinlang.org/docs/interfaces.html)
- [Kotlin — klasy sealed](https://kotlinlang.org/docs/sealed-classes.html)
- [Kotlin — operacje na kolekcjach](https://kotlinlang.org/docs/collection-operations.html)
- [Kotlin — wyjątki](https://kotlinlang.org/docs/exceptions.html)
- [Java SE 25 — dokumentacja Files na platformie JVM](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/nio/file/Files.html)

**Gratulacje — to koniec Poziomu II: Programowanie obiektowe (lekcje 9–13).**

Masz za sobą fundamenty i pierwszą aplikację z trwałym zapisem danych. Kolejny poziom poświęcimy narzędziom, silnikom serwerowym i przygotowaniu pierwszego pluginu. Lekcja 14 dotyczy warsztatu Kotlin/JVM, Gradle i budowania JAR, lekcja 15 silników i wyboru API, a w lekcji 16 powstanie pierwszy plugin Spigot.

**Następna: Poziom III — Lekcja 1 (14) — Warsztat Kotlin/JVM.**
