# Poziom IV — Lekcja 6 (22) — Scheduler, wydajność i wątki

**Poziom:** IV — Praktyczne pluginy Spigot  
**Lekcja:** 6 z 8 w Poziomie IV (22 z 36 w całym kursie)  
**Temat:** ticki, TPS, MSPT, główny wątek, BukkitScheduler, zadania opóźnione i cykliczne, I/O, bezpieczne przekazywanie wyników  
**Czas:** 120–150 minut (najlepiej dwa spotkania)  
**Potrzebujesz:** projektu Powitanie z lekcji 21, IntelliJ IDEA, lokalnego serwera Spigot 1.21.11, JDK 21, klienta Minecraft Java Edition  
**Wymagana wiedza:** funkcje, warunki, pętle, mapy, null, lambdy, zdarzenia, komendy i konfiguracja

---

## 1. Co dziś zbudujemy?

Do tej pory wszystkie tworzone przez nas komendy wykonywały swoje czynności natychmiast. Chcemy jednak, żeby plugin potrafił zrobić coś później, powtarzać czynność w określonych odstępach czasu i wykonywać pracę niezwiązaną ze światem gry bez zatrzymywania serwera.

Rozbudujemy Powitanie do wersji **1.6.0**. Zachowamy menu, podróże, domy, warpy i wcześniejsze komendy.

| Funkcja | Działanie |
|---|---|
| `/pw przypomnij` | Prywatna wiadomość po 100 tickach (około 5 sekund przy 20 TPS). |
| `/pw anuluj` | Anulowanie własnego oczekującego przypomnienia. |
| Cykliczne podpowiedzi | Wiadomość dla graczy w odstępach określonych w config.yml (domyślnie wyłączona). |
| `/pw raport` | Pobranie liczby graczy w chwili zlecenia oraz asynchroniczne sprawdzenie rozmiaru config.yml. |
| `/pw reload` | Odświeżenie konfiguracji i zastąpienie poprzedniego zadania cyklicznego. |

Raport jest dostępny dla osób z dodatkowym uprawnieniem powitanie.raport i konsoli, a przypomnienia tylko dla graczy. Po wyjściu gracza jego przypomnienie zostanie anulowane, a po wyłączeniu pluginu wszystkie nasze zadania zostaną zatrzymane w granicach możliwości schedulera. Domy i warpy nadal nie są zapisywane trwale.

**Najważniejsze pytanie lekcji:** gdzie i kiedy powinien wykonać się fragment kodu? Odpowiedź jest równie ważna jak to, co ten kod robi.

Samodzielne przykłady w Kotlinie oznaczono jako kotlin-run. Fragmenty ze Spigot API uruchamiamy wewnątrz pluginu na testowym serwerze.

## 2. Tick — krok pracy serwera

Minecraft nie wykonuje wszystkiego w dowolnych momentach. Serwer cyklicznie aktualizuje stan gry: obsługuje ruch, zdarzenia, byty, mechanizmy świata i wiele innych czynności. Pojedynczy krok tej pracy nazywamy **tickiem**.

Docelowo klasyczny serwer Spigot wykonuje 20 ticków na sekundę.

```text
tick 1    tick 2    tick 3                    tick 20
  |---------|---------|--------- ... ----------|
       około 50 ms pomiędzy kolejnymi krokami
```

| Czas przy 20 TPS | Liczba ticków |
|---|---:|
| 0,05 sekundy | 1 |
| pół sekundy | 10 |
| 1 sekunda | 20 |
| 5 sekund | 100 |
| 30 sekund | 600 |
| 1 minuta | 1200 |

W schedulerze często będziemy przekazywać liczbę ticków jako Long, dlatego przy liczbie znajdziesz literę L.

```kotlin-run
fun main() {
    val sekundy = 5L
    val ticki = sekundy * 20L
    println("Opoznienie: $ticki tickow")
}
```

Wynik:

```text
Opoznienie: 100 tickow
```

Czy 100 ticków zawsze trwa dokładnie pięć sekund? Nie. Scheduler liczy kroki serwera, a nie czas z zegarka. Jeśli serwer wykonuje jedynie 10 ticków na sekundę, 100 ticków zajmie w przybliżeniu 10 sekund. Przy zmieniającym się TPS czas będzie również się zmieniał.

Dlatego w komunikacie dla gracza mówimy „około 5 sekund”, a nie obiecujemy dokładnego czasu.

## 3. TPS oraz MSPT — dwie różne informacje

**TPS** (ticks per second) oznacza liczbę ticków wykonanych w ciągu sekundy. **MSPT** (milliseconds per tick) to czas potrzebny na przetworzenie jednego ticka, podany w milisekundach. Narzędzia diagnostyczne mogą uśredniać te wartości w różnych przedziałach czasu.

Serwer ma przy 20 TPS około 50 milisekund nominalnego budżetu na jeden tick. Jeżeli pracę skończy wcześniej, zwykle czeka na kolejny krok. Nie oznacza to, że nasz plugin może całe 50 ms zużyć samodzielnie — w tym samym czasie pracują świat gry, silnik i inne pluginy.

| Przykładowy średni MSPT | Orientacyjny TPS przy stałej pracy | Wniosek |
|---|---:|---|
| 10 ms | 20 | Duży zapas czasu. |
| 40 ms | 20 | Mniejszy zapas. |
| 50 ms | 20 | Granica nominalnego budżetu. |
| 100 ms | 10 | Serwer pracuje około dwa razy wolniej. |

To model uproszczony. Rzeczywiste obciążenie i TPS są zmienne, a pojedyncze długie ticki również powodują zauważalne zacięcia, nawet gdy dłuższa średnia TPS jest dobra.

Pomyśl o szkole: lekcja ma określoną długość, a lista czynności musi zmieścić się przed kolejną lekcją. Jeśli jedno zadanie zajmie za dużo czasu, opóźni to następne. Nie chodzi tylko o średnią, ale także o nagłe długie przerwy.

## 4. Czym jest wątek?

Wątek (thread) to jedna ścieżka wykonywania instrukcji programu. Gdy wywołujesz funkcję w innym miejscu programu, najczęściej nadal wykonuje się ona na tym samym wątku.

Klasyczny Spigot ma **główny wątek serwera**, na którym wykonywana jest większość operacji związanych ze stanem gry, oraz wątki pomocnicze. To nie oznacza, że cały serwer używa tylko jednego wątku.

```text
Glowny watek:  tick -> event -> komenda -> swiat -> nastepny tick
Watek roboczy:          odczyt pliku ............... wynik
```

W poprzedniej lekcji korzystaliśmy z Player, World, Block i Location podczas wykonywania komendy. To operacje powiązane ze stanem serwera. W modelu Spigot pozostawiamy je na głównym wątku.

### Sprawdzamy wykonywanie zwykłego programu

```kotlin-run
fun opis(etap: String) {
    println("$etap: ${Thread.currentThread().name}")
}

fun main() {
    opis("Poczatek")
    opis("Koniec")
}
```

Obie funkcje wypiszą tę samą nazwę wątku. Konkretna nazwa może zależeć od miejsca uruchomienia programu. Samo wydzielenie kodu do osobnej funkcji lub klasy nie tworzy osobnego wątku.

W pluginie można diagnostycznie sprawdzić:

```kotlin
plugin.logger.info("Glowny watek: ${Bukkit.isPrimaryThread()}")
```

W synchronicznym zadaniu i zwykłej komendzie uruchomionej przez Spigot oczekujemy true. Nie używaj jednak tej metody do maskowania błędnej architektury. Zamiast próbować naprawiać każdy fragment przypadkowymi sprawdzeniami, od początku określaj, gdzie ma działać.

Nie każdy event musi być synchroniczny. Zawsze sprawdzaj dokumentację zdarzenia i jego model wykonywania.

## 5. Dlaczego nie wolno po prostu poczekać?

Załóżmy, że chcesz wyświetlić graczowi wiadomość po pięciu sekundach. Taki kod może wyglądać logicznie:

```kotlin
// BLEDNY przyklad — nie uruchamiaj go w komendzie pluginu.
Thread.sleep(5000L)
player.sendMessage("Minelo 5 sekund")
```

Thread.sleep zatrzymuje **wątek, który go wywołał**. Jeżeli zrobisz to w zwykłej komendzie, główny wątek serwera nie będzie mógł wykonać swojej dalszej pracy przez około pięć sekund. Gracze mogą obserwować zatrzymanie świata, brak reakcji na polecenia lub opóźnienia.

Ta sama pułapka występuje w pętli, która bezustannie sprawdza aktualny czas. Nie czekaj aktywnie na głównym wątku. Wywołanie funkcji asynchronicznej, a następnie blokujące oczekiwanie na jej wynik przez get lub join na głównym wątku również może zatrzymać serwer.

Zamiast tego mówimy schedulerowi: „Wykonaj tę krótką czynność po upływie określonej liczby ticków”. Kod komendy kończy się, a serwer może dalej pracować.

## 6. BukkitScheduler — planowanie zadań

Scheduler jest mechanizmem API, który przyjmuje zadania do wykonania. Pobieramy go przez Bukkit.getScheduler(). W zadaniach synchronicznych Bukkit wykonuje powierzony kod na głównym wątku w odpowiednim momencie.

| Metoda | Co robi |
|---|---|
| runTask | Planuje jednorazowe zadanie synchroniczne na następny tick. |
| runTaskLater | Planuje jednorazowe zadanie synchroniczne po podanym opóźnieniu w tickach. |
| runTaskTimer | Planuje powtarzające się zadanie synchroniczne. |
| runTaskAsynchronously | Planuje jednorazową pracę asynchroniczną; nie używamy w niej API świata ani graczy. |
| BukkitTask.cancel | Próbuje anulować zaplanowane zadanie. |

W naszych przykładach przekazujemy Runnable i obiekt pluginu.

```kotlin
val scheduler = Bukkit.getScheduler()

scheduler.runTaskLater(plugin, Runnable {
    plugin.logger.info("Zadanie wykonane")
}, 100L)

plugin.logger.info("Zadanie zaplanowane")
```

Co zobaczymy w konsoli? Najpierw Zadanie zaplanowane. Dopiero po około 100 tickach pojawi się Zadanie wykonane. Metoda runTaskLater nie czeka na zakończenie zadania.

Runnable reprezentuje kod przeznaczony do wykonania. Przekazujemy ciało jako lambdę, którą znasz z lekcji 12. Jawnie stosujemy Runnable, aby Kotlin wybrał odpowiednią wersję metody schedulera.

Pierwszy argument to plugin będący właścicielem zadania. Pozwala schedulerowi wiązać zadania z jego cyklem życia. Nie tworzymy tu własnych wątków ani nie wywołujemy run ręcznie.

## 7. Zadanie opóźnione — pamiętamy UUID gracza

Gracz może opuścić serwer pomiędzy wydaniem komendy a wykonaniem zaplanowanego zadania. Poprawne zadanie musi uwzględnić tę możliwość.

```kotlin
val uuid = player.uniqueId

Bukkit.getScheduler().runTaskLater(plugin, Runnable {
    val gracz = Bukkit.getPlayer(uuid) ?: return@Runnable
    gracz.sendMessage("Pamietaj o /pw pomoc")
}, 100L)
```

Krok po kroku:

1. Na głównym wątku pobieramy UUID gracza.
2. Planujemy zadanie na 100 ticków później.
3. Po upływie opóźnienia ponownie szukamy gracza.
4. Jeżeli go nie ma, return@Runnable kończy tylko ciało zaplanowanego zadania.
5. Jeżeli gracz jest dostępny, wysyłamy wiadomość.

Sam UUID nie rozróżnia ponownego logowania. Jeżeli gracz wyjdzie i wróci przed upływem opóźnienia, może zostać znaleziony ponownie. Nasza docelowa klasa dodatkowo anuluje przypomnienie w PlayerQuitEvent, aby nie przenosić go między sesjami.

## 8. Zadanie cykliczne — opóźnienie i okres

Czasami jedna czynność ma wykonywać się wielokrotnie, na przykład komunikat przypominający o dostępnych komendach.

```kotlin
val zadanie = Bukkit.getScheduler().runTaskTimer(plugin, Runnable {
    plugin.logger.info("Cykliczny komunikat")
}, 40L, 200L)
```

| Argument | Znaczenie |
|---|---|
| plugin | Właściciel zadania. |
| Runnable | Kod, który ma być wykonywany. |
| 40L | Opóźnienie przed pierwszym wykonaniem (około 2 s). |
| 200L | Okres między wykonaniami (około 10 s). |

Przy nominalnym 20 TPS pierwsze wykonanie nastąpi po około dwóch sekundach, następne około dwunastej sekundy i kolejne około dwudziestej drugiej.

```text
Tick: 0         40                  240                 440
      |---------*-------------------*-------------------*
      start     1. wykonanie        2. wykonanie        3. wykonanie
```

Obiekt BukkitTask jest uchwytem do zadania. Możemy zachować go w zmiennej i później anulować:

```kotlin
zadanie.cancel()
```

Anulowanie nie cofa tego, co zostało już wykonane. Nie gwarantuje też natychmiastowego przerwania już działającej pracy asynchronicznej. Jeżeli w callbacku wysłaliśmy wiadomość, nie da się jej „odwysłać”.

Zadanie cykliczne pozostanie zaplanowane, dopóki go nie anulujemy lub scheduler nie zakończy go w związku z wyłączeniem pluginu. Nie uruchamiaj nowego timera przy każdym reload bez wcześniejszego anulowania poprzedniego.

## 9. Główny wątek czy zadanie asynchroniczne?

Działanie synchroniczne w modelu Spigot oznacza tu wykonanie na głównym wątku. Asynchroniczne oznacza wykonanie poza nim. Nie oznacza to automatycznie szybszego wykonania pojedynczego obliczenia.

| Przykładowa operacja | Gdzie wykonać? |
|---|---|
| Teleportacja, zmiana ekwipunku, bloków | Główny wątek. |
| Wysłanie komunikatu graczowi w naszym pluginie | Główny wątek. |
| Odczyt konfiguracji Bukkit, zbieranie UUID graczy | Główny wątek w naszym modelu. |
| Odczyt pliku przez Files, zapytanie do bazy, żądanie HTTP | Poza głównym wątkiem, z limitami i obsługą błędów. |
| Długie czyste obliczenia bez Bukkit API | Poza głównym wątkiem, z ograniczeniem nakładu pracy. |
| Przekazanie wyniku obliczeń do gracza | Ponownie główny wątek. |

I/O (input/output, wejście/wyjście) oznacza między innymi komunikację programu z dyskiem, bazą danych lub siecią. Nawet prosta operacja na pliku może trwać dłużej, niż oczekujemy, ponieważ jej czas zależy od systemu i urządzenia.

Przypomnij sobie Location i World z lekcji 21. Przeniesienie teleportacji do runTaskAsynchronously nie jest optymalizacją. Może prowadzić do niespójnego stanu gry, wyjątków lub trudnych do odtworzenia błędów.

```kotlin
// BLEDNY przyklad — nie wykonuj!
Bukkit.getScheduler().runTaskAsynchronously(plugin, Runnable {
    player.teleport(cel)
})
```

W zadaniu asynchronicznym nie korzystamy z Player, World, Inventory, config Bukkit ani innych obiektów zależnych od bieżącego stanu serwera. Oficjalna dokumentacja BukkitScheduler ostrzega przed używaniem API Bukkit w takich zadaniach. Nie zakładaj, że funkcja jest bezpieczna, tylko dlatego, że podczas pojedynczego testu nie zwróciła błędu.

W tej lekcji używamy klasycznego schedulera Spigot. Paper ma dodatkowe mechanizmy, a Folia inny model wykonywania zadań; wrócimy do nich w lekcji 29.

