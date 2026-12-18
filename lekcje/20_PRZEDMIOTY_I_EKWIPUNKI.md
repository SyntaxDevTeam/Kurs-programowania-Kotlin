# Poziom IV — Lekcja 4 (20) — Przedmioty i ekwipunki

**Poziom:** IV — Praktyczne pluginy Spigot  
**Lekcja:** 4 z 8 w Poziomie IV (20 z 36 w całym kursie)  
**Temat:** `ItemStack`, `Material`, `ItemMeta`, `PersistentDataContainer`, `NamespacedKey`, `Inventory`, `InventoryHolder`, `InventoryClickEvent` i `InventoryDragEvent`  
**Czas:** 90–120 minut (można podzielić na dwa spotkania)  
**Potrzebujesz:** projektu Powitanie z lekcji 19, IntelliJ IDEA, lokalnego serwera Spigot 1.21.11, JDK 21  
**Wymagana wiedza:** klasy i obiekty, funkcje, mapy, warunki, null, listenery, komendy, uprawnienia i konfiguracja YAML

---

## 1. Co zbudujemy?

Do tej pory komunikacja z pluginem odbywała się głównie przez czat i komendy. W tej lekcji dodamy interfejs, z którego gracz będzie mógł korzystać bez wpisywania kolejnych poleceń.

Zbudujemy menu otwierane komendą:

```text
/powitanie menu
```

W menu znajdą się dwa przyciski:
- **Informacje o graczu** — wyświetli nick, UUID i nazwę świata.
- **Przywitaj mnie** — wyśle graczowi skonfigurowaną wiadomość powitalną.

Przyciski będą prawdziwymi przedmiotami Minecraft. Nie wystarczy jednak nadać im odpowiedniej nazwy. Plugin musi wiedzieć, który przedmiot oznacza konkretną akcję. Do tego użyjemy `PersistentDataContainer`.

Dodatkowo zabezpieczymy menu przed wyjmowaniem i przenoszeniem przedmiotów. Poznamy więc nie tylko tworzenie GUI, ale również podstawy poprawnej obsługi zdarzeń ekwipunku.

Po zakończeniu lekcji Powitanie będzie miało wersję **1.4.0**.

## 2. ItemStack — przedmiot w kodzie

W Bukkit/Spigot przedmiot reprezentuje klasa `ItemStack`. Możesz myśleć o niej jako o stosie przedmiotów danego rodzaju.

```kotlin
val diamenty = ItemStack(Material.DIAMOND, 3)
```

Utworzyliśmy stos trzech diamentów. Pierwszy argument to materiał, a drugi określa liczbę sztuk.

Najczęściej używane materiały:
- `Material.DIAMOND` — diament;
- `Material.BOOK` — książka;
- `Material.EMERALD` — szmaragd;
- `Material.COMPASS` — kompas;
- `Material.PAPER` — papier;
- `Material.BARRIER` — bariera.

`Material` jest wyliczeniem zawierającym materiały dostępne w danej wersji API. Nazwy zapisujemy wielkimi literami, a wyrazy rozdzielamy znakiem podkreślenia.

Możesz odczytać i zmienić liczbę sztuk:

```kotlin
val przedmiot = ItemStack(Material.DIAMOND, 3)
println(przedmiot.amount)
przedmiot.amount = 5
```

Wynik pierwszego `println` to:

```text
3
```

Nie każdy blok jest przedmiotem, który można trzymać w ekwipunku. `ItemStack` służy do reprezentowania przedmiotów, dlatego przy tworzeniu stosu należy wybrać materiał, który rzeczywiście jest przedmiotem.

Możesz również utworzyć kopię istniejącego stosu:

```kotlin
val kopia = ItemStack(przedmiot)
```

To przydatne, kiedy chcesz zmodyfikować przedmiot, nie zmieniając oryginalnego obiektu.

## 3. ItemMeta — nazwa, opis i właściwości

Sam materiał i liczba sztuk to często za mało. Właściciel serwera może chcieć, aby zwykła książka miała własną nazwę i opis. Do tego służy `ItemMeta`.

```kotlin
val item = ItemStack(Material.BOOK)
val meta = item.itemMeta
```

Ważna rzecz: `getItemMeta()` zwraca kopię metadanych. Zmiany wykonane na tej kopii nie zostaną zastosowane do przedmiotu, dopóki nie przekażemy jej z powrotem przez `setItemMeta()`.

```kotlin
val item = ItemStack(Material.BOOK)
val meta = item.itemMeta

if (meta != null) {
    meta.setDisplayName(ChatColor.GREEN.toString() + "Ksiazka serwera")
    meta.lore = listOf(
        ChatColor.GRAY.toString() + "Przedmiot przygotowany przez plugin.",
        ChatColor.YELLOW.toString() + "Kliknij, aby poznac szczegoly."
    )
    item.itemMeta = meta
}
```

- `setDisplayName()` ustawia nazwę widoczną w grze.
- `lore` ustawia listę linii opisu.
- `item.itemMeta = meta` zapisuje zmodyfikowane metadane z powrotem w przedmiocie.

Dlaczego sprawdzamy `meta != null`? API może zwrócić wartość pustą dla materiału, który nie obsługuje metadanych. Książka je obsługuje, ale sprawdzanie wartości opcjonalnej chroni kod przed błędami.

