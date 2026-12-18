# Poziom II — Lekcja 5 (13) — Projekt obiektowy: mój pierwszy rejestr graczy z zapisem danych

**Poziom:** II — Programowanie obiektowe  
**Lekcja:** 5 z 5 w Poziomie II (13 z 36 w całym kursie)  
**Temat:** współpraca klas, rejestr graczy, prosta walidacja, zapis i odczyt pliku  
**Czas:** około 90–120 minut (możesz rozłożyć pracę na dwa spotkania)  
**Potrzebujesz:** IntelliJ IDEA i działający projekt Kotlin/JVM, osobny katalog do testów  
**Wymagana wiedza:** lekcje 1–12, szczególnie klasy, funkcje, kolekcje, warunki i `null`

---

> Pełne przykłady i samodzielne rozwiązania oznaczamy jako `kotlin-run`. Fragmenty do dołączenia do projektu lub do samodzielnej analizy oznaczamy jako `kotlin`.
>
> Dzisiejszy projekt jest zwykłą aplikacją konsolową, a nie pluginem Minecraft. Uruchom go w IntelliJ IDEA, ponieważ potrzebuje dostępu do plików i konsoli. Edytor na stronie może nie przechowywać plików pomiędzy uruchomieniami.
>
> Nie musisz zapamiętać całego kodu. Każdy etap uruchamiaj osobno. Na końcu znajduje się jeden kompletny program, który połączy wszystkie etapy.

## 1. Co już umiesz, a czego jeszcze nie?

Pamiętasz rejestr graczy z lekcji 8? Dodawaliśmy nicki i punkty, wyświetlaliśmy listę, szukaliśmy graczy i zmienialiśmy ich wyniki. Po zamknięciu programu wszystko znikało.

Dzisiaj rozwiążemy ten problem. Jednocześnie wykorzystamy to, czego nauczyłaś się na drugim poziomie: klasy, właściwości, metody i przetwarzanie kolekcji.

Wyobraź sobie mały turniej. Alex zdobył 20 punktów, a Maja 15. Chcesz zapisać ich wyniki i wrócić do nich następnego dnia. Nie ma sensu wpisywać ich ponownie za każdym razem.

Zbudujemy program, który:

- pozwala dodawać, wyświetlać, wyszukiwać i usuwać graczy;
- pozwala zmieniać ich punkty i sprawdzać sumę;
- odczytuje poprzednie dane przy uruchomieniu;
- zapisuje bieżący rejestr przy normalnym zakończeniu.

**Najważniejsze:** zamiast uczyć się wielu nowych konstrukcji, nauczymy się łączyć te, które już znamy. Jedynym większym nowym zagadnieniem jest praca z plikiem.

## 2. Etap pierwszy — jeden gracz

Zacznijmy od najmniejszego możliwego programu. Co potrzebujemy zapamiętać o graczu? Nick i punkty. Do tego idealnie pasuje klasa danych z lekcji 9.

```kotlin-run
data class Gracz(val nick: String, val punkty: Int = 0)

fun main() {
    val alex = Gracz("Alex")
    val maja = Gracz("Maja", 15)

    println(alex)
    println(maja)
}
```

Wynik:

```text
Gracz(nick=Alex, punkty=0)
Gracz(nick=Maja, punkty=15)
```

Jeżeli nie podamy punktów, zostanie użyta domyślna wartość zero. Każdy obiekt przechowuje własne dane.

Zauważ, że obie właściwości mają `val`. Gdy zechcemy zmienić punkty, stworzymy kopię obiektu. Pamiętasz `copy()`?

```kotlin-run
data class Gracz(val nick: String, val punkty: Int = 0)

fun main() {
    val alex = Gracz("Alex")
    val nowyAlex = alex.copy(punkty = 20)

    println(alex.punkty)
    println(nowyAlex.punkty)
}
```

Wynik:

```text
0
20
```

Stary obiekt się nie zmienił. Nowy ma dwadzieścia punktów. W rejestrze będziemy zastępować jeden obiekt drugim.

Spróbuj zmienić liczbę 20 na 30. Czy stary Alex również otrzyma 30 punktów? Nie — oba obiekty są niezależne.

## 3. Etap drugi — kto przechowuje wszystkich graczy?

Mamy już model jednego gracza. Potrzebujemy teraz miejsca na wiele takich obiektów.

Moglibyśmy utworzyć listę bezpośrednio w `main()`, ale chcemy, aby osobna klasa zarządzała rejestrem. Nazwiemy ją `RejestrGraczy`.

```kotlin-run
data class Gracz(val nick: String, val punkty: Int = 0)

class RejestrGraczy {
    private val gracze = mutableListOf<Gracz>()

    fun dodaj(gracz: Gracz) {
        gracze.add(gracz)
    }

    fun lista(): List<Gracz> {
        return gracze.toList()
    }
}

fun main() {
    val rejestr = RejestrGraczy()

    rejestr.dodaj(Gracz("Alex", 20))
    rejestr.dodaj(Gracz("Maja", 15))

    for (gracz in rejestr.lista()) {
        println("${gracz.nick}: ${gracz.punkty} pkt.")
    }
}
```

Wynik:

```text
Alex: 20 pkt.
Maja: 15 pkt.
```

Prześledź działanie:

1. Tworzymy jeden rejestr.
2. Przekazujemy do niego dwa obiekty klasy Gracz.
3. Rejestr sam dodaje obiekty do własnej listy.
4. Metoda lista zwraca kopię listy, którą możemy przeglądać.

Dlaczego lista jest prywatna? Chcemy, aby to rejestr decydował, kiedy można dodawać lub usuwać graczy. To właśnie enkapsulacja z lekcji 10.

Metoda `dodaj` w tym krótkim przykładzie ma typ `Unit`. Wykonuje czynność, ale nie informuje, czy udało się dodać gracza. W kolejnym etapie zmienimy ją tak, żeby zwracała `Boolean`.

## 4. Etap trzeci — dodawanie z kontrolą danych

Co się stanie, jeżeli dodamy Alexa drugi raz albo spróbujemy przypisać graczowi minus pięć punktów? Program powinien umieć odmówić.

W tym ćwiczeniu stosujemy proste zasady:

- nick nie może być pusty ani składać się wyłącznie z białych znaków; nie może też zaczynać się ani kończyć białymi znakami (menu usuwa je przez `trim()`);
- nie może zawierać średnika ani znaku końca wiersza, ponieważ wykorzystamy je w pliku;
- nie dodajemy dwóch graczy z identycznym nickiem; rozróżniamy wielkość liter;
- punkty nie mogą być ujemne.

Nie odwzorowujemy zasad prawdziwych kont Minecraft. To rejestr edukacyjny.

```kotlin-run
data class Gracz(val nick: String, val punkty: Int = 0)

fun poprawnyNick(nick: String): Boolean =
    nick.isNotBlank() && nick == nick.trim() && ';' !in nick && '\n' !in nick && '\r' !in nick

class RejestrGraczy {
    private val gracze = mutableListOf<Gracz>()

    fun znajdz(nick: String): Gracz? {
        return gracze.find { it.nick == nick }
    }

    fun dodaj(nick: String, punkty: Int): Boolean {
        if (!poprawnyNick(nick) || punkty < 0 || znajdz(nick) != null) {
            return false
        }

        gracze.add(Gracz(nick, punkty))
        return true
    }

    fun lista(): List<Gracz> = gracze.toList()
}

fun main() {
    val rejestr = RejestrGraczy()

    println(rejestr.dodaj("Alex", 20))
    println(rejestr.dodaj("Alex", 99))
    println(rejestr.dodaj("Maja", -5))
    println(rejestr.dodaj("Maja", 15))
    println(rejestr.lista())
}
```

Wynik:

```text
true
false
false
true
[Gracz(nick=Alex, punkty=20), Gracz(nick=Maja, punkty=15)]
```

Funkcja `isNotBlank()` sprawdza, czy tekst zawiera co najmniej jeden znak inny niż biały znak. Porównanie `nick == nick.trim()` pilnuje, by odczytany z pliku nick nie zawierał spacji na początku lub końcu. Zapis `!in` oznacza „nie należy do” — tutaj sprawdzamy, czy tekst nie zawiera średnika lub znaku nowego wiersza.

W metodzie `znajdz` używamy znanej z lekcji 12 funkcji `find`. Jeżeli gracz nie istnieje, otrzymujemy `null`. Jeśli istnieje, dostajemy jego obiekt.

Metoda dodaj zwraca false, gdy choć jeden warunek jest nieprawidłowy. Wtedy `return` kończy metodę przed dodaniem obiektu. W przeciwnym razie obiekt trafia do listy, a metoda zwraca true.

Porównaj to z poprzednim etapem. Wcześniejsza metoda Unit tylko dodawała. Teraz metoda Boolean dodaje i informuje o wyniku. Nie potrzebujemy tutaj wyjątków ani specjalnej klasy wyników.

## 5. Etap czwarty — zmiana, usuwanie i suma

Rejestr potrafi już dodawać graczy. Czas na pozostałe operacje. W poniższym przykładzie mamy gotową klasę rejestru, ale nadal nie zapisujemy plików ani nie pobieramy danych z konsoli.

```kotlin-run
data class Gracz(val nick: String, val punkty: Int = 0)

fun poprawnyNick(nick: String): Boolean =
    nick.isNotBlank() && nick == nick.trim() && ';' !in nick && '\n' !in nick && '\r' !in nick

class RejestrGraczy(poczatkowi: List<Gracz> = emptyList()) {
    private val gracze = poczatkowi.toMutableList()

    fun dodaj(nick: String, punkty: Int): Boolean {
        if (!poprawnyNick(nick) || punkty < 0 || znajdz(nick) != null) {
            return false
        }
        gracze.add(Gracz(nick, punkty))
        return true
    }

    fun znajdz(nick: String): Gracz? = gracze.find { it.nick == nick }

    fun lista(): List<Gracz> = gracze.toList()

    fun zmienPunkty(nick: String, punkty: Int): Boolean {
        val indeks = gracze.indexOfFirst { it.nick == nick }
        if (indeks == -1 || punkty < 0) return false
        gracze[indeks] = gracze[indeks].copy(punkty = punkty)
        return true
    }

    fun usun(nick: String): Boolean {
        val gracz = znajdz(nick) ?: return false
        return gracze.remove(gracz)
    }

    fun sumaPunktow(): Long = gracze.sumOf { it.punkty.toLong() }
}

fun main() {
    val rejestr = RejestrGraczy()
    rejestr.dodaj("Alex", 0)
    rejestr.dodaj("Maja", 15)

    println(rejestr.znajdz("Alex"))
    println(rejestr.znajdz("Lena"))
    println(rejestr.zmienPunkty("Alex", 20))
    println(rejestr.sumaPunktow())
    println(rejestr.usun("Maja"))
    println(rejestr.lista())
}
```

