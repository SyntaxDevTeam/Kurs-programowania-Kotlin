# Poziom V — Lekcja 3 (27) — Możliwości specyficzne dla Paper

**Poziom:** V — Przejście na Paper i bardziej zaawansowane pluginy  
**Lekcja:** 3 z 7 w Poziomie V (27 z 36 w całym kursie)  
**Temat:** drzewo komend Brigadier, zdarzenia Paper, cykl życia pluginu i zależności  
**Czas:** 120–180 minut, najlepiej w dwóch spotkaniach  
**Potrzebujesz:** IntelliJ IDEA, JDK 21, Wrapper Gradle 9.3.0, Paper 1.21.11, klient gry, konsola i kopia serwera testowego  
**Wymagana wiedza:** funkcje, lambdy, zdarzenia, uprawnienia, konfiguracja i SimpleWarpX z lekcji 26

## 1. Jak sprawdzić warp bez teleportacji?

Ktoś na czacie pyta, czy punkt `rynek` nadal istnieje. Otwierasz konsolę. Możesz wyświetlić wszystkie warpy, ale na długiej liście łatwo coś przeoczyć. Przydałoby się polecenie, które odpowiada na jedno pytanie.

```text
swxinfo check rynek
[SimpleWarpX] W rejestrze jest punkt rynek.
```

Czy po tej odpowiedzi możesz obiecać graczowi udaną teleportację? Wyobraź sobie, że chwilę wcześniej ktoś postawił w miejscu docelowym kamień. Nazwa wciąż jest zapisana. O bezpieczeństwie miejsca rozstrzyga osobna kontrola w `WarpService.go`.

Dziś zbudujesz **SimpleWarpX 1.3.0**. Nauczysz się rozpisywać polecenie na części, proponować aktualne nazwy, sprawdzać dostęp i obsłużyć skok gracza. Na koniec będziesz potrafiła uzasadnić wybór manifestu i wskazać, które czynności wymagają już działającej usługi warpów.

Na pierwszym spotkaniu wykonaj punkty 2–8. Na drugim dodaj obsługę skoku, wykonaj próby i rozwiąż zadania.

## 2. Dwie komendy w jednym projekcie

W klasie `WarpCommand` rozpoznawałaś podkomendy przez `when`. Odczytywałaś `args[0]`, sprawdzałaś długość tablicy i osobno przygotowywałaś propozycje w `onTabComplete`. Zachowamy ten kod dla `/swx`. Nowe polecenie `/swxinfo` zarejestrujemy za pomocą API Paper opartego na **Brigadierze**, bibliotece analizującej polecenia Minecrafta.

Zacznij od rozpisania wszystkich poprawnych miejsc, w których użytkownik może nacisnąć Enter.

| Wpis gracza | Oczekiwana reakcja |
|---|---|
| `/swxinfo` | Liczba zapamiętanych punktów i wskazówka |
| `/swxinfo check` | Przykład użycia z nazwą |
| `/swxinfo check rynek` | Informacja o obecności punktu |
| `/swxinfo check rynek extra` | Błąd składni, bo nie ma dalszej gałęzi |

```text
swxinfo                         ← licznik
└── check                       ← instrukcja
    └── <name>                  ← sprawdzenie
```

Każde miejsce na schemacie nazywamy **węzłem**. Pierwszy węzeł naszej komendy jest jej korzeniem. `swxinfo` i `check` to literały, czyli ustalone słowa. `name` jest nazwą argumentu. W jego miejscu wpiszesz na przykład `rynek`. Nawiasy ostre na schemacie oznaczają miejsce na wartość. W poprzedniej lekcji podobny zapis w MiniMessage pełnił inną rolę.

### Zanim uruchomisz serwer

Poniższy model pokazuje, jak liczba odczytanych słów wpływa na decyzję programu. Zakładamy, że użytkownik wpisał już nazwę komendy.

```kotlin-run
fun decyzja(slowa: List<String>): String = when {
    slowa.isEmpty() -> "licznik"
    slowa.first() != "check" -> "błąd składni"
    slowa.size == 1 -> "instrukcja"
    slowa.size == 2 -> "sprawdź: ${slowa[1]}"
    else -> "błąd składni"
}

fun main() {
    println(decyzja(emptyList()))
    println(decyzja(listOf("check")))
    println(decyzja(listOf("check", "rynek")))
    println(decyzja(listOf("check", "rynek", "extra")))
}
```

```text
licznik
instrukcja
sprawdź: rynek
błąd składni
```

Dlaczego `first()` jest tutaj bezpieczne? Pusta lista pasuje już do pierwszej gałęzi. Spróbuj przewidzieć rezultat dla `listOf("rynek")`. Właściwy parser zajmie się też typami argumentów, pozycją błędu i podpowiedziami. Ten program służy wyłącznie do przećwiczenia decyzji.

## 3. Kiedy można zarejestrować polecenie?

Zrób kopię projektu 1.2.0. Zapisz bieżącą listę punktów. Przed zmianami na serwerze testowym zatrzymaj go i zachowaj poprzedni JAR oraz kopię katalogu danych. W gotowym archiwum znajdziesz samodzielny projekt z Wrapperem, kartą prób i kompletem plików po zmianach.