W projekcie Powitanie skorzystamy z poznanej już metody `plugin.message()`. Dzięki temu nazwy i opisy przycisków będą pochodziły z `config.yml`, a nie z tekstów zapisanych na stałe w kodzie.

### Nazwa a opis

Nazwa to główny tekst wyświetlany po najechaniu na przedmiot. Opis, nazywany również lore, składa się z jednej lub kilku linii pod nazwą.

```text
Ksiazka serwera
Przedmiot przygotowany przez plugin.
Kliknij, aby poznac szczegoly.
```

Nie musisz dodawać własnego modelu graficznego, aby przygotować czytelny przedmiot. Zwykły materiał z odpowiednimi metadanymi wystarczy.

W tej lekcji korzystamy z tradycyjnych metod `setDisplayName()` i `setLore()`, które są dostępne w docelowym Spigot API. Później, podczas przejścia na Paper, poznasz nowoczesne komponenty Adventure i MiniMessage.

## 4. PersistentDataContainer — własne dane przedmiotu

Wyobraź sobie, że tworzysz dziesięć różnych przedmiotów. Jeden ma otwierać menu, drugi teleportować gracza, a trzeci uruchamiać specjalną funkcję. Czy można rozpoznać je po nazwie?

Można, ale to zły pomysł. Gracz może zmienić nazwę przedmiotu przy użyciu kowadła. Nazwa może też zostać zmieniona przez inny plugin lub tłumaczenie. Nie powinna być jedynym sposobem identyfikacji przedmiotu.

Lepszym rozwiązaniem jest zapisanie własnego znacznika w `PersistentDataContainer`.

To mechanizm pozwalający pluginowi przechowywać własne dane na obiektach obsługujących ten interfejs. `ItemMeta` implementuje `PersistentDataHolder`, dlatego możemy przechowywać dane bezpośrednio w metadanych przedmiotu.

### NamespacedKey

Każdy własny znacznik potrzebuje klucza. Tworzymy go za pomocą `NamespacedKey`:

```kotlin
val klucz = NamespacedKey(plugin, "typ_przedmiotu")
```

Pierwszy argument to instancja pluginu. Drugi to nazwa klucza. Powinna być krótka, jednoznaczna i zapisana małymi literami.

Przestrzeń nazw pochodzi z pluginu, a nazwa klucza jest naszym wyborem. Dzięki temu różne pluginy mogą przechowywać własne dane bez przypadkowego nadpisywania tych samych nazw.

### Zapisujemy znacznik

```kotlin
val meta = item.itemMeta

if (meta != null) {
    meta.persistentDataContainer.set(
        klucz,
        PersistentDataType.STRING,
        "nagroda"
    )
    item.itemMeta = meta
}
```

W tym przykładzie zapisujemy tekst `nagroda`. Parametry metody `set()` to klucz, typ danych i wartość.

### Odczytujemy znacznik

```kotlin
val meta = item.itemMeta

if (meta != null) {
    val typ = meta.persistentDataContainer.get(
        klucz,
        PersistentDataType.STRING
    )

    if (typ == "nagroda") {
        println("To jest przedmiot naszego pluginu.")
    }
}
```

Jeżeli klucz nie istnieje, metoda `get()` zwróci `null`. Warto znać również:
- `set()` — zapisuje wartość;
- `get()` — odczytuje wartość;
- `has()` — sprawdza, czy znacznik istnieje;
- `remove()` — usuwa znacznik;
- `getKeys()` — zwraca klucze zapisane w kontenerze.

Dostępne są różne typy danych, między innymi `STRING`, `INTEGER`, `DOUBLE` i `BYTE`. Typ odczytu musi odpowiadać typowi użytemu podczas zapisu.

**Ważne:** PersistentDataContainer nie jest systemem szyfrowania ani podpisem kryptograficznym. Pozwala rozpoznać przedmiot oznaczony przez plugin, ale sam w sobie nie chroni przed kopiowaniem przedmiotów lub innymi nadużyciami. Właściwe uprawnienia i skutki akcji zawsze sprawdzaj po stronie serwera.

W naszym menu użyjemy znacznika `menu_action`. Książka otrzyma wartość `info`, a szmaragd wartość `welcome`. Dzięki temu plugin rozpozna przeznaczenie przycisku nawet wtedy, gdy jego nazwa zostanie zmieniona.

## 5. Inventory — wirtualny ekwipunek

Klasa `Inventory` reprezentuje ekwipunek, który może przechowywać przedmioty. W Minecraft widzisz różne rodzaje ekwipunków: ekwipunek gracza, skrzynie, piece, stoły rzemieślnicze oraz wirtualne menu tworzone przez pluginy.

W tej lekcji interesuje nas ostatni rodzaj.

```kotlin
val inventory = Bukkit.createInventory(
    null,
    27,
    "Moje menu"
)
```

Parametry:
- `null` — na razie nie przypisujemy własnego właściciela;
- `27` — liczba slotów;
- `"Moje menu"` — tytuł wyświetlany graczowi.

Rozmiar skrzyniowego ekwipunku musi być wielokrotnością dziewięciu. Typowe rozmiary to 9, 18, 27, 36, 45 i 54 sloty.

Przedmiot umieszczamy w konkretnym slocie:

```kotlin
inventory.setItem(13, item)
```

Sloty numerujemy od zera. W ekwipunku 27-slotowym ostatni slot ma numer 26.

Aby otworzyć menu graczowi:

```kotlin
player.openInventory(inventory)
```

