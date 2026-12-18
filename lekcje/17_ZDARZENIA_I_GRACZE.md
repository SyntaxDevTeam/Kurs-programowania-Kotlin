# Poziom IV — Lekcja 1 (17) — Zdarzenia i gracze

**Poziom:** IV — Praktyczne pluginy Spigot  
**Lekcja:** 1 z 8 w Poziomie IV (17 z 36 w całym kursie)  
**Temat:** zdarzenia, Listener, EventHandler, PlayerJoinEvent, PlayerQuitEvent, Player, UUID, anulowanie BlockBreakEvent  
**Czas:** 90–120 minut (można podzielić na dwa spotkania)  
**Potrzebujesz:** projektu Powitanie z lekcji 15–16, IntelliJ IDEA, działającego lokalnego Spigot 1.21.11, JDK 21, zgodnego klienta Minecraft Java Edition  
**Wymagana wiedza:** klasy i interfejsy, kolekcje, warunki, interpolacja tekstu, cykl życia pluginu

---

> Rozwijamy ten sam projekt Powitanie. Nie tworzymy kolejnego projektu Gradle ani serwera. Zachowujemy konfigurację narzędzi z lekcji 15.
>
> Kod zależny od API Spigot oznaczamy jako `kotlin`. Uruchomisz go dopiero po zbudowaniu JAR i zainstalowaniu na lokalnym serwerze. Samodzielne przykłady języka Kotlin bez API oznaczamy jako `kotlin-run`.
>
> Dziś dodajemy pierwszą funkcję, którą gracz zobaczy w grze. Komendy i uprawnienia będziemy implementować w lekcji 18, a konfigurację komunikatów w lekcji 19. Ilustracje tekstowe i logi w tej lekcji przedstawiają oczekiwane rezultaty, nie nagranie działającego serwera.

## 1. Co się wydarzy, kiedy gracz wejdzie na serwer?

W lekcji 16 nasz plugin wypisywał wiadomość podczas włączania serwera. Kiedy wchodziłaś do gry, nic więcej się nie działo.

Dlaczego? `onEnable()` wywoływane jest podczas włączania pluginu, a nie podczas każdego wejścia gracza. Potrzebujemy innego mechanizmu.

Wyobraź sobie dzwonek przy drzwiach. Nie musisz co sekundę zaglądać, czy ktoś stoi przed wejściem. Dzwonek informuje Cię, kiedy ktoś przychodzi. Podobnie serwer może poinformować plugin o określonej sytuacji.

Taką sytuację nazywamy zdarzeniem — po angielsku *event*.

Przykładowe zdarzenia w Spigot API:

| Zdarzenie | Kiedy jest wywoływane? |
|---|---|
| PlayerJoinEvent | Gracz dołącza do serwera. |
| PlayerQuitEvent | Gracz opuszcza serwer. |
| BlockBreakEvent | Gracz próbuje zniszczyć blok. |
| BlockPlaceEvent | Gracz umieszcza blok. |
| PlayerMoveEvent | Gracz zmienia pozycję lub kierunek patrzenia w zakresie obsługiwanym przez zdarzenie. |

Nie piszemy pętli, która w kółko sprawdza listę graczy. Rejestrujemy kod, który serwer wywoła w odpowiednim momencie.

```text
Gracz wchodzi na serwer
          |
          v
   PlayerJoinEvent
          |
          v
Serwer wywoluje zarejestrowany handler
          |
          v
Plugin wysyla wiadomosc do gracza
```

Na koniec lekcji nasz plugin będzie:
- prywatnie witał gracza;
- rozpoznawał jego kolejne wejścia od momentu włączenia pluginu;
- zmieniał publiczne komunikaty wejścia i wyjścia;
- w ramach ćwiczenia blokował niszczenie bloków złota.

## 2. Listener — klasa, która słucha zdarzeń

Pamiętasz interfejsy z lekcji 10? Spigot udostępnia interfejs `Listener`. Oznacza on klasę, która może zawierać metody reagujące na zdarzenia.

Sam interfejs Listener nie wymaga napisania żadnej konkretnej metody. Nazywamy go interfejsem znacznikowym. Oznaczamy nim klasę, a później wskazujemy metody obsługujące zdarzenia.

Otwórz projekt Powitanie. W panelu Project odszukaj pakiet `pl.nauka.powitanie`. Kliknij go prawym przyciskiem, wybierz New → Kotlin Class/File, a następnie utwórz klasę GraczListener. Nazwy opcji IDE mogą się nieznacznie różnić.

```text
src/main/kotlin/pl/nauka/powitanie/
├── Powitanie.kt       (glowna klasa pluginu)
└── GraczListener.kt   (obsluga zdarzen gracza)
```

*Schemat 1. Obie klasy pozostają w tym samym pakiecie. Nie dodawaj nowej klasy głównej do plugin.yml.*

W nowym pliku umieść:

```kotlin
package pl.nauka.powitanie

import org.bukkit.event.Listener

class GraczListener : Listener
```

