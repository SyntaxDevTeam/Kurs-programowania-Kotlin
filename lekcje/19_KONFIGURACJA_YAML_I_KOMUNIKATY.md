# Poziom IV — Lekcja 3 (19) — Konfiguracja YAML i komunikaty

**Poziom:** IV — Praktyczne pluginy Spigot  
**Lekcja:** 3 z 8 w Poziomie IV (19 z 36 w całym kursie)  
**Temat:** `config.yml`, `saveDefaultConfig()`, `getConfig()`, odczyt ustawień, komunikaty, kolory i przeładowanie konfiguracji  
**Czas:** 90–120 minut (można podzielić na dwa spotkania)  
**Potrzebujesz:** projektu Powitanie z lekcji 18, IntelliJ IDEA, lokalnego serwera Spigot 1.21.11, JDK 21  
**Wymagana wiedza:** klasy i obiekty, funkcje, mapy, warunki, `null`, listenery, komendy i uprawnienia

---

## 1. Dlaczego konfiguracja jest potrzebna?

Do tej pory część ustawień i tekstów była zapisana bezpośrednio w kodzie pluginu. Jeśli właściciel serwera chciał zmienić kolor powitania, treść komunikatu albo wyłączyć ochronę bloków złota, musiał prosić programistę o zmianę kodu, ponowne zbudowanie JAR-a i podmianę pliku na serwerze.

To niewygodne. Właściciel serwera powinien móc zmienić takie rzeczy samodzielnie.

W tej lekcji przeniesiemy ustawienia i komunikaty do pliku `config.yml`. Dzięki temu osoba administrująca serwerem będzie mogła edytować je zwykłym edytorem tekstu, bez otwierania projektu w IntelliJ IDEA.

Rozbudujemy Powitanie o:
- osobny prefiks wiadomości;
- edytowalne teksty powitania, informacji o graczu i ochrony bloków;
- możliwość wyłączenia prywatnego powitania;
- możliwość wyłączenia ogłoszeń wejścia i wyjścia;
- możliwość wyłączenia ochrony bloków złota;
- komendę `/powitanie reload`, która wczyta zmiany bez restartowania serwera.

Nie tworzymy nowego pluginu. Kontynuujemy projekt z poprzedniej lekcji i zachowujemy wszystkie dotychczasowe funkcje.

## 2. Czym jest YAML?

YAML to tekstowy format zapisu danych konfiguracyjnych. Używa go wiele aplikacji i narzędzi, a w pluginach Bukkit/Spigot spotkasz go między innymi w `plugin.yml` i `config.yml`.

Przykład:

```yaml
nazwa: Powitanie
wersja: "1.3"
aktywne: true
```

Widzisz tu trzy wartości:
- `nazwa` jest tekstem;
- `wersja` jest tekstem;
- `aktywne` jest wartością logiczną: `true` albo `false`.

YAML pozwala również grupować dane:

```yaml
ustawienia:
  powitanie: true
  ogloszenia: false
```

Wcięcia są bardzo ważne. `powitanie` i `ogloszenia` należą do grupy `ustawienia`, ponieważ znajdują się niżej i są wcięte o dwa miejsca.

**Najważniejsze zasady na początek:**
1. Używaj spacji, nigdy tabulatorów.
2. Zachowuj równe wcięcia na tym samym poziomie.
3. Wartości tekstowe zapisuj w cudzysłowie, szczególnie gdy zawierają znaki takie jak `&`, `:`, `{` lub `}`.
4. `true` i `false` zapisuj bez cudzysłowów — wtedy są wartościami logicznymi, a nie tekstem.
5. Znak `#` rozpoczyna komentarz. Komentarz nie jest odczytywany jako ustawienie.

Błąd w YAML może sprawić, że konfiguracja nie zostanie poprawnie wczytana. Dlatego nie zmieniaj przypadkowo wcięć.

## 3. Tworzymy config.yml

W IntelliJ otwórz:

```text
src
└── main
    └── resources
        ├── plugin.yml
        └── config.yml
```

Kliknij prawym przyciskiem myszy katalog `resources`, wybierz New → File i wpisz `config.yml`.

Wklej poniższą zawartość:

```yaml
# Ustawienia pluginu Powitanie.
# Zmiany w tym pliku zastosujesz komenda /powitanie reload.

prefix: "&8[&aPowitanie&8]&r "

settings:
  # Czy gracz ma otrzymywac prywatna wiadomosc po dolaczeniu?
  send-private-welcome: true

  # Czy wejscia i wyjscia maja byc oglaszane na czacie?
  broadcast-join-quit: true

  # Czy plugin ma blokowac niszczenie blokow zlota?
  protect-gold-blocks: true

messages:
  first-join: "{prefix}&aWitaj, {player}! To Twoja pierwsza wizyta w tej sesji serwera."
  join-again: "{prefix}&aWitaj ponownie, {player}!"

  join-broadcast: "&8[&a+&8] &f{player} dolaczyl do gry."
  quit-broadcast: "&8[&c-&8] &f{player} opuscil gre."

  no-permission: "{prefix}&cNie masz uprawnienia do tej komendy."
  reload-no-permission: "{prefix}&cNie masz uprawnienia do przeladowania konfiguracji."
  player-only: "{prefix}&cTa opcja jest dostepna tylko w grze."
  player-not-found: "{prefix}&cNie znaleziono gracza online."

  info-name: "{prefix}&7Nick: &f{player}"
  info-uuid: "{prefix}&7UUID: &f{uuid}"
  info-world: "{prefix}&7Swiat: &f{world}"

  welcome-received: "{prefix}&aWitaj, {player}! Pozdrowienia od {sender}."
  welcome-sent: "{prefix}&aWyslano powitanie do {player}."

  gold-block-protected: "{prefix}&cTego bloku zlota nie mozesz zniszczyc."
  reload-success: "{prefix}&aKonfiguracja zostala przeladowana."

  help-header: "{prefix}&eDostepne komendy:"
  help-base: "&7/{label} pomoc &8- &fwyswietla pomoc"
  help-info: "&7/{label} info &8- &finformacje o graczu"
  help-welcome: "&7/{label} witaj <nick> &8- &fpowitanie gracza"
  help-reload: "&7/{label} reload &8- &fprzeladowanie konfiguracji"
```

Zwróć uwagę na trzy grupy danych.

**prefix** to wspólny początek wiadomości. Właściciel serwera może zmienić go na własny.

**settings** zawiera przełączniki. Wartość `true` oznacza włączenie funkcji, a `false` jej wyłączenie.

**messages** przechowuje teksty. Dzięki temu komunikaty nie są już na stałe wpisane w klasy Kotlin.

Wiadomości mogą zawierać znaczniki, na przykład `{player}` albo `{world}`. To miejsca, w których plugin później wstawi rzeczywiste wartości.

`{prefix}` działa podobnie, ale pobiera wartość z głównego ustawienia `prefix`. Nie jest to specjalna funkcja YAML. To umowa, którą sami zrealizujemy w Kotlinie.

## 4. Jak plugin otrzymuje plik konfiguracyjny?

Plik w `src/main/resources` trafia do wnętrza JAR-a podczas budowania projektu. Samo umieszczenie go w katalogu nie oznacza jeszcze, że właściciel serwera ma go w folderze pluginu.

Chcemy, aby przy pierwszym uruchomieniu plugin sam utworzył kopię pliku konfiguracyjnego w swoim katalogu.

W klasie `Powitanie`, na początku metody `onEnable()`, dodaj:

```kotlin
saveDefaultConfig()
```

Ta metoda zapisuje domyślny `config.yml` z JAR-a do katalogu danych pluginu, jeśli plik jeszcze nie istnieje.

Po pierwszym uruchomieniu serwera powinien pojawić się plik:

```text
plugins/
└── Powitanie/
    └── config.yml
```

To właśnie ten plik będzie edytował właściciel serwera.

**Ważne:** `saveDefaultConfig()` nie nadpisuje istniejącego pliku. Jeśli administrator zmienił już ustawienia, aktualizacja JAR-a nie powinna bez pytania kasować jego pracy.

Jeżeli dodasz nowy klucz w kolejnej wersji pluginu, nie zakładaj, że pojawi się automatycznie w istniejącym pliku. Brakujące wartości można odczytywać z domyślnej konfiguracji dołączonej do JAR-a, ale nie oznacza to automatycznego dopisania ich do pliku na dysku.

## 5. Odczytujemy ustawienia

Głównym sposobem dostępu do konfiguracji jest `getConfig()`. Zwraca obiekt `FileConfiguration`, który pozwala pobierać wartości według ich ścieżek.

Przykład:

```kotlin
val prefix = config.getString("prefix")
val ogloszenia = config.getBoolean("settings.broadcast-join-quit")
val ochrona = config.getBoolean("settings.protect-gold-blocks")
```

Ścieżka używa kropek do przechodzenia przez kolejne poziomy YAML.

Dla takiego fragmentu:

```yaml
settings:
  protect-gold-blocks: true
```

odczytujemy wartość przez:

```kotlin
config.getBoolean("settings.protect-gold-blocks")
```

Nie piszemy `config.getBoolean("settings").getBoolean(...)`. Cała ścieżka jest jednym tekstem.

Najczęściej używane metody:

| Metoda | Co odczytuje? |
|---|---|
| `getString(path)` | Tekst |
| `getInt(path)` | Liczbę całkowitą |
| `getDouble(path)` | Liczbę z częścią dziesiętną |
| `getBoolean(path)` | `true` albo `false` |
| `getStringList(path)` | Listę tekstów |
| `contains(path)` | Czy ścieżka istnieje? |

Możesz również podać wartość zastępczą. Na przykład:

```kotlin
val aktywna = config.getBoolean("settings.protect-gold-blocks", true)
```

Jeżeli ustawienie nie istnieje albo nie jest wartością logiczną, otrzymasz `true`.

Dla tekstu możesz użyć bezpiecznego odczytu z operatorem Elvis:

```kotlin
val prefix = config.getString("prefix") ?: ""
```

Jeżeli `getString` nie znajdzie tekstu, zamiast `null` otrzymasz pusty napis.

### Samodzielny przykład Kotlin

Przypomnij sobie operator Elvis z wcześniejszych lekcji:

```kotlin-run
fun main() {
    val ustawienie: String? = null
    val prefix = ustawienie ?: "[Serwer]"

    println(prefix)
}
```

Wynik:

```text
[Serwer]
```

W prawdziwym pluginie wartość będzie pochodziła z `config.yml`, a nie ze zmiennej wpisanej ręcznie.

## 6. Jedno miejsce do przygotowywania komunikatów

Nie chcemy powtarzać w każdej klasie kodu odpowiedzialnego za pobranie tekstu, podstawienie nicku i zamianę kolorów.

Dodamy do klasy `Powitanie` jedną metodę, która przygotuje komunikat na podstawie klucza i opcjonalnych danych.

Na początku pliku dodaj import:

```kotlin
import org.bukkit.ChatColor
```

Wewnątrz klasy `Powitanie`, ale poza metodami `onEnable()` i `onDisable()`, dodaj:

```kotlin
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
```

Prześledźmy tę metodę.

**Pierwszy parametr — key.** To nazwa komunikatu, np. `first-join`. Metoda odczyta wartość ze ścieżki `messages.first-join`.

**Drugi parametr — placeholders.** To mapa par: nazwa znacznika i wartość, którą chcemy wstawić. Domyślnie jest pusta, więc nie musimy jej przekazywać, jeśli komunikat nie wymaga dodatkowych danych.

**Operator Elvis.** Jeśli komunikatu nie ma, zwracamy czytelny tekst zastępczy. Dzięki temu nie próbujemy wysłać wartości `null`.

**replace.** Najpierw podmieniamy `{prefix}`, a następnie znaczniki przekazane w mapie.

**translateAlternateColorCodes.** Zamienia znaki kolorów zapisane w konfiguracji jako `&a`, `&c` lub `&l` na format rozumiany przez Minecraft.

Przykład użycia:

```kotlin
player.sendMessage(
    message(
        "first-join",
        mapOf("player" to player.name)
    )
)
```

Jeżeli w konfiguracji znajduje się tekst:

```yaml
first-join: "{prefix}&aWitaj, {player}!"
```

a gracz nazywa się Alex, metoda przygotuje wiadomość z prefiksem, zielonym kolorem i jego nickiem.

Nie jest to jeszcze MiniMessage. Używamy starszego systemu kodów kolorów Bukkit. Do nowoczesnych komponentów Adventure i MiniMessage przejdziemy na Poziomie V, gdy zaczniemy pracować z Paper.

Nie przepuszczaj przez translator kolorów dowolnego tekstu wpisanego przez użytkownika. W tej lekcji podstawiamy kontrolowane wartości, takie jak nick i UUID. Przy bardziej rozbudowanych komunikatach trzeba oddzielić zaufany format od danych użytkownika.

## 7. Aktualizujemy listener graczy

Otwórz `GraczListener.kt`. Od teraz listener potrzebuje dostępu do konfiguracji i metody `message`, dlatego przekażemy mu obiekt głównego pluginu przez konstruktor.

Zastąp całą klasę następującą wersją:

```kotlin
package pl.nauka.powitanie

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import java.util.UUID

class GraczListener(
    private val plugin: Powitanie
) : Listener {

    private val odwiedzajacy = mutableSetOf<UUID>()

    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        val gracz = event.player
        val pierwszaWizyta = odwiedzajacy.add(gracz.uniqueId)

        if (plugin.config.getBoolean("settings.send-private-welcome", true)) {
            val key = if (pierwszaWizyta) "first-join" else "join-again"
            gracz.sendMessage(plugin.message(key, mapOf("player" to gracz.name)))
        }

        event.joinMessage = if (
            plugin.config.getBoolean("settings.broadcast-join-quit", true)
        ) {
            plugin.message("join-broadcast", mapOf("player" to gracz.name))
        } else {
            null
        }
    }

    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        event.quitMessage = if (
            plugin.config.getBoolean("settings.broadcast-join-quit", true)
        ) {
            plugin.message("quit-broadcast", mapOf("player" to event.player.name))
        } else {
            null
        }
    }
}
```

Co się zmieniło?
- Listener otrzymuje `Powitanie` w konstruktorze.
- Ustawienie `settings.send-private-welcome` decyduje, czy wysyłamy prywatne powitanie.
- Treść powitania pobieramy z `config.yml`.
- Wartość `{player}` zostaje zastąpiona nickiem.
- Ustawienie `settings.broadcast-join-quit` steruje ogłoszeniami wejścia i wyjścia.

Zwróć uwagę na `event.joinMessage = null` oraz `event.quitMessage = null`. Jeżeli administrator wyłączy ogłoszenia, serwer nie powinien wysyłać pustej wiadomości. Wartość `null` oznacza tutaj brak komunikatu.

Zbiór `odwiedzajacy` nadal przechowuje UUID graczy w pamięci. Zmiana konfiguracji nie zmienia tego mechanizmu.

## 8. Aktualizujemy ochronę bloków

Otwórz `OchronaListener.kt`. Chcemy, aby administrator mógł wyłączyć ochronę bez usuwania listenera ani przebudowywania pluginu.

Zastąp całą klasę:

```kotlin
package pl.nauka.powitanie

import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent

class OchronaListener(
    private val plugin: Powitanie
) : Listener {

    @EventHandler(ignoreCancelled = true)
    fun onBreak(event: BlockBreakEvent) {
        if (!plugin.config.getBoolean("settings.protect-gold-blocks", true)) {
            return
        }

        if (event.block.type == Material.GOLD_BLOCK) {
            event.isCancelled = true
            event.player.sendMessage(plugin.message("gold-block-protected"))
        }
    }
}
```

Na początku metody sprawdzamy ustawienie. Jeśli jest wyłączone, kończymy obsługę przez `return`. Nie anulujemy wtedy niszczenia bloku.

Jeśli ochrona jest włączona, dotychczasowe działanie pozostaje bez zmian. Wiadomość pobieramy z konfiguracji.

To dobry przykład oddzielenia **mechanizmu** od **ustawień**. Kod nadal odpowiada za ochronę bloku, ale administrator sam decyduje, czy ta funkcja ma być aktywna.

## 9. Aktualizujemy komendy i dodajemy reload

Otwórz `PowitanieCommand.kt`. Dotychczasowa klasa nie miała dostępu do głównego obiektu pluginu. Teraz potrzebujemy go, aby odczytywać komunikaty i przeładowywać konfigurację.

Zmień konstruktor:

```kotlin
class PowitanieCommand(
    private val plugin: Powitanie
) : CommandExecutor, TabCompleter
```

Wszystkie komunikaty, które wcześniej były wpisane bezpośrednio w `sendMessage`, zamieniamy na wywołania `plugin.message(...)`.

Przykładowo zamiast:

```kotlin
sender.sendMessage("Nie znaleziono gracza online.")
```

użyjemy:

```kotlin
sender.sendMessage(plugin.message("player-not-found"))
```

W przypadku wiadomości zawierającej nick:

```kotlin
sender.sendMessage(
    plugin.message(
        "welcome-sent",
        mapOf("player" to cel.name)
    )
)
```

### Nowa podkomenda /powitanie reload

Dodajemy możliwość ponownego odczytania pliku bez restartowania serwera.

W metodzie `onCommand`, do istniejącego `when`, dodaj gałąź:

```kotlin
"reload" -> {
    if (!sender.hasPermission("powitanie.reload")) {
        sender.sendMessage(plugin.message("reload-no-permission"))
        return true
    }
    if (args.size != 1) return false

    plugin.reloadConfig()
    sender.sendMessage(plugin.message("reload-success"))
    true
}
```

`reloadConfig()` ponownie wczytuje konfigurację z pliku na dysku. W tym przypadku po zmianie ustawień nie musimy restartować serwera.