Wirtualne menu nie musi być związane z blokiem skrzyni w świecie. Plugin tworzy je w pamięci i wyświetla graczowi.

## 6. InventoryHolder — jak rozpoznać własne menu?

To jeden z najważniejszych elementów tej lekcji.

Załóżmy, że dwa pluginy tworzą menu o tytule "Menu". Jeżeli będziemy rozpoznawać nasze GUI wyłącznie po tytule, możemy przypadkowo obsłużyć ekwipunek należący do innego pluginu.

Zamiast tego stworzymy własną klasę implementującą `InventoryHolder`. Interfejs pozwala powiązać ekwipunek z obiektem, który go reprezentuje.

Utwórz plik `PowitanieMenuHolder.kt`:

```kotlin
package pl.nauka.powitanie

import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder

class PowitanieMenuHolder : InventoryHolder {
    private lateinit var ownedInventory: Inventory

    fun attach(inventory: Inventory) {
        ownedInventory = inventory
    }

    override fun getInventory(): Inventory = ownedInventory
}
```

Właściwość `ownedInventory` przechowuje ekwipunek należący do tego obiektu. Metoda `attach()` przypisuje utworzony ekwipunek, a `getInventory()` zwraca go zgodnie z wymaganiami interfejsu.

Dlaczego używamy `lateinit`? Ponieważ najpierw tworzymy obiekt właściciela, a dopiero później ekwipunek, który ma być z nim powiązany.

Nie odczytuj `getInventory()` przed wywołaniem `attach()`. W naszym kodzie najpierw tworzymy ekwipunek, przypisujemy go do holdera, a dopiero potem otwieramy go graczowi.

Później rozpoznajemy menu przez:

```kotlin
val naszeMenu = inventory.holder is PowitanieMenuHolder
```

To pewniejsza identyfikacja niż sprawdzanie tekstu tytułu.

## 7. Tworzymy klasę PowitanieMenu

Teraz połączymy poznane elementy w jedną klasę odpowiedzialną za budowanie menu.

Utwórz plik `PowitanieMenu.kt`. Klasa będzie tworzyć wirtualny ekwipunek, wypełniać tło szarymi szybami, tworzyć przyciski, nadawać im nazwy i opisy z konfiguracji, zapisywać znaczniki PDC oraz otwierać menu graczowi.

Najważniejszy fragment:

```kotlin
private val actionKey = NamespacedKey(plugin, "menu_action")
```

To klucz używany do zapisywania i odczytywania akcji przycisku. Tworzymy go raz, jako właściwość klasy.

Metoda `createButton()` przygotowuje przedmiot i zapisuje w jego metadanych nazwę, opis oraz znacznik. Metoda `getAction()` odczytuje znacznik z klikniętego przedmiotu.

Nazwa służy graczowi, a znacznik PDC służy naszemu kodowi.

## 8. InventoryClickEvent — reagujemy na kliknięcia

Samo otwarcie menu nie wystarczy. Potrzebujemy zdarzenia, które poinformuje plugin, że gracz kliknął konkretny slot. Do tego służy `InventoryClickEvent`.

W klasie listenera sprawdzimy, czy górny ekwipunek jest naszym menu, czy kliknięto górny ekwipunek, czy w slocie znajduje się przedmiot i jaką akcję zapisaliśmy w jego PDC.

Pierwsza kontrola:

```kotlin
val topInventory = event.view.topInventory
if (!menu.isMenu(topInventory)) return
```

Nie chcemy reagować na kliknięcia w skrzyniach, piecach i menu innych pluginów.

### Blokujemy przenoszenie przedmiotów

Jeżeli użytkownik kliknie przycisk, domyślne zachowanie Minecrafta może próbować przenieść przedmiot. W menu przyciski mają wywoływać akcje, a nie opuszczać GUI.

Dlatego po rozpoznaniu naszego menu wykonujemy:

```kotlin
event.isCancelled = true
```

Anulujemy całe zdarzenie, zanim przejdziemy do obsługi przycisku.

Następnie sprawdzamy, czy kliknięto górny ekwipunek:

```kotlin
if (event.clickedInventory != topInventory) return
```

Widok ekwipunku składa się z górnej części — naszego menu — oraz dolnej części — ekwipunku gracza. Kliknięcie dolnej części również zostanie anulowane, ale nie uruchomi żadnej akcji przycisku.

### Odczytujemy akcję

```kotlin
val player = event.whoClicked as? Player ?: return
val item = event.currentItem ?: return

when (menu.getAction(item)) {
    "info" -> player.sendMessage("Informacje o graczu")
    "welcome" -> player.sendMessage("Witaj!")
}
```

Nie zakładamy, że każdy slot zawiera przedmiot. Nie zakładamy też, że każdy przedmiot ma znacznik naszego pluginu. Jeżeli znacznik nie istnieje, `getAction()` zwróci `null` i żadna akcja nie zostanie wykonana.

W prawdziwej wersji menu zamiast tekstów wpisanych na stałe wywołamy `plugin.message()` i pobierzemy komunikaty z konfiguracji.

**Uwaga dotycząca InventoryClickEvent:** zdarzenie jest wywoływane podczas modyfikowania ekwipunku. Nie otwieraj ani nie zamykaj ekwipunku bezpośrednio z jego obsługi. Jeżeli w przyszłości kliknięcie ma otwierać kolejne GUI albo zamykać obecne, należy wykonać tę operację w zaplanowanym zadaniu na następnym ticku. Do schedulera wrócimy w lekcji 22.