Po dwukropku podajemy interfejs, bez nawiasów. To nie jest dziedziczenie po klasie JavaPlugin. Listener nie tworzy osobnego pluginu.

Główna klasa nadal odpowiada za włączanie i wyłączanie. GraczListener zajmuje się zdarzeniami dotyczącymi graczy. Jest to podział odpowiedzialności, którego uczyliśmy się w lekcji 13.

## 3. Pierwsza metoda reagująca na wejście

Zastąp zawartość GraczListener.kt następującym kodem:

```kotlin
package pl.nauka.powitanie

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent

class GraczListener : Listener {

    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        val gracz = event.player
        gracz.sendMessage("Witaj, ${gracz.name}!")
    }
}
```

Zatrzymajmy się przy każdej nowej instrukcji.

### @EventHandler

Jest to adnotacja, czyli specjalne oznaczenie deklaracji. W tym przypadku informuje mechanizm zdarzeń, że metoda ma obsługiwać event.

Nazwa onJoin jest naszą nazwą. Można nazwać metodę przywitajGracza i będzie działała tak samo, jeżeli zachowamy właściwą adnotację, parametr i rejestrację. Samo nadanie nazwy onJoin nie wystarcza.

### Parametr event

`event: PlayerJoinEvent` oznacza, że metoda otrzyma obiekt opisujący zdarzenie dołączenia gracza. Serwer przekaże go przy wywołaniu metody.

Nie tworzymy go samodzielnie i nie wywołujemy onJoin w onEnable. Serwer sam uruchomi właściwy handler.

### event.player

Z obiektu zdarzenia pobieramy gracza, którego dotyczy wejście. Kotlin pozwala zapisywać wiele metod pobierających dane z API w postaci właściwości, np. event.player odpowiada getPlayer().

### sendMessage

Metoda sendMessage wysyła tekst do odbiorcy. Wywołujemy ją na konkretnym graczu, więc komunikat jest prywatny. To coś innego niż logger.info, który zapisuje informację w logach serwera.

Jeżeli do gry wejdzie Alex, jego czat pokaże:

```text
Witaj, Alex!
```

Nie zobaczymy takiej wiadomości w czacie innego gracza z powodu samego wywołania sendMessage na Alexie.

## 4. Rejestracja listenera — brakujący krok

Mamy już klasę z metodą obsługi zdarzenia, ale serwer jeszcze o niej nie wie.

Otwórz Powitanie.kt i zastąp go:

```kotlin
package pl.nauka.powitanie

import org.bukkit.plugin.java.JavaPlugin

class Powitanie : JavaPlugin() {

    override fun onEnable() {
        server.pluginManager.registerEvents(GraczListener(), this)
        logger.info("Listener gracza zostal zarejestrowany.")
    }

    override fun onDisable() {
        logger.info("Powitanie zostalo wylaczone.")
    }
}
```

Przeanalizuj instrukcję registerEvents:

- server — dostęp do serwera przez klasę JavaPlugin;
- pluginManager — mechanizm zarządzania pluginami i rejestracji zdarzeń;
- GraczListener() — tworzymy instancję naszego listenera;
- this — przekazujemy bieżący obiekt pluginu Powitanie jako właściciela rejestracji.

Serwer musi znać zarówno obiekt listenera, jak i plugin, do którego należy. Przy normalnym wyłączeniu pluginu mechanizm serwera usuwa jego zarejestrowane listenery. Nie rejestruj ponownie tego samego handlera przy każdym wejściu gracza.

```text
Powitanie.onEnable()
      |
      +--> tworzy GraczListener
      |
      +--> registerEvents(listener, plugin)
                 |
                 v
        serwer zna metody handlera
```

## 5. Pierwsza próba — wiadomość w grze

W obu plikach z wersją ustaw 1.1.0: w build.gradle.kts oraz plugin.yml. Nie zmieniaj api-version ani pakietu.

W terminalu projektu:

```bash
./gradlew clean build
```

Windows (PowerShell):

```powershell
.\gradlew.bat clean build
```

Zatrzymaj serwer poleceniem stop. Usuń z katalogu plugins wyłącznie poprzedni JAR Powitanie. Skopiuj nowy plik `Powitanie-1.1.0-all.jar`. Uruchom serwer z jego własnego katalogu:

```bash
java -Xms1G -Xmx2G -jar spigot-1.21.11.jar nogui
```

Zachowaj ustawienia lokalne i online-mode=true z lekcji 16. Połącz się zgodnym klientem na 127.0.0.1:25565 lub wcześniej ustalonym porcie.

Oczekiwany efekt w konsoli:

```text
[Powitanie] Listener gracza zostal zarejestrowany.
```

Oczekiwany efekt w czacie (przykładowy nick):

```text
Witaj, Alex!
```

Wyjdź do menu gry i połącz się jeszcze raz, bez restartowania serwera. Powitanie powinno pojawić się ponownie. W konsoli nie powinien powtórzyć się komunikat rejestracji listenera tylko dlatego, że gracz wszedł do gry.