Wynik:

```text
Gracz(nick=Alex, punkty=0)
null
true
35
true
[Gracz(nick=Alex, punkty=20)]
```

Przyjrzyjmy się nowym fragmentom.

### Jak zmieniamy punkty?

`indexOfFirst { it.nick == nick }` wyszukuje indeks pierwszego elementu spełniającego warunek. Jeśli go nie znajdzie, zwróci minus jeden. Nie próbujemy wtedy odczytać nieistniejącej pozycji listy.

Jeśli gracz istnieje, a nowa liczba punktów nie jest ujemna, wstawiamy na jego miejsce kopię z nowymi punktami. Pozostałe obiekty zostają bez zmian.

### Jak usuwamy gracza?

Najpierw go wyszukujemy. Zapis `?: return false` kończy metodę, gdy wynik jest nullem. Jeśli mamy obiekt, metoda remove usuwa go z listy i zwraca informację o powodzeniu.

### Jak liczymy sumę?

`sumOf` sumuje wyniki wyrażenia dla kolejnych elementów listy. Każde punkty zamieniamy na Long, aby duża suma nie przekroczyła zakresu Int.

### Dlaczego konstruktor przyjmuje listę?

`poczatkowi: List<Gracz> = emptyList()` oznacza, że możemy rozpocząć od pustego rejestru albo przekazać mu wcześniej odczytanych graczy. `toMutableList()` tworzy osobną, modyfikowalną listę. W docelowym programie do konstruktora przekazujemy dane, które już zostały sprawdzone przy odczycie.

Na tym etapie rejestr działa. Wyłącz program, uruchom go ponownie i zauważ, że nadal tworzy te same dane od początku. Zajmiemy się teraz zachowaniem ich na później.

## 6. Etap piąty — nasz pierwszy zapis do pliku

Zapis do pliku nie musi być skomplikowany. Na platformie JVM możemy skorzystać z klasy `File` oraz funkcji `writeText()` i `readText()`.

```kotlin-run
import java.io.File

fun main() {
    val plik = File.createTempFile("lekcja13-", ".txt")

    try {
        plik.writeText("Alex;20\nMaja;15")
        println(plik.readText())
    } finally {
        plik.delete()
    }
}
```

Wynik:

```text
Alex;20
Maja;15
```

`import` pozwala użyć klasy File dostępnej na platformie JVM. Nie musimy instalować żadnej dodatkowej biblioteki.

W tym przykładzie tworzymy specjalny plik tymczasowy, zapisujemy dwa wiersze, odczytujemy je i próbujemy usunąć plik w bloku finally. Zrobiliśmy tak, aby nie nadpisywać żadnego własnego dokumentu.

W docelowym programie użyjemy `File("gracze.txt")`. Taki zapis wskazuje plik o danej nazwie w katalogu roboczym programu. Samo stworzenie obiektu File nie tworzy jeszcze pliku na dysku.

Metody File:

| Metoda | Co robi? |
|---|---|
| `exists()` | Sprawdza, czy ścieżka istnieje. |
| `writeText(tekst)` | Tworzy plik lub zastępuje jego zawartość tekstem. |
| `readText()` | Odczytuje cały tekst. |
| `readLines()` | Odczytuje tekst jako listę wierszy. |

Domyślnie odczyt i zapis tekstu korzystają z UTF-8. To sposób zapisywania znaków w pliku.

**Uwaga:** writeText nie dopisuje tekstu do końca, tylko zastępuje zawartość. Testuj w osobnym katalogu. Nigdy nie używaj ważnego dokumentu jako pliku ćwiczeniowego.

## 7. Jak zapisać obiekt jako tekst?

Plik nie wie, czym jest nasza klasa Gracz. Najpierw musimy ustalić własny prosty format zapisu. Jeden gracz to jeden wiersz. Średnik oddziela nick od punktów.

```kotlin-run
data class Gracz(val nick: String, val punkty: Int = 0)

fun main() {
    val gracze = listOf(Gracz("Alex", 20), Gracz("Maja", 15))

    val tekst = gracze.joinToString("\n") {
        "${it.nick};${it.punkty}"
    }

    println(tekst)
}
```

Wynik:

```text
Alex;20
Maja;15
```

`joinToString` łączy elementy w jeden napis. Lambda mówi, jak każdy obiekt zamienić na tekst, a znak nowego wiersza (zapisywany w kodzie jako `\n`) oddziela poszczególne elementy.

A jak z tekstu odtworzyć obiekt?

```kotlin-run
data class Gracz(val nick: String, val punkty: Int = 0)

fun main() {
    val linia = "Alex;20"
    val czesci = linia.split(';')
    val punkty = czesci.getOrNull(1)?.toIntOrNull()

    if (czesci.size == 2 && punkty != null) {
        println(Gracz(czesci[0], punkty))
    } else {
        println("Niepoprawny wiersz.")
    }
}
```