Dodaj także `reload` do metody `pokazPomoc`, ale wyłącznie wtedy, gdy nadawca ma uprawnienie `powitanie.reload`.

W `onTabComplete` dodaj tę samą opcję do listy podpowiedzi tylko dla osób uprawnionych. Pamiętaj, że podpowiedź nie jest zabezpieczeniem — sprawdzenie uprawnienia w `onCommand` nadal jest konieczne.

### Deklarujemy uprawnienie

W `plugin.yml`, w sekcji `permissions`, dopisz:

```yaml
  powitanie.reload:
    description: Przeladowanie konfiguracji pluginu
    default: op
```

Zwykły gracz nie powinien móc przeładowywać ustawień. Operator otrzymuje to uprawnienie domyślnie.

## 10. Rejestrujemy nową wersję listenerów i komendy

Ponieważ klasy otrzymują teraz obiekt `Powitanie` przez konstruktor, musimy przekazać go przy tworzeniu instancji.

W metodzie `onEnable()` klasy `Powitanie` zachowaj rejestrację komendy, ale zmień tworzenie obiektów na:

```kotlin
val obsluga = PowitanieCommand(this)
komenda.setExecutor(obsluga)
komenda.tabCompleter = obsluga

server.pluginManager.registerEvents(GraczListener(this), this)
server.pluginManager.registerEvents(OchronaListener(this), this)
```

Ważne: nie twórz drugiego obiektu pluginu przez `Powitanie()`. Serwer sam tworzy i zarządza instancją głównej klasy. Słowo `this` przekazuje aktualny obiekt do pozostałych klas.

Na samym początku `onEnable()` dodaj `saveDefaultConfig()`. Dzięki temu plik zostanie utworzony, zanim listener lub komenda spróbują odczytać ustawienia.

## 11. saveDefaultConfig, saveConfig i reloadConfig — czym się różnią?

To trzy metody o różnych zadaniach.

| Metoda | Działanie |
|---|---|
| `saveDefaultConfig()` | Kopiuje domyślny config z JAR-a, jeśli plik jeszcze nie istnieje. |
| `getConfig()` | Udostępnia aktualny obiekt konfiguracji do odczytu i modyfikacji. |
| `reloadConfig()` | Odrzuca bieżący stan w pamięci i ponownie odczytuje plik z dysku. |
| `saveConfig()` | Zapisuje aktualny obiekt konfiguracji do pliku. |

W naszej lekcji używamy `saveDefaultConfig()` podczas uruchamiania i `reloadConfig()` po komendzie administratora.

Nie wywołujemy `saveConfig()` po każdym starcie. Nie ma takiej potrzeby, ponieważ nie zmieniamy ustawień programowo. Co więcej, zapis może nadpisać plik administratora wartościami znajdującymi się aktualnie w pamięci.

Wyobraź sobie następującą sytuację:
1. Administrator zmienia `protect-gold-blocks` na `false` w pliku.
2. Wpisuje `/powitanie reload`.
3. Plugin odczytuje nową wartość.
4. Listener od razu korzysta z nowego ustawienia przy kolejnym zdarzeniu.

To właśnie chcemy osiągnąć.

## 12. Kompletna wersja plików

Aby uniknąć pomyłek przy łączeniu fragmentów, w katalogu projektu znajdziesz pełne wersje wszystkich klas:
- `Powitanie.kt` — główna klasa, ładowanie konfiguracji i metoda `message`.
- `PowitanieCommand.kt` — komendy, uprawnienia i reload.
- `GraczListener.kt` — komunikaty wejścia i wyjścia.
- `OchronaListener.kt` — konfigurowalna ochrona bloków.
- `plugin.yml` — metadane, komenda i uprawnienia.
- `config.yml` — domyślne ustawienia oraz komunikaty.

Pełne źródła referencyjne znajdują się w [projekt ZIP (19_powitanie.zip)](../projekty/19_powitanie.zip). Nie kopiuj plików do innego pakietu — nazwy pakietów muszą być zgodne z deklaracją w klasie głównej.

Wersję pluginu zmień na `1.3.0` w `plugin.yml` oraz w ustawieniu `version` w `build.gradle.kts`. Nie zmieniaj `api-version` ani wersji zależności Spigot API.

### Powitanie.kt — kompletna klasa