To pierwszy punkt kontrolny. Jeżeli nie widzisz wiadomości, sprawdź wersję pluginu, logi, adnotację i rejestrację, zanim przejdziesz dalej.

## 6. Player — obiekt gracza

`Player` to interfejs Spigot API reprezentujący gracza. Serwer dostarcza nam jego obiekt. Nie tworzymy własnej klasy Player ani nie przechowujemy samych nicków, kiedy potrzebujemy wykonać operację na aktualnie połączonym graczu.

Z obiektu możemy odczytywać dane i wywoływać metody.

| Zapis Kotlin | Znaczenie |
|---|---|
| gracz.name | Aktualny nick gracza. |
| gracz.uniqueId | Identyfikator UUID. |
| gracz.world.name | Nazwa bieżącego świata. |
| gracz.gameMode | Aktualny tryb gry. |
| gracz.sendMessage("Tekst") | Wysyłka tekstu do gracza. |

Na chwilę rozbuduj metodę onJoin (pozostałe pliki bez zmian):

```kotlin
@EventHandler
fun onJoin(event: PlayerJoinEvent) {
    val gracz = event.player
    gracz.sendMessage("Witaj, ${gracz.name}!")
    gracz.sendMessage("Swiat: ${gracz.world.name}")
    gracz.sendMessage("Tryb gry: ${gracz.gameMode}")
}
```

Dla gracza Alex w świecie world i trybie Survival otrzymamy przykładowo:

```text
Witaj, Alex!
Swiat: world
Tryb gry: SURVIVAL
```

Twój świat może mieć inną nazwę, a tryb gry inną wartość. Wykonaj ponowne budowanie i wymianę JAR, tak jak w sekcji 5. Zauważ, że te same instrukcje działają dla różnych graczy.

## 7. Nick a UUID — skąd wiemy, że to ten sam gracz?

W rejestrze z lekcji 13 identyfikowaliśmy graczy za pomocą nicków. W Minecraft gracz może zmienić nazwę swojego konta.

UUID jest identyfikatorem reprezentowanym przez 128 bitów, zwykle zapisywanym jako tekst z cyframi szesnastkowymi i myślnikami. Na prawidłowo uwierzytelnianym serwerze Java Edition UUID konta pozostaje ten sam przy zmianie nicku. Nie zakładaj jednak, że zmiana trybu uwierzytelniania serwera zachowa wszystkie identyfikatory.

Na potrzeby ćwiczenia zobaczmy niezależny przykład Kotlin/JVM. Nie korzysta on ze Spigot.

```kotlin-run
import java.util.UUID

fun main() {
    val identyfikator = UUID.fromString("123e4567-e89b-12d3-a456-426614174000")
    val odwiedzajacy = mutableSetOf<UUID>()

    println(odwiedzajacy.add(identyfikator))
    println(odwiedzajacy.add(identyfikator))
    println(odwiedzajacy.size)
}
```

Wynik:

```text
true
false
1
```

Użyliśmy znanego zbioru Set. Pierwsze dodanie identyfikatora zwraca true. Drugie dodanie tego samego identyfikatora zwraca false, ponieważ zbiór już go zawiera.

W pluginie nie generujemy nowego UUID przy każdym wejściu i nie używamy przykładowej wartości z programu. Pobieramy prawdziwy identyfikator z event.player.uniqueId.

Dlaczego nie przechowujemy obiektów Player w tym zbiorze? Gracz może się rozłączyć, a przy kolejnym wejściu serwer może używać innego obiektu reprezentującego tę samą osobę. Do zapamiętania jej tożsamości wystarczy UUID.

## 8. Witamy nowego i powracającego gracza

Wykorzystajmy teraz zbiór UUID w GraczListener.kt. Zastąp cały plik następującą wersją:

```kotlin
package pl.nauka.powitanie

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import java.util.UUID

class GraczListener : Listener {
    private val odwiedzajacy = mutableSetOf<UUID>()

    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        val gracz = event.player
        val pierwszaWizyta = odwiedzajacy.add(gracz.uniqueId)

        if (pierwszaWizyta) {
            gracz.sendMessage("Witaj, ${gracz.name}! To Twoja pierwsza wizyta w tej sesji serwera.")
        } else {
            gracz.sendMessage("Witaj ponownie, ${gracz.name}!")
        }
    }
}
```

Zbiór jest właściwością klasy, a nie zmienną lokalną w onJoin. Dzięki temu nie powstaje od nowa przy każdym wejściu.

Przykład przebiegu:

| Operacja | Zbiór zawiera UUID Alexa? | Wiadomość |
|---|---|---|
| Pierwsze wejście po włączeniu pluginu | Tak, po dodaniu | Witaj, Alex! To Twoja pierwsza wizyta w tej sesji serwera. |
| Alex wychodzi | Tak | — |
| Alex wchodzi ponownie | Tak, już wcześniej | Witaj ponownie, Alex! |
| Pełny restart serwera i wejście Alexa | Tak, ponownie dodany do nowego zbioru | Witaj, Alex! To Twoja pierwsza wizyta w tej sesji serwera. |