Wynik:

```text
Gracz(nick=Alex, punkty=20)
```

Funkcja split rozdziela tekst w miejscu średnika. Mamy więc dwa napisy: Alex i 20. Metoda getOrNull bezpiecznie odczytuje drugą część, jeśli istnieje. Funkcja toIntOrNull próbuje zamienić ją na liczbę. To konstrukcje, które już znamy.

Zmień napis w przykładzie na `"Alex;kot"`. Program powinien wypisać „Niepoprawny wiersz.”. W pełnym projekcie będziemy sprawdzać także pozostałe zasady rejestru.

## 8. Etap szósty — klasa odpowiedzialna za plik

Skoro mamy już osobną klasę rejestru, utworzymy kolejną: PlikGraczy. Będzie miała tylko dwa zadania — odczyt i zapis. Otrzyma obiekt File w konstruktorze.

Poniższy fragment dołącz do klas z etapu czwartego, jeśli chcesz pracować etapami. Nie uruchamiaj go osobno: potrzebuje klas Gracz i RejestrGraczy oraz importu File.

```kotlin
class PlikGraczy(private val plik: File) {
    fun odczytaj(): List<Gracz> {
        if (!plik.exists()) return emptyList()
        val rejestr = RejestrGraczy()
        val linie = plik.readLines()

        for (indeks in linie.indices) {
            val czesci = linie[indeks].split(';')
            val punkty = czesci.getOrNull(1)?.toIntOrNull()
            if (czesci.size != 2 || punkty == null ||
                !rejestr.dodaj(czesci[0], punkty)) {
                throw IllegalArgumentException("Błędny wiersz ${indeks + 1}.")
            }
        }
        return rejestr.lista()
    }

    fun zapisz(gracze: List<Gracz>) {
        val tekst = gracze.joinToString("\n") { "${it.nick};${it.punkty}" }
        plik.writeText(tekst)
    }
}
```

Przejdźmy przez metodę odczytaj:

1. Jeśli pliku jeszcze nie ma, zwracamy pustą listę.
2. Tworzymy pomocniczy rejestr i pobieramy wiersze pliku.
3. Pętla rozdziela każdy wiersz na części i próbuje odczytać punkty.
4. Jeśli format jest poprawny, wywołujemy znaną już metodę dodaj, która sprawdza nick, punkty i duplikaty.
5. Gdy chociaż jeden wiersz jest błędny, przerywamy odczyt, zgłaszając wyjątek z numerem wiersza.
6. Jeśli wszystko się udało, zwracamy listę graczy.

Zapis `throw IllegalArgumentException(...)` oznacza świadome zgłoszenie problemu. W funkcji main przechwycimy wyjątek tak, jak w lekcji 8. Nie wprowadzamy specjalnego systemu obsługi błędów.

Dlaczego nie pomijamy błędnego wiersza? Wyobraź sobie plik z poprawnym Alexem i błędną Mają. Gdyby program wczytał tylko Alexa, a potem zapisał listę, wpis Mai zostałby utracony. Wolimy odmówić startu i pozostawić plik bez zmian.

Metoda zapisz jest krótsza. Tworzy tekst przez joinToString, a potem przekazuje go do writeText. To dokładnie to, co ćwiczyliśmy w poprzednich przykładach.

## 9. Kto za co odpowiada?

Zanim dodamy menu, zatrzymajmy się na chwilę. Nasz program będzie składał się z czterech elementów:

| Element | Zadanie |
|---|---|
| Gracz | Dane jednej osoby: nick i punkty. |
| RejestrGraczy | Przechowywanie i zmienianie listy graczy, walidacja. |
| PlikGraczy | Wczytywanie i zapisywanie listy w pliku. |
| Menu | Pobieranie danych od użytkownika i wyświetlanie komunikatów. |

Funkcja main łączy te elementy.

To prosta kompozycja. Menu korzysta z rejestru. Rejestr przechowuje obiekty Gracz. PlikGraczy potrafi zamienić listę graczy na tekst i odczytać ją ponownie. Nie musimy używać dziedziczenia ani interfejsów tylko dlatego, że poznaliśmy je wcześniej.

**Najważniejsze pytanie:** jeśli chcemy zmienić sposób wyświetlania komunikatu, której klasy powinniśmy szukać? Menu. Jeśli chcemy zmienić zasady dodawania gracza — RejestrGraczy. Właśnie po to dzielimy odpowiedzialności.

## 10. Etap siódmy — menu

Menu z lekcji 8 opierało się na pętli while i instrukcji when. Tutaj wykorzystamy ten sam pomysł, ale będziemy wywoływać metody rejestru.

Przykład pokazuje tylko dodawanie gracza, przeglądanie listy i kończenie programu. Nie korzysta jeszcze z pliku. Uruchom go, a następnie wybierz kolejno opcję 1, opcję 2 i 0.

```kotlin-run
data class Gracz(val nick: String, val punkty: Int = 0)

class RejestrGraczy {
    private val gracze = mutableListOf<Gracz>()

    fun dodaj(gracz: Gracz) {
        gracze.add(gracz)
    }

    fun lista(): List<Gracz> = gracze.toList()
}

fun main() {
    val rejestr = RejestrGraczy()

    while (true) {
        println("1. Dodaj Alexa  2. Lista  0. Zakończ")
        when (readlnOrNull()?.trim()) {
            "1" -> rejestr.dodaj(Gracz("Alex", 20))
            "2" -> println(rejestr.lista())
            "0", null -> break
            else -> println("Nieznana opcja.")
        }
    }
}
```

