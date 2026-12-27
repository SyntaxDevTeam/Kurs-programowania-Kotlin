# Poziom V — Lekcja 5 (29) — Współbieżność, Folia i poprawne schedulery

**Poziom:** V — Przejście na Paper i bardziej zaawansowane pluginy  
**Lekcja:** 5 z 7 w Poziomie V (29 z 36 w całym kursie)  
**Temat:** Własność regionu i encji, planowanie zadań, korutyny i anulowanie  
**Czas:** 2 spotkania po 60–90 minut  
**Potrzebujesz:** IntelliJ IDEA, JDK 21, Wrapper Gradle 9.3.0, internet przy pierwszym uruchomieniu, odizolowany Paper 1.21.11 i SimpleWarpX 1.5.0  
**Wymagana wiedza:** kolekcje, JDBC, zadania Paper i SimpleWarpX 1.4.0

**Cel lekcji.** Wybierzesz właściciela zadania, uruchomisz raport na kopii nazw i zatrzymasz pracę razem z usługą.

## 1. Gracz wyszedł, a zegar nadal tyka

Wyobraź sobie, że Ola wpisuje komendę podróży na rynek. Zostały trzy sekundy. W tym czasie Ola wychodzi z gry i natychmiast wraca. Po zalogowaniu widzi już nowe powitanie. Czy za chwilę powinna zostać przeniesiona na rynek?

Pewnie odpowiedziałaś, że podróż powinna wygasnąć. A teraz przyjrzyj się temu, czym dysponuje kod. Identyfikator konta po ponownym wejściu jest dokładnie taki sam. Nawet blok, na którym stoi Ola, może być ten sam. Jeżeli sprawdzisz tylko te dwie rzeczy, wyszukasz właściwe konto i wykonasz cudze, przedawnione polecenie z poprzedniej sesji.

Współbieżność zaczyna się już tutaj. Dwie czynności mogą przeplatać się w czasie, nawet jeśli ich kolejne kroki wykonuje jeden wątek. Równoległość pojawia się, gdy część pracy naprawdę odbywa się jednocześnie. W obu przypadkach pytaj, co mogło się zmienić od chwili podjęcia decyzji.

## 2. Kopia i bieżący stan

Administrator prosi o raport. W chwili przyjęcia prośby na liście są rynek i rzeka. Podczas liczenia dochodzi port. Czy raport z wynikiem dwa jest błędny? To zależy, na jaki moment umówiłaś się z administratorem. Przyjmiemy stan z chwili zlecenia.

Na wątku serwera kopiujemy nazwy. W tle grupujemy je według pierwszej litery. Obie nazwy zaczynają się na er, więc dostaniemy jedną grupę z dwoma elementami. Kopiujemy listę napisów. Gdybyś skopiowała listę graczy, nadal miałabyś w ręku odwołania do żywych obiektów serwera. Sama kopia pojemnika nie rozwiązałaby problemu.

Odwrotna sytuacja dotyczy teleportacji. Tu właśnie chcesz znać aktualne uprawnienia oraz stan podłoża w chwili wykonania. Zapamiętana nazwa wystarcza do raportu. Zapamiętana wczoraj informacja, że pod nogami jest kamień, nie wystarcza do bezpiecznej podróży.

### Zatrzymaj się przy wyniku

Najpierw zapisz przewidywany wynik. Uruchom program i porównaj go z notatką.

```kotlin-run
fun main() {
    val live = mutableListOf("rynek", "rzeka")
    val snapshot = live.toList()
    live.add("port")
    println(snapshot.groupingBy { it.first() }.eachCount())
    println(live.size)
}
```

Zobaczysz `{r=2}` oraz `3`. Zastąp `live.toList()` przez `live`. Pojawi się też grupa `p`. Zmienna `val` chroni przypisanie, nie zawartość listy.

## 3. Kto może dotknąć świata?

Scheduler to mechanizm, któremu zlecasz wykonanie czynności w odpowiednim czasie i kontekście. Na zwykłym Paper zadanie synchroniczne obsługujące grę trafia na główny wątek. Przy dwudziestu tikach na sekundę sześćdziesiąt tików zajmuje trzy sekundy. Przy dziesięciu trwa już sześć. Usypianie wątku serwera zatrzymałoby również pracę potrzebną pozostałym graczom.

Folia może aktualizować niezależne regiony równolegle. Pomyśl o dwóch graczach oddalonych o tysiące bloków. Chcesz za chwilę wysłać wiadomość jednemu z nich. Gracz może w tym czasie przenieść się do innego regionu. Dlatego zadanie związane z graczem powierz mechanizmowi przypisanemu do tej encji. Podąży za nią. Kiedy encja przestanie istnieć, potrzebujesz krótkiego sprzątania, które nie próbuje już korzystać z gracza.