## 10. Współdzielone dane — dlaczego potrzebujemy bezpiecznego przekazywania wyników?

Dwa wątki mogą próbować czytać lub zmieniać ten sam obiekt w tym samym czasie. Na przykład dwie operacje zwiększające licznik mogą odczytać tę samą starą wartość, a potem obie zapisać ten sam wynik. Jedno zwiększenie wtedy zniknie.

```text
Licznik na poczatku: 10

Watek A: odczyt 10 -> oblicz 11 -> zapisz 11
Watek B: odczyt 10 -> oblicz 11 -> zapisz 11

Wynik: 11 (oczekiwano 12)
```

To jeden z przykładów wyścigu (race condition). Nie rozwiązujemy go przez dodanie przypadkowego sleep, licząc na szczęśliwe ułożenie zdarzeń. Zwykła mutableListOf lub mutableMapOf nie nadaje się automatycznie do jednoczesnej modyfikacji z różnych wątków.

Nasza strategia:

- dane gry zbieramy wyłącznie na głównym wątku;
- do pracy asynchronicznej przekazujemy prostą migawkę danych i ścieżkę pliku;
- nie przekazujemy żywego obiektu Player, World ani konfiguracji Bukkit;
- wynik przesyłamy przez kolejkę przystosowaną do pracy wielu wątków;
- na głównym wątku odbieramy wynik i wysyłamy komunikat.

ConcurrentLinkedQueue to kolejka, której operacje add i poll są przystosowane do współbieżnego użycia. add umieszcza element na końcu, poll pobiera i usuwa pierwszy albo zwraca null, jeśli nie ma żadnego.

```kotlin-run
import java.util.concurrent.ConcurrentLinkedQueue

fun main() {
    val kolejka = ConcurrentLinkedQueue<String>()
    kolejka.add("Raport A")
    kolejka.add("Raport B")

    println(kolejka.poll())
    println(kolejka.poll())
    println(kolejka.poll())
}
```

Wynik:

```text
Raport A
Raport B
null
```

Ten samodzielny przykład nie uruchamia wątku roboczego. Pokazuje sposób użycia kolejki. W naszym pluginie jedna strona będzie dodawać wynik z zadania asynchronicznego, a druga pobierać go synchronicznie. Kolejka nie sprawia, że wszystkie obiekty znajdujące się w środku automatycznie stają się bezpieczne: przesyłamy prostą niemodyfikowaną wartość.

## 11. Tworzymy klasę Harmonogram

Otwórz projekt Powitanie z lekcji 21. W pakiecie pl.nauka.powitanie dodaj nowy plik Harmonogram.kt. Klasa zarządza przypomnieniami, cyklicznymi podpowiedziami i anulowaniem.

```kotlin
package pl.nauka.powitanie

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.scheduler.BukkitTask
import java.util.UUID

class Harmonogram(private val plugin: Powitanie) : Listener {
    private val przypomnienia = mutableMapOf<UUID, BukkitTask>()
    private var porady: BukkitTask? = null

    fun przypomnij(gracz: Player) {
        val uuid = gracz.uniqueId
        if (uuid in przypomnienia) {
            gracz.sendMessage(plugin.message("reminder-pending"))
            return
        }

        val zadanie = Bukkit.getScheduler().runTaskLater(plugin, Runnable {
            przypomnienia.remove(uuid)
            val online = Bukkit.getPlayer(uuid) ?: return@Runnable
            online.sendMessage(plugin.message("reminder-text"))
        }, 100L)

        przypomnienia[uuid] = zadanie
        gracz.sendMessage(plugin.message("reminder-scheduled"))
    }

    fun anuluj(gracz: Player) {
        val zadanie = przypomnienia.remove(gracz.uniqueId)
        if (zadanie == null) {
            gracz.sendMessage(plugin.message("reminder-none"))
            return
        }
        zadanie.cancel()
        gracz.sendMessage(plugin.message("reminder-cancelled"))
    }

    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        przypomnienia.remove(event.player.uniqueId)?.cancel()
    }

    fun odswiezPorady() {
        porady?.cancel()
        porady = null
        if (!plugin.config.getBoolean("settings.tips-enabled", false)) return

        val sekundy = plugin.config.getLong("settings.tips-interval-seconds", 60L)
            .coerceIn(10L, 3600L)
        val okres = sekundy * 20L

        porady = Bukkit.getScheduler().runTaskTimer(plugin, Runnable {
            val tekst = plugin.message("tip-text")
            for (gracz in Bukkit.getOnlinePlayers()) {
                gracz.sendMessage(tekst)
            }
        }, okres, okres)
    }

    fun zatrzymaj() {
        porady?.cancel()
        porady = null
        przypomnienia.values.forEach { it.cancel() }
        przypomnienia.clear()
    }
}
```

### Mapa oczekujących przypomnień

Właściwość przypomnienia przechowuje UUID jako klucz i BukkitTask jako wartość. Dla jednego gracza występuje maksymalnie jedno przypomnienie. Jeżeli gracz ponownie użyje tej komendy przed wykonaniem zadania, informujemy go, że już czeka.

Po wykonaniu zadania usuwamy wpis z mapy. Dzięki temu kolejna komenda może stworzyć następne przypomnienie. Zapis uchwytu odbywa się zaraz po zaplanowaniu, zanim opóźnione zadanie będzie mogło wykonać się w kolejnym ticku.

Metoda anuluj usuwa wpis i wywołuje cancel. Listener onQuit robi to samo bez wysyłania wiadomości do rozłączającego się gracza. Mapa nie jest współdzielona z wątkiem asynchronicznym — wszystkie jej modyfikacje przeprowadzamy na głównym wątku.

### Cykliczne podpowiedzi

Właściwość porady jest typu BukkitTask? — może zawierać uchwyt lub null. Funkcja odswiezPorady najpierw anuluje poprzedni timer i czyści uchwyt. Następnie odczytuje nowe ustawienia.

coerceIn(10L, 3600L) ogranicza skonfigurowaną wartość do przedziału 10–3600 sekund. Dzięki temu wpisanie 0 nie spowoduje niekontrolowanego wywoływania zadania, a bardzo duża liczba nie doprowadzi do przepełnienia przy mnożeniu przez 20.

Pierwsza podpowiedź pojawi się dopiero po okresie, nie natychmiast po włączeniu. Wysyłamy jedną wiadomość każdemu aktualnie połączonemu graczowi. Nie tworzymy osobnego timera dla każdego gracza, kiedy wszyscy mają otrzymać ten sam komunikat.

### Zatrzymanie

Metoda zatrzymaj anuluje timer i wszystkie oczekujące przypomnienia, a następnie czyści mapę. Wywołamy ją w onDisable. Scheduler również wiąże zadania z pluginem na podstawie argumentu plugin, ale jawne zamykanie naszego stanu jest czytelne i pozwala uniknąć pozostawienia referencji po wyłączeniu.

## 12. Tworzymy klasę Raporty — zadanie asynchroniczne

Przygotujemy mały przykład I/O. Nie będziemy jeszcze zapisywać domów i warpów do pliku — to następna lekcja. Nasz raport odczyta jedynie metadane pliku konfiguracyjnego (rozmiar w bajtach) oraz poda liczbę graczy z chwili zlecenia.

```text
Glowny watek                     Watek roboczy
 /pw raport
        |
 pobierz sciezke i liczbe
 graczy (migawka)
        | ---------------------> Files.size(plik)
        |                              |
 serwer nadal pracuje             wynik lub blad
        |                              |
 synchronicznie poll() <------- kolejka bezpieczna
        |
 wyslij wynik do odbiorcy
 anuluj timer odbioru
```

Utwórz plik Raporty.kt w tym samym pakiecie.