Po wyborze opcji 2 zobaczysz:

```text
[Gracz(nick=Alex, punkty=20)]
```

To uproszczona demonstracja menu, nie końcowa wersja rejestru. Nie sprawdza powtórzeń, ponieważ chcemy skupić się na samej pętli.

W kompletnym programie menu otrzyma rejestr w konstruktorze. Gdy użytkownik wybierze 1, poprosi o nick i punkty, a następnie wywoła metodę dodaj. Zależnie od wartości true albo false wyświetli odpowiedni komunikat.

Zapis `?: continue` pozwala wrócić do początku pętli, jeśli użytkownik nie podał wartości. Opcja zero albo zakończenie wejścia spowoduje break, czyli opuszczenie pętli.

## 11. Łączymy wszystkie etapy — kompletny program

Utwórz nowy projekt Kotlin/JVM w IntelliJ IDEA lub osobny katalog testowy. Wklej **tylko** poniższy program do Main.kt. Nie doklejaj wcześniejszych przykładów — zawierają klasy o tych samych nazwach.

Możesz również pobrać [projekt ZIP z gotowym Main.kt](../projekty/13_rejestr_graczy.zip).

```kotlin-run
import java.io.File
import java.io.IOException

data class Gracz(val nick: String, val punkty: Int = 0)

fun poprawnyNick(nick: String): Boolean =
    nick.isNotBlank() && nick == nick.trim() && ';' !in nick && '\n' !in nick && '\r' !in nick

class RejestrGraczy(poczatkowi: List<Gracz> = emptyList()) {
    private val gracze = poczatkowi.toMutableList()

    fun dodaj(nick: String, punkty: Int): Boolean {
        if (!poprawnyNick(nick) || punkty < 0 || znajdz(nick) != null) {
            return false
        }
        gracze.add(Gracz(nick, punkty))
        return true
    }

    fun znajdz(nick: String): Gracz? = gracze.find { it.nick == nick }

    fun lista(): List<Gracz> = gracze.toList()

    fun zmienPunkty(nick: String, punkty: Int): Boolean {
        val indeks = gracze.indexOfFirst { it.nick == nick }
        if (indeks == -1 || punkty < 0) return false
        gracze[indeks] = gracze[indeks].copy(punkty = punkty)
        return true
    }

    fun usun(nick: String): Boolean {
        val gracz = znajdz(nick) ?: return false
        return gracze.remove(gracz)
    }

    fun sumaPunktow(): Long = gracze.sumOf { it.punkty.toLong() }
}

class PlikGraczy(private val plik: File) {
    fun odczytaj(): List<Gracz> {
        if (!plik.exists()) return emptyList()
        val rejestr = RejestrGraczy()
        val linie = plik.readLines()

        for (indeks in linie.indices) {
            val czesci = linie[indeks].split(';')
            val punkty = czesci.getOrNull(1)?.toIntOrNull()
            if (czesci.size != 2 || punkty == null ||
                !rejestr.dodaj(czesci[0], punkty)) {
                throw IllegalArgumentException("Błędny wiersz ${indeks + 1}.")
            }
        }
        return rejestr.lista()
    }

    fun zapisz(gracze: List<Gracz>) {
        val tekst = gracze.joinToString("\n") { "${it.nick};${it.punkty}" }
        plik.writeText(tekst)
    }
}

class Menu(private val rejestr: RejestrGraczy) {
    private fun pobierzNick(): String? {
        print("Podaj nick: ")
        return readlnOrNull()?.trim()
    }

    private fun pobierzPunkty(): Int? {
        print("Podaj punkty: ")
        val punkty = readlnOrNull()?.trim()?.toIntOrNull()
        if (punkty == null) println("Niepoprawna liczba.")
        return punkty
    }

    private fun pokazListe() {
        val gracze = rejestr.lista()
        if (gracze.isEmpty()) println("Rejestr jest pusty.")
        for (gracz in gracze) println("${gracz.nick}: ${gracz.punkty} pkt.")
    }

    fun uruchom() {
        while (true) {
            println("\n1. Dodaj  2. Lista  3. Szukaj")
            println("4. Zmień punkty  5. Usuń  6. Suma  0. Zakończ")
            print("Wybierz: ")

            when (readlnOrNull()?.trim()) {
                "1" -> {
                    val nick = pobierzNick() ?: continue
                    val punkty = pobierzPunkty() ?: continue
                    if (rejestr.dodaj(nick, punkty)) println("Dodano gracza.")
                    else println("Nie można dodać gracza.")
                }
                "2" -> pokazListe()
                "3" -> {
                    val nick = pobierzNick() ?: continue
                    val gracz = rejestr.znajdz(nick)
                    if (gracz == null) println("Nie znaleziono gracza.")
                    else println("${gracz.nick}: ${gracz.punkty} pkt.")
                }
                "4" -> {
                    val nick = pobierzNick() ?: continue
                    val punkty = pobierzPunkty() ?: continue
                    if (rejestr.zmienPunkty(nick, punkty)) println("Zmieniono punkty.")
                    else println("Nie można zmienić punktów.")
                }
                "5" -> {
                    val nick = pobierzNick() ?: continue
                    if (rejestr.usun(nick)) println("Usunięto gracza.")
                    else println("Nie znaleziono gracza.")
                }
                "6" -> println("Suma punktów: ${rejestr.sumaPunktow()}")
                "0", null -> break
                else -> println("Nieznana opcja.")
            }
        }
    }
}

fun main() {
    val plik = File("gracze.txt")
    val magazyn = PlikGraczy(plik)
    val gracze = try {
        magazyn.odczytaj()
    } catch (e: IOException) {
        println("Nie udało się odczytać pliku: ${e.message}")
        return
    } catch (e: IllegalArgumentException) {
        println("Nie udało się wczytać danych: ${e.message}")
        return
    }

    val rejestr = RejestrGraczy(gracze)
    println("Plik danych: ${plik.absolutePath}")
    Menu(rejestr).uruchom()

    try {
        magazyn.zapisz(rejestr.lista())
        println("Dane zapisane. Do zobaczenia!")
    } catch (e: IOException) {
        println("Błąd zapisu: ${e.message}. Dane mogły nie zostać zapisane.")
    }
}
```