Wszystkie omawiane klasy są w `src/main/kotlin/pl/nauka/simplewarpx/`. Otwórz `SimpleWarpX.kt` i znajdź `onEnable`. Przeczytaj pierwsze linie aż do `service = loaded`.

1. `saveDefaultConfig()` przygotowuje brakującą konfigurację.
2. Konstruktor `WarpService(this)` próbuje odczytać dane. W przypadku błędu plugin zapisuje komunikat, wyłącza się i kończy tę metodę.
3. Po sukcesie `loaded` wskazuje na gotową usługę. Tę samą instancję przekażemy obu komendom i listenerowi.

Gdyby każda komenda tworzyła własny `WarpService`, jedna mogłaby wciąż widzieć starą listę po dodaniu punktu przez drugą. Wspólna instancja daje też jedno miejsce do zatrzymania zadań w `onDisable`.

**Cykl życia** opisuje kolejne etapy pracy pluginu. W zwykłym `JavaPlugin` spotkasz `onLoad()`, `onEnable()` i `onDisable()`. Na etapie ładowania część serwera i pozostałe pluginy mogą jeszcze nie być gotowe. W naszym projekcie przygotowujemy usługę podczas włączania, a przy wyłączeniu wywołujemy `stop()`.

Paper daje dodatkowo `LifecycleEventManager`. Za jego pomocą zapisujemy funkcję, którą Paper wywoła, gdy będzie zbierał komendy. Występują tu dwa różne momenty.

- Podczas rejestracji Paper otrzymuje opis drzewa.
- Podczas wykonywania polecenia odczytujesz aktualny stan, na przykład liczbę warpów.

Obsługa rejestracji może zostać wywołana ponownie przy przebudowie dyspozytora komend. Dlatego w środku budujemy świeże drzewo. Tworzenie usługi, otwieranie plików czy uruchamianie powtarzalnych zadań zostaw poza tym blokiem.

## 4. Jak czytać kod Brigadiera?

Zacznij od krótkiego fragmentu. Pełny plik wstawisz w punkcie 6.

```kotlin
val root = Commands.literal("swxinfo")
    .requires { source -> source.sender.hasPermission("simplewarpx.use") }
    .executes { ctx ->
        val count = service.names().size.toString()
        plugin.tell(ctx.source.sender, "info", mapOf("count" to count))
        Command.SINGLE_SUCCESS
    }
```

`Commands.literal` rozpoczyna budowanie węzła. Nazwa jest zapisana bez ukośnika. `requires` przyjmuje funkcję zwracającą `Boolean`. W tym przykładzie uprawnienie obejmuje cały podpięty niżej fragment drzewa. Ograniczenie samych podpowiedzi nie zatrzymałoby osoby, która zna pełną treść polecenia.

`executes` określa zachowanie po zakończeniu polecenia na tym węźle. `ctx` jest kontekstem aktualnego wykonania. `ctx.source` ma typ `CommandSourceStack`. Odnajdziesz tam między innymi nadawcę, wykonawcę i położenie związane z wykonaniem.

Przy zwykłym wpisie gracza nadawca i wykonawca zwykle się pokrywają. Przy wykonywaniu w cudzym kontekście, na przykład przez `/execute as`, mogą się różnić. W tej lekcji sprawdzamy uprawnienia nadawcy i do niego wysyłamy wynik. Konsola też może zapytać o punkt. Rzutowanie nadawcy na `Player` byłoby tu zbędne.

Ostatnie wyrażenie lambdy to jej wynik. Brigadier oczekuje liczby całkowitej. Przyjmujemy `Command.SINGLE_SUCCESS` (1) dla udanego odczytu, a 0 dla braku nazwy, błędnej nazwy lub braku punktu. To nasza konwencja wyniku. Tekst dla użytkownika wysyła osobno `tell`. Zwrócenie zera samo w sobie nie generuje komunikatu o błędzie składni.

### Trzy podobne nazwy

| Nazwa | Do czego służy |
|---|---|
| `org.bukkit.command.Command` | Dotychczasowy parametr `onCommand` w `WarpCommand.kt` |
| `com.mojang.brigadier.Command` | Między innymi stała `SINGLE_SUCCESS` |
| `io.papermc.paper.command.brigadier.Commands` | Fabryki węzłów i rejestracja poleceń w Paper |

Jeżeli edytor nie rozpoznaje `SINGLE_SUCCESS`, sprawdź przede wszystkim import w nowym pliku. Zostaw import Bukkit w starym pliku.

## 5. Argument i podpowiedzi

Do `check` dołączymy jeden argument przez `Commands.argument("name", StringArgumentType.word())`. `word()` czyta pojedyncze słowo bez cudzysłowów. `StringArgumentType.getString(ctx, "name")` pobiera je po nazwie nadanej w definicji. W obu miejscach musi być ten sam klucz.

Parser może zaakceptować słowo `a.b`. Nasz `warpName` odrzuci kropkę. Wpis `RYNEK` zostanie natomiast znormalizowany do `rynek`. Rozróżniamy więc trzy pytania.

1. Czy polecenie pasuje do drzewa?
2. Czy argument spełnia zasady nazw warpów?
3. Czy taki punkt jest w rejestrze?