## 9. InventoryDragEvent — blokujemy przeciąganie

Jest jeszcze jedna droga przenoszenia przedmiotów. Gracz może przeciągnąć przedmiot myszką przez kilka slotów. Nie jest to zwykłe kliknięcie, dlatego nie obsłuży tego `InventoryClickEvent`.

Do przeciągania służy osobne zdarzenie `InventoryDragEvent`.

```kotlin
@EventHandler
fun onInventoryDrag(event: InventoryDragEvent) {
    if (menu.isMenu(event.view.topInventory)) {
        event.isCancelled = true
    }
}
```

Dzięki temu gracz nie przeniesie przedmiotu do naszego GUI ani z niego przez przeciąganie.

W prawdziwym GUI warto sprawdzać zarówno kliknięcia, jak i przeciąganie. Zabezpieczenie tylko jednego zdarzenia pozostawia drugą drogę interakcji.

## 10. Dodajemy komendę /powitanie menu

Menu powinno dać się otworzyć bezpośrednio z gry.

W klasie `PowitanieCommand` dodamy nowy argument `menu`. Nie może go wykonać konsola, ponieważ nie ma własnego ekwipunku gracza. Dlatego sprawdzamy typ nadawcy:

```kotlin
"menu" -> {
    if (args.size != 1) return false
    if (sender !is Player) {
        sender.sendMessage(plugin.message("player-only"))
        return true
    }
    menu.open(sender)
    true
}
```

W konstruktorze `PowitanieCommand` przekazujemy teraz dwa obiekty: główny plugin oraz klasę menu.

Dopiszemy również komendę do pomocy i podpowiedzi TAB. Opcja `menu` będzie widoczna wyłącznie dla graczy. Podstawowe uprawnienie `powitanie.uzyj` nadal kontroluje dostęp do całej komendy.

Nie tworzymy nowego uprawnienia.

## 11. Rejestrujemy menu i listener

W klasie głównej `Powitanie` utworzymy jeden obiekt menu:

```kotlin
val menu = PowitanieMenu(this)
```

Następnie przekażemy go do komendy i listenera:

```kotlin
val obsluga = PowitanieCommand(this, menu)
server.pluginManager.registerEvents(PowitanieMenuListener(this, menu), this)
```

Komenda i listener korzystają z tej samej instancji `PowitanieMenu`. Nie tworzymy osobnych, niezależnych obiektów bez potrzeby.

Listener rejestrujemy tylko raz, podczas `onEnable()`. Nie rejestrujemy go za każdym otwarciem menu, ponieważ mogłoby to spowodować wielokrotne wykonywanie tej samej akcji.

Dotychczasowe klasy `GraczListener` i `OchronaListener` pozostają bez zmian.

## 12. Aktualizujemy config.yml i plugin.yml

Dodajemy nowe komunikaty do sekcji `messages` w `config.yml`:

```yaml
  menu-title: "&8&lMenu Powitanie"
  menu-info-name: "&bInformacje o graczu"
  menu-info-lore: "&7Kliknij, aby zobaczyc swoje dane."
  menu-welcome-name: "&aPrzywitaj mnie"
  menu-welcome-lore: "&7Kliknij, aby otrzymac wiadomosc powitalna."
  menu-welcome-message: "{prefix}&aMilo Cie widziec, {player}!"
  help-menu: "&7/{label} menu &8- &fotwiera menu pluginu"
```

W istniejącym pliku `plugins/Powitanie/config.yml` nie twórz drugiej sekcji `messages:`. Dopisz te klucze wewnątrz już istniejącej sekcji.

Metoda `saveDefaultConfig()` nie nadpisuje istniejącego pliku administratora. Nowe klucze z domyślnego pliku dołączonego do JAR-a mogą być dostępne jako wartości domyślne, ale nie zostaną automatycznie dopisane do pliku na dysku. Jeżeli chcesz edytować ich treść, dopisz je ręcznie do istniejącej konfiguracji.

W `plugin.yml` zmieniamy wersję na `1.4.0`. W `build.gradle.kts` również ustawiamy wersję `1.4.0`. Nie zmieniamy wersji API, pakietu ani zależności.

Nie potrzebujemy nowej biblioteki. Wszystkie mechanizmy pochodzą ze Spigot API.

## 13. Kompletna wersja plików

Aby uniknąć błędów podczas łączenia fragmentów, w katalogu projektu znajdziesz pełne wersje wszystkich klas.

```text
src/main/
├── kotlin/pl/nauka/powitanie/
│   ├── Powitanie.kt
│   ├── PowitanieCommand.kt
│   ├── PowitanieMenu.kt
│   ├── PowitanieMenuHolder.kt
│   ├── PowitanieMenuListener.kt
│   ├── GraczListener.kt
│   └── OchronaListener.kt
└── resources/
    ├── plugin.yml
    └── config.yml
```

Pełne źródła referencyjne znajdują się w [projekt ZIP (20_powitanie.zip)](../projekty/20_powitanie.zip). To kod do istniejącego projektu Gradle z poprzednich lekcji, a nie nowy projekt z wrapperem i serwerem.

### Powitanie.kt