W tym ćwiczeniu sesja oznacza okres od włączenia pluginu do jego wyłączenia. Nie oznacza jednej sesji połączenia gracza. Zwykle pokrywa się z czasem działania naszego serwera testowego.

**Ważne:** zbiór zapamiętuje odwiedzających tylko w pamięci, nie na dysku. Nie oznacza pierwszej wizyty gracza w historii serwera. Trwały zapis poznamy później. API udostępnia także `gracz.hasPlayedBefore()`, które dotyczy wcześniejszej gry na serwerze według jego zapisanych danych. Nie zastępuj nim naszego zbioru, ponieważ ćwiczymy inną regułę.

Nie usuwaj UUID przy wyjściu, jeśli chcesz rozpoznawać powracających graczy w bieżącej sesji. Zbiór rośnie wraz z liczbą unikalnych odwiedzających. W dużym serwerze trzeba świadomie dobrać sposób przechowywania danych; nasze ćwiczenie dotyczy małego lokalnego testu.

Zbuduj i wdróż tę wersję. Wejdź, wyjdź i wejdź ponownie. Sprawdź obie wiadomości. Następnie wykonaj pełny restart i potwierdź, że pamięć zbioru została wyzerowana.

## 9. Publiczna wiadomość wejścia i wyjścia

Prywatne powitanie to nie to samo, co ogłoszenie o dołączeniu do gry.

`PlayerJoinEvent` posiada właściwość joinMessage, która pozwala ustawić publiczny komunikat wejścia. `PlayerQuitEvent` posiada quitMessage dla wyjścia.

W GraczListener dodaj import:

```kotlin
import org.bukkit.event.player.PlayerQuitEvent
```

Na końcu istniejącej metody onJoin dodaj:

```kotlin
event.joinMessage = "[+] ${gracz.name} dolaczyl do gry."
```

A wewnątrz klasy, poza metodą onJoin, dodaj drugą metodę:

```kotlin
@EventHandler
fun onQuit(event: PlayerQuitEvent) {
    event.quitMessage = "[-] ${event.player.name} opuscil gre."
}
```

Nie rejestrujemy osobno każdej metody. GraczListener został już zarejestrowany, więc serwer odnajdzie obie oznaczone metody.

### Jak odróżnić oba rodzaje komunikatów?

```text
Alex wchodzi:

CZAT ALEXA                     CZAT MAI (jesli jest online)
Witaj, Alex! ...               [+] Alex dolaczyl do gry.
[+] Alex dolaczyl do gry.

Alex wychodzi:

CZAT MAI
[-] Alex opuscil gre.
```

*Schemat 2. Prywatna wiadomość trafia do Alexa, a komunikat wejścia lub wyjścia jest ogłoszeniem serwera. Kolejność wyświetlania, pozostałe linie i zachowanie innych pluginów mogą się różnić.*

Po wyjściu Alex nie otrzyma wiadomości na swój odłączony już klient. Przy testowaniu jednoosobowym sprawdź komunikat wyjścia w konsoli, jeżeli serwer go tam zapisuje. Do potwierdzenia widoczności dla innych graczy potrzebujesz drugiego połączonego, uprawnionego użytkownika. Nie używaj dodatkowych nieautoryzowanych kont.

Możemy też ustawić `event.joinMessage = null` albo `event.quitMessage = null`, aby nie wysyłać standardowego ogłoszenia. Nie jest to anulowanie dołączenia ani wyjścia gracza. PlayerJoinEvent i PlayerQuitEvent nie implementują Cancellable.

W tej lekcji używamy String i klasycznych metod wiadomości ze Spigot API. Paper oferuje dodatkowe możliwości, które poznamy na Poziomie V.

## 10. Cancellable — kiedy zdarzenie można anulować?

Do tej pory reagowaliśmy na zdarzenie lub zmienialiśmy jego komunikat. Część zdarzeń pozwala również zatrzymać domyślną operację.

W Spigot API oznacza to zwykle implementację interfejsu `Cancellable`. Przykładem jest `BlockBreakEvent`. Kiedy gracz próbuje zniszczyć blok, handler może zdecydować, że operacja nie powinna zostać wykonana.

Utwórz w tym samym pakiecie nową klasę OchronaListener.kt.

```kotlin
package pl.nauka.powitanie

import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent

class OchronaListener : Listener {
    @EventHandler(ignoreCancelled = true)
    fun onBreak(event: BlockBreakEvent) {
        if (event.block.type == Material.GOLD_BLOCK) {
            event.isCancelled = true
            event.player.sendMessage("Tego bloku zlota nie mozesz zniszczyc.")
        }
    }
}
```

Rozłóżmy ten kod na części.

- event.block — blok, którego dotyczy niszczenie.
- event.block.type — materiał bloku.
- Material.GOLD_BLOCK — stała typu enum reprezentująca pełny blok złota, a nie rudę złota. Enum znamy z lekcji 11.
- event.isCancelled = true — ustawiamy anulowanie zdarzenia (odpowiada metodzie setCancelled(true)).
- event.player.sendMessage — wyjaśniamy graczowi, dlaczego jego działanie zostało zatrzymane.