A jeśli chodzi o lampę przy wejściu na rynek? Lampa ma stałe współrzędne. Właściwy jest mechanizm regionu zawierającego ten blok. Zadania dotyczące globalnego stanu, na przykład czasu świata, należą do mechanizmu globalnego. Nie daje on swobodnego dostępu do bloków w innych regionach. Obliczenia na prywatnej kopii danych możesz z kolei wykonać poza wątkami gry.

Spróbuj teraz zaplanować podróż między regionami. Region docelowy sprawdza miejsce. Do kontekstu gracza wraca wynik oraz numer żądania. Tam sprawdzasz, czy prośba nadal obowiązuje, i rozpoczynasz teleportację asynchroniczną. W międzyczasie podłoże mogło się zmienić. Dla miejsc wymagających gwarancji bezpieczeństwa potrzebujesz dodatkowej reguły, na przykład chronionej strefy lądowania. Żaden numer żądania nie zabezpieczy samego bloku przed zniszczeniem.

## 4. Co zrobić z rozpoczętą pracą?

Korutyna pozwala opisać pracę, którą można zawiesić i wznowić. Wyobraź sobie, że czekasz na potwierdzenie. Możesz oddać wątek innym zadaniom do czasu otrzymania odpowiedzi. Samo dopisanie słowa suspend do funkcji nie zamieni blokującego odczytu bazy w taką operację. Dlatego zostawiamy obsługę bazy na jej dotychczasowym, osobnym wątku.

Dla raportu tworzymy zakres życia powiązany z usługą. Wybieramy pulę do obliczeń i zapamiętujemy uchwyt uruchomionej pracy. Dopóki raport trwa, odrzucamy kolejne zlecenie. Przy wyłączeniu usługi anulujemy cały zakres. Anulowanie wymaga współpracy. Tuż przed zapisaniem komunikatu sprawdzamy, czy zadanie jest nadal aktywne. Przy bardzo długiej pętli warto sprawdzać to również w jej środku.

Czy warto uruchamiać korutynę, żeby policzyć dwa napisy? Dla tak małej listy prosty kod na miejscu prawdopodobnie byłby tańszy. Używamy krótkiego raportu, żebyś mogła prześledzić przekazanie danych i zamknięcie zadania bez dodatkowych trudności związanych z siecią.

Przy próbie na serwerze dodaj jeszcze port i poproś o nowy raport. W logu szukaj jednej nazwy na pe i dwóch na er. Potem zacznij podróż i wyjdź przed jej zakończeniem. Właśnie sprawdziłaś dwa zupełnie różne powody, dla których wynik pracy może stać się nieaktualny.

## Warsztat w SimpleWarpX 1.5.0

W `build.gradle.kts` dodaj w `dependencies` linię `implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core-jvm:1.10.2")`. Skopiuj klasę Report do pakietu usługi. W `WarpCommand` rozpoznaj `report` po kontroli gotowości, liczby argumentów i `simplewarpx.manage`. Otwórz `WarpService.stop` i znajdź `report.close()`.

Na Paper pracę z graczem wykonujemy w dotychczasowym zadaniu. Poniższe **oddzielne** fragmenty pomagają zaplanować port. Zakładamy dostęp do pluginu, gracza i lokalizacji bloku. Funkcja `releaseToken` ma usuwać wyłącznie identyfikator z bezpiecznego współbieżnie rejestru.

```kotlin
player.scheduler.runDelayed(plugin, { _ ->
    player.sendMessage("Minęło 60 tików")
}, Runnable { releaseToken() }, 60L)

plugin.server.regionScheduler.execute(plugin, location, Runnable {
    plugin.logger.info(location.block.type.name)
})

plugin.server.globalRegionScheduler.execute(plugin, Runnable {
    plugin.logger.info("Zadanie globalne")
})
```

Przy `teleportAsync` nie wołaj `join()` na wątku gry. Obsłuż sukces, wynik `false` i wyjątek. Dalszy dostęp do encji ponownie zaplanuj u właściciela. Nie przenoś zmiennej `Location` między zadaniami, jeśli ktoś może ją modyfikować.

**Granica zgodności.** W projekcie `pending` jest zwykłą mapą, `safeTarget` czyta zdalne bloki, a odbiornik SQL używa BukkitScheduler. Samo `@Volatile` na referencji `points` publikuje nowy obraz mapy, ale nie zapewnia atomowości dwóch zapisów. Zanim dodasz `folia-supported: true`, przebuduj te ścieżki, obsługę wyłączenia i teleportacji oraz przetestuj zmianę regionu. Ten projekt pozostaje na Paper.

### Report.kt

`launch` zwraca Job. `SupervisorJob` oddziela porażki dzieci, ale nie obsługuje wyjątku za Ciebie. Wywołania start i close są szeregowane na Paper.

Plik `src/main/kotlin/pl/nauka/simplewarpx/Report.kt`

```kotlin
package pl.nauka.simplewarpx

import kotlinx.coroutines.*

internal class Report {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var current: Job? = null

    fun start(names: List<String>, publish: (String) -> Unit): Boolean {
        if (current?.isActive == true) return false
        val snapshot = names.toList()
        current = scope.launch {
            val groups = snapshot.groupingBy { it.first() }.eachCount().toSortedMap()
            ensureActive()
            publish("Punkty według pierwszej litery: $groups")
        }
        return true
    }

    fun close() = scope.cancel()
}
```