```kotlin
package pl.nauka.powitanie

import org.bukkit.ChatColor
import org.bukkit.plugin.java.JavaPlugin

class Powitanie : JavaPlugin() {
    override fun onEnable() {
        saveDefaultConfig()
        val menu = PowitanieMenu(this)

        val komenda = checkNotNull(getCommand("powitanie")) {
            "Brak komendy powitanie w plugin.yml"
        }
        val obsluga = PowitanieCommand(this, menu)
        komenda.setExecutor(obsluga)
        komenda.tabCompleter = obsluga

        server.pluginManager.registerEvents(GraczListener(this), this)
        server.pluginManager.registerEvents(OchronaListener(this), this)
        server.pluginManager.registerEvents(PowitanieMenuListener(this, menu), this)

        logger.info("Konfiguracja, listenery, komenda i menu zostaly zaladowane.")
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

### PowitanieCommand.kt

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
    private val menu: PowitanieMenu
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
            sender.sendMessage(plugin.message("help-menu", mapOf("label" to label)))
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
            }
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

### PowitanieMenuHolder.kt

```kotlin
package pl.nauka.powitanie

import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder

class PowitanieMenuHolder : InventoryHolder {
    private lateinit var ownedInventory: Inventory

    fun attach(inventory: Inventory) {
        ownedInventory = inventory
    }

    override fun getInventory(): Inventory = ownedInventory
}
```

### PowitanieMenu.kt

```kotlin
package pl.nauka.powitanie

import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.entity.Player
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import org.bukkit.persistence.PersistentDataType

class PowitanieMenu(
    private val plugin: Powitanie
) {
    private val actionKey = NamespacedKey(plugin, "menu_action")

    fun open(player: Player) {
        val holder = PowitanieMenuHolder()
        val inventory = Bukkit.createInventory(holder, 27, plugin.message("menu-title"))
        holder.attach(inventory)

        for (slot in 0 until inventory.size) {
            inventory.setItem(slot, createFiller())
        }

        inventory.setItem(
            11,
            createButton(Material.BOOK, "menu-info-name", "menu-info-lore", "info")
        )
        inventory.setItem(
            15,
            createButton(Material.EMERALD, "menu-welcome-name", "menu-welcome-lore", "welcome")
        )

        player.openInventory(inventory)
    }

    fun isMenu(inventory: Inventory): Boolean {
        return inventory.holder is PowitanieMenuHolder
    }

    fun getAction(item: ItemStack): String? {
        val meta = item.itemMeta ?: return null
        return meta.persistentDataContainer.get(actionKey, PersistentDataType.STRING)
    }

    private fun createButton(
        material: Material,
        nameKey: String,
        loreKey: String,
        action: String
    ): ItemStack {
        val item = ItemStack(material)
        val meta: ItemMeta = item.itemMeta ?: return item

        meta.setDisplayName(plugin.message(nameKey))
        meta.lore = listOf(plugin.message(loreKey))
        meta.persistentDataContainer.set(actionKey, PersistentDataType.STRING, action)
        item.itemMeta = meta
        return item
    }

    private fun createFiller(): ItemStack {
        val item = ItemStack(Material.GRAY_STAINED_GLASS_PANE)
        val meta = item.itemMeta ?: return item
        meta.setDisplayName(" ")
        item.itemMeta = meta
        return item
    }
}
```

### PowitanieMenuListener.kt

```kotlin
package pl.nauka.powitanie

import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryDragEvent

class PowitanieMenuListener(
    private val plugin: Powitanie,
    private val menu: PowitanieMenu
) : Listener {

    @EventHandler
    fun onInventoryClick(event: InventoryClickEvent) {
        val topInventory = event.view.topInventory
        if (!menu.isMenu(topInventory)) return

        event.isCancelled = true
        if (event.clickedInventory != topInventory) return

        val player = event.whoClicked as? Player ?: return
        val item = event.currentItem ?: return

        when (menu.getAction(item)) {
            "info" -> {
                player.sendMessage(plugin.message("info-name", mapOf("player" to player.name)))
                player.sendMessage(plugin.message("info-uuid", mapOf("uuid" to player.uniqueId.toString())))
                player.sendMessage(plugin.message("info-world", mapOf("world" to player.world.name)))
            }
            "welcome" -> {
                player.sendMessage(
                    plugin.message("menu-welcome-message", mapOf("player" to player.name))
                )
            }
        }
    }

    @EventHandler
    fun onInventoryDrag(event: InventoryDragEvent) {
        if (menu.isMenu(event.view.topInventory)) {
            event.isCancelled = true
        }
    }
}
```

### plugin.yml

```yaml
name: Powitanie
version: '1.4.0'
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

### config.yml

```yaml
# Ustawienia pluginu Powitanie.
# Zmiany w tym pliku zastosujesz komenda /powitanie reload.

prefix: "&8[&aPowitanie&8]&r "

settings:
  send-private-welcome: true
  broadcast-join-quit: true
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

  menu-title: "&8&lMenu Powitanie"
  menu-info-name: "&bInformacje o graczu"
  menu-info-lore: "&7Kliknij, aby zobaczyc swoje dane."
  menu-welcome-name: "&aPrzywitaj mnie"
  menu-welcome-lore: "&7Kliknij, aby otrzymac wiadomosc powitalna."
  menu-welcome-message: "{prefix}&aMilo Cie widziec, {player}!"

  help-header: "{prefix}&eDostepne komendy:"
  help-base: "&7/{label} pomoc &8- &fwyswietla pomoc"
  help-info: "&7/{label} info &8- &finformacje o graczu"
  help-menu: "&7/{label} menu &8- &fotwiera menu pluginu"
  help-welcome: "&7/{label} witaj <nick> &8- &fpowitanie gracza"
  help-reload: "&7/{label} reload &8- &fprzeladowanie konfiguracji"
```