```kotlin
package pl.nauka.powitanie

import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.scheduler.BukkitTask
import java.io.IOException
import java.nio.file.Files
import java.util.concurrent.ConcurrentLinkedQueue

class Raporty(private val plugin: Powitanie) {
    private data class Wynik(val bajty: Long?)

    private var odbior: BukkitTask? = null
    private var pracownik: BukkitTask? = null

    fun uruchom(sender: CommandSender) {
        if (odbior != null) {
            sender.sendMessage(plugin.message("report-busy"))
            return
        }

        // Migawka danych i sciezki na glownym watku.
        val plik = plugin.dataFolder.resolve("config.yml").toPath()
        val liczbaGraczy = Bukkit.getOnlinePlayers().size
        val uuid = (sender as? Player)?.uniqueId
        val kolejka = ConcurrentLinkedQueue<Wynik>()

        // Odbior wyniku synchronicznie. Kolejka jest oddzielna dla kazdego raportu.
        val scheduler = Bukkit.getScheduler()
        odbior = scheduler.runTaskTimer(plugin, Runnable {
            val wynik = kolejka.poll() ?: return@Runnable
            odbior?.cancel()
            odbior = null
            pracownik = null

            // Nie wysylamy wyniku do poprzedniej sesji gracza.
            if (uuid != null && Bukkit.getPlayer(uuid) !== sender) return@Runnable

            val bajty = wynik.bajty
            if (bajty == null) {
                sender.sendMessage(plugin.message("report-error"))
            } else {
                sender.sendMessage(plugin.message("report-result", mapOf(
                    "online" to liczbaGraczy.toString(),
                    "bytes" to bajty.toString()
                )))
            }
        }, 1L, 10L)

        // Pracownik nie korzysta z Bukkit API, graczy ani obiektu pluginu.
        pracownik = scheduler.runTaskAsynchronously(plugin, Runnable {
            val bajty = try {
                Files.size(plik)
            } catch (_: IOException) {
                null
            } catch (_: SecurityException) {
                null
            }
            kolejka.add(Wynik(bajty))
        })

        sender.sendMessage(plugin.message("report-started"))
    }

    fun zatrzymaj() {
        odbior?.cancel()
        odbior = null
        pracownik?.cancel()
        pracownik = null
    }
}
```

### Etap A — przygotowanie na głównym wątku

Jeśli odbior nie jest null, raport już oczekuje na ukończenie. Odrzucamy następne żądanie. Dzięki temu nie uruchamiamy wielu operacji I/O pod wpływem wielokrotnego wykonywania komendy. To limit globalny dla całego pluginu, niezależnie od osoby wydającej komendę.

Ustalamy bezpieczną ścieżkę do config.yml wewnątrz katalogu pluginu. Nie pobieramy nazwy ani ścieżki z argumentu użytkownika. Pobieramy liczbę graczy oraz ewentualny UUID odbiorcy. Liczba jest migawką, nie żywym stanem.

Tworzymy osobną kolejkę dla konkretnego żądania. Jeżeli poprzedni pracownik skończy po wyłączeniu pluginu, nie ma dostępu do kolejki nowego żądania.

### Etap B — oczekiwanie bez blokowania

Uruchamiamy timer synchroniczny z opóźnieniem jednego ticka i okresem dziesięciu ticków. Każde wywołanie poll zajmuje krótki czas i nie czeka na pojawienie się elementu. Jeżeli kolejka jest pusta, return@Runnable kończy bieżący callback. Timer może spróbować ponownie przy następnym wykonaniu.

Gdy pojawi się wynik, anulujemy timer i czyścimy jego uchwyt. Nie potrzebujemy stale uruchomionego zadania, kiedy raport nie jest przygotowywany.

### Etap C — operacja na wątku roboczym

runTaskAsynchronously uruchamia kod poza głównym wątkiem. Pracownik ma ścieżkę pliku i kolejkę. Wywołuje Files.size, co w przypadku zwykłego pliku zwraca jego długość w bajtach. Nie przetwarza konfiguracji przez Bukkit i nie modyfikuje pliku.

IOException oznacza problem związany między innymi z dostępem do pliku. SecurityException także może oznaczać niedozwolony dostęp. W tych przypadkach zapisujemy Wynik(null), a nie pozostawiamy odbioru w oczekiwaniu na nigdy niedostarczony wynik. Nie mylimy null z 0 — pusty plik może mieć rozmiar zero.

Do kolejki zawsze trafia wynik w przewidzianych ścieżkach: albo rozmiar, albo informacja o błędzie. Nie używamy player.sendMessage ani plugin.message w zadaniu asynchronicznym.

### Etap D — wynik i sesja gracza

Po odebraniu rezultatu wracamy do świata gry na głównym wątku. Jeżeli odbiorcą był gracz, sprawdzamy, czy Bukkit.getPlayer(uuid) zwraca ten sam obiekt sesji. Operator === sprawdza tożsamość obiektu, a !== jej brak. Gracz, który wyszedł lub połączył się ponownie w trakcie przygotowywania raportu, nie otrzyma odpowiedzi przeznaczonej dla poprzedniego połączenia.

Odbiorca konsolowy nie ma UUID gracza, więc przechodzi ten warunek i otrzymuje wynik. Raport nie wystawia żadnych danych osobowych graczy — tylko liczbę.

### Co z zatrzymaniem pracownika?

Wyłączenie pluginu anuluje timer odbioru i próbuje anulować pracownika. Nie gwarantuje, że już rozpoczęta operacja dyskowa natychmiast się zakończy. Ponieważ nasza praca jest tylko odczytem metadanych i przekazuje wynik do odrębnej kolejki, nie zmienia świata ani danych w nowej sesji pluginu.

Ten mały przykład nie implementuje limitu czasu I/O. Gdyby dysk lub system plików nie odpowiadał, raport może pozostać w toku, choć główny wątek nadal działa. Nie powtarzaj bez ograniczeń takich żądań w produkcji; przy sieci i bazach danych stosujemy odpowiednie timeouty, ograniczenia współbieżności, obsługę wyjątków i świadome zamykanie zasobów. Do trwałego zapisu wrócimy w lekcji 23, a do baz i bardziej złożonej współbieżności w lekcjach 28–29.

## 13. Łączymy nowe klasy z pluginem

### Powitanie.kt

Podmieniamy klasę główną. Używamy po jednej instancji Harmonogram i Raporty, przekazując je do obsługi komendy. Rejestrujemy Harmonogram również jako listener, aby funkcja onQuit została wywołana.

```kotlin
package pl.nauka.powitanie

import org.bukkit.ChatColor
import org.bukkit.plugin.java.JavaPlugin

class Powitanie : JavaPlugin() {
    private var harmonogram: Harmonogram? = null
    private var raporty: Raporty? = null

    override fun onEnable() {
        saveDefaultConfig()
        val menu = PowitanieMenu(this)
        val podroze = Podroze(this)
        val harmonogram = Harmonogram(this)
        val raporty = Raporty(this)
        this.harmonogram = harmonogram
        this.raporty = raporty

        val komenda = checkNotNull(getCommand("powitanie")) {
            "Brak komendy powitanie w plugin.yml"
        }
        val obsluga = PowitanieCommand(this, menu, podroze, harmonogram, raporty)
        komenda.setExecutor(obsluga)
        komenda.tabCompleter = obsluga

        server.pluginManager.registerEvents(GraczListener(this), this)
        server.pluginManager.registerEvents(OchronaListener(this), this)
        server.pluginManager.registerEvents(PowitanieMenuListener(this, menu), this)

        server.pluginManager.registerEvents(harmonogram, this)
        harmonogram.odswiezPorady()

        logger.info("Konfiguracja, listenery, komenda, menu i harmonogram zostaly zaladowane.")
    }

    override fun onDisable() {
        harmonogram?.zatrzymaj()
        raporty?.zatrzymaj()
        harmonogram = null
        raporty = null
        logger.info("Powitanie zostalo wylaczone.")
    }

    fun message(
        key: String,
        placeholders: Map<String, String> = emptyMap()
    ): String {
        var text = config.getString("messages.$key")
            ?: "&cBrak komunikatu: $key"

        text = text.replace("{prefix}", config.getString("prefix") ?: "")
        placeholders.forEach { (name, value) ->
            text = text.replace("{$name}", value)
        }
        return ChatColor.translateAlternateColorCodes('&', text)
    }
}
```