### Co powinien podpowiedzieć Tab?

```kotlin-run
fun podpowiedzi(nazwy: List<String>, poczatek: String): List<String> =
    nazwy.filter { it.startsWith(poczatek, ignoreCase = true) }.sorted()

fun main() {
    val warpy = mutableListOf("rynek", "port", "rybak")
    println(podpowiedzi(warpy, "RY"))
    warpy.add("rycina")
    println(podpowiedzi(warpy, "ry"))
    println(podpowiedzi(warpy, "las"))
}
```

```text
[rybak, rynek]
[rybak, rycina, rynek]
[]
```

Po dodaniu punktu ponownie wywołałaś funkcję na bieżącej liście. Tak samo `service.names()` wywołamy wewnątrz `suggests`. Gdybyś zapisała kopię listy podczas włączania pluginu, nowy punkt mógłby nie pojawić się aż do ponownej rejestracji.

`builder.remaining` zawiera wpisaną część aktualnego argumentu. `builder.suggest` dodaje propozycję, a `builder.buildFuture()` zwraca wynik w formie wymaganej przez Brigadiera. Tu lista jest gotowa w pamięci, więc tworzymy wynik od razu. Samo słowo `Future` nie uruchamia dodatkowego wątku. W tym miejscu nie odczytuj za każdym naciśnięciem klawisza pliku z dysku.

## 6. Nowy plik WarpInfoCommand.kt

Utwórz plik w pakiecie `pl.nauka.simplewarpx`. Prześledź budowę od końca gałęzi do korzenia. Najpierw przygotowujemy argument, potem słowo `check`, a na końcu `swxinfo`.

```kotlin
package pl.nauka.simplewarpx

import com.mojang.brigadier.Command
import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.brigadier.tree.LiteralCommandNode
import io.papermc.paper.command.brigadier.CommandSourceStack
import io.papermc.paper.command.brigadier.Commands
import org.bukkit.command.CommandSender

internal class WarpInfoCommand(
    private val plugin: SimpleWarpX,
    private val service: WarpService
) {
    fun build(): LiteralCommandNode<CommandSourceStack> {
        val name = Commands.argument("name", StringArgumentType.word())
            .suggests { _, builder ->
                val start = builder.remaining
                for (warp in service.names()) {
                    if (warp.startsWith(start, ignoreCase = true)) {
                        builder.suggest(warp)
                    }
                }
                builder.buildFuture()
            }
            .executes { ctx ->
                val raw = StringArgumentType.getString(ctx, "name")
                checkWarp(ctx.source.sender, raw)
            }

        val check = Commands.literal("check")
            .executes { ctx ->
                plugin.tell(ctx.source.sender, "check-usage")
                0
            }
            .then(name)

        return Commands.literal("swxinfo")
            .requires { source ->
                source.sender.hasPermission("simplewarpx.use")
            }
            .executes { ctx ->
                val count = service.names().size.toString()
                plugin.tell(ctx.source.sender, "info", mapOf("count" to count))
                Command.SINGLE_SUCCESS
            }
            .then(check)
            .build()
    }

    private fun checkWarp(sender: CommandSender, raw: String): Int {
        val name = warpName(raw)
        if (name == null) {
            plugin.tell(sender, "invalid-name")
            return 0
        }
        val fields = mapOf("name" to name)
        if (name !in service.names()) {
            plugin.tell(sender, "missing", fields)
            return 0
        }
        plugin.tell(sender, "found", fields)
        return Command.SINGLE_SUCCESS
    }
}
```

`then(name)` dołącza argument do `check`. `then(check)` podpina tę gałąź do korzenia. `build()` zwraca gotowy węzeł typu `LiteralCommandNode<CommandSourceStack>`. Zapis w nawiasach trójkątnych informuje, z jakim typem źródła polecenia pracuje drzewo.

Prześledź teraz `/swxinfo check RYNEK`. Parser dochodzi do argumentu i wykonuje funkcję tego węzła. Nie wypisuje po drodze ani licznika, ani instrukcji. `checkWarp` normalizuje nazwę, szuka jej wśród aktualnych kluczy i przekazuje wartość do `tell`. Korzystamy z `Placeholder.unparsed` z poprzedniej lekcji. Do szablonu trafi zwykły tekst.

Jeżeli gracz poda tylko `check`, funkcja przypisana do tego literału pokaże przykład. Przy dodatkowym słowie po nazwie nie ma już pasującej ścieżki. Komunikat składniowy może pochodzić od klienta lub serwera, zanim `checkWarp` zostanie wywołane.

## 7. Podłączenie drzewa i konfiguracja

W `build.gradle.kts` ustaw `version = "1.3.0"`. W `src/main/resources/plugin.yml` zmień `version` na `'1.3.0'`. Pozostaw `api-version: '1.21.11'`, deklarację `simplewarpx`, alias `swx` i dotychczasowe uprawnienia. Nową komendę rejestruje kod. Nie dopisuj jej drugi raz w sekcji `commands`.

W `SimpleWarpX.kt` dochodzi import `io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents`. Zwróć też uwagę na dodatkowy argument konstruktora listenera. Wprowadzimy go w punkcie 9. Przed budowaniem wykonaj obie zmiany.