```kotlin
package pl.nauka.powitanie

import org.bukkit.ChatColor
import org.bukkit.plugin.java.JavaPlugin

class Powitanie : JavaPlugin() {

    override fun onEnable() {
        saveDefaultConfig()

        val komenda = checkNotNull(getCommand("powitanie")) {
            "Brak komendy powitanie w plugin.yml"
        }
        val obsluga = PowitanieCommand(this)
        komenda.setExecutor(obsluga)
        komenda.tabCompleter = obsluga

        server.pluginManager.registerEvents(GraczListener(this), this)
        server.pluginManager.registerEvents(OchronaListener(this), this)

        logger.info("Konfiguracja, listenery i komenda zostaly zaladowane.")
    }

    override fun onDisable() {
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

### PowitanieCommand.kt — kompletna klasa

```kotlin
package pl.nauka.powitanie

import org.bukkit.Bukkit
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.command.TabCompleter
import org.bukkit.entity.Player

class PowitanieCommand(
    private val plugin: Powitanie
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
            "reload" -> {
                if (!sender.hasPermission("powitanie.reload")) {
                    sender.sendMessage(plugin.message("reload-no-permission"))
                    return true
                }
                if (args.size != 1) return false

                plugin.reloadConfig()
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
        }
        if (sender.hasPermission("powitanie.witaj")) {
            sender.sendMessage(plugin.message("help-welcome", mapOf("label" to label)))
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
            plugin.message(
                "welcome-received",
                mapOf("player" to cel.name, "sender" to sender.name)
            )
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
            if (sender is Player) opcje.add("info")
            if (sender.hasPermission("powitanie.witaj")) opcje.add("witaj")
            if (sender.hasPermission("powitanie.reload")) opcje.add("reload")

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

        return emptyList()
    }
}
```

### plugin.yml — kompletna zawartość

```yaml
name: Powitanie
version: '1.3.0'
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
```

## 13. Budujemy i testujemy na serwerze

Zbuduj projekt:

```bash
./gradlew clean build
```

Na Windows:

```powershell
.\gradlew.bat clean build
```

Zatrzymaj serwer poleceniem `stop`. Usuń starą wersję JAR-a z katalogu `plugins`, skopiuj nowy plik `Powitanie-1.3.0-all.jar` i uruchom serwer ponownie.

Po pierwszym uruchomieniu sprawdź, czy istnieje:

```text
plugins/Powitanie/config.yml
```

Otwórz go w edytorze tekstu.

### Test A — zmiana komunikatów

1. Zmień `prefix` na `&8[&bMojSerwer&8]&r `.
2. Zmień `first-join`, aby wyświetlał własny tekst.
3. Zapisz plik.
4. W grze lub konsoli wpisz `/powitanie reload`.
5. Wejdź ponownie na serwer albo wywołaj inną funkcję wysyłającą wiadomość.

Oczekujemy nowego prefiksu i tekstu. Nie restartowaliśmy serwera.

### Test B — wyłączenie ogłoszeń

Zmień:

```yaml
broadcast-join-quit: false
```

Przeładuj konfigurację. Wejdź i wyjdź z serwera. Ogłoszenia publiczne powinny zniknąć, ale prywatne powitanie nadal działać.

### Test C — wyłączenie prywatnego powitania

Zmień:

```yaml
send-private-welcome: false
```

Przeładuj konfigurację i wejdź ponownie. Nie powinieneś otrzymać prywatnej wiadomości. Ogłoszenie publiczne nadal może być widoczne.

### Test D — wyłączenie ochrony złota

Zmień:

```yaml
protect-gold-blocks: false
```

Po przeładowaniu spróbuj zniszczyć blok złota. Powinno to być możliwe. Zmień wartość ponownie na `true`, przeładuj i sprawdź, czy ochrona wróciła.

### Test E — uprawnienia

Zwykły gracz bez OP powinien móc korzystać z podstawowych komend, ale nie powinien móc wykonać `/powitanie reload`.

Operator powinien móc przeładować konfigurację. Sprawdź również, czy podpowiedź `reload` pojawia się tylko dla uprawnionych.

### Test F — trwałość

Zmień ustawienie, przeładuj konfigurację, a następnie zrestartuj serwer. Ustawienie powinno pozostać takie samo, ponieważ zapisaliśmy je w pliku na dysku, a nie tylko w pamięci procesu.

## 14. Typowe błędy

| Problem | Możliwa przyczyna |
|---|---|
| `config.yml` nie powstał | Pliku nie ma w `src/main/resources` albo nie trafił do JAR-a. |
| Plugin nie uruchamia się po dodaniu konfiguracji | Błąd składni YAML, np. nieprawidłowe wcięcia. |
| Wiadomość wyświetla `{player}` | Brak znacznika w mapie przekazanej do `message()`. |
| Wiadomość pokazuje `&a` zamiast koloru | Nie zastosowano `translateAlternateColorCodes`. |
| `/powitanie reload` nie działa | Sprawdź uprawnienie `powitanie.reload` i rejestrację komendy. |
| Zmiany nie pojawiają się w grze | Nie wykonano reload albo edytowano inny plik. |
| Po aktualizacji brakuje nowych ustawień w pliku | `saveDefaultConfig()` nie nadpisuje istniejącego pliku. |
| Ochrona nie działa | Sprawdź `settings.protect-gold-blocks` i wynik przeładowania. |
| Pojawia się tekst zastępczy | Brak klucza `messages.<nazwa>` albo błędna ścieżka. |

Jeżeli konfiguracja nie daje się wczytać, sprawdź `logs/latest.log`. Nie próbuj naprawiać błędnego YAML przez losowe zmienianie wcięć. Przywróć poprawny fragment i uruchom ponownie przeładowanie.

## 15. Zadania do samodzielnego wykonania

Pracuj na lokalnym serwerze. Każde zadanie sprawdź po użyciu `/powitanie reload`.

### Zadanie 1 — własny prefiks (łatwe)

Zmień prefiks na nazwę swojego serwera. Użyj co najmniej dwóch kolorów.

### Zadanie 2 — własne powitanie (łatwe)

Zmień treść `first-join`, zachowując znacznik `{player}`. Sprawdź, czy nick nadal jest prawidłowo podstawiany.

### Zadanie 3 — wyłączenie ogłoszeń (łatwe)

Wyłącz `broadcast-join-quit`, pozostawiając prywatne powitanie włączone. Sprawdź oba zachowania.

### Zadanie 4 — wyłączenie prywatnych wiadomości (łatwe)

Wyłącz `send-private-welcome`, ale pozostaw publiczne ogłoszenia aktywne.

### Zadanie 5 — konfiguracja ochrony (łatwe)

Wyłącz ochronę bloków złota, przetestuj niszczenie, a następnie ponownie ją włącz.

### Zadanie 6 — opcjonalny UUID (średnie)

Dodaj ustawienie `settings.show-uuid: true`. Jeżeli jest włączone, `pokazInfo` ma wysyłać UUID. Jeżeli jest wyłączone, pomija tę wiadomość. Wartość ma być odczytywana z konfiguracji przy każdym wywołaniu komendy.

### Zadanie 7 — własny komunikat (średnie)

Dodaj do sekcji `messages` w `config.yml` klucz `server-status`. Następnie przygotuj w kodzie krótką metodę, która wyświetli ten komunikat graczowi lub konsoli. Nie wpisuj treści komunikatu bezpośrednio do Kotlin.

### Zadanie 8 — test administratora (zaliczeniowe)

Przygotuj własny zestaw ustawień, który:
- wyłącza publiczne ogłoszenia;
- pozostawia prywatne powitanie;
- wyłącza ochronę złota;
- zmienia prefiks;
- zmienia treść powitania.

Przeładuj konfigurację bez restartu, sprawdź wszystkie funkcje, a następnie zrestartuj serwer i potwierdź, że ustawienia pozostały zapisane.

## 16. Mini-test

1. Do czego służy plik `config.yml`?
2. Gdzie umieszczamy domyślny `config.yml` w projekcie?
3. Co robi `saveDefaultConfig()`?
4. Czy `saveDefaultConfig()` nadpisuje istniejący plik administratora?
5. Czym różnią się `reloadConfig()` i `saveConfig()`?
6. Co oznacza ścieżka `settings.protect-gold-blocks`?
7. Jak bezpiecznie odczytać tekst, który może nie istnieć?
8. Do czego służy `ChatColor.translateAlternateColorCodes()`?
9. Dlaczego nie należy przepuszczać dowolnego tekstu użytkownika przez translator kolorów?
10. Jakie uprawnienie kontroluje `/powitanie reload`?

---

## 17. Odpowiedzi i przykładowe rozwiązania

### Zadanie 1 — własny prefiks

Przykład:

```yaml
prefix: "&8[&bMoonVale&8]&r "
```

### Zadanie 2 — własne powitanie

Przykład:

```yaml
first-join: "{prefix}&dWitaj na serwerze, {player}! Milej gry!"
```

Nie usuwaj `{player}`, jeśli nick ma być automatycznie podstawiany.

### Zadanie 3 — wyłączenie ogłoszeń

```yaml
broadcast-join-quit: false
```

### Zadanie 4 — wyłączenie prywatnych wiadomości

```yaml
send-private-welcome: false
```

### Zadanie 5 — konfiguracja ochrony

```yaml
protect-gold-blocks: false
```

Po teście przywróć `true`.

### Zadanie 6 — opcjonalny UUID

W `config.yml`, w sekcji settings:

```yaml
show-uuid: true
```

W `pokazInfo`, po wysłaniu nicku:

```kotlin
if (plugin.config.getBoolean("settings.show-uuid", true)) {
    sender.sendMessage(
        plugin.message("info-uuid", mapOf("uuid" to sender.uniqueId.toString()))
    )
}
```

W ten sposób odczytujemy ustawienie przy każdym wywołaniu komendy. Nie zapisujemy go raz na starcie do osobnej zmiennej.

### Zadanie 7 — własny komunikat

W `config.yml`, wewnątrz sekcji `messages`:

```yaml
messages:
  server-status: "{prefix}&aSerwer dziala poprawnie."