Właściwości nullable pozwalają wyłączyć plugin nawet wtedy, gdy jego inicjalizacja nie doszła do końca. Na starcie tworzymy obie instancje, a w onDisable prosimy je o zakończenie zadań. Nie tworzymy nowego Harmonogram w metodzie obsługującej pojedynczą komendę.

### PowitanieCommand.kt

Dodajemy dwa argumenty konstruktora: harmonogram i raporty. W bloku when umieszczamy obsługę przypomnij, anuluj i raport. Przypomnienia wymagają gracza; raport sprawdza dodatkowe uprawnienie. Przy reload najpierw przeładowujemy konfigurację, następnie odświeżamy timer. TabCompleter oraz pomoc uwzględniają nowe polecenia i ich uprawnienia.

Pełny kod poniżej zachowuje wszystkie polecenia z wcześniejszych lekcji.

```kotlin
package pl.nauka.powitanie

import org.bukkit.Bukkit
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.command.TabCompleter
import org.bukkit.entity.Player

class PowitanieCommand(
    private val plugin: Powitanie,
    private val menu: PowitanieMenu,
    private val podroze: Podroze,
    private val harmonogram: Harmonogram,
    private val raporty: Raporty
) : CommandExecutor, TabCompleter {

    override fun onCommand(
        sender: CommandSender,
        command: Command,
        label: String,
        args: Array<out String>
    ): Boolean {
        if (!sender.hasPermission("powitanie.uzyj")) {
            sender.sendMessage(plugin.message("no-permission"))
            return true
        }

        return when (args.firstOrNull()?.lowercase()) {
            null, "pomoc" -> {
                if (args.size > 1) return false
                pokazPomoc(sender, label)
                true
            }
            "info" -> {
                if (args.size != 1) return false
                pokazInfo(sender)
                true
            }
            "witaj" -> {
                if (!sender.hasPermission("powitanie.witaj")) {
                    sender.sendMessage(plugin.message("no-permission"))
                    return true
                }
                if (args.size != 2) return false
                przywitaj(sender, args[1])
                true
            }
            "menu" -> {
                if (args.size != 1) return false
                if (sender !is Player) {
                    sender.sendMessage(plugin.message("player-only"))
                    return true
                }
                menu.open(sender)
                true
            }
            "pozycja", "blok", "spawn", "ustawdom", "dom", "ustawwarp", "warp" -> {
                val opcja = args[0].lowercase()
                val wymagane = if (opcja == "ustawwarp" || opcja == "warp") 2 else 1
                if (args.size != wymagane) return false
                if (sender !is Player) {
                    sender.sendMessage(plugin.message("player-only"))
                    return true
                }
                if (opcja == "ustawwarp" && !sender.hasPermission("powitanie.ustawwarp")) {
                    sender.sendMessage(plugin.message("no-permission"))
                    return true
                }

                when (opcja) {
                    "pozycja" -> podroze.pokazPozycje(sender)
                    "blok" -> podroze.pokazBlok(sender)
                    "spawn" -> podroze.spawn(sender)
                    "ustawdom" -> podroze.ustawDom(sender)
                    "dom" -> podroze.dom(sender)
                    "ustawwarp" -> podroze.ustawWarp(sender, args[1])
                    "warp" -> podroze.warp(sender, args[1])
                }
                true
            }
            "przypomnij", "anuluj" -> {
                if (args.size != 1) return false
                if (sender !is Player) {
                    sender.sendMessage(plugin.message("player-only"))
                    return true
                }
                if (args[0].equals("przypomnij", ignoreCase = true)) {
                    harmonogram.przypomnij(sender)
                } else {
                    harmonogram.anuluj(sender)
                }
                true
            }
            "raport" -> {
                if (!sender.hasPermission("powitanie.raport")) {
                    sender.sendMessage(plugin.message("no-permission"))
                    return true
                }
                if (args.size != 1) return false
                raporty.uruchom(sender)
                true
            }
            "reload" -> {
                if (!sender.hasPermission("powitanie.reload")) {
                    sender.sendMessage(plugin.message("reload-no-permission"))
                    return true
                }
                if (args.size != 1) return false
                plugin.reloadConfig()
                harmonogram.odswiezPorady()
                sender.sendMessage(plugin.message("reload-success"))
                true
            }
            else -> false
        }
    }

    private fun pokazPomoc(sender: CommandSender, label: String) {
        sender.sendMessage(plugin.message("help-header"))
        sender.sendMessage(plugin.message("help-base", mapOf("label" to label)))

        if (sender is Player) {
            sender.sendMessage(plugin.message("help-info", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-menu", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-position", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-block", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-spawn", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-sethome", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-home", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-warp", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-remind", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-cancel", mapOf("label" to label)))
            if (sender.hasPermission("powitanie.ustawwarp")) {
                sender.sendMessage(plugin.message("help-setwarp", mapOf("label" to label)))
            }
        }
        if (sender.hasPermission("powitanie.witaj")) {
            sender.sendMessage(plugin.message("help-welcome", mapOf("label" to label)))
        }
        if (sender.hasPermission("powitanie.raport")) {
            sender.sendMessage(plugin.message("help-report", mapOf("label" to label)))
        }
        if (sender.hasPermission("powitanie.reload")) {
            sender.sendMessage(plugin.message("help-reload", mapOf("label" to label)))
        }
    }

    private fun pokazInfo(sender: CommandSender) {
        if (sender !is Player) {
            sender.sendMessage(plugin.message("player-only"))
            return
        }
        sender.sendMessage(plugin.message("info-name", mapOf("player" to sender.name)))
        sender.sendMessage(plugin.message("info-uuid", mapOf("uuid" to sender.uniqueId.toString())))
        sender.sendMessage(plugin.message("info-world", mapOf("world" to sender.world.name)))
    }

    private fun przywitaj(sender: CommandSender, nick: String) {
        val cel = Bukkit.getPlayerExact(nick)
        if (cel == null || (sender is Player && !sender.canSee(cel))) {
            sender.sendMessage(plugin.message("player-not-found"))
            return
        }
        cel.sendMessage(
            plugin.message("welcome-received", mapOf("player" to cel.name, "sender" to sender.name))
        )
        sender.sendMessage(plugin.message("welcome-sent", mapOf("player" to cel.name)))
    }

    override fun onTabComplete(
        sender: CommandSender,
        command: Command,
        alias: String,
        args: Array<out String>
    ): List<String> {
        if (!sender.hasPermission("powitanie.uzyj")) return emptyList()
        if (args.size == 1) {
            val opcje = mutableListOf("pomoc")
            if (sender is Player) {
                opcje.add("info")
                opcje.add("menu")
                opcje.addAll(listOf("pozycja", "blok", "spawn", "ustawdom", "dom", "warp", "przypomnij", "anuluj"))
                if (sender.hasPermission("powitanie.ustawwarp")) opcje.add("ustawwarp")
            }
            if (sender.hasPermission("powitanie.witaj")) opcje.add("witaj")
            if (sender.hasPermission("powitanie.reload")) opcje.add("reload")
            if (sender.hasPermission("powitanie.raport")) opcje.add("raport")
            return opcje.filter { it.startsWith(args[0], ignoreCase = true) }
        }
        if (args.size == 2 &&
            args[0].equals("witaj", ignoreCase = true) &&
            sender.hasPermission("powitanie.witaj")
        ) {
            return Bukkit.getOnlinePlayers()
                .filter { sender !is Player || sender.canSee(it) }
                .map { it.name }
                .filter { it.startsWith(args[1], ignoreCase = true) }
                .sorted()
        }
        if (args.size == 2 && sender is Player &&
            args[0].equals("warp", ignoreCase = true)
        ) {
            return podroze.podpowiedziWarpow(args[1])
        }
        return emptyList()
    }
}
```