Nie zniechęcaj się długością programu. Większość instrukcji poznaliśmy w krótkich przykładach. Znajdź w kodzie cztery klasy i funkcję main. Spróbuj opisać je własnymi słowami.

### Co dzieje się po uruchomieniu?

Najpierw main tworzy obiekt PlikGraczy i próbuje odczytać dane. Jeśli odczyt się nie uda, program informuje o błędzie i kończy pracę bez uruchamiania menu. Jeśli pliku nie ma, otrzymuje pustą listę.

Następnie tworzy rejestr, przekazując mu wczytane dane. Wyświetla pełną ścieżkę pliku, aby łatwo można go było znaleźć, i uruchamia menu.

Podczas pracy menu wywołuje metody rejestru. Na przykład dodanie gracza zmienia listę w pamięci, a wyświetlenie listy ją odczytuje.

Gdy wybierzesz zero, menu kończy działanie. Dopiero wtedy main zapisuje bieżącą listę do pliku. Przy udanym zapisie otrzymasz komunikat „Dane zapisane. Do zobaczenia!”.

**Zapisujemy przy normalnym wyjściu, nie po każdej operacji.** To świadome uproszczenie tego ćwiczenia. Jeśli przerwiesz aplikację przyciskiem Stop, może nie dojść do zapisu. Zwykłe writeText nie jest też odporne na przerwanie podczas zapisywania. Dlatego pracuj na testowych danych, nie uruchamiaj dwóch kopii na tym samym pliku i zachowaj kopię ważnych informacji. Bardziej niezawodny zapis poznamy później.

## 12. Sprawdź program krok po kroku

### Próba 1 — dodaj dwóch graczy

Rozpocznij w katalogu bez pliku gracze.txt.

| Opcja | Co wpisujesz? | Co powinno się stać? |
|---|---|---|
| 2 | — | Rejestr jest pusty. |
| 1 | Alex, 0 | Dodano gracza. |
| 1 | Maja, 15 | Dodano gracza. |
| 3 | Alex | Alex: 0 pkt. |
| 4 | Alex, 20 | Zmieniono punkty. |
| 6 | — | Suma punktów: 35 |
| 2 | — | Alex: 20 pkt. oraz Maja: 15 pkt. |
| 0 | — | Dane zapisane. Do zobaczenia! |

Na ekranie zobaczysz menu pomiędzy operacjami. W tabeli pokazano najważniejsze komunikaty.

Po wybraniu zera znajdź plik w katalogu wskazanym na początku programu. Jego treść powinna wyglądać tak:

```text
Alex;20
Maja;15
```

### Próba 2 — uruchom program drugi raz

Nie zmieniaj katalogu roboczego i nie usuwaj pliku. Wybierz 2 i 6. Powinni pojawić się Alex, Maja i suma 35.

Następnie wybierz 5 i wpisz Maja. Wybierz 2. Pozostanie Alex z 20 punktami. Po wybraniu 0 plik będzie zawierał jeden wiersz:

```text
Alex;20
```

### Próba 3 — błędne dane

Mając w rejestrze Alexa, spróbuj:

| Opcja i dane | Oczekiwany rezultat |
|---|---|
| 1, Alex, 99 | Nie można dodać gracza. |
| 1, A;B, 5 | Nie można dodać gracza. |
| 1, Lena, -5 | Nie można dodać gracza. |
| 1, Lena, kot | Niepoprawna liczba. |
| 3, Lena | Nie znaleziono gracza. |
| 4, Lena, 7 | Nie można zmienić punktów. |
| 9 | Nieznana opcja. |

Lista nadal powinna zawierać wyłącznie Alexa z 20 punktami.

### Próba 4 — błędny plik

Zakończ program, skopiuj plik testowy, a następnie zmień jego treść na:

```text
Alex;20
Maja;kot
```

Uruchom aplikację. Oczekiwany komunikat:

```text
Nie udało się wczytać danych: Błędny wiersz 2.
```

Menu nie powinno się uruchomić. Sprawdź, czy plik nadal ma oba wiersze. Po zakończeniu próby przywróć poprawną kopię.

