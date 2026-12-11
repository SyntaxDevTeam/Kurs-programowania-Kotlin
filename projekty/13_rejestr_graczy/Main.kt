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