Zwróć uwagę, że oczekujące przypomnienia i raport nie są usuwane przez naszą komendę reload. Odświeżane są wyłącznie cykliczne podpowiedzi, a nowe komunikaty będą odczytywane przy wykonaniu zadania. To inna operacja niż wyłączenie pluginu lub restart serwera.

## 14. Konfiguracja YAML i kompletny projekt

W pliku src/main/resources/config.yml dodaj pod istniejącą sekcją settings dwa ustawienia (nie twórz drugiej sekcji settings):

```yaml
  tips-enabled: false
  tips-interval-seconds: 60
```

W sekcji messages dopisz nowe klucze. Nie usuwaj wcześniejszych wiadomości.

```yaml
  # Harmonogram - lekcja 22
  reminder-pending: "{prefix}&eMasz juz oczekujace przypomnienie."
  reminder-text: "{prefix}&aPamietaj: /pw pomoc pokazuje dostepne komendy."
  reminder-scheduled: "{prefix}&aPrzypomnienie za 100 tickow (okolo 5 sekund)."
  reminder-none: "{prefix}&7Nie masz oczekujacego przypomnienia."
  reminder-cancelled: "{prefix}&aAnulowano przypomnienie."
  tip-text: "{prefix}&ePodpowiedz: /pw menu otwiera menu pluginu."
  report-busy: "{prefix}&eInny raport jest w toku. Sprobuj pozniej."
  report-started: "{prefix}&7Przygotowuje raport..."
  report-error: "{prefix}&cNie mozna odczytac rozmiaru config.yml."
  report-result: "{prefix}&7Gracze online w chwili zlecenia: &f{online}&7 | Rozmiar config.yml: &f{bytes} B"
  help-remind: "&7/{label} przypomnij &8- &fprzypomnienie za 100 tickow"
  help-cancel: "&7/{label} anuluj &8- &fanuluje przypomnienie"
  help-report: "&7/{label} raport &8- &fdiagnostyka konfiguracji"
```

W pliku plugin.yml zmieniamy wersję i dokładamy uprawnienie powitanie.raport. Kompletna zawartość:

```yaml
name: Powitanie
version: '1.6.0'
main: pl.nauka.powitanie.Powitanie
api-version: '1.21.11'
description: Pierwszy plugin edukacyjny

commands:
  powitanie:
    description: Komendy pluginu Powitanie
    usage: '/<command> pomoc'
    aliases: [pw]
    permission: powitanie.uzyj

permissions:
  powitanie.uzyj:
    description: Dostep do komendy Powitanie
    default: true
  powitanie.witaj:
    description: Wysylanie powitania innemu graczowi
    default: op
  powitanie.reload:
    description: Przeladowanie konfiguracji pluginu
    default: op
  powitanie.ustawwarp:
    description: Tworzenie i aktualizacja publicznych warpow
    default: op
  powitanie.raport:
    description: Diagnostyka pliku konfiguracji i liczby graczy
    default: op
```

Pamiętaj o zmianie wersji w build.gradle.kts na 1.6.0, zachowując konfigurację Spigot API i Kotlin runtime z lekcji 15.

Kompletna struktura źródeł:

```text
src/main/
├── kotlin/pl/nauka/powitanie/
│   ├── Powitanie.kt
│   ├── PowitanieCommand.kt
│   ├── Harmonogram.kt
│   ├── Raporty.kt
│   ├── Podroze.kt
│   ├── GraczListener.kt
│   ├── OchronaListener.kt
│   ├── PowitanieMenu.kt
│   ├── PowitanieMenuHolder.kt
│   └── PowitanieMenuListener.kt
└── resources/
    ├── plugin.yml
    └── config.yml
```

**Projekt do pobrania:** [22_powitanie.zip](../projekty/22_powitanie.zip).

Archiwum zawiera wszystkie źródła i zasoby do projektu Gradle z lekcji 15 — także te, których w tej lekcji nie zmieniamy. Rozpakuj je i przenieś zawartość src do istniejącego projektu. Nie jest to skompilowany JAR ani osobny Gradle Wrapper.

Jeśli masz już config.yml w katalogu plugins/Powitanie na serwerze, saveDefaultConfig nie zastąpi Twojego pliku. Dopisz nowe opcje i komunikaty do istniejących sekcji (albo na testowym serwerze po wykonaniu kopii wygeneruj czystą konfigurację). Wartości domyślne są dostępne również z zasobu w JAR.

## 15. Budujemy i sprawdzamy działanie

Najpierw zatrzymaj lokalny serwer komendą stop. Zbuduj projekt, tak jak w lekcji 16:

Linux/macOS:

```bash
./gradlew clean build
```

Windows:

```powershell
.\gradlew.bat clean build
```

W katalogu build/libs odszukaj Powitanie-1.6.0-all.jar (nazwa zależy od ustawień Gradle). Usuń poprzedni JAR Powitanie z katalogu plugins i wstaw nowy, zachowując kopię konfiguracji. Nie zostawiaj jednocześnie dwóch wersji. Uruchom serwer, sprawdź konsolę i zaloguj się do gry.

### Próba A — opóźnione przypomnienie

1. Wpisz /pw przypomnij.
2. Otrzymasz informację o zaplanowaniu.
3. W trakcie oczekiwania poruszaj się i wykonaj /pw info.
4. Po 100 tickach powinna pojawić się druga wiadomość.

Serwer nie powinien się zatrzymać podczas oczekiwania. Po wykonaniu przypomnienia możesz zaplanować kolejny egzemplarz.

### Próba B — duplikat i anulowanie

Wpisz /pw przypomnij dwa razy szybko, a następnie /pw anuluj. Pierwsze polecenie ma zaplanować zadanie, drugie poinformować, że już istnieje, a trzecie je anulować. Odczekaj dłużej niż pięć sekund przy normalnym TPS. Przypomnienie nie powinno nadejść. Kolejne /pw anuluj informuje o braku zadania.

### Próba C — wyjście gracza

Zaplanuj przypomnienie, natychmiast wyjdź z gry i wróć. W nowej sesji nie powinna pojawić się wiadomość ze starego zadania. Zaloguj też drugiego gracza, jeśli masz możliwość. Obaj mogą niezależnie zlecać i anulować własne przypomnienia.

### Próba D — cykliczne podpowiedzi i reload

W serwerowym config.yml ustaw tips-enabled: true oraz tips-interval-seconds: 10. Wykonaj /pw reload jako operator. Obserwuj około trzy cykle. Następnie zmień okres na 20 i wykonaj reload dwukrotnie. Powinien pozostać jeden timer, a okres liczy się od ostatniego przeładowania. Ustaw tips-enabled: false, przeładuj i sprawdź, czy podpowiedzi przestały przychodzić.

### Próba E — asynchroniczny raport

W konsoli wpisz pw raport, a następnie w grze (z odpowiednim uprawnieniem) /pw raport. Wynik może pojawić się szybko. Sprawdź liczbę online oraz rozmiar pliku config.yml w bajtach we właściwościach pliku; rozmiar na dysku może oznaczać inną wartość niż długość pliku. Nie zmieniaj pliku pomiędzy zleceniem i pomiarem.

Wykonaj polecenie jako gracz bez powitanie.raport. Oczekuj odmowy i braku podpowiedzi tej opcji. Żeby łatwiej zobaczyć blokadę duplikatów, możesz na osobnej kopii testowej zwiększyć okres odbioru wyniku do 100L oraz pierwsze opóźnienie do 100L, a po teście przywrócić 1L, 10L. Nie spowalniaj głównego wątku przez sleep.

### Próba F — błąd odczytu i wyłączenie