Jeśli materiał jest inny, nie wykonujemy żadnej instrukcji w if. Nie ustawiamy isCancelled na false, ponieważ inny plugin mógł już anulować zdarzenie.

Adnotacja `@EventHandler(ignoreCancelled = true)` oznacza, że handler nie zostanie wywołany, jeśli zdarzenie jest anulowane w momencie jego obsługi. Nie oznacza, że inne listenery nie będą już wywoływane. Kolejność obsługi jest związana m.in. z priorytetami zdarzeń. Nie uczymy się dziś ich szczegółowej konfiguracji.

Ważne: jest to celowo prosta reguła dla testowego serwera. Dotyczy niszczenia bloków złota przez graczy we wszystkich światach. Nie jest pełną ochroną działek, nie chroni przed każdym sposobem zniszczenia bloku, np. eksplozją, i nie powinna trafiać w tej postaci na cudzy serwer produkcyjny.

## 11. Kompletna wersja projektu

Połączymy teraz wszystkie poznane funkcje. W projekcie mamy trzy klasy Kotlin i jeden plik metadanych. Każdą klasę umieść w oddzielnym pliku. Zastąp wcześniejsze wersje, nie doklejaj ich obok siebie.

### Powitanie.kt

```kotlin
package pl.nauka.powitanie

import org.bukkit.plugin.java.JavaPlugin

class Powitanie : JavaPlugin() {
    override fun onEnable() {
        server.pluginManager.registerEvents(GraczListener(), this)
        server.pluginManager.registerEvents(OchronaListener(), this)
        logger.info("Listenery zostaly zarejestrowane.")
    }

    override fun onDisable() {
        logger.info("Powitanie zostalo wylaczone.")
    }
}
```

### GraczListener.kt

```kotlin
package pl.nauka.powitanie

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import java.util.UUID

class GraczListener : Listener {
    private val odwiedzajacy = mutableSetOf<UUID>()

    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        val gracz = event.player
        val pierwszaWizyta = odwiedzajacy.add(gracz.uniqueId)

        if (pierwszaWizyta) {
            gracz.sendMessage("Witaj, ${gracz.name}! To Twoja pierwsza wizyta w tej sesji serwera.")
        } else {
            gracz.sendMessage("Witaj ponownie, ${gracz.name}!")
        }

        event.joinMessage = "[+] ${gracz.name} dolaczyl do gry."
    }

    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        event.quitMessage = "[-] ${event.player.name} opuscil gre."
    }
}
```

### OchronaListener.kt

```kotlin
package pl.nauka.powitanie

import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent

class OchronaListener : Listener {
    @EventHandler(ignoreCancelled = true)
    fun onBreak(event: BlockBreakEvent) {
        if (event.block.type == Material.GOLD_BLOCK) {
            event.isCancelled = true
            event.player.sendMessage("Tego bloku zlota nie mozesz zniszczyc.")
        }
    }
}
```

### plugin.yml

```yaml
name: Powitanie
version: '1.1.0'
main: pl.nauka.powitanie.Powitanie
api-version: '1.21.11'
description: Pierwszy plugin edukacyjny
```

Zachowaj build.gradle.kts i settings.gradle.kts z lekcji 15, z version = "1.1.0". Nie dodajemy nowych zależności. Import java.util.UUID korzysta z JDK, a wszystkie pozostałe nowe typy pochodzą ze Spigot API.

```text
Powitanie/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle/...
└── src/main/
    ├── kotlin/pl/nauka/powitanie/
    │   ├── Powitanie.kt
    │   ├── GraczListener.kt
    │   └── OchronaListener.kt
    └── resources/
        └── plugin.yml
```

*Schemat 3. Końcowa struktura projektu. plugin.yml nadal wskazuje wyłącznie klasę Powitanie.*

Dlaczego mamy osobny listener ochrony? GraczListener zajmuje się komunikatami i zapamiętywaniem wizyt. OchronaListener ma inne zadanie. Gdy zechcemy zmienić jedną regułę, wiemy, gdzie szukać.

## 12. Testujemy plugin na serwerze

Zbuduj i wdróż wersję końcową tak jak w sekcji 5. Przed każdą wymianą JAR zatrzymaj serwer. Nie używaj reload.

W konsoli oczekujemy:

```text
[Powitanie] Enabling Powitanie v1.1.0
[Powitanie] Listenery zostaly zarejestrowane.
```

To przykładowe linie, nie rzeczywisty zapis sesji. Sprawdź także, czy nie ma błędów włączania.

### Test A — dołączenie i ponowne wejście

Wejdź na serwer. Pierwsza wizyta powinna dać dłuższe powitanie. Wyjdź i wejdź ponownie bez restartu: oczekujemy „Witaj ponownie” i publicznego ogłoszenia. Wykonaj stop i ponowne uruchomienie. Pierwsze wejście ponownie powinno wyświetlić dłuższe powitanie.

