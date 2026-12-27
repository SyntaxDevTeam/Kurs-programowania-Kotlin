# Poziom V — Lekcja 7 (31) — Projekt etapowy — rozbudowany plugin Paper

**Poziom:** V — Przejście na Paper i bardziej zaawansowane pluginy  
**Lekcja:** 7 z 7 w Poziomie V (31 z 36 w całym kursie)  
**Temat:** Paper, Brigadier, trwałość SQL, diagnostyka i próby odbiorowe  
**Czas:** 3 spotkania po 90 minut i próby na serwerze  
**Potrzebujesz:** IntelliJ IDEA, JDK 21, Wrapper Gradle 9.3.0, internet przy pierwszym uruchomieniu, odizolowany Paper 1.21.11 i SimpleWarpX 1.7.0  
**Wymagana wiedza:** Zależności opcjonalne, usługi, własne zdarzenia i anulowanie

**Cel lekcji.** Odtworzysz przerwaną podróż, odczytasz stan z komendy i przygotujesz dowody do zgłoszenia.

## 1. Na liście jest, ale nie działa

Dostajesz zgłoszenie od Oli. Po restarcie nie może wrócić na rynek. Pierwsza myśl to utrata danych. Zanim otworzysz bazę, poproś o jedną informację. Czy rynek pojawia się na liście? Tak. Czy komenda sprawdzająca nazwę go rozpoznaje? Również tak. A gdy administrator sam podchodzi na rynek, podróż nagle działa.

Co zmieniło się po przyjściu administratora? W pobliżu gracza serwer wczytał fragment świata. Plugin ostrożnie odmawia podróży do niewczytanego miejsca. Odczyt nazwy z pamięci i zgoda na przeniesienie postaci odpowiadają na różne pytania. To dobry trop. Żeby go potwierdzić, musisz jeszcze wykluczyć zmianę innych warunków.

Dzisiaj zamykasz piąty poziom kursu. Twoim zadaniem jest odtworzenie zgłoszenia i zebranie takiego zestawu obserwacji, żeby druga osoba mogła dojść do tego samego wniosku.

## 2. Cztery informacje zamiast zrzutu bazy

Wyobraź sobie mały panel diagnostyczny. Pierwsze pole mówi, czy zakończyło się ładowanie. Drugie pokazuje liczbę punktów dostępnych w pamięci. Trzecie liczy graczy czekających na podróż. Ostatnie mówi, czy usługa czeka jeszcze na odbiór wyniku operacji bazy danych.

Co może zobaczyć operator w trakcie zapisu nowego miejsca? Przez krótką chwilę licznik punktów może wskazywać dwa, choć dodajesz trzeci. Po odebraniu potwierdzenia podmieniamy mapę i pojawia się trzy. Przy szybkim dysku możesz w ogóle nie uchwycić stanu pośredniego. Brak takiej obserwacji nie świadczy o pominięciu zapisu.

Diagnostyka korzysta z istniejącego stanu. Jeżeli przy każdym pytaniu otworzysz połączenie z bazą, sama dołożysz pracy do kolejki, której długość próbujesz zrozumieć. W naszym przypadku w ogóle nie mierzymy długości kolejki. Mamy jedno miejsce na odbiornik i widzimy, czy jest zajęte.

### Zatrzymaj się przy wyniku

Najpierw zapisz przewidywany wynik. Uruchom program i porównaj go z notatką.

```kotlin-run
fun main() {
    val waiting = mutableSetOf<String>()
    println(waiting.size)
    waiting.add("Ola")
    waiting.add("Ola")
    println(waiting.size)
    waiting.remove("Ola")
    println(waiting.size)
}
```

Wynik `0, 1, 0` wynika z unikalności elementów zbioru. W projekcie mapa przechowuje także uchwyt zadania. Samo nadpisanie uchwytu nie anuluje starego zadania.

## 3. Dwie osoby i jedna podróż

Przygotuj dwa konta. Ola będzie zwykłą uczestniczką gry, a ty operatorką. Ustaw piętnaście sekund oczekiwania. Na początku nikt nie czeka. Poproś Olę o wejście na rynek i odczytaj licznik. Powinnaś zobaczyć jedną osobę. Poproś ją o przejście na sąsiedni blok. Licznik powinien wrócić do zera.