Na testowym serwerze, po wykonaniu kopii pliku, zmień tymczasowo nazwę config.yml na config-kopia.yml podczas działania pluginu. Nie wykonuj reload. Użyj raportu i oczekuj komunikatu o błędzie; następnie przywróć nazwę config.yml i sprawdź kolejny raport. Jeśli katalog jest zarządzany przez inne narzędzie, wykonaj tę próbę wyłącznie na kopii lokalnej.

Zaplanuj przypomnienie, zatrzymaj serwer i uruchom ponownie. Nie powinno istnieć stare przypomnienie; dokładnie jeden nowy timer podpowiedzi uruchomi się tylko wtedy, gdy jest włączony w konfiguracji.

### Próba G — regresja

Sprawdź /pw pomoc, /pw menu, /pw ustawdom, /pw dom, /pw warp i ochronę bloków. Nowy Harmonogram nie zastąpił innych klas. Sprawdź również normalną komendę reload, uprawnienia i podpowiedzi klawiszem Tab.

## 16. Wydajność — co rzeczywiście możemy zrobić?

Dobre działanie pluginu nie polega na umieszczeniu każdego wywołania w zadaniu asynchronicznym. Liczy się nakład pracy, częstotliwość, dostęp do właściwych danych i unikanie zbędnego oczekiwania.

| Problem | Lepsze podejście |
|---|---|
| Polling co tick bez potrzeby | Reakcja na event lub rozsądny okres; zatrzymywanie niepotrzebnych timerów. |
| Wiadomość do każdego gracza z osobnego timera | Jedno zadanie cykliczne i pętla po aktualnych graczach. |
| Bardzo duża synchroniczna pętla po blokach | Ograniczona porcja pracy na tick lub bezpieczniejsze API; nie przenosimy zmian bloków przypadkowo poza główny wątek. |
| Nieograniczone I/O w zadaniu | Limit równoczesnych żądań, odpowiednie timeouty, obsługa błędów. |
| Ciągłe zapytania do tego samego pliku | Przemyślana pamięć podręczna i aktualizowanie wtedy, gdy potrzebne. |
| Log co tick | Loguj istotne informacje, błędy i diagnostykę z rozsądną częstotliwością. |

Możemy orientacyjnie zmierzyć czas trwania czystej operacji za pomocą System.nanoTime(). To pomiar różnicy czasu, nie godziny dnia.

```kotlin-run
fun main() {
    val start = System.nanoTime()
    val suma = (1..1000).sum()
    val czasNs = System.nanoTime() - start
    val czasMs = czasNs / 1_000_000.0

    println("Suma: $suma")
    println("Czas w ms: $czasMs")
}
```

Suma będzie wynosiła 500500. Czas zależy od sprzętu, środowiska, rozgrzania JVM i innych procesów. Jeden pomiar nie jest rzetelnym benchmarkiem. Nie dodawaj ciężkich pętli do serwera tylko po to, aby wywołać lagi. W rzeczywistej diagnostyce obserwujemy logi, dostępne metryki TPS/MSPT i używamy profilera dopasowanego do konkretnego serwera. W Spigot i Paper narzędzia i ich komendy mogą się różnić.

## 17. Typowe błędy

| Błąd | Dlaczego? | Jak poprawić? |
|---|---|---|
| Thread.sleep wewnątrz komendy | Wstrzymuje główny wątek. | Zaplanuj runTaskLater. |
| Mylenie sekund z tickami | Opóźnienie 5L to 5 ticków, nie 5 sekund. | Przelicz sekundy razy 20L. |
| Nowy timer przy każdym reload | Poprzedni timer nadal wysyła wiadomości. | Anuluj go przed utworzeniem nowego. |
| Teleportowanie w runTaskAsynchronously | Operacja na stanie gry poza właściwym wątkiem. | Wykonaj teleportację synchronicznie. |
| Gracz wychodzi przed wykonaniem zadania | Stary odbiorca nie jest już aktualny. | UUID, weryfikacja sesji i anulowanie w onQuit. |
| Zwykła mapa modyfikowana na dwóch wątkach | Wyścigi, nieprzewidywalna widoczność danych. | Jeden właściciel danych lub odpowiednie mechanizmy współbieżności. |
| Brak wyniku przy IOException | Synchroniczny odbiór czeka bez końca. | Przekaż także wynik błędu. |
| Blokujący get/join w komendzie | Główny wątek oczekuje na pracownika. | Odbieraj wynik później bez blokowania. |
| Zadania pozostawione po wyłączeniu | Niepotrzebna praca i referencje. | Anuluj uchwyty i wyczyść stan. |

## 18. Zadania do samodzielnego wykonania

Nie zaglądaj do odpowiedzi przed wykonaniem próby. Przykłady z Bukkit API testuj na lokalnym serwerze.

### Zadanie 1 — przeliczanie ticków (łatwe)

Napisz samodzielną funkcję ticki(sekundy: Long): Long, która przelicza nieujemną liczbę sekund na ticki. Wywołaj ją dla 1, 15 i 120 sekund. Ustal oczekiwane wyniki. Dla uproszczenia przyjmij zakres 0–3600 sekund.

### Zadanie 2 — spóźnione wykonanie (łatwe)

Co wypisze poniższy kod, gdy zostanie wykonany w zwykłej komendzie Spigot? W jakiej kolejności? Ile mniej więcej sekund upłynie przed ostatnim logiem przy 20 TPS i przy 10 TPS?

```kotlin
plugin.logger.info("A")
Bukkit.getScheduler().runTaskLater(plugin, Runnable {
    plugin.logger.info("B")
}, 60L)
plugin.logger.info("C")
```

### Zadanie 3 — okres podpowiedzi (łatwe)

Zmień serwerowy config.yml tak, aby włączone podpowiedzi trafiały do graczy mniej więcej raz na pół minuty przy 20 TPS. Przeładuj konfigurację. Ile ticków wynosi okres? Co stanie się po dwukrotnym reload?

### Zadanie 4 — osobna funkcja przypomnienia (średnie)

Zmień metodę przypomnij tak, aby oczekiwała około 10 sekund przy 20 TPS. Popraw także opis w konfiguracji. Zachowaj blokadę duplikatów i anulowanie.

### Zadanie 5 — wybór wątku (średnie)

Przypisz do głównego wątku lub do pracy asynchronicznej: odczyt listy graczy, obliczanie sumy dużej listy liczb skopiowanej wcześniej, sprawdzenie rozmiaru pliku, ustawienie bloku, wysłanie diagnozy graczowi, zapytanie do bazy danych. Wyjaśnij, które dane należy skopiować przed przekazaniem pracy.

### Zadanie 6 — kolejka wyników (średnie)

Napisz samodzielny program z ConcurrentLinkedQueue<Int>. Dodaj liczby 4, 8, 15. Pobieraj je za pomocą poll, aż pojawi się null i wyświetl sumę. Nie używaj sleep ani dodatkowego wątku.

### Zadanie 7 — status przypomnienia (trudniejsze)

Dodaj komendę /pw statusprzypomnienia, która mówi graczowi, czy ma aktywne oczekujące przypomnienie. Nie ujawniaj prywatnej mapy. Uwzględnij pomoc, podpowiedzi, sprawdzenie argumentów i wiadomość z config.yml. Nie podawaj czasu pozostałego do wykonania, ponieważ nie przechowujemy tej informacji.

### Zadanie 8 — zaliczenie: Powitanie 1.6.1

Zbuduj wersję ze statusem przypomnienia oraz konfigurowalnym opóźnieniem w sekundach. Ogranicz jego wartość do 1–60 sekund. Wartość odczytuj przy planowaniu nowego przypomnienia, zmiana nie powinna wpływać na już zaplanowane zadania. Użyj placeholdera {seconds} w komunikacie. Wykonaj próby A–G i opisz, dlaczego asynchroniczne raportowanie nie wywołuje Bukkit API.

## 19. Mini-test

