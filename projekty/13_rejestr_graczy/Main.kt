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