Klasy `GraczListener.kt` i `OchronaListener.kt` pozostają takie jak w lekcji 19. Ich kopie znajdują się w katalogu projektu referencyjnego.

## 14. Budujemy i testujemy na serwerze

Najpierw zmień wersję w `build.gradle.kts` na `1.4.0` i sprawdź wersję w `plugin.yml`.

```bash
./gradlew clean build
```

Na Windows:

```powershell
.\gradlew.bat clean build
```

Zatrzymaj lokalny serwer poleceniem `stop`. Zastąp poprzedni JAR nowym plikiem `Powitanie-1.4.0-all.jar` i uruchom serwer ponownie.

Nie testuj pierwszej wersji GUI na serwerze produkcyjnym. Używaj lokalnego serwera z lekcji 16.

### Test A — otwieranie menu

1. Zaloguj się na serwer.
2. Wpisz `/powitanie menu`.
3. Powinien otworzyć się ekwipunek zatytułowany „Menu Powitanie”.
4. W menu powinny być widoczne dwa przyciski i szare tło.

### Test B — informacje o graczu

Kliknij książkę. Plugin powinien wysłać na czat nick, UUID i nazwę świata. Zmień świat, jeśli masz taką możliwość, i ponownie kliknij przycisk. Wartości powinny odpowiadać aktualnemu stanowi gracza.

### Test C — powitanie

Kliknij szmaragd. Powinieneś otrzymać komunikat z konfiguracji, w którym placeholder `{player}` został zastąpiony Twoim nickiem.

### Test D — ochrona przed wyjmowaniem

Spróbuj przeciągnąć książkę do ekwipunku, kliknąć przycisk prawym przyciskiem, użyć Shift i kliknięcia, kliknąć slot klawiszem numerycznym oraz przeciągnąć przedmiot z dolnego ekwipunku do menu i z menu do dolnego ekwipunku.

Żaden przycisk nie powinien zostać zabrany ani przeniesiony.

### Test E — kliknięcia w tło

Kliknij puste sloty i szare szyby. Nie powinny wykonywać żadnej akcji.

### Test F — konsola

W konsoli serwera wpisz:

```text
powitanie menu
```

Powinien pojawić się komunikat, że opcja jest dostępna tylko w grze. Konsola nie ma własnego ekwipunku gracza.

### Test G — konfiguracja

Zmień `menu-welcome-message` w `config.yml`, wykonaj `/powitanie reload`, a następnie kliknij szmaragd.

Nowa wiadomość powinna zostać użyta bez restartu serwera. Jeżeli zmienisz tytuł, nazwę albo opis przycisku, zamknij i ponownie otwórz menu, aby utworzyć je z nowymi wartościami.

### Test H — pozostałe funkcje

Sprawdź, czy nadal działają `/powitanie info`, `/powitanie witaj <nick>`, `/powitanie reload`, prywatne powitania po wejściu, publiczne ogłoszenia i ochrona bloków złota.

Nowa wersja nie powinna usuwać funkcji z poprzednich lekcji.

## 15. Typowe błędy

| Problem | Co sprawdzić? |
|---|---|
| Menu się nie otwiera | Czy nadawca jest graczem i czy utworzono `PowitanieMenu`? |
| Brak komendy menu w TAB | Czy sender jest typu Player i czy podpowiedzi są zarejestrowane? |
| Kliknięcie nie wywołuje akcji | Czy przedmiot ma znacznik PDC i czy odczyt używa tego samego klucza? |
| Przedmiot pokazuje starą nazwę | Czy zmieniono metadane i przypisano je ponownie do ItemStack? |
| Przedmiot można zabrać | Czy anulujesz InventoryClickEvent i InventoryDragEvent? |
| Kliknięcie w ekwipunek gracza uruchamia akcję | Czy sprawdzasz `event.clickedInventory` względem górnego ekwipunku? |
| Plugin reaguje na cudze GUI | Czy rozpoznajesz menu przez własny InventoryHolder, a nie tytuł? |
| `getAction()` zwraca null | Czy klucz NamespacedKey i typ PersistentDataType są zgodne? |
| Błąd przy odczycie metadanych | Czy sprawdzasz, czy itemMeta nie jest null? |
| Akcja wykonuje się kilka razy | Czy listener nie jest rejestrowany przy każdym otwarciu menu? |
| Nowe teksty nie pojawiają się w pliku | Czy pamiętasz, że saveDefaultConfig nie nadpisuje istniejącej konfiguracji? |
| Menu nie blokuje przeciągania | Czy zarejestrowano InventoryDragEvent? |

Jeżeli coś nie działa, sprawdź `logs/latest.log`. Najpierw ustal, czy błąd występuje podczas uruchamiania pluginu, otwierania GUI czy obsługi konkretnego zdarzenia. Nie zmieniaj kilku klas jednocześnie bez sprawdzenia, która część powoduje problem.

## 16. Zadania do samodzielnego wykonania

Wszystkie zadania wykonuj w projekcie Powitanie 1.4.0. Nie usuwaj istniejących przycisków ani wcześniejszych funkcji.

### Zadanie 1 — własny przedmiot (łatwe)