## 13. Porządkujemy pliki projektu

Kiedy program działa, możesz przenieść klasy do osobnych plików:

```text
src/main/kotlin/
├── Main.kt
├── Gracz.kt
├── RejestrGraczy.kt
├── PlikGraczy.kt
└── Menu.kt
```

W Gracz.kt umieść klasę Gracz. Funkcję poprawnyNick umieść razem z RejestrGraczy. W PlikGraczy.kt dodaj import java.io.File. W Main.kt zostaw funkcję main oraz oba importy.

Wszystkie pliki muszą należeć do tego samego pakietu. Jeśli wcześniej nie używałaś deklaracji package, nie musisz jej teraz dodawać.

Po przeniesieniu definicji usuń ich stare kopie z Main.kt. Uruchom program i powtórz próbę zapisu i odczytu. Przenoszenie działającego kodu w celu poprawy organizacji nazywamy refaktoryzacją. Nie zmieniamy w tym kroku zasad działania aplikacji.

## 14. Gdy coś nie działa

| Objaw | Co sprawdzić? |
|---|---|
| Plik nie powstaje | Czy wybrałaś opcję 0 i pojawił się komunikat o zapisie? |
| Po restarcie nie ma graczy | Czy uruchamiasz program w tym samym katalogu roboczym? |
| Program nie może odczytać danych | Sprawdź numer błędnego wiersza, liczbę średników, punkty i powtórzone nicki. |
| Dodawanie zwraca false | Sprawdź nick, punkty i czy gracz już istnieje. |
| Kotlin zgłasza konflikt nazw | Upewnij się, że nie wkleiłaś kilku pełnych przykładów obok siebie. |
| Nie można zapisać pliku | Sprawdź prawa zapisu do katalogu i komunikat błędu. |

Jeżeli trudno Ci znaleźć błąd, wróć do małego przykładu z odpowiedniego etapu. Nie musisz analizować całej aplikacji naraz. Możesz też ustawić breakpoint w metodzie, która nie działa tak, jak oczekujesz, i sprawdzić wartości parametrów.

## 15. Zadania do samodzielnego wykonania

Zadania 1–4 to krótkie ćwiczenia. Zadania 5–8 dotyczą kompletnego projektu. Najpierw spróbuj samodzielnie.

### Zadanie 1 — Własny gracz (łatwe)

Utwórz obiekt Gracz z nickiem Lena i 10 punktami. Stwórz kopię z 25 punktami. Wyświetl obie liczby.

### Zadanie 2 — Wyszukiwanie (łatwe)

Utwórz listę graczy: Alex z 20 punktami i Maja z 15. Za pomocą find wyszukaj Maję, a potem Lenę. Wyświetl wyniki.

### Zadanie 3 — Przewidź wynik (łatwe)

Co wypisze program?

```kotlin
data class Gracz(val nick: String, val punkty: Int)

fun main() {
    val gracze = listOf(Gracz("Alex", 0), Gracz("Maja", 15))
    println(gracze.find { it.nick == "Alex" }?.punkty)
    println(gracze.find { it.nick == "Lena" }?.punkty)
}
```

### Zadanie 4 — Zamiana na tekst (średnie)

Zamień listę Alexa (20) i Leny (5) na dwa wiersze tekstu za pomocą joinToString. Oddziel nick od punktów średnikiem.

### Zadanie 5 — Liczba graczy (średnie)

Dodaj do klasy RejestrGraczy metodę liczbaGraczy, która zwraca liczbę zapisanych osób. Wyświetl wynik na końcu metody pokazListe w Menu.

### Zadanie 6 — Sprawdzanie stanu (średnie)

Dodaj metodę aktywni, która zwraca graczy mających więcej niż zero punktów. Przetestuj z Alexem (0), Mają (15) i Leną (5). Nie usuwaj graczy z głównej listy.

### Zadanie 7 — Ranking (średnie)

Dodaj do rejestru metodę ranking, która zwraca listę posortowaną od największej do najmniejszej liczby punktów. W menu dodaj opcję 7, która wyświetli tę listę. Użyj sortedByDescending.

### Zadanie 8 — Samodzielny zapis i odczyt (zaliczeniowe)

Wykonaj pełną próbę działania projektu:

1. Dodaj Lenę z 10 punktami.
2. Zmień jej punkty na 25 i zakończ program opcją 0.
3. Otwórz plik gracze.txt i sprawdź wpis Leny.
4. Uruchom program ponownie i wyszukaj Lenę.
5. Usuń Lenę, zapisz i uruchom aplikację trzeci raz. Sprawdź, czy jej nie ma.
6. Wyjaśnij własnymi słowami, dlaczego samo dodanie gracza do listy nie zapisuje go jeszcze na dysku.

Jeśli czujesz się pewnie, spróbuj uruchomić tę próbę również po rozdzieleniu klas na osobne pliki.

## 16. Mini-test — sprawdź swoją wiedzę

1. Jakie informacje przechowuje klasa Gracz?
2. Czy copy zmienia oryginalny obiekt?
3. Dlaczego lista graczy jest prywatna?
4. Dlaczego metoda dodaj zwraca Boolean zamiast Unit?
5. Co zwraca find, gdy nie znajdzie elementu?
6. Co oznacza minus jeden zwrócone przez indexOfFirst?
7. Jaką funkcją zapisujemy tekst do pliku?
8. Kiedy kompletny program zapisuje rejestr?
9. Dlaczego nie uruchamiamy menu, gdy plik zawiera błędny wiersz?
10. Którą klasę zmienimy, jeśli chcemy zmodyfikować zasady dodawania graczy?