### WarpService.kt

Logger pobieramy przed przejściem do tła. Odbiorca zamyka w sobie tylko logger.

Plik `src/main/kotlin/pl/nauka/simplewarpx/WarpService.kt`

```kotlin
private val report = Report()

    fun report(sender: CommandSender) {
        val log = plugin.logger
        val accepted = report.start(names()) { line -> log.info(line) }
        sender.sendMessage(if (accepted) "Raport trafi do logu." else "Raport już trwa.")
    }
```

## Uruchomienie i próba odbiorowa

1. Rozpakuj projekt do nowego katalogu. Z katalogu z plikiem `gradlew` wykonaj `./gradlew clean build` (Windows PowerShell `.\gradlew.bat clean build`). Przy błędzie zatrzymaj się na pierwszym nieudanym zadaniu i odczytaj jego przyczynę.
2. Zatrzymaj serwer testowy, skopiuj katalog danych i poprzedni JAR poza `plugins`. Zostaw w `plugins` tylko jedną wersję SimpleWarpX, plik `build/libs/SimpleWarpX-1.5.0-all.jar`. Uruchom serwer i poczekaj na log gotowości.
3. Jeżeli potrzebujesz punktu, stań na kamieniu z dwoma blokami powietrza nad nim i jako operator użyj `/swx set rynek`. Zaczekaj na potwierdzenie zapisu. Podczas prób trzymaj docelowy chunk załadowany.
4. Utwórz rynek, rzeka i port. Operator wpisuje /swx report. W logu oczekuj {p=1, r=2} na pustym wcześniej serwerze. Spróbuj jako zwykły gracz. Zatrzymaj serwer po zleceniu raportu.

Zapisz konkretny build serwera, użyte konto, wynik i jeden dowód. Jeśli czegoś nie uruchomiłaś, wpisz „nie sprawdzono”.

## Zadania do samodzielnego wykonania

1. Policz czas 60 tików przy 15 TPS.
2. Dobierz właściciela dla zamknięcia drzwi.
3. Zaplanuj wiadomość po zmianie regionu.
4. Zmień kopię listy na alias i porównaj wynik.
5. Wywołaj raport bez uprawnienia.
6. Zaprojektuj próbę wyjścia w trakcie podróży.
7. Znajdź ryzyko w sprawdzeniu celu z regionu gracza.
8. Napisz funkcję akceptującą wynik tylko dla bieżącej sesji i żądania.

## Mini-test

1. Czym jest tik?
2. Co robi launch?
3. Kto obsługuje blok?
4. Czy globalny scheduler posiada każdy region?
5. Co robi ensureActive?
6. Czy suspend wybiera wątek?
7. Co zamykamy w stop?
8. Czy projekt deklaruje Folię?

## Odpowiedzi i przykładowe rozwiązania

### Ćwiczenia

1. 60 podzielone przez 15 daje 4 sekundy przy stałym tempie.
2. Region bloku drzwi. Zapisz świat i współrzędne, ponownie sprawdź typ bloku.
3. Użyj schedulera encji i obsłuż jej usunięcie bez wywołań API gracza.
4. Po zmianie obie referencje widzą port. Przywróć toList().
5. Oczekuj odmowy i braku nowego raportu w logu.
6. Wydłuż odliczanie, wyjdź i wróć. Po starym terminie pozycja nowej sesji nie może się zmienić.
7. Cel może należeć do innego regionu. Sprawdź go u właściciela i odeślij dane z numerem żądania.
8. Porównaj oba identyfikatory. Przetestuj także zmianę tylko jednego z nich.

### Uruchamialne rozwiązanie zadania 8


```kotlin-run
fun main() {
    fun current(session: Int, request: Int) = session == 4 && request == 7
    check(!current(3, 7))
    check(!current(4, 6))
    println(current(4, 7))
}
```

### Mini-test

1. Jednym krokiem aktualizacji gry.
2. Uruchamia korutynę i zwraca Job.
3. Region położenia bloku.
4. Nie, ma własny zakres odpowiedzialności.
5. Zgłasza anulowanie, jeśli zadanie przestało być aktywne.
6. Nie. O wykonaniu decyduje kontekst i wywoływany kod.
7. Zakres raportu, zadania Paper i zasoby SQL zgodnie z ich cyklem życia.
8. Nie. Współdzielony stan i dostęp do świata nadal wymagają portu.

## Podsumowanie

Potrafisz już odróżnić stan z chwili zlecenia od stanu potrzebnego przy wykonaniu. W kolejnej lekcji do decyzji o podróży dopuścimy drugi plugin.

## Dokumentacja

- <https://docs.papermc.io/paper/dev/folia-support/>
- <https://kotlinlang.org/docs/cancellation-and-timeouts.html>