Teraz powtórz próbę, zmieniając tylko jeden szczegół. Ola ma obrócić głowę, pozostając na miejscu. Obrót zmienia kierunek patrzenia, lecz nie zmienia bloku. Odliczanie powinno trwać dalej. Ten drugi eksperyment wykryje błąd, którego sama próba z chodzeniem nigdy nie pokaże. Gdyby program anulował podróż przy każdym ruchu kamery, pierwsza próba nadal zakończyłaby się zgodnie z oczekiwaniem.

Przy trzecim podejściu zostaw Olę w spokoju, a sama zmień położenie rynku i zaczekaj na potwierdzenie przed końcem odliczania. Plugin powinien wykryć zmianę celu. W ten sposób sprawdzasz współpracę zapisu, pamięci i zadania odłożonego w czasie.

## 4. Wróć do zgłoszenia

Wybierz kamienną platformę daleko od miejsca startowego świata. Upewnij się, że nie ma tam stale wczytanych fragmentów ani innych graczy. Po zapisaniu punktu odejdź. Po ponownym uruchomieniu serwera najpierw sprawdź nazwę i liczbę punktów. Dopiero potem spróbuj podróży.

Jeśli masz dostęp do debuggera na serwerze testowym, ustaw punkt zatrzymania przy warunku sprawdzającym wczytanie fragmentu. Wygodniejsza bywa obserwacja wyniku bez zatrzymywania serwera. Długie zatrzymanie głównego wątku może uruchomić mechanizm wykrywania zawieszenia. Nie wykonuj takiej próby na serwerze graczy.

Gdy administrator podejdzie do platformy, powtórz próbę, pozostawiając podłoże i uprawnienia bez zmian. Jeżeli warunek przeszedł od fałszu do prawdy, a podróż się udała, masz dowód wspierający hipotezę. Jeżeli obie próby widziały wczytany fragment, sprawdź granicę świata, podłoże oraz wolną przestrzeń na wysokości stóp i głowy.

Ostatnim zadaniem jest krótka wiadomość dla Oli. Powiedz, co udało się potwierdzić, dlaczego lista działała przez cały czas i co może zrobić do czasu zmiany zasad ładowania. W ten sposób techniczna obserwacja staje się użyteczną odpowiedzią.

## Warsztat w SimpleWarpX 1.7.0

Wróć do funkcji `go`. Odnajdź wybór celu, rezerwację w `pending`, ponowną kontrolę i wywołanie teleportacji. W `WarpCommand` dodaj `diag` z kontrolą `simplewarpx.manage`. Ogranicz też podpowiedzi i pomoc. Sama komenda przechodzi przez wcześniejszy warunek `ready`, więc przy starcie zobaczysz komunikat o ładowaniu. Brak gotowości diagnozuj także w logu.

| Próba | Czynność | Kryterium |
|---|---|---|
| Brigadier | `/swxinfo check rynek` i podpowiedź po `ry` | Nazwa istnieje i jest podpowiadana |
| Zapis | `/swx set port`, potwierdzenie, pełny restart | Port wraca bez odtwarzania YAML |
| Zdarzenie Paper | `cancel-on-jump: true`, przeładuj i skocz | Odliczanie znika |
| Integracja | `closed-warp: rynek` | Odmowa przed wpisem do pending |
| Prywatność | Zwykłe konto wpisuje `/swx diag` | Brak danych diagnostycznych |
| Zgodność | Ten sam JAR na drugiej kopii Paper | Zanotuj oba numery buildów i wyniki oddzielnie |

W `SqlStoreTest` znajdź próbę wycofania transakcji. Wyjaśnij, czemu pozytywny wynik nie wystarcza do zaliczenia wiersza o skoku. Nie wymuszaj ładowania chunków na głównym wątku tylko po to, żeby usunąć komunikat odmowy.

### WarpService.kt

Stan bieżący, bez zapytania do bazy. Pole sqlPending obejmuje również chwilę między ukończeniem zadania a odebraniem wyniku.