1. Ile ticków na sekundę docelowo wykonuje Spigot?
2. Ile nominalnie milisekund ma budżet jednego ticka przy 20 TPS?
3. Ile ticków odpowiada 15 sekundom przy 20 TPS?
4. Dlaczego 100 ticków nie gwarantuje dokładnie 5 sekund?
5. Czym różnią się runTaskLater i runTaskTimer?
6. Co przechowuje obiekt BukkitTask i jak odwołać zadanie?
7. Dlaczego Thread.sleep nie jest metodą oczekiwania wewnątrz komendy?
8. Czy teleportację gracza możemy wykonać w runTaskAsynchronously?
9. Dlaczego ponownie sprawdzamy odbiorcę przypomnienia?
10. Co zrobić z poprzednim timerem przy reload?
11. Jaką rolę pełnią migawka i ConcurrentLinkedQueue w raporcie?
12. Czy cancel gwarantuje natychmiastowe przerwanie rozpoczętego asynchronicznego I/O?

## 20. Odpowiedzi i przykładowe rozwiązania

### Zadanie 1 — przeliczanie

```kotlin-run
fun ticki(sekundy: Long): Long {
    require(sekundy in 0L..3600L)
    return sekundy * 20L
}

fun main() {
    println(ticki(1L))
    println(ticki(15L))
    println(ticki(120L))
}
```

Wyniki: 20, 300, 2400. require nie pozwala przekroczyć przyjętego zakresu argumentu.

### Zadanie 2 — kolejność

Najpierw A, potem C, po 60 tickach B. Przy stałych 20 TPS jest to około 3 sekund, przy 10 TPS około 6 sekund.

### Zadanie 3 — timer

settings.tips-enabled: true, settings.tips-interval-seconds: 30, okres 600 ticków. Każdy reload anuluje poprzednie zadanie, więc po drugim reload działa tylko jeden timer liczony od nowa.

### Zadanie 4 — opóźnienie

Zmień 100L na 200L w wywołaniu runTaskLater w Harmonogram. W config.yml zaktualizuj reminder-scheduled i help-remind do 200 ticków (około 10 sekund). Nie zmieniaj mechanizmu mapy i eventu quit.

### Zadanie 5 — wybór wątku

Główny wątek: lista graczy, ustawienie bloku, wysłanie diagnozy. Praca asynchroniczna: duże czyste obliczenie, Files.size, zapytanie do bazy. Przed zadaniem roboczym należy przygotować niezmienny zestaw prostych danych, np. UUID, wartości liczbowe, kopię listy bez żywych obiektów serwera i ścieżkę pliku. Wynik wraca na główny wątek. Baza wymaga także limitów i obsługi błędów.

### Zadanie 6 — kolejka

```kotlin-run
import java.util.concurrent.ConcurrentLinkedQueue

fun main() {
    val kolejka = ConcurrentLinkedQueue<Int>()
    kolejka.add(4)
    kolejka.add(8)
    kolejka.add(15)

    var suma = 0
    while (true) {
        val liczba = kolejka.poll() ?: break
        suma += liczba
    }
    println(suma)
}
```

Wynik: 27. W przykładzie całość działa w jednym wątku, więc null oznacza, że zakończyliśmy pobieranie wszystkich wcześniej dodanych elementów. W realnej kolejce współbieżnej null oznacza tylko brak dostępnego elementu w tej chwili.

### Zadanie 7 — status

Dodaj do klasy Harmonogram:

```kotlin
fun czyOczekuje(uuid: UUID): Boolean {
    return uuid in przypomnienia
}
```

Do when w PowitanieCommand (po sprawdzeniu podstawowego uprawnienia) dodaj:

```kotlin
"statusprzypomnienia" -> {
    if (args.size != 1) return false
    if (sender !is Player) {
        sender.sendMessage(plugin.message("player-only"))
        return true
    }
    val key = if (harmonogram.czyOczekuje(sender.uniqueId)) {
        "reminder-pending"
    } else {
        "reminder-none"
    }
    sender.sendMessage(plugin.message(key))
    true
}
```

Istniejące klucze już zawierają odpowiednie wiadomości. Dodaj nowy klucz pomocniczy help-reminder-status do messages z opisem /{label} statusprzypomnienia, wyświetl go przez plugin.message w sekcji pomocy dla gracza i dopisz statusprzypomnienia do listy opcji gracza w TabCompleter. Nie zwracaj mapy z klasy.

### Zadanie 8 — konfigurowane opóźnienie

W settings dopisz:

```yaml
  reminder-delay-seconds: 5
```

W metodzie przypomnij, po sprawdzeniu duplikatu, dodaj:

```kotlin
val sekundy = plugin.config.getLong("settings.reminder-delay-seconds", 5L)
    .coerceIn(1L, 60L)
val opoznienie = sekundy * 20L
```

Przekaż opoznienie zamiast 100L do runTaskLater. Po zaplanowaniu wyślij:

```kotlin
gracz.sendMessage(plugin.message("reminder-scheduled",
    mapOf("seconds" to sekundy.toString())))
```

W config.yml ustaw reminder-scheduled na wiadomość „Przypomnienie za około {seconds} sekund przy 20 TPS” z dotychczasowym prefiksem, a help-remind na opis konfiguracji opóźnienia zamiast stałej liczby ticków. Zmień wersję w plugin.yml i build.gradle.kts na 1.6.1.

Zaliczenie: brak duplikatów, brak starego przypomnienia po wyjściu, brak podwójnego timera po reload, poprawne uprawnienia i działający raport, również gdy plik jest niedostępny.

### Mini-test — odpowiedzi

1. 20.
2. Około 50 ms.
3. 300.
4. Czas zależy od tempa pracy serwera.
5. Later wykonuje się raz po opóźnieniu, Timer wykonuje się cyklicznie.
6. To uchwyt do zaplanowanego zadania; używamy cancel().
7. Zatrzymuje główny wątek i opóźnia ticki.
8. Nie w modelu używanym w tej lekcji. Teleportujemy synchronicznie.
9. Gracz mógł wyjść; nie chcemy wysłać wiadomości do nieaktualnej sesji.
10. Anulować, wyczyścić uchwyt i utworzyć jeden nowy, jeśli opcja jest aktywna.
11. Migawka odłącza dane od bieżącego stanu serwera, a kolejka bezpiecznie przekazuje niemodyfikowany wynik do odbioru na głównym wątku.
12. Nie. Rozpoczęta operacja może dokończyć pracę; potrzebujemy rozsądnego projektu cyklu życia i ograniczeń I/O.

## 21. Podsumowanie

Dzisiaj nauczyłaś się planować działania w czasie, nie zatrzymując serwera. Potrafisz odróżnić ticki od sekund, TPS od MSPT, a także jednorazowe zadanie od zadania cyklicznego. Wiesz, dlaczego nie wolno operować na świecie z asynchronicznego pracownika oraz jak rozdzielić przygotowanie danych, wykonanie I/O i odebranie wyniku.

Powitanie 1.6.0 zachowuje wszystkie wcześniejsze funkcje i dodaje przypomnienia, podpowiedzi oraz prosty raport diagnostyczny. Docelowy projekt to [22_powitanie.zip](../projekty/22_powitanie.zip). Nie umieszczaj wygenerowanych JAR-ów, danych serwera ani rozpakowanego katalogu projektu w repozytorium kursu.

## Dokumentacja

- [Spigot API — BukkitScheduler](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/scheduler/BukkitScheduler.html)
- [Spigot API — BukkitTask](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/scheduler/BukkitTask.html)
- [Spigot API — BukkitRunnable](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/scheduler/BukkitRunnable.html)
- [Spigot API — Bukkit](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/Bukkit.html)
- [JDK 21 — ConcurrentLinkedQueue](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ConcurrentLinkedQueue.html)
- [JDK 21 — Files](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/nio/file/Files.html)

---

**Następna: Poziom IV — Lekcja 7 (23) — Trwałe dane pluginu.** Nauczymy się zapisywać i odczytywać dane tak, aby domy oraz warpy nie znikały po ponownym uruchomieniu serwera.