```kotlin
package pl.nauka.simplewarpx

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import org.bukkit.command.CommandSender
import org.bukkit.plugin.java.JavaPlugin
import java.util.logging.Level

class SimpleWarpX : JavaPlugin() {
    private var service: WarpService? = null

    override fun onEnable() {
        saveDefaultConfig()
        val loaded = try {
            WarpService(this)
        } catch (e: Exception) {
            logger.log(Level.SEVERE, "Nie mozna wczytac warps.yml. Plugin wylaczony; plik zachowany.", e)
            server.pluginManager.disablePlugin(this)
            return
        }

        service = loaded
        val handler = WarpCommand(this, loaded)
        val command = checkNotNull(getCommand("simplewarpx")) { "Brak komendy w plugin.yml" }
        command.setExecutor(handler)
        command.tabCompleter = handler
        val info = WarpInfoCommand(this, loaded)
        lifecycleManager.registerEventHandler(LifecycleEvents.COMMANDS) { event ->
            event.registrar().register(info.build(), "Informacje o publicznych warpach")
        }
        server.pluginManager.registerEvents(WarpListener(this, loaded), this)
        logger.info("SimpleWarpX gotowy. Liczba warpow: ${loaded.names().size}")
    }

    override fun onDisable() {
        service?.stop()
        service = null
        logger.info("SimpleWarpX wylaczony.")
    }

    private val mini = MiniMessage.miniMessage()

    internal fun tell(sender: CommandSender, key: String,
        values: Map<String, String> = emptyMap()) {
        val template = config.getString("messages-mm.$key")
        if (template == null) {
            sender.sendMessage(Component.text("Brak komunikatu: $key"))
            return
        }

        val prefix = mini.deserialize(config.getString("messages-mm.prefix") ?: "")
        val tags = TagResolver.builder()
            .resolver(Placeholder.component("prefix", prefix))
        for ((name, value) in values) {
            tags.resolver(Placeholder.unparsed(name, value))
        }
        val message = mini.deserialize(template, tags.build())
        sender.sendMessage(message)
    }
}
```

`event.registrar()` udostępnia obiekt rejestrujący komendy dla bieżącego zdarzenia. `info.build()` tworzy drzewo, drugi argument opisuje polecenie. Gdy ktoś wpisze `/swx reload`, stara komenda wywoła `reloadConfig()`. To odświeża ustawienia, nie uruchamia ponownie `onEnable`.

### Ustawienia w dwóch miejscach

W pliku `src/main/resources/config.yml` po ostatnim wpisie sekcji `messages-mm` dopisz poniższy fragment. Tak samo uzupełnij istniejący plik `plugins/SimpleWarpX/config.yml` na kopii serwera. Zachowaj stare pola oraz własne teksty.

```yaml
  info: '<prefix><yellow>Liczba warpów: <count>. Użyj /swxinfo check [nazwa].</yellow>'
  found: '<prefix><green>W rejestrze jest punkt <name>.</green>'
  jumped: '<prefix><yellow>Skok przerwał odliczanie.</yellow>'
  check-usage: '<prefix><yellow>Podaj nazwę, np. /swxinfo check rynek.</yellow>'

cancel-on-jump: false
```

Pierwsze cztery linie mają wcięcie dwóch spacji. Ostatni klucz jest na głównym poziomie obok `teleport-delay-seconds`. Jeżeli umieścisz go wewnątrz `messages-mm`, odczyt po ścieżce `cancel-on-jump` nie znajdzie tej wartości. Domyślne `false` zachowuje działanie poprzedniej wersji.

W komunikacie `info` pole `<count>` otrzyma liczbę zamienioną na tekst. `<name>` w `found` oznacza sprawdzoną nazwę. W szablonach `missing` i `invalid-name` korzystamy z istniejących wpisów.

## 8. plugin.yml, paper-plugin.yml i zależności

W tym miejscu zatrzymaj się na chwilę. Nasz plugin ma kod charakterystyczny dla Paper, a w katalogu zasobów nadal leży `plugin.yml`. Jak to możliwe?

Serwer Paper obsługuje klasyczny sposób ładowania pluginów Bukkit. Taki plugin może korzystać z klas Paper udostępnionych podczas kompilacji i wykonania. Sam wybór pliku nie zapewnia zgodności ze Spigotem. Nasz kod wymaga Paper.

| Pytanie | `plugin.yml` w SimpleWarpX | Model `paper-plugin.yml` |
|---|---|---|
| Jak deklarujemy klasyczną komendę? | `commands` oraz `getCommand` dla `/swx` | Sekcja `commands` nie rejestruje w ten sposób poleceń. Trzeba przygotować rejestrację w kodzie. |
| Czy można użyć Brigadiera? | Tak, przez menedżer cyklu życia | Tak, także z opcjonalnego bootstrappera |
| Jak opisać inne pluginy? | Między innymi `depend`, `softdepend`, `loadbefore` | Zależności dla etapów `bootstrap` i `server` z osobnymi ustawieniami |
| Czy potrzebujemy dodatkowego etapu startu? | Wystarcza nam `onEnable` | Można wskazać `bootstrapper` lub `loader`, gdy istnieje taka potrzeba |