Plik `src/main/kotlin/pl/nauka/simplewarpx/WarpService.kt`

```kotlin
fun diagnostics() = "ready=$ready points=${points.size} waiting=${pending.size} sqlPending=${receiver != null}"
```

### WarpService.kt

Czytaj od pierwszego return null. `floorDiv` działa również dla ujemnych współrzędnych. Blok o X równym -1 należy do chunka -1.

Plik `src/main/kotlin/pl/nauka/simplewarpx/WarpService.kt`

```kotlin
private fun safeTarget(p: WarpPoint): Location? {
        val world = Bukkit.getWorld(p.worldId) ?: return null
        if (p.y <= world.minHeight || p.y >= world.maxHeight - 1) return null
        if (!world.isChunkLoaded(Math.floorDiv(p.x, 16), Math.floorDiv(p.z, 16))) return null

        val target = Location(world, p.x + 0.5, p.y.toDouble(), p.z + 0.5, p.yaw, p.pitch)
        val border = world.worldBorder
        if (!border.isInside(target.clone().add(-0.49, 0.0, -0.49)) ||
            !border.isInside(target.clone().add(0.49, 0.0, 0.49))
        ) return null

        if (world.getBlockAt(p.x, p.y - 1, p.z).type !in safeGround) return null
        if (!world.getBlockAt(p.x, p.y, p.z).type.isAir) return null
        if (!world.getBlockAt(p.x, p.y + 1, p.z).type.isAir) return null
        return target
    }
```

### WarpListener.kt

Porównaj ruch, skok oraz zmianę świata przez inny plugin. Wyjście usuwa zadanie.

Plik `src/main/kotlin/pl/nauka/simplewarpx/WarpListener.kt`

```kotlin
package pl.nauka.simplewarpx

import com.destroystokyo.paper.event.player.PlayerJumpEvent
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.entity.PlayerDeathEvent
import org.bukkit.event.player.PlayerMoveEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.event.player.PlayerTeleportEvent

internal class WarpListener(
    private val plugin: SimpleWarpX,
    private val service: WarpService
) : Listener {
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onJump(event: PlayerJumpEvent) {
        if (!plugin.config.getBoolean("cancel-on-jump", false)) return
        service.cancel(event.player, "jumped")
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onMove(event: PlayerMoveEvent) {
        if (!service.isWaiting(event.player)) return
        if (event.hasChangedBlock()) {
            service.cancel(event.player, "moved")
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onTeleport(event: PlayerTeleportEvent) {
        // Wlasne zadanie usunelo uchwyt z mapy przed teleportacja.
        service.cancel(event.player, "moved")
    }

    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        service.cancel(event.player)
    }

    @EventHandler
    fun onDeath(event: PlayerDeathEvent) {
        service.cancel(event.entity)
    }
}
```

## Uruchomienie i próba odbiorowa

1. Rozpakuj projekt do nowego katalogu. Otwórz w nim PowerShell i wykonaj `.\gradlew.bat clean build`. Na Linuksie użyj `./gradlew clean build`. Przy błędzie zatrzymaj się na pierwszym nieudanym zadaniu i odczytaj jego przyczynę.
2. Zatrzymaj serwer testowy, skopiuj katalog danych i poprzedni JAR poza `plugins`. Zostaw w `plugins` tylko jedną wersję SimpleWarpX, plik `build/libs/SimpleWarpX-1.7.0-all.jar`. Uruchom serwer i poczekaj na log gotowości.
3. Jeżeli potrzebujesz punktu, stań na kamieniu z dwoma blokami powietrza nad nim i jako operator użyj `/swx set rynek`. Zaczekaj na potwierdzenie zapisu. Podczas prób trzymaj docelowy chunk załadowany.
4. Wydłuż odliczanie do 15 sekund. Z drugiego konta lub konsoli wykonaj /swx diag przed, w trakcie i po anulowaniu. Przy jednej podróży oczekuj waiting=0, 1, 0. Po restarcie porównaj points i /swxinfo.

Zapisz konkretny build serwera, użyte konto, wynik i jeden dowód. Jeśli czegoś nie uruchomiłaś, wpisz „nie sprawdzono”.

## Zadania do samodzielnego wykonania