```

Przykładowa metoda w klasie PowitanieCommand:

```kotlin
private fun pokazStatus(sender: CommandSender) {
    sender.sendMessage(plugin.message("server-status"))
}
```

Wywołaj ją w nowej gałęzi `when`, dodając również wpis w pomocy i podpowiedziach, jeżeli zadanie ma być dostępne jako komenda.

### Zadanie 8 — zaliczenie

Nie wymaga dodatkowej klasy ani nowej biblioteki. Przygotuj konfigurację, przeładuj ją i wykonaj wszystkie próby. Najważniejsze jest potwierdzenie, że zmiany działają bez restartowania serwera i są zachowane po ponownym uruchomieniu.

### Mini-test — odpowiedzi

1. Przechowuje ustawienia i komunikaty, które administrator może zmieniać bez przebudowy pluginu.
2. W `src/main/resources/config.yml`.
3. Kopiuje domyślny plik z JAR-a do katalogu pluginu, jeśli go tam jeszcze nie ma.
4. Nie.
5. `reloadConfig()` odczytuje plik z dysku; `saveConfig()` zapisuje aktualną konfigurację z pamięci.
6. To ścieżka do ustawienia zagnieżdżonego w grupie `settings`.
7. `getString("ścieżka") ?: "wartość domyślna"`.
8. Zamienia alternatywne kody kolorów, np. `&a`, na format rozumiany przez Bukkit.
9. Ponieważ użytkownik mógłby wstawić własne kody formatowania i zmienić wygląd wiadomości.
10. `powitanie.reload`.

---

## 18. Podsumowanie

Twój plugin nie przechowuje już wszystkich tekstów i ustawień bezpośrednio w kodzie. Potrafisz utworzyć domyślną konfigurację, odczytywać jej wartości, przygotowywać wiadomości z placeholderami i przeładowywać ustawienia bez restartowania serwera.

Zapisz działającą wersję w Git:

```bash
git status
git add src
git commit -m "Dodaj konfiguracje YAML i komunikaty Powitanie"
```

Nie dodawaj plików serwera ani wygenerowanych JAR-ów. Kod referencyjny wersji `1.3.0` znajduje się w [projekt ZIP (19_powitanie.zip)](../projekty/19_powitanie.zip). To źródła do istniejącego projektu Gradle, a nie osobny kompletny projekt z wrapperem i serwerem.

## Dokumentacja

- [Spigot API — JavaPlugin](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/plugin/java/JavaPlugin.html) — `saveDefaultConfig()`, `getConfig()`, `reloadConfig()` i `saveConfig()`.
- [Spigot API — ConfigurationSection](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/configuration/ConfigurationSection.html) — odczyt tekstów, liczb i wartości logicznych.
- [Spigot API — FileConfiguration](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/configuration/file/FileConfiguration.html) — wczytywanie i zapisywanie konfiguracji.
- [Spigot API — ChatColor](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/ChatColor.html) — kody kolorów i `translateAlternateColorCodes()`.

Dokumentacja API została sprawdzona 15 grudnia 2026. Wersja Javadocs może przedstawiać nowsze wydanie Spigot niż wersja używana w ćwiczeniu. Nie przeprowadzono kompilacji całego projektu przeciw artefaktowi Spigot ani rzeczywistego testu na serwerze w środowisku autora. Scenariusze testowe i oczekiwane wyniki należy potwierdzić na lokalnym serwerze uczennicy.

**Następna: Poziom IV — Lekcja 4 (20) — Przedmioty i ekwipunki.**

Poznamy `ItemStack`, `ItemMeta`, tworzenie własnych przedmiotów, `Inventory`, obsługę kliknięć w GUI oraz `PersistentDataContainer`, który pozwoli odróżniać przedmioty stworzone przez nasz plugin od zwykłych przedmiotów Minecraft.