Utwórz przedmiot `ItemStack(Material.PAPER, 5)`. Ustaw mu własną nazwę i dwie linie opisu. Pamiętaj, aby po zmianie ItemMeta przypisać metadane z powrotem do przedmiotu.

### Zadanie 2 — zmiana materiału (łatwe)

Zmień materiał przycisku informacji z książki na kompas. Nie zmieniaj jego znacznika PDC. Sprawdź, czy akcja nadal działa.

### Zadanie 3 — własny znacznik (średnie)

Dodaj klucz `item_type` z wartością `tutorial` do metadanych papieru. Następnie odczytaj znacznik i wyświetl komunikat tylko wtedy, gdy wartość jest zgodna.

### Zadanie 4 — trzeci przycisk (średnie)

Dodaj przycisk `COMPASS` z nazwą „Status serwera”. Zapisz w PDC akcję `status`. Po kliknięciu wyświetl liczbę graczy online za pomocą `Bukkit.getOnlinePlayers().size`. Dodaj nazwę i opis do konfiguracji.

### Zadanie 5 — zmiana rozmiaru GUI (średnie)

Zwiększ menu z 27 do 54 slotów. Zachowaj wszystkie przyciski i upewnij się, że wypełnienie tła nadal działa.

### Zadanie 6 — kontrola kliknięcia (średnie)

Dodaj do menu komunikat wyjaśniający, że przyciski reagują na kliknięcie. Sprawdź, czy kliknięcia prawym i lewym przyciskiem nie powodują podwójnego wykonania akcji. Jeżeli chcesz ograniczyć działanie do lewego przycisku, wykorzystaj `event.isLeftClick()`.

### Zadanie 7 — rozpoznawanie własnego przedmiotu (trudniejsze)

Utwórz metodę, która przyjmuje dowolny `ItemStack` i zwraca `true`, jeśli jego ItemMeta zawiera znacznik `item_type` o wartości `tutorial`. Obsłuż brak metadanych i brak znacznika. Nie sprawdzaj nazwy przedmiotu.

### Zadanie 8 — zaliczenie: rozbudowane menu

Rozbuduj Powitanie do wersji 1.4.1:
- dodaj trzeci przycisk Status serwera;
- dodaj czwarty przycisk Pomoc;
- przechowuj akcje przycisków w PersistentDataContainer;
- przenieś nazwy, opisy i komunikaty do config.yml;
- zabezpiecz kliknięcia i przeciąganie;
- zachowaj działanie wszystkich wcześniejszych komend;
- sprawdź menu na lokalnym serwerze;
- zapisz kod i wyniki testów w Git.

## 17. Mini-test

1. Do czego służy klasa ItemStack?
2. Czym różnią się Material i ItemMeta?
3. Dlaczego po zmianie ItemMeta trzeba przypisać ją z powrotem do ItemStack?
4. Do czego służy lore?
5. Dlaczego nie należy identyfikować przycisku wyłącznie po nazwie?
6. Co przechowuje PersistentDataContainer?
7. Do czego służy NamespacedKey?
8. Dlaczego rozmiar skrzyniowego Inventory musi być wielokrotnością dziewięciu?
9. Dlaczego warto używać własnego InventoryHolder?
10. Czym różnią się InventoryClickEvent i InventoryDragEvent?
11. Dlaczego anulujemy zdarzenie kliknięcia w naszym menu?
12. Czy samo anulowanie InventoryClickEvent blokuje również przeciąganie przedmiotów?

---

## 18. Odpowiedzi i przykładowe rozwiązania

### Zadanie 1 — własny przedmiot

```kotlin
val item = ItemStack(Material.PAPER, 5)
val meta = item.itemMeta

if (meta != null) {
    meta.setDisplayName(ChatColor.GREEN.toString() + "Papier kursowy")
    meta.lore = listOf(
        ChatColor.GRAY.toString() + "Przykladowy przedmiot.",
        ChatColor.YELLOW.toString() + "Utworzony w Kotlinie."
    )
    item.itemMeta = meta
}
```

### Zadanie 2 — zmiana materiału

W wywołaniu `createButton()` zmień `Material.BOOK` na `Material.COMPASS`. Nie zmieniaj argumentu `"info"`. To on identyfikuje akcję.

### Zadanie 3 — własny znacznik

```kotlin
val key = NamespacedKey(plugin, "item_type")
val meta = item.itemMeta

if (meta != null) {
    meta.persistentDataContainer.set(key, PersistentDataType.STRING, "tutorial")
    item.itemMeta = meta
}
```

Odczyt:

```kotlin
val typ = item.itemMeta
    ?.persistentDataContainer
    ?.get(key, PersistentDataType.STRING)

if (typ == "tutorial") {
    player.sendMessage("Rozpoznano przedmiot kursowy.")
}
```

### Zadanie 4 — trzeci przycisk

Dodaj do konfiguracji nazwę, opis i komunikat. W `PowitanieMenu.open()` umieść nowy przycisk w wolnym slocie:

```kotlin
inventory.setItem(
    13,
    createButton(Material.COMPASS, "menu-status-name", "menu-status-lore", "status")
)
```

W `PowitanieMenuListener` dodaj kolejną gałąź:

```kotlin
"status" -> {
    player.sendMessage(
        plugin.message(
            "menu-status-message",
            mapOf("count" to Bukkit.getOnlinePlayers().size.toString())
        )
    )
}
```