**PluginBootstrap** daje dostęp do wcześniejszego etapu inicjalizacji i kontekstu `BootstrapContext`. Przykładowym powodem jego użycia jest udostępnienie komend funkcjom paczek danych odpowiednio wcześnie podczas startu. Nie zakładaj wtedy, że instancja `JavaPlugin`, światy i nasz `WarpService` już istnieją. **PluginLoader** służy do przygotowania środowiska ładowania, na przykład dodania bibliotek do ścieżki klas. To odrębne zadanie. Model pluginów Paper jest oznaczony w dokumentacji jako eksperymentalny.

### Trzy rodzaje zależności

- **API kompilacji.** W projekcie zostaje `compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")`. Paper zapewnia API podczas działania. Nie dołączaj do JAR-a własnej kopii serwerowego Brigadiera.
- **Biblioteka programu.** Bibliotekę standardową Kotlina dołączamy przez dotychczasowe `implementation` i Shadow. Pozostają Kotlin 2.3.20 i Shadow 9.3.0.
- **Inny plugin.** Wyobraź sobie opcjonalną integrację z fikcyjnym pluginem `MapaMiasta`. W klasycznym manifeście zapis wyglądałby tak.

```yaml
softdepend: [MapaMiasta]
```

Dla osobnego projektu w modelu Paper przykładowa deklaracja serwerowa wyglądałaby następująco.

```yaml
dependencies:
  server:
    MapaMiasta:
      load: BEFORE
      required: false
      join-classpath: true
```

`BEFORE` wskazuje, że zależność ma załadować się przed naszym pluginem. `required: false` pozwala uruchomić nasz plugin bez niej. `join-classpath: true` daje dostęp do klas zależności. Nie pobiera jej automatycznie. Jeśli integracja jest opcjonalna, sprawdź dostępność i stan pluginu, zanim utworzysz obiekt integracji odwołujący się do jego typów. W przeciwnym razie brak klasy może zatrzymać start mimo opcjonalnej deklaracji.

Oba fragmenty są przykładami do analizy. Nie dopisuj ich do SimpleWarpX. Zmiana samej nazwy manifestu pozostawiłaby nasze `getCommand("simplewarpx")` bez wymaganej deklaracji. Aby przejść na drugi model, najpierw przygotuj też nową rejestrację starej komendy i aliasu.

## 9. Zdarzenie gracza i zdarzenie cyklu życia

`LifecycleEvents.COMMANDS` dotyczy przygotowania dyspozytora. Z kolei `PlayerJumpEvent` informuje o skoku gracza. Obsłużymy je przez zwykły listener. W Paper 1.21.11 import tego zdarzenia zaczyna się od `com.destroystokyo.paper`. Zwróć na to uwagę przy podpowiedziach IDE.

Administratorka chce, żeby gracz mógł obrócić głowę, ale skok natychmiast kończył odliczanie. Dajemy jej przełącznik. Nowe zachowanie uzupełnia znaną już kontrolę granicy bloku.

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

`MONITOR` pozwala obserwować zdarzenie po wcześniejszych etapach obsługi. `ignoreCancelled = true` pomija skok anulowany wcześniej. Nie ustawiamy `event.isCancelled`. Gracz nadal może skakać. Zatrzymujemy wyłącznie nasze zadanie.

Skok może też doprowadzić do zmiany bloku w pionie. Co chroni nas przed dwoma komunikatami? Otwórz `WarpService.kt` i odszukaj początek funkcji `cancel`.

```kotlin
val task = pending.remove(player.uniqueId) ?: return false
```

Pierwsze wywołanie usuwa zadanie. Kolejne nie znajduje go w mapie i kończy pracę. Nie musimy zakładać konkretnej kolejności dostarczania obu zdarzeń, żeby sprawdzić liczbę komunikatów.

```kotlin-run
fun main() {
    val oczekujacy = mutableSetOf("Ola")
    for (powod in listOf("skok", "ruch")) {
        if (oczekujacy.remove("Ola")) {
            println("Anulowanie: $powod")
        }
    }
    println("Pozostało: ${oczekujacy.size}")
}
```

```text
Anulowanie: skok
Pozostało: 0
```

Odwróć kolejność elementów listy. Zmieni się powód w pierwszej linii, liczba anulowań pozostanie taka sama. Model używa zbioru imion. W rzeczywistym projekcie mapa wiąże UUID z uchwytem zadania, które trzeba jeszcze zatrzymać.

## 10. Budowanie, instalacja i próby

Otwórz folder z `settings.gradle.kts`. W IntelliJ IDEA wybierz Wrapper projektu i JDK 21 jako Gradle JVM. Przy pierwszym pobieraniu bibliotek potrzebujesz sieci.

Linux i macOS

```bash
./gradlew --version
./gradlew clean build
jar tf build/libs/SimpleWarpX-1.3.0-all.jar
```

Windows PowerShell

```powershell
.\gradlew.bat --version
.\gradlew.bat clean build
jar tf build/libs/SimpleWarpX-1.3.0-all.jar
```