### Test B — anulowanie zdarzenia

Używaj wyłącznie swojego świata testowego. Z konsoli własnego serwera możesz nadać sobie na czas ćwiczenia tryb Creative oraz bloki. Zastąp Alex swoim aktualnym nickiem:

```text
gamemode creative Alex
give Alex minecraft:gold_block 1
give Alex minecraft:dirt 1
```

To istniejące komendy Minecraft, nie komendy napisane przez nasz plugin.

Postaw oba bloki poza obszarem ochrony spawnu, tak aby standardowa rozgrywka pozwalała je niszczyć. Jeśli nie możesz niszczyć nawet zwykłych bloków, sprawdź tryb gry, ochronę spawnu i inne pluginy. Nie wyłączaj zabezpieczeń produkcyjnych.

Spróbuj zniszczyć blok ziemi. Powinien zniknąć w normalny sposób. Spróbuj zniszczyć blok złota.

```text
PRZED PROBA          PO PROBIE

[ ZIEMIA ]           [ puste miejsce ]
[ ZLOTO  ]           [ ZLOTO          ]

Czat:
Tego bloku zlota nie mozesz zniszczyc.
```

*Schemat 4. Oczekiwany efekt ochrony. W Creative nie oczekujemy dropu przedmiotów. Liczy się to, czy blok pozostaje na miejscu.*

Jeżeli blok złota nie znika, a ziemia znika, reguła działa. Jeżeli złoto znika, sprawdź rejestrację OchronaListener, wersję JAR i komunikaty błędów.

Po teście przywróć poprzedni tryb gry. Aby usunąć testowy blok złota, możesz zatrzymać serwer i tymczasowo usunąć rejestrację OchronaListener z kodu, zbudować i wdrożyć nową wersję. W tym ćwiczeniu nie dodajemy wyjątków op ani permissions.

### Test C — wyłączenie

Wpisz stop i sprawdź komunikat wyłączenia. Zapisz wyniki w notatniku:

| Próba | Oczekiwany efekt | Twój wynik |
|---|---|---|
| Pierwsze wejście po starcie | Dłuższe powitanie | |
| Drugie wejście bez restartu | Witaj ponownie | |
| Wyjście | Komunikat z [-] | |
| Wejście po restarcie | Dłuższe powitanie | |
| Niszczenie ziemi | Dozwolone | |
| Niszczenie złota | Anulowane, wiadomość | |
| stop | Komunikat wyłączenia | |

## 13. Typowe błędy

| Objaw | Co sprawdzić? |
|---|---|
| onEnable działa, ale powitania brak | Czy GraczListener jest zarejestrowany i ma @EventHandler? |
| Komunikat pojawia się dwa razy | Czy listener nie został zarejestrowany dwa razy? Czy drugi plugin nie wysyła podobnej wiadomości? |
| Gracz zawsze otrzymuje pierwsze powitanie | Czy zbiór UUID nie jest tworzony wewnątrz metody? Czy serwer nie był restartowany? |
| Błąd unresolved reference: player | Czy parametr metody ma właściwy typ zdarzenia? |
| Błąd przy isCancelled w PlayerJoinEvent | To zdarzenie nie jest Cancellable. Nie służy do blokowania logowania. |
| Złoto nie jest chronione | Sprawdź materiał, rejestrację OchronaListener oraz aktualny JAR. |
| Nie można zniszczyć żadnego bloku | Sprawdź ochronę spawnu, tryb gry i inne pluginy. |
| Po restarcie pojawia się stary tekst | Sprawdź plik -all.jar w katalogu plugins. |

Metody obsługi tych zdarzeń powinny kończyć się szybko. Nie umieszczaj w nich Thread.sleep, zapytań HTTP ani długiego oczekiwania na pliki czy bazę danych. Gdy dojdziemy do schedulerów w lekcji 22, wyjaśnimy bezpieczną pracę z czasem i wątkami. Nie uruchamiaj samodzielnie kodu modyfikującego świat w dowolnym wątku.

## 14. Zadania do samodzielnego wykonania

Zrób commit działającej wersji przed eksperymentami. Zadania wykonuj po kolei, na własnym serwerze testowym. Po każdym sprawdź efekt.

### Zadanie 1 — Nazwa metody (łatwe)

Zmień nazwę onJoin na przywitajGracza. Zachowaj adnotację i typ parametru. Sprawdź, czy metoda nadal działa.

### Zadanie 2 — Informacja o świecie (łatwe)

Dodaj prywatną wiadomość „Swiat: world”, korzystając z rzeczywistej nazwy świata gracza. Nie wpisuj nazwy world na sztywno.

### Zadanie 3 — Zbiór UUID (łatwe)

Bez uruchamiania przewidź wynik:

```kotlin
import java.util.UUID

fun main() {
    val alex = UUID.fromString("123e4567-e89b-12d3-a456-426614174000")
    val maja = UUID.fromString("123e4567-e89b-12d3-a456-426614174001")
    val odwiedzajacy = mutableSetOf<UUID>()

    println(odwiedzajacy.add(alex))
    println(odwiedzajacy.add(maja))
    println(odwiedzajacy.add(alex))
    println(odwiedzajacy.size)
}
```