Pamiętaj o imporcie `org.bukkit.Bukkit` w listenerze.

### Zadanie 5 — zmiana rozmiaru GUI

Zmień argument 27 na 54 w wywołaniu `Bukkit.createInventory()`. Pętla `0 until inventory.size` automatycznie wypełni wszystkie sloty nowego ekwipunku.

### Zadanie 6 — kontrola kliknięcia

Przed odczytaniem akcji:

```kotlin
if (!event.isLeftClick()) return
```

Zdarzenie nadal pozostaje anulowane. Dzięki temu prawy klik nie wykona akcji i nie przeniesie przedmiotu.

### Zadanie 7 — rozpoznawanie własnego przedmiotu

```kotlin
fun isTutorialItem(item: ItemStack): Boolean {
    val meta = item.itemMeta ?: return false
    val type = meta.persistentDataContainer.get(
        NamespacedKey(plugin, "item_type"),
        PersistentDataType.STRING
    )
    return type == "tutorial"
}
```

Wartość `false` zwracamy, jeśli przedmiot nie ma metadanych albo nie zawiera właściwego znacznika.

### Zadanie 8 — zaliczenie

Wersja 1.4.1 powinna zachować strukturę klas. Każdy przycisk ma własną wartość PDC, a listener rozpoznaje akcję przez `when`. Nie używaj nazw przedmiotów jako identyfikatorów.

### Mini-test — odpowiedzi

1. Reprezentuje stos przedmiotów określonego materiału.
2. Material określa rodzaj przedmiotu, ItemMeta przechowuje jego dodatkowe właściwości.
3. Ponieważ getItemMeta zwraca kopię metadanych.
4. Do przechowywania opisu przedmiotu w jednej lub wielu liniach.
5. Nazwę można zmienić; nie jest stabilnym identyfikatorem.
6. Własne dane pluginu przypisane do obiektu obsługującego PersistentDataHolder.
7. Do jednoznacznego wskazania własnego znacznika w przestrzeni nazw pluginu.
8. Ponieważ skrzyniowy ekwipunek składa się z rzędów po dziewięć slotów.
9. Pozwala rozpoznać własne GUI bez porównywania tytułu.
10. Pierwsze obsługuje kliknięcia, drugie przeciąganie przedmiotów.
11. Aby domyślna obsługa Minecrafta nie przenosiła przycisków.
12. Nie. Przeciąganie wymaga osobnego InventoryDragEvent.

---

## 19. Podsumowanie

W tej lekcji stworzyłaś pierwsze interaktywne GUI dla pluginu Minecraft.

Potrafisz tworzyć przedmioty przez ItemStack, zmieniać ich nazwy i opisy przez ItemMeta, przechowywać własne znaczniki w PersistentDataContainer, tworzyć wirtualne ekwipunki, rozpoznawać własne menu przez InventoryHolder, obsługiwać kliknięcia i przeciąganie oraz łączyć GUI z komendami, listenerami i konfiguracją.

Zapisz działającą wersję w Git:

```bash
git status
git add src
git commit -m "Dodaj menu GUI i przedmioty Powitanie"
```

Nie dodawaj plików serwera ani wygenerowanych JAR-ów. Kod referencyjny wersji 1.4.0 znajduje się w [projekt ZIP (20_powitanie.zip)](../projekty/20_powitanie.zip).

## Dokumentacja

- [Spigot API 1.21.11 — ItemStack](https://javadoc.mcio.dev/spigot/1.21.11/org/bukkit/inventory/ItemStack.html) — tworzenie stosów przedmiotów i praca z ItemMeta.
- [Spigot API 1.21.11 — ItemMeta](https://javadoc.mcio.dev/spigot/1.21.11/org/bukkit/inventory/meta/ItemMeta.html) — nazwy, lore i PersistentDataHolder.
- [Spigot API 1.21.11 — Inventory](https://javadoc.mcio.dev/spigot/1.21.11/org/bukkit/inventory/Inventory.html) — sloty i zawartość ekwipunku.
- [Spigot API 1.21.11 — InventoryHolder](https://javadoc.mcio.dev/spigot/1.21.11/org/bukkit/inventory/InventoryHolder.html) — właściciel ekwipunku.
- [Spigot API 1.21.11 — InventoryClickEvent](https://javadocs.olziedev.com/spigot/1.21.11/org/bukkit/event/inventory/InventoryClickEvent.html) — kliknięcia i anulowanie domyślnej operacji.
- [Spigot API — PersistentDataContainer](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/persistence/PersistentDataContainer.html) — własne dane i znaczniki.
- [Spigot API — NamespacedKey](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/NamespacedKey.html) — klucze we własnej przestrzeni nazw.

Sygnatury i zachowanie omawianych elementów sprawdzono w dokumentacji Spigot API 1.21.11 dostępnej w dniu przygotowania materiału. Nie przeprowadzono kompilacji całego projektu przeciw artefaktowi Spigot ani rzeczywistego testu w grze w środowisku autora. Przed uznaniem wersji 1.4.0 za gotową należy wykonać wszystkie próby na lokalnym serwerze uczennicy.

**Następna: Poziom IV — Lekcja 5 (21) — Światy, bloki i teleportacja.**

Poznamy `World`, `Location`, bezpieczne teleportowanie, sprawdzanie bloków, spawn, domy i warpy. Rozbudujemy Powitanie o pierwsze proste funkcje związane ze światem Minecraft.