Jeśli rozpakowanie odebrało skryptowi prawo wykonania, na Linuksie lub macOS użyj `chmod +x gradlew`. Po `BUILD SUCCESSFUL` sprawdź obecność `plugin.yml`, `config.yml`, `pl/nauka/simplewarpx/WarpInfoCommand.class` i `kotlin/Unit.class`. Na wyłączonym serwerze odłóż stary JAR poza `plugins/` i zainstaluj tylko nowe wydanie z końcówką `-all.jar`.

Po uruchomieniu sprawdź w `logs/latest.log` wersję 1.3.0 i wpis `SimpleWarpX gotowy`. Porównaj liczbę punktów z kopią. Zapisz wyniki w `TESTY.md` z archiwum.

### Próba A — stanowisko operatora

Na płaskim, bezpiecznym placu przygotuj punkt `rynek`. Jeżeli musisz go utworzyć, poczekaj na potwierdzenie zapisu. Dla rejestru z jednym punktem oczekujemy takich odpowiedzi.

```text
/swxinfo
[SimpleWarpX] Liczba warpów: 1. Użyj /swxinfo check [nazwa].
/swxinfo check
[SimpleWarpX] Podaj nazwę, np. /swxinfo check rynek.
/swxinfo check RYNEK
[SimpleWarpX] W rejestrze jest punkt rynek.
```

Sprawdź też `a.b`, niezajętą nazwę `port` i dodatkowe słowo po `rynek`. Zapisz, które odpowiedzi pochodzą z konfiguracji. W konsoli wykonaj `swxinfo check rynek` bez ukośnika. Pozycja żadnego gracza nie powinna się zmienić.

### Próba B — aktualność danych i dostęp

Wpisz `/swxinfo check ry` i naciśnij Tab. Utwórz nowy punkt `port` na bezpiecznej platformie, poczekaj na powodzenie zapisu i sprawdź podpowiedzi dla `po`. Usuń wyłącznie swój testowy punkt i po potwierdzeniu powtórz próbę. Nie restartuj serwera między tymi krokami.

Zwykły gracz domyślnie ma `simplewarpx.use`. Samo odebranie operatora nie wystarczy do próby odmowy. Jeżeli masz system uprawnień, ustaw na koncie testowym jawne zaprzeczenie tego uprawnienia, połącz się ponownie i sprawdź zarówno Tab, jak i ręcznie wpisaną pełną komendę. Przywróć ustawienia. Bez możliwości zmiany uprawnień zaznacz próbę jako pominiętą.

### Próba C — skok

Na czas doświadczenia ustaw osiem sekund oczekiwania. Po każdej zmianie ustawień użyj `/swx reload` jako operatorka i rozpocznij nowe odliczanie. Zacznij od obrotu głowy. Następnie wykonaj skok z ziemi na otwartym terenie przy `false` i powtórz przy `true`.

Uwaga na pułapkę w tym teście. Przy `false` zwykły wysoki skok też może przekroczyć granicę bloku. Zapisz powód anulowania. Żeby lepiej odróżnić oba mechanizmy, spróbuj również pod niskim sufitem, gdzie możesz rozpocząć skok bez zmiany indeksu bloku. Obserwuj wysokość stóp w F3. Jeśli nie możesz potwierdzić zdarzenia, ustaw punkt przerwania w `onJump` w sesji debugowania. Sprawdź również skok bez odliczania.

Przywróć własny czas i wybraną opcję. Uruchom serwer ponownie i sprawdź obie komendy. W razie wycofania aktualizacji zatrzymaj kopię testową i przywróć poprzedni JAR oraz konfigurację.

## 11. Jak rozpoznać miejsce błędu?

| Objaw | Pierwsza rzecz do sprawdzenia |
|---|---|
| Nie ma `SINGLE_SUCCESS` | Import `com.mojang.brigadier.Command` |
| `WarpListener` wymaga dodatkowego argumentu | Czy jednocześnie zmieniłaś konstruktor i `WarpListener(this, loaded)`? |
| Nie działa nawet `/swx` | W logu znajdź pierwszą przyczynę błędu włączania, sprawdź manifest i dane |
| Działa `/swx`, ale nie `/swxinfo` | Wersja JAR-a, rejestracja `COMMANDS`, uprawnienie, konflikt z inną komendą |
| Nazwa jest w podpowiedziach, ale cel jest niedostępny | Sprawdź świat, załadowanie chunku i wolne miejsce w celu |
| Po edycji YAML skok nadal działa po staremu | Wcięcie `cancel-on-jump`, plik na serwerze, przeładowanie i drugi warunek ruchu |

Przy wyjątku zachowaj pełny fragment od pierwszego błędu przez `Caused by` do wiersza z nazwą Twojej klasy. Zapisz też, czy problem wystąpił podczas startu, uzupełniania argumentu czy po naciśnięciu Enter.

## 12. Zadania do samodzielnego wykonania

### Zadanie 1. Czytanie drzewa

Dla `/swxinfo`, `/swxinfo check`, `/swxinfo check rynek` oraz `/swxinfo rynek` wskaż wykonywaną funkcję lub przyczynę braku wykonania.

### Zadanie 2. Kolejność przygotowania

