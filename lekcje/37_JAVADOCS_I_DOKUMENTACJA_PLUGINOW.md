# Lekcja dodatkowa (37) — Jak rozwijać pluginy po zakończeniu kursu?

**Poziom:** epilog po sześciu poziomach kursu  
**Lekcja:** dodatkowa, poza programem 36 lekcji i punktacją egzaminu  
**Temat:** czytanie Javadocs, dokumentowanie pluginów, KDoc, Dokka i sprawdzanie zmian w API  
**Czas:** dwa spotkania po 60–90 minut, później krótki przegląd przy każdej aktualizacji  
**Potrzebujesz:** przeglądarka, IntelliJ IDEA, projekt warsztatowy SimpleWarpX 1.10.0, JDK 21, Wrapper Gradle 9.3.0 i kopia testowa Paper 1.21.11  
**Wymagana wiedza:** funkcje, typy z `?`, obsługa komend i zdarzeń, praca z projektem Gradle  

**Cel lekcji.** Samodzielnie ustalisz, co gwarantuje wybrana metoda, znajdziesz ograniczenie w swoim kodzie i przygotujesz dokumentację, na podstawie której druga osoba odtworzy wynik.

## 1. Pierwsze zgłoszenie po kursie

> Po aktualizacji serwera na liście nadal mam rynek. Kiedy próbuję się tam przenieść, widzę, że cel jest niedostępny. Znalazłam poradę, żeby zmienić `teleport` na `teleportAsync`. Pomoże?

Masz już gotową propozycję poprawki. Zanim otworzysz edytor, zapisz pytanie, które da się rozstrzygnąć jednym doświadczeniem.

**Czy w nieudanej próbie program w ogóle dochodzi do wywołania teleportacji?**

Wrócimy do tego za chwilę. Najpierw nauczysz się sprawdzać, co oznaczają obie nazwy z porady. Ten sam sposób pracy przyda Ci się przy zmianach w obsłudze ekwipunku, komend, zdarzeń czy regionów.

## 2. Minikurs czytania Javadocs

### Krok 1. Ustal, którą książkę otwierasz

Javadocs to dokumentacja API wygenerowana z deklaracji i komentarzy autorów. Możesz z niej korzystać, pisząc w Kotlinie. Zaczynaj od zależności w swoim `build.gradle.kts`.

```kotlin
compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")
```

Czytaj zapis w trzech częściach. `io.papermc.paper` wskazuje grupę, `paper-api` nazwę biblioteki, a ostatni fragment wersję używaną podczas kompilacji. Przy zależności SNAPSHOT w obrębie tej samej wersji mogą pojawiać się kolejne kompilacje. Do zgłoszenia dopisz rzeczywisty build serwera oraz identyfikator własnego wydania.