### Zadanie 4 — Zmiana publicznego ogłoszenia (średnie)

Zmień wiadomość wejścia na „Gracz Alex jest juz z nami!”, wykorzystując aktualny nick. Następnie przetestuj joinMessage = null i opisz, czy prywatne powitanie nadal działa. Przywróć ogłoszenie.

### Zadanie 5 — Licznik odwiedzających (średnie)

Po dodaniu UUID wyślij graczowi informację o liczbie różnych osób, które weszły od włączenia pluginu. Nie przedstawiaj tej liczby jako aktualnej liczby graczy online.

### Zadanie 6 — Dwa chronione materiały (średnie)

Rozbuduj ochronę o pełny blok diamentu (DIAMOND_BLOCK). Użyj znanego operatora || lub zbioru materiałów. Ziemia nadal ma być możliwa do zniszczenia.

### Zadanie 7 — Samodzielny listener (średnie)

Utwórz BudowanieListener.kt, który reaguje na BlockPlaceEvent. Jeśli gracz umieści blok złota, wyślij mu prywatny komunikat „Postawiono blok zlota.”. Nie anuluj umieszczania. Zarejestruj nową klasę w onEnable. Wypróbuj na własnym świecie i usuń demonstracyjny listener po zakończeniu, jeżeli nie chcesz go zachować.

### Zadanie 8 — Rozbudowa Powitanie (zaliczeniowe)

Przygotuj wersję 1.1.1 na podstawie końcowego projektu:
1. Zachowaj rozpoznawanie UUID oraz publiczne komunikaty.
2. Przy wejściu pokaż graczowi nazwę świata oraz liczbę unikalnych odwiedzających w bieżącej sesji.
3. Chroń złoto i diament, ale nie ziemię.
4. Ustaw wersję w obu plikach i zbuduj JAR.
5. Zatrzymaj serwer, wymień JAR i uruchom go ponownie.
6. Sprawdź pierwsze i ponowne wejście, restart, komunikat wyjścia oraz wszystkie trzy materiały.
7. Zapisz zmianę i wyniki testów w Git.

## 15. Mini-test

1. Czym różni się onEnable od PlayerJoinEvent?
2. Do czego służy Listener?
3. Co oznacza @EventHandler?
4. Dlaczego sama adnotacja nie wystarcza bez registerEvents?
5. Czym różnią się sendMessage i joinMessage?
6. Dlaczego UUID jest lepszym identyfikatorem konta niż zmienny nick?
7. Dlaczego zbiór odwiedzających znajduje się wewnątrz klasy, ale poza metodą?
8. Czy ustawienie joinMessage na null blokuje wejście?
9. Co oznacza event.isCancelled = true w BlockBreakEvent?
10. Co oznacza ignoreCancelled = true?

---

## 16. Odpowiedzi i przykładowe rozwiązania

### Zadanie 1 — nazwa metody

W GraczListener zmień deklarację z fun onJoin na fun przywitajGracza. Adnotacja pozostaje, typ parametru PlayerJoinEvent również. Nazwa metody nie decyduje o rodzaju zdarzenia.

### Zadanie 2 — informacja o świecie

Dodaj wewnątrz handlera wejścia po pobraniu gracza:

```kotlin
gracz.sendMessage("Swiat: ${gracz.world.name}")
```

### Zadanie 3 — zbiór UUID

```text
true
true
false
2
```

Dwa różne UUID tworzą dwa wpisy. Ponowne dodanie pierwszego UUID nie zwiększa zbioru.

### Zadanie 4 — publiczne ogłoszenie

```kotlin
event.joinMessage = "Gracz ${gracz.name} jest juz z nami!"
```

Po zastąpieniu tej linii przez event.joinMessage = null znika ogłoszenie wejścia, ale prywatna wiadomość i faktyczne dołączenie gracza nie zostają anulowane.

### Zadanie 5 — licznik odwiedzających

Po operacji odwiedzajacy.add(gracz.uniqueId) dodaj:

```kotlin
gracz.sendMessage("Odwiedzajacy w tej sesji: ${odwiedzajacy.size}")
```

Jeden gracz wchodzący trzykrotnie daje nadal jeden wpis. Po restarcie zbiór zaczyna się od nowa.

### Zadanie 6 — dwa materiały

Zastąp metodę w OchronaListener:

```kotlin
@EventHandler(ignoreCancelled = true)
fun onBreak(event: BlockBreakEvent) {
    val material = event.block.type
    if (material == Material.GOLD_BLOCK || material == Material.DIAMOND_BLOCK) {
        event.isCancelled = true
        event.player.sendMessage("Tego bloku nie mozesz zniszczyc.")
    }
}
```

### Zadanie 7 — samodzielny listener

Plik BudowanieListener.kt:

```kotlin
package pl.nauka.powitanie

import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockPlaceEvent

class BudowanieListener : Listener {
    @EventHandler(ignoreCancelled = true)
    fun onPlace(event: BlockPlaceEvent) {
        if (event.blockPlaced.type == Material.GOLD_BLOCK) {
            event.player.sendMessage("Postawiono blok zlota.")
        }
    }
}
```

Do onEnable w Powitanie dodaj:

```kotlin
server.pluginManager.registerEvents(BudowanieListener(), this)
```

To nowy listener; nie zastępuje wcześniejszej rejestracji.

### Zadanie 8 — rozbudowa

Połącz rozwiązania 2, 5 i 6 z końcowym kodem. Zachowaj pozostałe metody i rejestracje. Zmień version na 1.1.1 w build.gradle.kts oraz plugin.yml. Oczekiwany JAR: Powitanie-1.1.1-all.jar.

Przykładowy wynik pierwszej wizyty Alexa w świecie world:

```text
Witaj, Alex! To Twoja pierwsza wizyta w tej sesji serwera.
Swiat: world
Odwiedzajacy w tej sesji: 1
[+] Alex dolaczyl do gry.
```

Kolejne wejście Alexa bez restartu daje „Witaj ponownie” i nadal liczbę 1, jeśli nikt inny nie dołączył. Złoto i diament są chronione, ziemia nie. Sprawdź to na serwerze, nie tylko przez kompilację.

### Mini-test — odpowiedzi

1. onEnable jest metodą cyklu życia pluginu; PlayerJoinEvent opisuje wejście gracza.
2. Oznacza klasę zawierającą metody obsługi zdarzeń.
3. Oznacza metodę obsługującą zdarzenie.
4. Serwer musi poznać instancję listenera oraz plugin będący właścicielem rejestracji.
5. sendMessage kieruje tekst do odbiorcy, joinMessage ustawia publiczne ogłoszenie wejścia.
6. Przy prawidłowym uwierzytelnianiu UUID pozostaje identyfikatorem konta mimo zmiany nicku.
7. Aby stan zachował się pomiędzy wywołaniami handlera.
8. Nie, zmienia tylko komunikat.
9. Anuluje domyślne niszczenie bloku, o ile inny kod później nie zmieni wyniku.
10. Handler pomija zdarzenie, które jest już anulowane w chwili jego obsługi.

---

## 17. Podsumowanie

Dzisiaj po raz pierwszy Twój plugin reaguje na działania gracza. Wykorzystałaś interfejsy, metody, warunki, zbiory oraz dane pochodzące z API. Potrafisz odróżnić wiadomość prywatną, publiczną i log serwera. Wiesz też, że nie wszystkie zdarzenia można anulować.

Zapisz działający kod w Git, np. git add src build.gradle.kts i git commit -m "Dodaj listenery graczy i ochrone zlota". Przed commitem sprawdź git status i nie dodawaj plików serwera.

**Kod referencyjny wersji 1.1.0:** [projekt ZIP (17_powitanie.zip)](../projekty/17_powitanie.zip). Zawiera trzy klasy i plugin.yml do istniejącego projektu Gradle, a nie Wrapper, serwer ani skompilowany JAR.

## Dokumentacja

- [Spigot API — Listener](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/event/Listener.html)
- [Spigot API — EventHandler](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/event/EventHandler.html)
- [Spigot API — PluginManager](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/plugin/PluginManager.html)
- [Spigot API — Player](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/entity/Player.html)
- [Spigot API — PlayerJoinEvent](https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/event/player/PlayerJoinEvent.html)
- [Spigot API — PlayerQuitEvent](https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/event/player/PlayerQuitEvent.html)
- [Spigot API — BlockBreakEvent](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/event/block/BlockBreakEvent.html)
- [Spigot API — Cancellable](https://hub.spigotmc.org/javadocs/bukkit/org/bukkit/event/Cancellable.html)
- [Paper 1.21.11 — PlayerJoinEvent](https://jd.papermc.io/paper/1.21.11/org/bukkit/event/player/PlayerJoinEvent.html) (pomocniczo dla wspólnego API; nie używamy dodatkowych metod Paper).
- [PaperMC — obsługa zdarzeń](https://docs.papermc.io/paper/dev/event-listeners/) (ogólny mechanizm Bukkit).
- [JDK 21 — UUID](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/UUID.html)

Dokumentacja Spigot pod aktualnymi adresami może przedstawiać nowsze wydanie niż używane na kursie. Podstawowe sygnatury sprawdzono w dostępnych wynikach dokumentacji Spigot i wersjonowanej dokumentacji Paper 1.21.11. Nie przeprowadzono kompilacji przeciw rzeczywistemu artefaktowi Spigot ani uruchomienia gry na serwerze autora. Oczekiwane rezultaty należy potwierdzić podczas ćwiczeń.

**Następna: Poziom IV — Lekcja 2 (18) — Komendy, argumenty i uprawnienia.**

Nauczymy się tworzyć własne komendy, odróżniać gracza od konsoli, sprawdzać argumenty i uprawnienia oraz podpowiadać parametry komend.