Ułóż czynności w poprawnej kolejności. Utworzenie obiektu komendy, wczytanie konfiguracji, przekazanie drzewa rejestratorowi, utworzenie usługi, zapisanie obsługi zdarzenia `COMMANDS`. Co się zmieni, jeżeli usługa zgłosi błąd podczas wczytywania?

### Zadanie 3. Podpowiedź dla portu

Napisz zwykły program, który dla nazw `port`, `portal`, `lotnisko` i `portowy` wypisze alfabetycznie nazwy zaczynające się od `POR`. Potem usuń `portal` i ponów wyszukiwanie.

### Zadanie 4. Znajdź pomyłkę

Co jest niespójne w tym fragmencie? Popraw go i dodaj jedno sprawdzenie na serwerze.

```kotlin
Commands.argument("name", StringArgumentType.word())
    .executes { ctx ->
        val raw = StringArgumentType.getString(ctx, "warp")
        checkWarp(ctx.source.sender, raw)
    }
```

### Zadanie 5. Zdarzenia w odwrotnej kolejności

Zmień przykład ze zbiorem tak, aby najpierw wystąpił ruch, później skok i jeszcze jeden ruch. Ustal, ile razy zostanie wypisana informacja o anulowaniu. Wyjaśnij wynik.

### Zadanie 6. Uprawnienie do sprawdzania

Zaprojektuj dodatkowe uprawnienie `simplewarpx.check` tylko dla gałęzi `check`. Licznik ma zostać dostępny z samym `simplewarpx.use`. Pamiętaj o wskazówce w liczniku, żeby użytkownik bez dostępu nie otrzymywał zachęty do użycia niedostępnej funkcji.

### Zadanie 7. Decyzja o manifeście

Ktoś zmienił nazwę `plugin.yml` na `paper-plugin.yml` i zostawił `getCommand("simplewarpx")`. Wyjaśnij ryzyko, zaproponuj najmniejszą naprawę i wskaż sytuację, w której warto rozważyć bootstrapper.

### Zadanie 8. Mini-projekt — własny status

Dodaj `/swxinfo status`. Gracz ma zobaczyć, czy czeka na teleportację. Konsoli wyświetl dotychczasową odpowiedź `player-only`. Użyj `service.isWaiting`, dwóch nowych wpisów MiniMessage i istniejącego uprawnienia korzenia. Sprawdź stan przed odliczaniem, w jego trakcie i po `/swx cancel`. Nie uruchamiaj drugiego zadania.

## 13. Mini-test

1. Czym różnią się literał i argument?
2. Która metoda łączy dwa węzły?
3. Kiedy wykona się funkcja przypisana bezpośrednio do `check`?
4. Dlaczego podpowiedzi nie wystarczą do kontroli dostępu?
5. Kto otrzymuje wynik w naszej komendzie?
6. Co oznacza `Command.SINGLE_SUCCESS`?
7. Dlaczego `a.b` dociera do walidatora nazw?
8. Kiedy odczytujemy nazwy do podpowiedzi?
9. Czy `buildFuture()` samo przenosi odczyt na inny wątek?
10. Co dzieje się z odliczaniem po zmianie bloku przy `cancel-on-jump: false`?
11. Jakie zadanie ma `PluginLoader`?
12. Czy poprawna odpowiedź `found` gwarantuje bezpieczną teleportację?

## 14. Rozwiązania i odpowiedzi

### Zadanie 1

Pierwszy wpis wykonuje licznik, drugi wyświetla instrukcję, trzeci wywołuje `checkWarp`. W czwartym brakuje literału `check`. Korzeń nie ma bezpośredniego argumentu z nazwą.

### Zadanie 2

Konfiguracja → usługa → obiekt komendy → zapisanie obsługi `COMMANDS` → przekazanie drzewa podczas zdarzenia. W naszym kodzie wyjątek przy tworzeniu usługi prowadzi do wyłączenia pluginu i `return`. Rejestracja nie zostanie przygotowana.

### Zadanie 3

```kotlin-run
fun main() {
    val punkty = mutableListOf("port", "portal", "lotnisko", "portowy")
    fun pokaz() {
        println(punkty.filter { it.startsWith("POR", ignoreCase = true) }.sorted())
    }
    pokaz()
    punkty.remove("portal")
    pokaz()
}
```

```text
[port, portal, portowy]
[port, portowy]
```

Lokalna funkcja `pokaz` za każdym razem odczytuje aktualną zawartość tej samej listy.

### Zadanie 4

Zdefiniowano `name`, ale próbowano pobrać `warp`. Wewnątrz `executes` popraw odczyt.

```kotlin
val raw = StringArgumentType.getString(ctx, "name")
```

Dla istniejącego punktu sprawdź `/swxinfo check rynek`. Sam licznik nie wykonuje błędnej linii, więc jego udana próba nie wykryłaby tej pomyłki.

### Zadanie 5

```kotlin-run
fun main() {
    val oczekujacy = mutableSetOf("Ola")
    for (powod in listOf("ruch", "skok", "ruch")) {
        if (oczekujacy.remove("Ola")) println("Anulowanie: $powod")
    }
    println("Pozostało: ${oczekujacy.size}")
}
```

```text
Anulowanie: ruch
Pozostało: 0
```

Tylko pierwsze usunięcie zwraca prawdę.