W warsztacie zostajemy przy **1.21.11**, żeby porównać dokumentację z kodem, który znasz. To wersja przykładu. Dla nowego projektu sprawdź [instrukcję konfiguracji Paper](https://docs.papermc.io/paper/dev/project-setup/) i wymagania środowiska dla swojego celu. Numeru JDK nie odczytasz z `api-version`.

Otwórz [Player w dokumentacji Paper 1.21.11](https://jd.papermc.io/paper/1.21.11/org/bukkit/entity/Player.html). Sprawdź nagłówek i pakiet `org.bukkit.entity`. Ten sam prosty wyraz `Player` może występować w innych bibliotekach.

### Krok 2. Odszukaj właściciela metody

Na stronie gracza wyszukaj `teleport`. Zobaczysz nazwy pojawiające się także w grupach metod odziedziczonych, opisanych jako *Methods inherited from…*. Gracz jest encją, więc może korzystać z operacji zadeklarowanych przez [Entity](https://jd.papermc.io/paper/1.21.11/org/bukkit/entity/Entity.html).

W IntelliJ możesz wybrać na wywołaniu **Go to Declaration** i **Quick Documentation**. Gdy skrót nie działa, wyszukaj nazwę akcji w **Find Action**. Sprawdź, do której biblioteki prowadzi deklaracja. Jeśli IDE nadal pokazuje starą wersję po zmianie zależności, zsynchronizuj projekt Gradle i przeczytaj wynik synchronizacji.

**Małe ćwiczenie.** Znajdź w klasie `Entity` dwie sekcje. *Method Summary* pomaga wybrać kandydatów. *Method Details* zawiera opis konkretnego wariantu. Dopiero tam czytaj warunki działania. Kliknięcie nazwy typu `Location` prowadzi do opisu lokalizacji, a kliknięcie nazwy metody do jej szczegółów.

### Krok 3. Rozłóż sygnaturę na części

Na potrzeby ćwiczenia uprościmy wygląd deklaracji, pomijając odnośniki i część kwalifikatorów.

```text
boolean teleport(@NotNull Location location, @NotNull TeleportCause cause)
```

| Element | Pytanie | Odpowiedź dla tego wariantu |
|---|---|---|
| `boolean` | Co dostanę po wywołaniu? | Informację o powodzeniu. W Kotlinie użyjesz `Boolean`. |
| `teleport` | Jaką operację wybieram? | Przeniesienie encji, na której wywołuję metodę. |
| `Location location` | Dokąd? | Do podanej lokalizacji. |
| `TeleportCause cause` | Z jakiej przyczyny? | W tym projekcie przyczyną jest działanie pluginu. |
| `@NotNull` | Czy wolno przekazać brak wartości? | Oba argumenty wymagają wartości. |

Na tej samej stronie znajdziesz też wariant przyjmujący inną encję jako cel. Funkcje o tej samej nazwie i różnych zestawach parametrów to **przeciążenia**. Przy wyborze porównuj liczbę, typy i kolejność argumentów. Samo podobieństwo nazw nie wystarcza.

W `WarpService.go` używamy takiego fragmentu.

```kotlin
val ok = online.teleport(target, PlayerTeleportEvent.TeleportCause.PLUGIN)
plugin.tell(online, if (ok) "teleported" else "teleport-failed", mapOf("name" to name))
```

Zatrzymaj się przy `if (ok)`. W sekcji *Returns* autor API określa, kiedy otrzymasz prawdę. Gdybyś pominęła wynik i zawsze wysyłała „Przeniesiono”, komunikat mógłby kłamać nawet przy poprawnie skompilowanym kodzie.

### Krok 4. Przeczytaj to, czego nie widać w nazwie

| Napis w dokumentacji | Jak wykorzystać go w pracy |
|---|---|
| *Parameters* | Sprawdź jednostkę, zakres i znaczenie każdego argumentu. Przykładowo 20 tików przy 10 TPS trwa dwie sekundy. |
| *Returns* | Odróżnij brak wyniku od pustej kolekcji, odmowy i poprawnej wartości. |
| *Throws* | Zapisz konkretną sytuację powodującą wyjątek. Brak tej sekcji nie gwarantuje, że wykonanie zawsze się uda. |
| *Since* | Odczytaj, kiedy element dodano, jeśli autor udostępnia tę informację. Dla starszego celu potwierdź obecność w jego dokumentacji. |
| *Deprecated* | Przeczytaj powód i proponowany zamiennik. Porównaj skutki uboczne i wynik obu metod. |
| *For removal* | Zaplanuj migrację. Ostrzeżenie o zamiarze usunięcia nie wyznacza samo w sobie daty. |
| *See Also* / *API Note* | Sprawdź powiązane operacje i ograniczenia, np. pasażerów lub zmianę świata. |
| `@Nullable` / `@NotNull` | Zwróć uwagę, czy adnotacja dotyczy wyniku, parametru czy elementu kolekcji. |

Jeżeli IDE pokazuje typ zakończony `!`, np. `Location!`, jest to typ platformowy. Informacja o możliwości braku wartości może być niepełna. Poszukaj gwarancji w dokumentacji i obsłuż brak, gdy jest możliwy. Dopisanie `!!` przenosi ryzyko do czasu wykonania.

### Krok 5. Co właściwie znaczy Async?

Porównaj teraz dwa warianty na stronie `Entity`.

| Wariant | Co dostajesz od razu? | Co trzeba obsłużyć? |
|---|---|---|
| `teleport(location, cause)` | `Boolean` | Sukces albo brak powodzenia operacji. |
| `teleportAsync(location, cause)` | `CompletableFuture<Boolean>` | Późniejsze zakończenie z `true`, z `false` lub wyjątkiem. |

`CompletableFuture` reprezentuje wynik, który może pojawić się później. `@NotNull` przy obiekcie przyszłego wyniku nie gwarantuje, że podróż się powiedzie. Przeczytaj też [przewodnik Paper o teleportacji](https://docs.papermc.io/paper/dev/entity-teleport/).

**Nie wywołuj `get()` ani `join()` na głównym wątku, czekając na `teleportAsync`.** Przy niewczytanym fragmencie świata możesz zablokować wątek potrzebny do ukończenia operacji. Na Folii trzeba ponadto uwzględnić właściciela encji i regionu. Sam przyrostek `Async` nie pozwala dowolnie czytać bloków z tła.

Poniższy model działa bez serwera. Pokazuje trzy wyniki, które warto rozróżnić w komunikatach. Nie symuluje ładowania świata.

```kotlin-run
fun opis(wynik: Result<Boolean>): String =
    wynik.fold(
        onSuccess = { if (it) "Przeniesiono" else "Nie przeniesiono" },
        onFailure = { "Błąd operacji" }
    )

fun main() {
    println(opis(Result.success(true)))
    println(opis(Result.success(false)))
    println(opis(Result.failure(IllegalStateException("Próba"))))
}
```

```text
Przeniesiono
Nie przeniesiono
Błąd operacji
```

Drugi wiersz bywa zaskakujący. `Result.success(false)` oznacza, że operacja zwróciła zwykłą odpowiedź, a odpowiedź brzmi „nie”. `fold` wybiera gałąź dla wartości lub dla wyjątku. W projekcie zachowaj szczegóły błędu do diagnozy, a graczowi przekaż zrozumiałą informację.

## 3. Wracamy do zgłoszenia Oli

Otwórz `src/main/kotlin/pl/nauka/simplewarpx/WarpService.kt`. W funkcji `safeTarget` znajdź ten warunek.

```kotlin
if (!world.isChunkLoaded(Math.floorDiv(p.x, 16), Math.floorDiv(p.z, 16))) return null
```

1. `p.x` i `p.z` opisują bloki. [World.isChunkLoaded](https://jd.papermc.io/paper/1.21.11/org/bukkit/World.html) w wariancie przyjmującym dwie liczby potrzebuje współrzędnych **chunka**.
2. Jeden chunk ma szerokość 16 bloków. `floorDiv(-1, 16)` daje `-1`. Zwykłe całkowite `-1 / 16` dałoby `0`. Test tylko po dodatniej stronie świata mógłby ukryć pomyłkę.
3. Dla niewczytanego chunka funkcja oddaje `null`. W `go` sprawdzenie odbywa się przed odliczaniem i ponownie przed próbą przeniesienia.
4. Jeżeli któryś z tych warunków zatrzyma próbę, program nie dotrze do `online.teleport(...)`. Sama zamiana tego wywołania niczego tu nie zmieni.

**Odpowiedź dla Oli po potwierdzeniu przyczyny**

> Rynek jest zapisany. Ta wersja pluginu pozwala wejść tylko do wczytanego obszaru. Poproszę obsługę o sprawdzenie miejsca. Jeśli nadal zobaczysz odmowę, podaj godzinę próby i nazwę punktu.

**Jak zdobyć dowód?** Na kopii serwera wybierz punkt daleko od spawnu. Po restarcie sprawdź jego nazwę, a w debuggerze lub tymczasowym logu odczytaj wynik `isChunkLoaded` przed powrotem z funkcji. Powtórz próbę po wczytaniu obszaru przez drugiego gracza. Sprawdź też podłoże i przestrzeń. Sam komunikat `unsafe` obejmuje kilka przyczyn.

Jeśli wymaganie ma się zmienić, zaplanuj oddzielny etap przygotowania obszaru, odczyt bloków we właściwym kontekście, ponowną kontrolę sesji i celu oraz obsługę porażki. Proste usunięcie warunku mogłoby spowodować synchroniczne wczytanie przy wcześniejszym `getBlockAt`. W projekcie warsztatowym zostawiamy dotychczasową zasadę.

## 4. Gdzie śledzić zmiany po kursie?

Zapisz w zakładkach przede wszystkim źródła, do których potrafisz przypisać konkretne pytanie.

| Pytanie | Źródło i sposób użycia |
|---|---|
| Co zmieniło się w samej grze? | [Minecraft Java Edition — informacje o wydaniach](https://www.minecraft.net/en-us/updates). Poszukaj zmian mechaniki, danych i komend dotyczących Twojego pluginu. |
| Co z tego wynika dla Paper? | [PaperMC News](https://papermc.io/news/) i [dokumentacja programisty](https://docs.papermc.io/paper/dev/). Przeczytaj uwagi migracyjne przed podniesieniem wersji zależności. |
| Czy metoda istnieje w mojej wersji? | [Indeks Javadocs Paper](https://jd.papermc.io/). Otwórz starą i docelową wersję w dwóch kartach. |
| Czy wywołanie jest właściwe na Folii? | [Obsługa Folii w pluginach](https://docs.papermc.io/paper/dev/folia-support/), [model regionów](https://docs.papermc.io/folia/reference/overview/) i [repozytorium Folii](https://github.com/PaperMC/Folia). Ustal, kto posiada encję, blok i współdzielony stan. |
| Co oferuje Spigot? | [Spigot Javadocs](https://hub.spigotmc.org/javadocs/spigot/) oraz [ogłoszenia SpigotMC](https://www.spigotmc.org/). Dla starego serwera otwórz również deklarację z odpowiedniej zależności w IDE. |
| Skąd pochodzi konkretna zmiana? | [Pull requesty Paper](https://github.com/PaperMC/Paper/pulls) i [zgłoszenia](https://github.com/PaperMC/Paper/issues). Wyszukaj nazwę klasy lub metody, sprawdź status, gałąź i build. Otwarty PR to jeszcze propozycja. |
| Co zmieniło się w bibliotekach? | [Nowości Kotlin](https://kotlinlang.org/docs/releases.html), [zgodność Gradle i JDK](https://docs.gradle.org/current/userguide/compatibility.html), [Adventure](https://docs.papermc.io/adventure/). Aktualizuj po jednej grupie zależności, aby łatwiej znaleźć przyczynę regresji. |

### Jak oddzielić przydatną poradę od nieaktualnego przykładu?

Załóżmy, że na forum widzisz kod z `Bukkit.getScheduler()`. Najpierw odczytaj datę, silnik i wersję. Potem wyszukaj użyte klasy w docelowym API. W przypadku Folii rozpisz pracę według właścicieli. Zadanie dotyczące gracza należy do encji, a odczyt bloku do odpowiedniego regionu. Zwykła mapa współdzielona przez te zadania wymaga osobnego projektu dostępu.

Na GitHubie możesz włączyć obserwowanie wydań wybranego narzędzia przez *Watch → Custom → Releases*, jeśli projekt publikuje je w tym miejscu. Dla Paper śledź też ogłoszenia i informacje o buildach. Forum, Discord, film i odpowiedź asystenta pomagają znaleźć trop. Do dokumentacji własnego pluginu wpisz wersjonowane źródło i wynik przeprowadzonej próby.

## 5. Minikurs dokumentowania własnego pluginu

### Trzy osoby, trzy pytania

Wyobraź sobie README zaczynające się słowami „Plugin posiada zaawansowany system warpów”. Co na tej podstawie wpisze Ola? W którym miejscu administrator skróci odliczanie? Skąd twórczyni dodatku dowie się, kiedy można zatrzymać podróż?

W projekcie znajdziesz trzy krótkie dokumenty. Otwórz je i wykonaj opisane czynności tak, jakbyś po raz pierwszy widziała SimpleWarpX.

| Odbiorca | Plik | Kryterium dobrej instrukcji |
|---|---|---|
| Gracz | `docs/GRACZ.md` | Znajduje rynek, rozpoczyna podróż i umie ją anulować. |
| Administrator | `docs/ADMIN.md` | Instaluje jedną właściwą paczkę, nadaje minimalne prawa i potrafi odtworzyć problem. |
| Autor integracji | `docs/API.md` | Wie, jak dołączyć API, w jakim momencie otrzyma zdarzenie i czego ono nie gwarantuje. |

### Przykład instrukcji dla gracza

> Wpisz `/swx find ry`. Dla nazw `ryba`, `rynek` i `stary` zobaczysz `ryba, rynek`. Wybierz `/swx go rynek` i pozostań na tym samym bloku. Gdy zmienisz zdanie, wpisz `/swx cancel`.

Taki tekst zawiera stan początkowy, działanie i widoczny rezultat. Możesz go sprawdzić w grze. Zwróć uwagę, że `stary` zawiera litery `ry` na końcu. Ten jeden przykład tłumaczy znaczenie prefiksu.

### Przykład instrukcji dla administratora

W pliku `plugins/SimpleWarpX/config.yml` odszukaj istniejący klucz i zmień wartość. Nie dodawaj drugi raz tej samej nazwy.

```yaml
teleport-delay-seconds: 5
```

Domyślna wartość wynosi 3. Plugin ogranicza ją do przedziału 1–30. Wykonaj `/swx reload` z uprawnieniami `simplewarpx.use` i `simplewarpx.reload`. Rozpocznij **nową** podróż. Przy 20 TPS odliczanie zajmie około pięciu sekund. Wcześniej zaplanowane zadanie ma już wyliczony termin. Zmiana silnika bazy wymaga restartu i osobnej procedury przeniesienia danych.

### Przykład umowy dla autora integracji

`WarpRequestEvent` sygnalizuje próbę po wstępnej zgodzie `WarpPolicy`. Można ją anulować przed odliczaniem. Reguła dostępu może zostać wywołana ponownie. Gdyby partner pobierał opłatę przy każdym sprawdzeniu, mógłby obciążyć konto dwukrotnie. Opisz ten skutek w dokumentacji metody. Nie obiecuj rozliczenia po sukcesie, jeśli API nie udostępnia takiego potwierdzenia.

## 6. KDoc i Dokka — od komentarza do strony HTML

**KDoc** to format komentarzy dokumentacyjnych Kotlina. Komentarz zaczyna się od `/**` i znajduje się bezpośrednio nad deklaracją. Pierwsze zdanie powinno mieć sens również w krótkiej podpowiedzi IDE.

W module `domain` znajdź `Names.kt` i metodę `Directory.find`.

```kotlin
/**
 * Wyszukuje publiczne punkty po początku nazwy.
 *
 * @param raw Prefiks podany przez użytkownika, bez usuwania spacji.
 * @return Najwyżej pięć nazw w porządku leksykograficznym, pusta lista
 * dla braku trafień lub `null`, gdy [warpName] odrzuci prefiks.
 */
fun find(raw: String): List<String>? {
    val prefix = warpName(raw) ?: return null
    return source.names().filter { it.startsWith(prefix) }.sorted().take(5)
}
```

- `@param` opisuje wejście. Informacja o spacjach jest ważniejsza niż powtórzenie słowa „String”.
- `@return` rozróżnia `null`, pustą listę i listę wyników.
- `[warpName]` tworzy odsyłacz do deklaracji. Użyj podglądu i spróbuj przejść do funkcji.
- `@property` opisuje właściwość, np. `userId` w zdarzeniu.
- `@throws` służy do udokumentowania wyjątku i jego przyczyny. Dla błędnego prefiksu `find` zwraca `null`, więc nie dopisuj wymyślonego wyjątku.

**Dokka** czyta deklaracje i KDoc, a następnie generuje dokumentację. W projekcie warsztatowym zastosowano konfigurację wielomodułową. W głównym `build.gradle.kts` dodano poniższe wpisy do istniejących bloków.

```kotlin
plugins {
    id("org.jetbrains.dokka") version "2.3.0"
    // Pozostałe wtyczki projektu pozostają na miejscu.
}

dependencies {
    dokka(project(":domain"))
    // Zachowaj też implementation(project(":domain")).
}
```

W `domain/build.gradle.kts` obok `kotlin("jvm")` znajduje się `id("org.jetbrains.dokka")`. Zależność `dokka` dołącza dokumentację modułu do wspólnego wyniku. `implementation` pozostaje potrzebne do wykonania kodu.

Z katalogu głównego projektu wykonaj kolejno poniższe polecenia. W PowerShell zamiast `./gradlew` użyj `.\gradlew.bat`.

```bash
./gradlew clean build
./gradlew :dokkaGenerate
```

Otwórz `build/dokka/html/index.html`. Odszukaj `WarpPolicy.allows`, `WarpRequestEvent` oraz `Directory.find`. Sprawdź, czy widzisz opis drugiego wywołania reguły oraz osobno opis pustej listy i `null`. Uruchomienie `clean` po generowaniu usunie lokalny wynik.

| Objaw | Gdzie zajrzeć |
|---|---|
| Gradle nie odnalazł wtyczki | Najpierw sprawdź identyfikator, wersję, dostęp do repozytorium i tryb offline. W tej sytuacji generowanie jeszcze nie ruszyło. |
| Brak zadania | Uruchom `./gradlew tasks --all` i sprawdź, w którym module zastosowałaś wtyczkę. |
| Brak klasy katalogu w HTML | Sprawdź wtyczkę w `domain`, zależność `dokka(project(":domain"))` i widoczność deklaracji. |
| Strona istnieje, a opis jest pusty | Sprawdź `/**`, położenie komentarza i to, czy otwierasz właściwy katalog wynikowy. |

Dokumentacja narzędzi — [składnia KDoc](https://kotlinlang.org/docs/kotlin-doc.html) i [Dokka dla Gradle](https://kotlinlang.org/docs/dokka-gradle.html).

## 7. Twój rytm pracy po wydaniu nowej wersji

**Po ogłoszeniu.** Zapisz wersję gry, silnik, JDK i fragment zmian dotyczący Twojej funkcji. Jeśli zmiana dotyczy innego obszaru, wystarczy krótka notatka z uzasadnieniem.

**Przed zmianą kodu.** Utwórz gałąź roboczą i kopię serwera. W `docs/AKTUALIZACJA.md` zapisz obie sygnatury oraz różnicę w zachowaniu. Przy zmianie wersji świata zachowaj pełną kopię sprzed migracji. Próbę powrotu wykonuj na kopii.

**Po kompilacji.** Sprawdź czysty start, aktualizację istniejących danych, uprawnienia, odmowę, restart i integrację. Dla każdego deklarowanego silnika prowadź osobną kartę. Wiersz „kompiluje się” nie zastępuje wyniku „wykonano na buildzie X”.

**Przed publikacją.** Przeczytaj opis wydania oczami osoby aktualizującej serwer. Podaj zmianę, konsekwencję, potrzebne działanie i sposób wycofania. Jeśli aktualizujesz wyłącznie dokumentację, możesz zapisać to w sekcji roboczej changelogu bez zmieniania wersji pluginu.

## 8. Zadania do samodzielnego wykonania

1. Zacznij na stronie `Player` i znajdź deklarację `teleport` z lokalizacją i przyczyną. Zapisz właściciela, parametry i wynik.
2. Dla bloku o współrzędnych X = −17 i Z = 31 wyznacz współrzędne chunka. Znajdź pasujący wariant `isChunkLoaded`.
3. Wyjaśnij Oli, jak sprawdzisz, czy zmiana na `teleportAsync` wpłynie na jej problem.
4. Znajdź w Javadocs docelowej wersji element oznaczony jako przestarzały. Zapisz, czy wskazano zamiennik, planowane usunięcie i termin. Nie uzupełniaj braków domysłami.
5. Przygotuj krótką pomoc dla gracza, który zna tylko pierwsze dwie litery nazwy, a lista zwraca pięć wyników.
6. Napisz instrukcję dla administratora, który chce ustawić siedem sekund oczekiwania. Dodaj próbę kontrolną.
7. Uruchom Dokkę i sprawdź, czy twórca integracji dowie się z samego HTML, dlaczego nie wolno pobierać opłaty w `allows`.
8. Napisz funkcję zwracającą numer chunka dla współrzędnej bloku. Udokumentuj jednostkę wejścia i zachowanie dla liczb ujemnych. Sprawdź −17, −1, 0, 15 i 16.

## 9. Mini-test

1. Po czym poznasz, że czytasz dokumentację właściwego API?
2. Dlaczego metoda gracza może być opisana w `Entity`?
3. Co odróżnia przeciążenia tej samej metody?
4. Czy `@NotNull CompletableFuture<Boolean>` gwarantuje sukces?
5. Dlaczego `join()` na głównym wątku może zatrzymać serwer?
6. Co oznacza `@Deprecated` bez daty usunięcia?
7. Jak różnią się KDoc i Dokka?
8. Czy obecność zdarzenia próby wystarcza do zliczenia udanych teleportacji?
9. Czy pozytywna próba na Paper potwierdza zgodność z Folią?
10. Co wpisać w karcie, jeśli testu nie udało się wykonać?

## 10. Odpowiedzi i przykładowe rozwiązania

### Ćwiczenia

1. `org.bukkit.entity.Entity`, parametry `Location` oraz `PlayerTeleportEvent.TeleportCause`, wynik `boolean` opisujący powodzenie.
2. `Math.floorDiv(-17, 16)` daje −2, a `Math.floorDiv(31, 16)` daje 1. Wybierz `world.isChunkLoaded(-2, 1)`.
3. „Sprawdzę, czy program rozpoczyna teleportację. Jeżeli zatrzymuje się już przy sprawdzaniu obszaru, trzeba zmienić sposób przygotowania celu”.
4. Przykład z [Entity w Paper 1.21.11](https://jd.papermc.io/paper/1.21.11/org/bukkit/entity/Entity.html#isInWaterOrBubbleColumn()). Metoda `isInWaterOrBubbleColumn()` jest oznaczona jako przestarzała od 1.21.5. Zalecana `isInWater()` uwzględnia kolumnę bąbelków. Adnotacja nie podaje terminu usunięcia ani `forRemoval=true`. Porównaj zachowanie w wodzie, w kolumnie bąbelków oraz na suchym bloku. Numer po `since` w tej adnotacji wskazuje początek odradzania metody, a nie jej wprowadzenie.
5. „Wpisz `/swx find ry`. Widzisz maksymalnie pięć nazw. Dopisz następną literę, np. `/swx find ryn`, żeby zawęzić wynik”.
6. Ustaw `teleport-delay-seconds: 7`, wykonaj `/swx reload` z wymaganymi uprawnieniami i rozpocznij nową podróż. Oczekuj 140 tików. Przy 20 TPS to około siedmiu sekund.
7. Otwórz `WarpPolicy → allows`. Warunkiem zaliczenia jest widoczna informacja, że jedna podróż może wywołać metodę dwukrotnie. Jeżeli generowanie nie ruszyło, zapisz błąd i pozostaw wynik jako niesprawdzony.
8. Przykładowe rozwiązanie poniżej.

```kotlin-run
/**
 * Wyznacza numer chunka na jednej osi.
 *
 * @param block Współrzędna bloku na osi X albo Z.
 * @return Numer chunka po zaokrągleniu w dół, także dla wartości ujemnych.
 */
fun chunkOf(block: Int): Int = Math.floorDiv(block, 16)

fun main() {
    val chunks = listOf(-17, -1, 0, 15, 16).map(::chunkOf)
    check(chunks == listOf(-2, -1, 0, 0, 1))
    println(chunks)
}
```

Wynik to `[-2, -1, 0, 0, 1]`. Granica pomiędzy −1 i 0 sprawdza przypadek, w którym zwykłe dzielenie całkowite dałoby błędny numer.

### Mini-test

1. Porównaj platformę, wersję biblioteki, pakiet oraz deklarację z zależnością projektu.
2. Gracz dziedziczy operacje encji.
3. Zestaw parametrów, w tym ich liczba, typy i kolejność.
4. Nie. Otrzymujesz obiekt przyszłego wyniku. Wynikiem może być `false` albo operacja może zakończyć się wyjątkiem.
5. Zablokowany wątek może być potrzebny do ukończenia czynności, na którą czeka.
6. Autor odradza używanie elementu. Nie da się z tego wywnioskować konkretnej daty usunięcia.
7. W KDoc zapisujesz objaśnienia przy kodzie. Dokka tworzy z nich i deklaracji dokumentację.
8. Nie. Późniejsze kontrole nadal mogą zatrzymać podróż.
9. Nie. Trzeba zweryfikować model regionów, działanie zadań i współdzielony stan na właściwej platformie.
10. „Nie sprawdzono” wraz z przyczyną i następną próbą do wykonania.

## Na zakończenie

Na początku kursu sprawdzałaś, czy program wyświetli oczekiwany napis. Dziś możesz odpowiedzieć na trudniejsze pytanie użytkownika, wskazać konkretny warunek w kodzie i zaplanować próbę, która potwierdzi albo podważy Twoje przypuszczenie.

Przy następnej aktualizacji wybierz jedną metodę, której naprawdę używasz. Otwórz jej dokumentację, zapisz jedną obietnicę autora i sprawdź ją na kopii serwera. Potem dopisz do własnej instrukcji jedno zdanie, którego Tobie brakowało podczas diagnozy.