1. Odtwórz sekwencję odliczania z dwiema osobami.
2. Zmień tylko kierunek patrzenia.
3. Przygotuj próbę odebrania uprawnień.
4. Wskaż przyczynę braku ready=false w diag.
5. Rozdziel dowody trwałości i bezpieczeństwa.
6. Znajdź chunk dla X=-17.
7. Napisz odpowiedź przy potwierdzonym braku chunka.
8. Zaimplementuj opis stanu z pierwszeństwem ładowania przed zapisem.

## Mini-test

1. Czy diag testuje połączenie?
2. Kto ma dostęp?
3. Co liczy waiting?
4. Czy obrót zmienia blok?
5. Czy każda odmowa oznacza brak chunka?
6. Kiedy porównujemy zmieniony punkt?
7. Jaki dowód przetrwania zapisu jest mocniejszy niż lista przed restartem?
8. Co podać w raporcie zgodności?

## Odpowiedzi i przykładowe rozwiązania

### Ćwiczenia

1. Zanotuj 0 przed, 1 w trakcie, 0 po ruchu o blok.
2. Licznik pozostaje na 1 do zakończenia lub innego powodu anulowania.
3. Zacznij z prawem use, odbierz w trakcie i potwierdź odmowę przed teleportacją.
4. Wspólna bramka gotowości zatrzymuje komendę wcześniej.
5. Po restarcie sprawdź nazwę, a potem oddzielnie warunki podłoża.
6. Podłoga z -17/16 to -2.
7. Rynek jest zapisany. Serwer odmawia wejścia do niewczytanego obszaru. Poproś obsługę o wczytanie miejsca.
8. Sprawdź gotowość, następnie odbiornik, na końcu stan bezczynny.

### Uruchamialne rozwiązanie zadania 8


```kotlin-run
fun main() {
    fun state(ready: Boolean, pending: Boolean) = when {
        !ready -> "ładowanie"
        pending -> "odbiór SQL"
        else -> "bezczynny"
    }
    println(state(false, true))
    println(state(true, true))
    println(state(true, false))
}
```

### Mini-test

1. Nie. Czyta stan usługi.
2. Nadawca z use oraz manage.
3. Graczy z zarezerwowanym zadaniem.
4. Nie.
5. Nie. Sprawdź pozostałe warunki.
6. Przed wykonaniem podróży z zapamiętanym celem.
7. Ponowny odczyt zmienionych danych po pełnym starcie.
8. Dokładny build serwera, wersję JDK i pluginu, bazę, kroki oraz wynik.

## Podsumowanie

Wróć do tabeli z próbami. Do każdego wiersza dopisz, co faktycznie się wydarzyło i czy wynik zgadza się z oczekiwaniem. Taki zapis nazywamy kartą prób. Zapisz też wersje Paper, JDK i pluginu oraz rodzaj bazy danych, żeby móc powtórzyć test w tych samych warunkach.

**Przykład sprawdzenia zapisu warpu.** Wybierz wolną nazwę, wpisz `/swx set port` i poczekaj na potwierdzenie. Zatrzymaj serwer poleceniem `stop`, uruchom go ponownie i sprawdź `/swx list`. Powtórz próbę z nową nazwą, np. `most`. Dzięki temu stary wpis nie ukryje błędu nowego zapisu.

| Co sprawdzasz | Oczekiwany wynik | Przykładowy wynik | Ocena |
|---|---|---|---|
| Zapis po restarcie | Każdy nowy punkt jest na liście | Po pierwszym restarcie widać port, po drugim brakuje mostu | Do poprawy |

Jeśli jedna próba się udała, a druga nie, zachowaj oba wyniki i fragment logu z czasu zapisu. Sprawdź przyczynę i powtórz test po poprawce. Wpisz „zaliczone”, gdy kolejne próby dają oczekiwany wynik, a „nie sprawdzono”, gdy testu nie udało się wykonać.

 Na poziomie szóstym wydzielisz część logiki, którą można badać bez serwera.

## Dokumentacja

- <https://docs.papermc.io/paper/dev/command-api/basics/introduction/>
- <https://docs.papermc.io/paper/dev/scheduler/>