## 17. Co powinno zostać w pamięci po Poziomie II?

Na tym etapie nie musisz umieć napisać całej aplikacji z pamięci. Powinnaś jednak samodzielnie utworzyć klasę, przekazać dane w konstruktorze, wywołać metodę, przetwarzać listę i wyjaśnić, w jaki sposób obiekty współpracują.

Jeżeli potrafisz uruchomić projekt, dodać do niego metodę i sprawdzić zapis po restarcie, osiągnęłaś cel tej lekcji.

---

## 18. Odpowiedzi i przykładowe rozwiązania

### Zadanie 1 — własny gracz

```kotlin-run
data class Gracz(val nick: String, val punkty: Int = 0)

fun main() {
    val lena = Gracz("Lena", 10)
    val kopia = lena.copy(punkty = 25)

    println(lena.punkty)
    println(kopia.punkty)
}
```

Wynik:

```text
10
25
```

### Zadanie 2 — wyszukiwanie

```kotlin-run
data class Gracz(val nick: String, val punkty: Int)

fun main() {
    val gracze = listOf(Gracz("Alex", 20), Gracz("Maja", 15))

    println(gracze.find { it.nick == "Maja" })
    println(gracze.find { it.nick == "Lena" })
}
```

Wynik:

```text
Gracz(nick=Maja, punkty=15)
null
```

### Zadanie 3 — przewidywanie wyniku

```text
0
null
```

Alex istnieje i ma zero punktów. Leny nie ma w rejestrze.

### Zadanie 4 — zamiana na tekst

```kotlin-run
data class Gracz(val nick: String, val punkty: Int)

fun main() {
    val gracze = listOf(Gracz("Alex", 20), Gracz("Lena", 5))
    println(gracze.joinToString("\n") { "${it.nick};${it.punkty}" })
}
```

Wynik:

```text
Alex;20
Lena;5
```

### Zadanie 5 — liczba graczy

Wewnątrz klasy RejestrGraczy dodaj:

```kotlin
fun liczbaGraczy(): Int = gracze.size
```

Na końcu pokazListe w klasie Menu dodaj:

```kotlin
println("Liczba graczy: ${rejestr.liczbaGraczy()}")
```

Dla dwóch graczy zobaczysz Liczba graczy: 2.

### Zadanie 6 — aktywni gracze

Wewnątrz klasy RejestrGraczy dodaj:

```kotlin
fun aktywni(): List<Gracz> = gracze.filter { it.punkty > 0 }
```

Dla danych z zadania wynik zawiera Maję i Lenę. Alex nadal pozostaje w głównej liście.

### Zadanie 7 — ranking

W klasie RejestrGraczy dodaj:

```kotlin
fun ranking(): List<Gracz> = gracze.sortedByDescending { it.punkty }
```

W menu dopisz informację o opcji 7, a w when dodaj:

```kotlin
"7" -> {
    for (gracz in rejestr.ranking()) {
        println("${gracz.nick}: ${gracz.punkty} pkt.")
    }
}
```

Dla Alexa (20), Mai (15) i Leny (25) kolejność to Lena, Alex, Maja.

### Zadanie 8 — zapis i odczyt

Przykładowy wpis po aktualizacji Leny i normalnym wyjściu:

```text
Lena;25
```

Po ponownym uruchomieniu wyszukiwanie wyświetli Lena: 25 pkt. Po usunięciu i ponownym zapisaniu wpis powinien zniknąć. Samo dodanie do kolekcji nie zmienia pliku, ponieważ kolekcja znajduje się w pamięci programu.

### Mini-test — odpowiedzi

1. Nick i punkty.
2. Nie, tworzy nowy egzemplarz.
3. Żeby zmiany odbywały się przez metody rejestru.
4. Aby przekazać informację, czy udało się dodać gracza.
5. Null.
6. Nie znaleziono pasującego elementu.
7. writeText().
8. Po normalnym zakończeniu menu, np. po wybraniu opcji 0.
9. Żeby nie utracić części danych przez zapis niepełnej listy.
10. RejestrGraczy.

---

## Dodatkowe źródła (dla chętnych)

- [Kotlin — klasy danych](https://kotlinlang.org/docs/data-classes.html)
- [Kotlin — kolekcje](https://kotlinlang.org/docs/collections-overview.html)
- [Kotlin — wyjątki](https://kotlinlang.org/docs/exceptions.html)

**Gratulacje — ukończyłaś Poziom II: Programowanie obiektowe (lekcje 9–13).**

Zbudowałaś aplikację, która składa się z kilku współpracujących klas i potrafi zachowywać dane. Następny poziom zaczniemy od silników Minecraft i wyboru API. W lekcji 15 przygotujemy IntelliJ IDEA z rozszerzeniem Minecraft Development i zbudujemy szablon projektu. W lekcji 16 samodzielnie napiszemy i uruchomimy pierwszy plugin Spigot.

**Następna: Poziom III — Lekcja 1 (14) — Silniki Minecraft i ich API.**