### Zadanie 6

W istniejącej sekcji `permissions` dopisz obok pozostałych uprawnień poniższy wpis.

```yaml
  simplewarpx.check:
    description: Sprawdzanie nazw warpów
    default: op
```

W `WarpInfoCommand.build` umieść poniższe wywołanie bezpośrednio po `Commands.literal("check")`, przed `executes`.

```kotlin
.requires { it.sender.hasPermission("simplewarpx.check") }
```

W sekcji `messages-mm` dodaj `count-only: '<prefix><yellow>Liczba warpów: <count>.</yellow>'`. W obsłudze korzenia zastąp wywołanie `plugin.tell` poniższym fragmentem. Pozostaw końcowe `Command.SINGLE_SUCCESS`.

```kotlin
val sender = ctx.source.sender
val key = if (sender.hasPermission("simplewarpx.check")) "info" else "count-only"
plugin.tell(sender, key, mapOf("count" to count))
```

Zwykły gracz z samym `use` widzi liczbę. Osoba z oboma uprawnieniami może też wykonać `check`. Sprawdź ręcznie oba konta po ponownym połączeniu.

### Zadanie 7

Rejestracja klasycznej komendy opiera się na wpisie `commands` w `plugin.yml`. Przy braku deklaracji `getCommand` nie zapewni wymaganego obiektu, więc `checkNotNull` może przerwać włączenie. Przywróć dotychczasowy manifest. Bootstrapper rozważ wtedy, gdy polecenia muszą być dostępne już na wczesnym etapie ładowania funkcji paczek danych.

### Zadanie 8

W `WarpInfoCommand.kt` dodaj import `org.bukkit.entity.Player`. W funkcji `build` przed zwróceniem korzenia przygotuj dodatkowy literał.

```kotlin
val status = Commands.literal("status")
    .executes { ctx ->
        val sender = ctx.source.sender
        if (sender is Player) {
            val key = if (service.isWaiting(sender)) "pending" else "idle"
            plugin.tell(sender, key)
            Command.SINGLE_SUCCESS
        } else {
            plugin.tell(sender, "player-only")
            0
        }
    }
```

W łańcuchu korzenia, pomiędzy `.then(check)` i `.build()`, dopisz `.then(status)`. Obie gałęzie mają wspólne wymaganie `simplewarpx.use`. W sekcji `messages-mm` w zasobach i na serwerze dodaj dwa wpisy.

```yaml
  pending: '<prefix><yellow>Trwa odliczanie.</yellow>'
  idle: '<prefix><gray>Nie czekasz na teleportację.</gray>'
```

Zbuduj i zainstaluj zmieniony projekt. Na próbę ustaw dłuższe opóźnienie, np. 20 sekund. Najpierw oczekujesz `idle`, po udanym rozpoczęciu `/swx go rynek` zobaczysz `pending`, a po `/swx cancel` ponownie `idle`. W konsoli sprawdź `swxinfo status`. Po próbach przywróć opóźnienie. Archiwum zawiera wersję bazową do wykonania ćwiczeń.

### Klucz do mini-testu

1. Literał jest ustalonym słowem, argument przyjmuje wartość danego typu.
2. `then`.
3. Po zakończeniu polecenia na `/swxinfo check` bez argumentu.
4. Można samodzielnie wpisać całą komendę. Dostęp sprawdza `requires`.
5. Nadawca, czyli `ctx.source.sender`.
6. Stałą o wartości 1, używaną tutaj do oznaczenia sukcesu.
7. Typ `word()` dopuszcza kropkę, a reguły nazw warpów ją wykluczają.
8. W chwili przygotowywania propozycji w `suggests`.
9. Nie. Tutaj wynik jest przygotowywany od razu.
10. Zmiana bloku nadal przerywa odliczanie.
11. Przygotowuje środowisko ładowania, na przykład dodatkowe biblioteki.
12. Nie. Potwierdza wyłącznie obecność nazwy w rejestrze.

## 15. Podsumowanie

Teraz możesz odpowiedzieć na pytanie o rynek z konsoli. Wiesz, dlaczego lista podpowiedzi zmienia się po zapisie, czym różnią się dwa rodzaje zdarzeń i co chroni przed podwójnym anulowaniem.

W lekcji 28 zajmiemy się SQL. Zwróć uwagę, że obecne `service.names()` czyta z pamięci. Przy pracy z bazą trzeba będzie osobno zaplanować czas pobierania danych, aby podpowiadanie komend nie wstrzymywało gry.

## Dokumentacja

- [Paper — rejestracja komend](https://docs.papermc.io/paper/dev/command-api/basics/registration/)
- [Paper 1.21.11 — Commands](https://jd.papermc.io/paper/1.21.11/io/papermc/paper/command/brigadier/Commands.html)
- [Paper 1.21.11 — PlayerJumpEvent](https://jd.papermc.io/paper/1.21.11/com/destroystokyo/paper/event/player/PlayerJumpEvent.html)
- [Paper — manifest, bootstrapper, loader i zależności](https://docs.papermc.io/paper/dev/getting-started/paper-plugins/)
- [Paper — klasyczny plugin.yml](https://docs.papermc.io/paper/dev/plugin-yml/)
