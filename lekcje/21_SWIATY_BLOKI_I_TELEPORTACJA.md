# Poziom IV — Lekcja 5 (21) — Światy, bloki i teleportacja

**Poziom:** IV — Praktyczne pluginy Spigot  
**Lekcja:** 5 z 8 w Poziomie IV (21 z 36 w całym kursie)  
**Temat:** `World`, `Location`, współrzędne, `Block`, chunki, teleportacja, spawn, domy i warpy  
**Czas:** 120–150 minut (najlepiej dwa spotkania)  
**Potrzebujesz:** projektu Powitanie z lekcji 20, IntelliJ IDEA, lokalnego serwera Spigot 1.21.11, JDK 21, klienta Minecraft Java Edition  
**Wymagana wiedza:** warunki, funkcje, mapy, klasy danych, null, zdarzenia, komendy, uprawnienia i konfiguracja YAML

---

## 1. Co dziś zbudujemy?

Twój plugin potrafi już reagować na zdarzenia, obsługiwać komendy, odczytywać konfigurację i wyświetlać menu. Dzisiaj zajmiemy się samym światem gry. Rozbudujemy Powitanie do wersji **1.5.0** o prosty system podróży.

| Komenda | Działanie |
|---|---|
| `/powitanie pozycja` | Świat i współrzędne bloku zawierającego stopy. |
| `/powitanie blok` | Materiał bloku jeden poziom poniżej stóp. |
| `/powitanie spawn` | Teleportacja na spawn aktualnego świata. |
| `/powitanie ustawdom` | Zapamiętanie własnego domu. |
| `/powitanie dom` | Powrót do zapisanego domu. |
| `/powitanie ustawwarp <nazwa>` | Zapis lub aktualizacja publicznego punktu (dodatkowe uprawnienie). |
| `/powitanie warp <nazwa>` | Teleportacja do publicznego punktu. |

Komendy działają również przez alias `/pw`. Wszystkie wymagają gracza i podstawowego uprawnienia powitanie.uzyj. Zachowujemy dotychczasowe GUI, zdarzenia i komendy.

Domy oraz warpy będą na razie przechowywane **tylko w pamięci**. Restart serwera lub ponowne włączenie pluginu usuwa je. Przeładowanie konfiguracji przez naszą komendę reload ich nie usuwa. Trwały zapis to temat lekcji 23, a w lekcji 24 stworzymy samodzielny plugin SimpleWarpX.

Przykłady zależne od Spigot API uruchamiaj na serwerze. Samodzielne programy Kotlin mają oznaczenie kotlin-run. Fragmentów z obiektami player, sender albo world nie uruchamiamy jako niezależnych programów.

## 2. World — w którym świecie jesteśmy?

Serwer może obsługiwać kilka światów jednocześnie, na przykład zwykły świat, Nether oraz End. Każdy ma własny teren, granice wysokości i spawn.

World to interfejs reprezentujący załadowany świat. Gdy mamy obiekt Player, możemy pobrać świat gracza:

```kotlin
val world = player.world
player.sendMessage("Swiat: ${world.name}")
```

Nazwa może być inna na każdym serwerze. Nie zakładaj, że zawsze istnieje świat o nazwie world.

Możemy również pobrać listę wszystkich załadowanych światów:

```kotlin
for (world in Bukkit.getWorlds()) {
    println(world.name)
}
```

Bukkit.getWorld("world") może zwrócić null. Podana nazwa może nie istnieć albo świat może nie być załadowany. Znasz już obsługę null, dlatego możemy sprawdzić wynik przed użyciem:

```kotlin
val world = Bukkit.getWorld("world")
if (world == null) {
    sender.sendMessage("Swiat nie jest zaladowany.")
    return true
}
```

Ten fragment umieszczamy w metodzie obsługującej komendę. Nie próbujemy automatycznie tworzyć brakującego świata.

Każdy świat ma również UUID, dostępny jako world.uid. Do zapamiętania punktu użyjemy tego identyfikatora zamiast samej nazwy. Jeśli świat zostanie wyładowany, ponowne wyszukanie przez Bukkit.getWorld(UUID) może zwrócić null. Nie chcemy teleportować gracza na podstawie starej referencji do świata.

## 3. Location — miejsce i kierunek patrzenia

Location opisuje pozycję we wskazanym świecie. Obejmuje współrzędne i obrót.

| Właściwość | Znaczenie |
|---|---|
| world | Świat |
| x | Oś wschód–zachód |
| y | Wysokość |
| z | Oś północ–południe |
| yaw | Obrót w poziomie |
| pitch | Nachylenie głowy |

Włącz w grze ekran debugowania klawiszem F3 (czasem Fn + F3). Odszukaj XYZ. Porusz się o kilka bloków i obserwuj zmiany. X i Z zmieniają się w poziomie, Y podczas wchodzenia na górę lub schodzenia.

```text
           Y (gora)
           ^
           |
           o ------> X (wschod)
          /
         v
       Z (poludnie)

-Y: dol   -X: zachod   -Z: polnoc
```

*Schemat osi, nie zrzut ekranu z gry.*

```kotlin
val l = player.location
println(l.x)
println(l.y)
println(l.z)
println(l.yaw)
println(l.pitch)
println(l.blockX)
```

Współrzędne x, y, z są typu Double. Gracz nie musi znajdować się dokładnie w środku bloku. Współrzędne blockX, blockY, blockZ są liczbami całkowitymi i wskazują komórkę siatki bloków.

Przy x = 12.8 wartość blockX wynosi 12. Przy x = -0.2 wynosi -1, a nie 0. Wynika to z zaokrąglania w dół.

### Samodzielny przykład Kotlin

```kotlin-run
import kotlin.math.floor

fun main() {
    val x = -0.2
    println(x.toInt())
    println(floor(x).toInt())
}
```

Wynik:

```text
0
-1
```

Zwykłe toInt obcina część ułamkową w kierunku zera. Floor zaokrągla w dół. W pluginie nie musimy robić tego ręcznie: używamy blockX, blockY i blockZ.

## 4. Tworzenie i kopiowanie lokalizacji

Możemy stworzyć własny obiekt Location:

```kotlin
val cel = Location(player.world, 10.5, 65.0, 5.5, 0f, 0f)
```

To wartość w pamięci. Samo utworzenie obiektu nie przesuwa gracza ani nie tworzy bloków.

Blok o współrzędnych X = 10 i Z = 5 rozciąga się od 10 do 11 oraz od 5 do 6. Współrzędne 10.5 i 5.5 wskazują jego środek. Podczas teleportacji ustawimy stopy gracza na całkowitej wysokości Y i wycentrujemy go na X i Z.

Location jest modyfikowalna. Metoda add zmienia obiekt, na którym ją wywołano. Jeśli chcesz zachować poprzednią pozycję, wykonaj kopię.

```kotlin
val start = player.location
val obok = start.clone().add(0.0, 1.0, 0.0)
```

Po wykonaniu kodu obok wskazuje miejsce o jeden blok wyżej. Start pozostaje niezmieniony. Sam gracz nadal stoi w pierwotnym miejscu.

## 5. Block — odczyt i zmiana bloków

Świat jest siatką bloków. Block reprezentuje blok we wskazanym świecie i miejscu. Właściwość type informuje o jego materiale.

```kotlin
val block = player.location.block
println(block.type)
```

Zauważ, że location.block wskazuje blok zawierający daną pozycję. Gdy gracz stoi na pełnym bloku, pozycja jego stóp znajduje się zwykle w powietrzu. Dlatego blok jeden poziom poniżej pobierzemy z Y pomniejszonym o jeden.

```kotlin
val l = player.location
val world = player.world
val y = l.blockY - 1
if (y in world.minHeight until world.maxHeight &&
    world.isChunkLoaded(Math.floorDiv(l.blockX, 16), Math.floorDiv(l.blockZ, 16))
) {
    val block = world.getBlockAt(l.blockX, y, l.blockZ)
    println(block.type)
}
```

Nie zakładaj, że każdy gracz stoi na ziemi. Może latać, pływać lub stać na krawędzi. Blok jeden poziom niżej może być powietrzem albo wodą. Nie jest to metoda wyszukiwania najbliższej powierzchni.

### Zmiana bloku

API pozwala też zmieniać materiał bloku:

```kotlin
// block: wcześniej świadomie wybrany blok w świecie testowym.
if (block.type.isAir) {
    block.type = Material.STONE
}
```

To operacja modyfikująca świat, a nie tylko zmienną. Powyższy fragment pokazuje API. Jeśli chcesz go wypróbować, użyj odizolowanego świata testowego, pustego miejsca i własnego tymczasowego polecenia z uprawnieniem. Programowa zmiana nie musi przechodzić przez te same zabezpieczenia co ręczne stawianie bloków. W Powitanie nie dodajemy komendy zmieniającej teren.

## 6. Wysokość świata i chunki

World.minHeight to najniższe poprawne Y bloku, a world.maxHeight to pierwsze Y, które już nie należy do świata.

Przykład: jeśli minHeight wynosi -64, a maxHeight wynosi 320, poprawne wartości Y to -64 do 319. W innej konfiguracji mogą być inne. Nie wpisuj ich na stałe.

Minecraft dzieli świat na chunki, czyli pionowe kolumny o podstawie 16 × 16 bloków. Chunk może być załadowany w pamięci albo nie. Odczytywanie bloków z niezaładowanego obszaru może powodować kosztowne wczytywanie danych lub generowanie terenu.

W naszym ćwiczeniu nie będziemy wymuszać ładowania celu. Odrzucimy teleportację, jeśli chunk docelowy nie jest załadowany.

```kotlin
val chunkX = Math.floorDiv(l.blockX, 16)
val chunkZ = Math.floorDiv(l.blockZ, 16)
val zaladowany = world.isChunkLoaded(chunkX, chunkZ)
```

Chunk o X = 0 zawiera bloki 0–15. Chunk o X = -1 zawiera bloki -16–-1. Dlatego używamy Math.floorDiv, a nie zwykłego dzielenia całkowitego przez 16.

```kotlin-run
fun main() {
    for (x in listOf(-17, -16, -1, 0, 15, 16)) {
        println("$x -> ${Math.floorDiv(x, 16)}")
    }
}
```

Wynik:

```text
-17 -> -2
-16 -> -1
-1 -> -1
0 -> 0
15 -> 0
16 -> 1
```

Sprawdzenie załadowania jednego chunka nie gwarantuje, że teleportacja nie będzie wymagać dodatkowej pracy silnika. To celowe ograniczenie ćwiczenia. Do wydajności i wątków wrócimy w następnej lekcji.

## 7. Pierwsza teleportacja

Najprostszy zapis to:

```kotlin
val cel = player.world.spawnLocation
val ok = player.teleport(cel)
if (ok) {
    player.sendMessage("Teleportacja wykonana.")
} else {
    player.sendMessage("Teleportacja nieudana.")
}
```

Metoda teleport() zwraca Boolean. Wartość true informuje o powodzeniu operacji według API, false oznacza, że operacja nie została wykonana. Na przykład inny plugin może anulować zdarzenie teleportacji.

Ale sama możliwość wykonania teleportacji nie oznacza, że miejsce jest bezpieczne. Gracz może pojawić się w ścianie, nad przepaścią, w lawie lub poza granicą świata.

Nie użyjemy powyższego fragmentu bezpośrednio jako gotowej komendy. Najpierw przygotujemy kontrolę celu. W końcowym kodzie jawnie podamy PlayerTeleportEvent.TeleportCause.PLUGIN. Inne pluginy nadal mogą zmienić lub anulować teleportację. Dlatego sprawdzamy wynik metody, a nie zakładamy sukcesu.

## 8. Jak sprawdzić miejsce docelowe?

Przygotujemy prosty, konserwatywny algorytm dla stojącego gracza. Punkt musi mieć pełne podłoże i dwa bloki powietrza.

```text
      DOBRY CEL                  ODRZUCONY CEL
Y+1   [ POWIETRZE ] glowa        [ KAMIEN    ]
Y     [ POWIETRZE ] stopy        [ POWIETRZE ]
Y-1   [ KAMIEN    ] podloze      [ KAMIEN    ]
      X + 0.5, Z + 0.5
```

Punkt oznacza miejsce stóp. Przykład: Y stóp = 65. Podłoże to blok Y = 64, przestrzeń na nogi Y = 65, na głowę Y = 66.

Kolejność sprawdzeń:

1. Odszukaj załadowany świat po UUID.
2. Upewnij się, że podłoże i głowa mieszczą się w granicach wysokości.
3. Sprawdź, czy chunk celu jest już załadowany.
4. Utwórz Location w środku bloku.
5. Sprawdź granicę świata (dwa przeciwległe punkty blisko narożników bloku).
6. Odczytaj trzy materiały i oceń podłoże oraz wolną przestrzeń.
7. Dopiero wtedy wykonaj teleportację i sprawdź jej wynik.

Dlaczego nie wystarczy block.type.isSolid? Niektóre bloki mają nieregularne kształty, a inne są niebezpieczne. Nie każdy materiał oznaczony jako solidny jest odpowiednią powierzchnią do lądowania.

W ćwiczeniu użyjemy krótkiej listy dozwolonych podłoży: STONE, COBBLESTONE, GRASS_BLOCK, DIRT i OAK_PLANKS. Nad podłożem wymagamy dwóch bloków powietrza (type.isAir).

| Miejsce | Decyzja |
|---|---|
| Kamień i dwa bloki powietrza, w granicach załadowanego świata | Można próbować teleportacji |
| Kamień, powietrze i blok na wysokości głowy | Odmowa |
| Lawa zamiast podłoża | Odmowa |
| Płyta, schody lub piasek (nie ma ich na naszej liście) | Odmowa |
| Poprawny układ bloków w niezaładowanym chunku | Odmowa |
| Brak świata albo cel poza borderem | Odmowa |

**Nie jest to uniwersalny algorytm bezpiecznej teleportacji.** Celowo odrzuca wiele miejsc, które mogłyby być bezpieczne. Nie analizuje sąsiednich zagrożeń, mobów, ognia w pobliżu, prędkości gracza, nietypowej skali postaci, ochrony regionów ani zmian celu wprowadzonych przez inne pluginy. Nie obiecujemy bezpieczeństwa w każdych warunkach. Testuj w spokojnym świecie lokalnym.

## 9. Dom, spawn i warp — czym się różnią?

- Spawn jest istniejącym punktem świata. Pobieramy go przez world.spawnLocation. Nie zmieniamy spawnu świata i nie odczytujemy punktu odrodzenia z łóżka.
- Dom to prywatny punkt zapisany przez gracza. Każdy gracz ma jeden dom, rozpoznawany po UUID.
- Warp to publiczny, nazwany punkt. Może go zapisać tylko uprawniony gracz. Każdy gracz z podstawowym uprawnieniem może go użyć.

Dwa kluczowe typy map:

```kotlin
private val domy = mutableMapOf<UUID, Punkt>()
private val warpy = mutableMapOf<String, Punkt>()
```

W mapie domów kluczem jest UUID gracza. Zapis kolejnego punktu zastępuje jego poprzedni dom, ale nie wpływa na domy innych graczy.

W mapie warpów kluczem jest nazwa, np. rynek. Zmienimy jej wielkość liter przez lowercase, więc Rynek i rynek oznaczają ten sam punkt. Dopuszczamy od 1 do 24 znaków: litery a-z, cyfry, podkreślenie i myślnik. Uprawniony gracz może nadpisać istniejący warp, świadomie podając tę samą nazwę.

Regex to wzorzec tekstu. Wyrażenie [a-z0-9_-] oznacza jeden z wymienionych znaków, a {1,24} określa dopuszczalną liczbę znaków. Matches sprawdza cały napis. Nie musisz dziś uczyć się budowy bardziej zaawansowanych wyrażeń regularnych.

```kotlin-run
fun main() {
    val wzorzec = Regex("[a-z0-9_-]{1,24}")
    for (nazwa in listOf("Rynek", "portal_2", "Rynek!", "", "a".repeat(25))) {
        println(wzorzec.matches(nazwa.lowercase()))
    }
}
```

Wynik:

```text
true
true
false
false
false
```

Nie przechowujemy obiektu Player w mapie. Dane gracza rozpoznajemy po UUID. Punkt przechowuje UUID świata, całkowite współrzędne oraz yaw i pitch. Jest niemodyfikowalną klasą danych — małą migawką miejsca, niezależną od późniejszych zmian obiektu Location.

## 10. Tworzymy klasę Podroze

Utwórz plik Podroze.kt w pakiecie pl.nauka.powitanie. Poniżej znajduje się cała klasa. Nie musisz zapamiętywać jej na pamięć. Przeczytaj po kolei metody.

```kotlin
package pl.nauka.powitanie

import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerTeleportEvent
import java.util.UUID

private data class Punkt(
    val worldId: UUID,
    val x: Int,
    val y: Int,
    val z: Int,
    val yaw: Float,
    val pitch: Float
)

class Podroze(private val plugin: Powitanie) {
    private val domy = mutableMapOf<UUID, Punkt>()
    private val warpy = mutableMapOf<String, Punkt>()
    private val nazwaWarpa = Regex("[a-z0-9_-]{1,24}")

    private val podloze = setOf(
        Material.STONE,
        Material.COBBLESTONE,
        Material.GRASS_BLOCK,
        Material.DIRT,
        Material.OAK_PLANKS
    )

    fun pokazPozycje(player: Player) {
        val l = player.location
        player.sendMessage(
            plugin.message("position", mapOf(
                "world" to player.world.name,
                "x" to l.blockX.toString(),
                "y" to l.blockY.toString(),
                "z" to l.blockZ.toString()
            ))
        )
    }

    fun pokazBlok(player: Player) {
        val l = player.location
        val world = player.world
        val y = l.blockY - 1
        if (y !in world.minHeight until world.maxHeight ||
            !world.isChunkLoaded(Math.floorDiv(l.blockX, 16), Math.floorDiv(l.blockZ, 16))
        ) {
            player.sendMessage(plugin.message("block-unavailable"))
            return
        }

        val block = world.getBlockAt(l.blockX, y, l.blockZ)
        player.sendMessage(
            plugin.message("block-below", mapOf("material" to block.type.name))
        )
    }

    private fun punkt(location: Location): Punkt {
        return Punkt(
            checkNotNull(location.world).uid,
            location.blockX,
            location.blockY,
            location.blockZ,
            location.yaw,
            location.pitch
        )
    }

    private fun bezpiecznyCel(p: Punkt): Location? {
        val world = Bukkit.getWorld(p.worldId) ?: return null

        if (p.y <= world.minHeight || p.y >= world.maxHeight - 1) return null

        val chunkX = Math.floorDiv(p.x, 16)
        val chunkZ = Math.floorDiv(p.z, 16)
        if (!world.isChunkLoaded(chunkX, chunkZ)) return null

        val cel = Location(
            world, p.x + 0.5, p.y.toDouble(), p.z + 0.5, p.yaw, p.pitch
        )
        val border = world.worldBorder
        if (!border.isInside(cel.clone().add(-0.49, 0.0, -0.49)) ||
            !border.isInside(cel.clone().add(0.49, 0.0, 0.49))
        ) return null

        val dol = world.getBlockAt(p.x, p.y - 1, p.z)
        val nogi = world.getBlockAt(p.x, p.y, p.z)
        val glowa = world.getBlockAt(p.x, p.y + 1, p.z)

        if (dol.type !in podloze) return null
        if (!nogi.type.isAir || !glowa.type.isAir) return null

        return cel
    }

    private fun teleportuj(player: Player, p: Punkt) {
        val cel = bezpiecznyCel(p)
        if (cel == null) {
            player.sendMessage(plugin.message("travel-unsafe"))
            return
        }
        val ok = player.teleport(cel, PlayerTeleportEvent.TeleportCause.PLUGIN)
        val key = if (ok) "travel-success" else "travel-failed"
        player.sendMessage(plugin.message(key))
    }

    fun spawn(player: Player) {
        teleportuj(player, punkt(player.world.spawnLocation))
    }

    fun ustawDom(player: Player) {
        val p = punkt(player.location)
        if (bezpiecznyCel(p) == null) {
            player.sendMessage(plugin.message("travel-unsafe"))
            return
        }
        domy[player.uniqueId] = p
        player.sendMessage(plugin.message("home-saved"))
    }

    fun dom(player: Player) {
        val p = domy[player.uniqueId]
        if (p == null) {
            player.sendMessage(plugin.message("home-missing"))
            return
        }
        teleportuj(player, p)
    }

    fun ustawWarp(player: Player, rawName: String) {
        val name = rawName.lowercase()
        if (!nazwaWarpa.matches(name)) {
            player.sendMessage(plugin.message("warp-invalid"))
            return
        }
        val p = punkt(player.location)
        if (bezpiecznyCel(p) == null) {
            player.sendMessage(plugin.message("travel-unsafe"))
            return
        }
        warpy[name] = p
        player.sendMessage(plugin.message("warp-saved", mapOf("name" to name)))
    }

    fun warp(player: Player, rawName: String) {
        val name = rawName.lowercase()
        if (!nazwaWarpa.matches(name)) {
            player.sendMessage(plugin.message("warp-invalid"))
            return
        }
        val p = warpy[name]
        if (p == null) {
            player.sendMessage(plugin.message("warp-missing", mapOf("name" to name)))
            return
        }
        teleportuj(player, p)
    }

    fun podpowiedziWarpow(prefix: String): List<String> {
        return warpy.keys
            .filter { it.startsWith(prefix, ignoreCase = true) }
            .sorted()
    }
}
```

Najważniejsze elementy:

**punkt()** — zamienia aktualną lokalizację w naszą klasę danych. Pobieramy świat z lokalizacji gracza lub spawnu załadowanego świata. CheckNotNull wyraża tutaj wymaganie, że te konkretne pozycje mają świat.

**bezpiecznyCel()** — jedna wspólna kontrola. Zwraca Location, gdy cel spełnia nasze warunki, albo null. Wykonuje ją zarówno zapisywanie punktów, jak i teleportacja. Zapisanie bezpiecznego miejsca wczoraj nie oznacza, że jest nadal bezpieczne dziś.

**teleportuj()** — korzysta z bezpiecznyCel, odmawia operacji, jeśli cel jest niedostępny, i sprawdza wynik teleport.

**ustawDom() i ustawWarp()** — aktualizują mapę dopiero po poprawnej walidacji. Jeżeli próba zapisania nowego punktu nie powiedzie się, stary zapis zostaje zachowany.

**dom() i warp()** — szukają klucza w mapie. Brak zapisu jest normalną sytuacją, nie wyjątkiem. Po znalezieniu korzystają z tej samej metody teleportuj.

**spawn()** — pobiera aktualny spawn świata gracza. Nie tworzymy dodatkowej mapy dla spawnu.

Wszystkie operacje Bukkit wykonujemy tutaj w zwykłej obsłudze komend na głównym wątku Spigot. Nie uruchamiaj ich w samodzielnych wątkach. Scheduler omówimy w lekcji 22.

## 11. Łączymy podróże z pluginem

W klasie Powitanie.kt, w onEnable, obok tworzenia menu dodaj:

```kotlin
val menu = PowitanieMenu(this)
val podroze = Podroze(this)
```

Zastąp tworzenie executora:

```kotlin
val obsluga = PowitanieCommand(this, menu, podroze)
```

Nie twórz Podroze przy każdym poleceniu. W przeciwnym razie obiekt miałby za każdym razem nowe, puste mapy. Jedna instancja działa przez cały czas włączenia pluginu.

Uzupełnij konstruktor klasy PowitanieCommand:

```kotlin
class PowitanieCommand(
    private val plugin: Powitanie,
    private val menu: PowitanieMenu,
    private val podroze: Podroze
) : CommandExecutor, TabCompleter
```

Dodaj poniższą gałąź do istniejącego when w metodzie onCommand, przed gałęzią reload:

```kotlin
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
```

Pierwszy warunek w onCommand z poprzedniej lekcji nadal sprawdza powitanie.uzyj. Dla podróży dodatkowo sprawdzamy liczbę argumentów i typ nadawcy. Args[1] odczytujemy tylko w gałęziach wymagających dwóch argumentów.

Dostęp do ustawwarp sprawdzamy przed wykonaniem metody. Pozostałe polecenia podróży nie wymagają OP. W konsoli nie znamy pozycji gracza, dlatego wszystkie siedem podkomend przy prawidłowych argumentach zwraca informację, że działa tylko w grze.

W metodzie pokazPomoc dodaj wewnątrz istniejącego if (sender is Player):

```kotlin
            sender.sendMessage(plugin.message("help-position", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-block", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-spawn", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-sethome", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-home", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-warp", mapOf("label" to label)))
            if (sender.hasPermission("powitanie.ustawwarp")) {
                sender.sendMessage(plugin.message("help-setwarp", mapOf("label" to label)))
            }
```

W metodzie onTabComplete, wewnątrz warunku dla gracza przy pierwszym argumencie, dodaj:

```kotlin
opcje.addAll(listOf("pozycja", "blok", "spawn", "ustawdom", "dom", "warp"))
if (sender.hasPermission("powitanie.ustawwarp")) opcje.add("ustawwarp")
```

Na końcu onTabComplete, przed ostatnim return emptyList(), wstaw:

```kotlin
if (args.size == 2 && sender is Player &&
    args[0].equals("warp", ignoreCase = true)
) {
    return podroze.podpowiedziWarpow(args[1])
}
```

Gracz wpisujący /pw warp r otrzyma podpowiedź rynek, jeżeli taki warp już zapisano. Nie podpowiadamy prywatnych domów ani nie pokazujemy zwykłym graczom ustawwarp. Nadal kontrolujemy uprawnienia podczas wykonywania komendy.

## 12. Konfiguracja i uprawnienia

W plugin.yml zmień version na 1.5.0. W istniejącej sekcji permissions dopisz:

```yaml
  powitanie.ustawwarp:
    description: Tworzenie i aktualizacja publicznych warpow
    default: op
```

Nie twórz kolejnej sekcji permissions. Główna komenda i alias pw pozostają bez zmian. Uprawnienie powitanie.ustawwarp domyślnie otrzymują operatorzy, ale można nadać je osobnej randze.

Do istniejącej sekcji messages w config.yml dopisz:

```yaml
  # Podroze - lekcja 21
  position: "{prefix}&7Swiat: &f{world}&7 | X: &f{x}&7 Y: &f{y}&7 Z: &f{z}"
  block-below: "{prefix}&7Blok ponizej: &f{material}"
  block-unavailable: "{prefix}&cNie mozna odczytac bloku ponizej."
  travel-unsafe: "{prefix}&cCel niedostepny lub nie spelnia warunkow bezpieczenstwa."
  travel-success: "{prefix}&aTeleportacja wykonana."
  travel-failed: "{prefix}&cSerwer nie wykonal teleportacji."
  home-saved: "{prefix}&aZapisano dom w pamieci."
  home-missing: "{prefix}&cNie masz zapisanego domu. Uzyj /powitanie ustawdom."
  warp-invalid: "{prefix}&cNazwa warpa: od 1 do 24 znakow a-z, 0-9, _ lub -."
  warp-saved: "{prefix}&aZapisano publiczny warp {name} w pamieci."
  warp-missing: "{prefix}&cNie istnieje warp {name}."
  help-position: "&7/{label} pozycja &8- &fwspolrzedne bloku"
  help-block: "&7/{label} blok &8- &fmaterial pod stopami"
  help-spawn: "&7/{label} spawn &8- &fspawn aktualnego swiata"
  help-sethome: "&7/{label} ustawdom &8- &fzapisuje dom"
  help-home: "&7/{label} dom &8- &fteleportuje do domu"
  help-setwarp: "&7/{label} ustawwarp <nazwa> &8- &fzapisuje publiczny warp"
  help-warp: "&7/{label} warp <nazwa> &8- &fteleportuje do warpa"
```

Zachowaj wcześniejsze wiadomości. W rzeczywistym pliku plugins/Powitanie/config.yml możesz dopisać nowe wpisy do istniejącej sekcji messages, jeśli chcesz edytować ich treść. Wartości domyślne pozostają dostępne z JAR-a, ale saveDefaultConfig nie nadpisze istniejącego pliku.

## 13. Kompletna wersja projektu

Nowa struktura:

```text
src/main/
├── kotlin/pl/nauka/powitanie/
│   ├── Powitanie.kt
│   ├── PowitanieCommand.kt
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

Poniżej pełne wersje zmodyfikowanych klas i pliku metadanych. Klasę Podroze znajdziesz w sekcji 10. Pozostałe listenery i klasy GUI pozostają dokładnie takie jak w lekcji 20.

### Powitanie.kt

```kotlin
package pl.nauka.powitanie

import org.bukkit.ChatColor
import org.bukkit.plugin.java.JavaPlugin

class Powitanie : JavaPlugin() {
    override fun onEnable() {
        saveDefaultConfig()
        val menu = PowitanieMenu(this)
        val podroze = Podroze(this)

        val komenda = checkNotNull(getCommand("powitanie")) {
            "Brak komendy powitanie w plugin.yml"
        }
        val obsluga = PowitanieCommand(this, menu, podroze)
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
    private val menu: PowitanieMenu,
    private val podroze: Podroze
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
            sender.sendMessage(plugin.message("help-position", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-block", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-spawn", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-sethome", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-home", mapOf("label" to label)))
            sender.sendMessage(plugin.message("help-warp", mapOf("label" to label)))
            if (sender.hasPermission("powitanie.ustawwarp")) {
                sender.sendMessage(plugin.message("help-setwarp", mapOf("label" to label)))
            }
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
                opcje.addAll(listOf("pozycja", "blok", "spawn", "ustawdom", "dom", "warp"))
                if (sender.hasPermission("powitanie.ustawwarp")) opcje.add("ustawwarp")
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
        if (args.size == 2 && sender is Player &&
            args[0].equals("warp", ignoreCase = true)
        ) {
            return podroze.podpowiedziWarpow(args[1])
        }
        return emptyList()
    }
}
```

### plugin.yml

```yaml
name: Powitanie
version: '1.5.0'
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
```

Pełny config.yml oraz wszystkie źródła: [projekt ZIP (21_powitanie.zip)](../projekty/21_powitanie.zip). Jest to komplet źródeł do istniejącego projektu Gradle, a nie osobny gotowy Wrapper lub plik JAR. Zaktualizuj version w build.gradle.kts do 1.5.0 i pozostaw wcześniejsze zależności.

## 14. Budujemy i sprawdzamy działanie

W katalogu projektu uruchom:

```bash
./gradlew clean build
```

Windows:

```powershell
.\gradlew.bat clean build
```

Zatrzymaj lokalny serwer poleceniem stop. Wymień poprzedni JAR na Powitanie-1.5.0-all.jar i uruchom serwer. Nie pozostawiaj dwóch wersji pluginu jednocześnie.

Przygotuj płaskie, spokojne miejsce testowe z kamienia lub trawy, z co najmniej dwoma blokami wolnej przestrzeni nad nim. Testuj w survivalu. Nie wybieraj miejsc nad przepaścią i nie wchodź do lawy w celu sprawdzenia odmowy.

### Próba A — współrzędne

Stań na pełnym bloku, sprawdź pozycję klawiszem F3, a następnie wpisz /pw pozycja. Współrzędne blokowe powinny odpowiadać położeniu stóp, a nie głowy. Wpisz /pw blok. Na kamiennym podłożu oczekujemy:

```text
[Powitanie] Blok ponizej: STONE
```

Przejdź do ujemnego X i sprawdź, czy wartość nie jest obcinana w kierunku zera.

### Próba B — dom i brak zapisu

Wpisz /pw dom przed pierwszym zapisem. Oczekujemy informacji o braku domu. Następnie stań na poprawnej powierzchni, wpisz /pw ustawdom, odejdź kilka bloków (pozostań blisko, aby chunk był załadowany) i wpisz /pw dom. Powinno Cię przenieść na środek zapisanego bloku. Powtórz z nowym miejscem: stary dom zostanie zastąpiony.

### Próba C — zmiana terenu

Zapisz dom na kamiennej platformie. Odejdź i postaw w miejscu stóp zapisanego punktu zwykły blok. Wpisz /pw dom. Plugin powinien odmówić i nie teleportować Cię do ściany. Usuń przeszkodę, upewnij się, że podłoże nadal jest kamienne, i spróbuj ponownie.

Przy próbie zapisania punktu w nieprawidłowym miejscu wcześniejszy dom ma pozostać bez zmian. Możesz to przetestować, stojąc na pełnym bloku spoza listy, np. na bloku złota.

### Próba D — publiczny warp

Jako operator stań na przygotowanej powierzchni i wpisz /pw ustawwarp Rynek. Odejdź kilka bloków. Wpisz /pw warp rynek. Sprawdź też wielką literę, podpowiedzi po wpisaniu /pw warp r, brakujący warp oraz błędną nazwę Rynek!.

Wpisanie /pw ustawwarp rynek w nowym poprawnym miejscu aktualizuje ten sam punkt. Nie tworzy drugiego warpa o tej samej nazwie.

### Próba E — uprawnienia

Na lokalnym serwerze zanotuj swój pierwotny status operatora. Jeżeli masz OP, użyj deop TWÓJ_NICK w konsoli. Upewnij się, że nie masz dodatkowego uprawnienia powitanie.ustawwarp. Spróbuj utworzyć warp. Oczekujemy odmowy oraz braku ustawwarp w podpowiedziach. Istniejący warp nadal powinien działać. Domy i informacje o pozycji powinny być dostępne.

Przywróć pierwotny status po teście. Sprawdź w konsoli także powitanie pozycja i powitanie warp rynek. Oczekujemy komunikatu o konieczności wykonania polecenia w grze, o ile konsola ma podstawowe uprawnienie.

### Próba F — spawn i niezaładowany chunk

W świecie z płaskim, prawidłowym spawnem spróbuj /pw spawn. Jeśli spawn nie spełnia naszego warunku albo jego chunk nie jest załadowany, otrzymasz odmowę — to zamierzone.

Aby przetestować niezaładowany chunk, zapisz warp poza obszarem stale załadowanym, odejdź odpowiednio daleko i upewnij się przy użyciu narzędzi administracyjnych, że docelowy chunk nie jest załadowany. Nie wymuszaj wyładowania chunków zajętych przez graczy. Polecenie warp powinno odmówić zamiast wymuszać ładowanie. Jeżeli chunk nadal pozostaje załadowany, ten przypadek nie został jeszcze przetestowany.

### Próba G — pamięć i regresja

Zapisz dom i warp. Wykonaj /pw reload jako operator lub z konsoli. Punkty nadal istnieją. Zrestartuj serwer. Punkty znikają, ponieważ nie zapisaliśmy ich na dysku.

Na koniec sprawdź wszystkie funkcje wcześniejszych lekcji: wejście, wyjście, ochronę złota, menu, informacje, witaj i reload. Zmiana ma tylko rozszerzać plugin.

## 15. Typowe błędy

| Objaw | Co sprawdzić? |
|---|---|
| Unresolved reference: Location | Import org.bukkit.Location i zależność Spigot API. |
| Pozycja przy ujemnym X jest błędna | Użyj blockX zamiast x.toInt(). |
| Blok pod stopami to AIR | Być może gracz leci, stoi na krawędzi albo jest w wodzie. |
| Dom zawsze znika natychmiast | Czy nie tworzysz nowej instancji Podroze dla każdej komendy? |
| Warp działa tylko z jedną wielkością liter | Normalizuj nazwy przy zapisie i odczycie. |
| Cel niedostępny | Sprawdź podłoże, powietrze, wysokość, border, świat i chunk. |
| Teleportacja nie została wykonana | Inny plugin mógł odmówić; sprawdź wynik teleport(). |
| Zwykły gracz tworzy warp | Sprawdź hasPermission i testuj bez OP. |
| Brak nowych tekstów | Sprawdź sekcję messages i poprawność YAML. |
| Domy znikają po restarcie | To ograniczenie tej lekcji, a nie błąd mapy. |

Nie rozwiązuj problemów z bezpieczeństwem przez usunięcie walidacji celu.

## 16. Zadania do samodzielnego wykonania

Wszystkie zadania wykonuj w kopii działającej wersji 1.5.0. Zadania 1–7 ćwiczą pojedyncze elementy, a zadanie 8 je łączy.

### Zadanie 1 — kierunek patrzenia (łatwe)

Do wyniku pozycja dodaj yaw oraz pitch. Pobierz je z tej samej lokalizacji i wyświetl z pomocą komunikatu w YAML.

### Zadanie 2 — współrzędne ujemne (łatwe)

Przewidź wynik przed uruchomieniem:

```kotlin
import kotlin.math.floor

fun main() {
    val x = -16.7
    println(x.toInt())
    println(floor(x).toInt())
    println(Math.floorDiv(floor(x).toInt(), 16))
}
```

### Zadanie 3 — bezpieczne podłoże (łatwe)

Dodaj Material.BRICKS do listy dozwolonych podłoży. Sprawdź dom na cegłach oraz odmowę na bloku spoza listy. Nie usuwaj kontroli powietrza.

### Zadanie 4 — dodatkowy odczyt (średnie)

W komendzie blok pokaż także materiał bloku zawierającego stopy. Pamiętaj, że oba Y muszą mieścić się w granicach świata. Wykorzystaj konfigurację komunikatów.

### Zadanie 5 — usuwanie domu (średnie)

Dodaj /pw usundom. Usuń tylko dom nadawcy, korzystając z jego UUID. Zwróć osobny komunikat, gdy domu nie było. Dodaj pomoc, podpowiedź i sprawdzenie argumentów oraz typu nadawcy.

### Zadanie 6 — lista warpów (średnie)

Dodaj /pw warpy. Wyświetl posortowane nazwy publicznych warpów lub komunikat o pustej liście. Nie udostępniaj na zewnątrz modyfikowalnej mapy.

### Zadanie 7 — usuwanie warpa (trudniejsze)

Dodaj `/pw usunwarp <nazwa>`. Wymagaj powitanie.ustawwarp, normalizuj i waliduj nazwę tak jak przy zapisie, obsłuż brak warpa. Dodaj podpowiedzi nazw tylko uprawnionym graczom.

### Zadanie 8 — zaliczenie: system podróży 1.5.1

Połącz zadania 1, 3, 5, 6 i 7. Zachowaj wszystkie wcześniejsze funkcje, komunikaty w YAML i wspólną kontrolę teleportacji. Wykonaj próby z dwoma graczami, jeśli masz możliwość: ich domy muszą być niezależne, a warp publiczny. Sprawdź również brak uprawnienia, niewłaściwą nazwę, usunięcie punktu i niebezpieczny cel.

Jeśli masz tylko jedno konto, wykonaj próby kolejno i zaznacz, że niezależność dwóch kont nie została przetestowana. Zmień wersję w obu plikach. Zapisz wyniki i kod w Git.

## 17. Mini-test

1. Czym różnią się World i Location?
2. Jakie informacje oprócz współrzędnych przechowuje Location?
3. Ile wynosi blockX dla pozycji x = -0.2?
4. Dlaczego podczas add warto czasem wykonać clone?
5. Dlaczego blok pod stopami nie musi być tym samym co location.block?
6. Co oznaczają minHeight i maxHeight?
7. Jak duża jest podstawa chunka i dlaczego używamy floorDiv?
8. Co oznacza false zwrócone przez teleport?
9. Dlaczego przed teleportacją sprawdzamy zarówno podłoże, jak i przestrzeń nad nim?
10. Dlaczego domy są indeksowane po UUID, a warpy po nazwie?
11. Czy PDC z poprzedniej lekcji jest konieczny do zapisu domów w tej mapie?
12. Co stanie się z domem po reload konfiguracji, a co po restarcie?

---

## 18. Odpowiedzi i przykładowe rozwiązania

### Zadanie 1 — kierunek

W sekcji messages dopisz:

```yaml
  direction: "{prefix}&7Yaw: &f{yaw}&7 Pitch: &f{pitch}"
```

W pokazPozycje dodaj po dotychczasowym komunikacie:

```kotlin
player.sendMessage(
    plugin.message("direction", mapOf("yaw" to l.yaw.toString(), "pitch" to l.pitch.toString()))
)
```

### Zadanie 2 — współrzędne ujemne

```text
-16
-17
-2
```

Pierwszy wynik to obcięcie części ułamkowej. Drugi to zaokrąglenie w dół, trzeci to indeks chunka.

### Zadanie 3 — podłoże

Do setOf w klasie Podroze dopisz po przecinku Material.BRICKS. Pozostałe warunki bezpiecznyCel pozostają bez zmian.

### Zadanie 4 — odczyt bloku

W pokazBlok po istniejącym warunku sprawdź również Y stóp, a następnie pobierz materiał:

```kotlin
if (l.blockY !in world.minHeight until world.maxHeight) return
val stopy = world.getBlockAt(l.blockX, l.blockY, l.blockZ)
player.sendMessage(plugin.message("block-feet", mapOf("material" to stopy.type.name)))
```

Dopisz do messages:

```yaml
  block-feet: "{prefix}&7Blok na wysokosci stop: &f{material}"
```

### Zadanie 5 — usuwanie domu

W klasie Podroze dodaj metodę:

```kotlin
fun usunDom(player: Player) {
    val usuniety = domy.remove(player.uniqueId)
    val key = if (usuniety == null) "home-missing" else "home-removed"
    player.sendMessage(plugin.message(key))
}
```

Dopisz do istniejącej sekcji messages klucze home-removed oraz help-delhome. Wartość home-removed może brzmieć "{prefix}&aUsunieto dom.", a help-delhome — "&7/{label} usundom &8- &fusuwa dom". Home-missing już istnieje.

W PowitanieCommand dopisz "usundom" do wspólnej gałęzi poleceń, a do wewnętrznego when dodaj "usundom" -> podroze.usunDom(sender). Liczba argumentów pozostaje 1. Dodaj wpis do pomocy i opcji TAB gracza, tak jak dla dom.

### Zadanie 6 — lista warpów

```kotlin
fun pokazWarpy(player: Player) {
    val nazwy = warpy.keys.sorted()
    if (nazwy.isEmpty()) {
        player.sendMessage(plugin.message("warps-empty"))
        return
    }
    player.sendMessage(plugin.message("warps-list", mapOf("names" to nazwy.joinToString(", "))))
}
```

Dodaj do messages:

```yaml
  warps-empty: "{prefix}&7Brak warpow."
  warps-list: "{prefix}&7Warpy: &f{names}"
```

Podłącz metodę analogicznie do dom, ale pod nazwą warpy. Dodaj help-warps do konfiguracji, wpis do pomocy i podpowiedź w pierwszym argumencie. Metoda tworzy posortowaną listę nazw, nie ujawnia mapy.

### Zadanie 7 — usuwanie warpa

```kotlin
fun usunWarp(player: Player, rawName: String) {
    val name = rawName.lowercase()
    if (!nazwaWarpa.matches(name)) {
        player.sendMessage(plugin.message("warp-invalid"))
        return
    }
    val usuniety = warpy.remove(name)
    val key = if (usuniety == null) "warp-missing" else "warp-removed"
    player.sendMessage(plugin.message(key, mapOf("name" to name)))
}
```

Dodaj komunikaty warp-removed oraz help-delwarp. Wartość warp-removed: "{prefix}&aUsunieto warp {name}.". Dopisz usunwarp do wspólnej gałęzi poleceń i zmień obliczenie wymagane tak, aby usunwarp wymagał dwóch argumentów. Rozszerz warunek uprawnień na obie administracyjne operacje: ustawwarp i usunwarp. W wewnętrznym when wywołaj podroze.usunWarp(sender, args[1]).

W pomoc i TAB dodaj usunwarp tylko w warunku hasPermission("powitanie.ustawwarp"). Dla drugiego argumentu rozszerz warunek z lekcji:

```kotlin
if (args.size == 2 && sender is Player && (
        args[0].equals("warp", ignoreCase = true) ||
        (args[0].equals("usunwarp", ignoreCase = true) &&
            sender.hasPermission("powitanie.ustawwarp"))
    )
) {
    return podroze.podpowiedziWarpow(args[1])
}
```

### Zadanie 8 — kryteria zaliczenia

Wersja 1.5.1 ma przejść próby z rozdziału 14 oraz pokazać kierunek, pozwalać na ceglane podłoże, wyświetlać warpy i usuwać wyłącznie wskazane punkty. Po usunięciu domu polecenie dom ma zgłaszać brak zapisu. Po usunięciu warpa ma zniknąć z listy i podpowiedzi. Nieudana próba usunięcia nie może naruszyć innych punktów. Przejrzyj kod i upewnij się, że żadna komenda nie omija teleportuj.

### Mini-test — odpowiedzi

1. World reprezentuje świat, Location konkretną pozycję w świecie.
2. Yaw i pitch, czyli kierunek patrzenia.
3. -1.
4. Add zmienia obiekt. Clone pozwala zmodyfikować kopię.
5. Location opisuje pozycję stóp; podłoże zwykle znajduje się poziom niżej.
6. MinHeight jest włączoną dolną granicą, maxHeight wyłączoną górną granicą.
7. 16 × 16 bloków; floorDiv poprawnie przypisuje ujemne współrzędne.
8. Operacja nie została wykonana.
9. Aby uniknąć prostych przypadków upadku, cieczy lub pojawienia się w bloku.
10. UUID identyfikuje gracza, nazwa identyfikuje publiczny punkt.
11. Nie. Używamy map w pamięci, a nie danych przedmiotu.
12. Reload zachowuje mapy, restart usuwa niezapisane punkty.

---

## 19. Podsumowanie

Potrafisz odczytywać świat, współrzędne i bloki oraz tworzyć i kopiować lokalizacje. Rozumiesz, dlaczego samo wywołanie teleport nie wystarczy. Zbudowałaś wspólną kontrolę celu, własny dom i publiczne warpy, zachowując konfigurację oraz uprawnienia z poprzednich lekcji.

Zapisz kod:

```bash
git status
git add src build.gradle.kts
git commit -m "Dodaj system podrozy Powitanie"
```

Nie dodawaj katalogu serwera, światów ani wygenerowanych JAR-ów. Kod referencyjny: [Powitanie 1.5.0 (ZIP)](../projekty/21_powitanie.zip).

## Dokumentacja

- [Spigot API — Location](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/Location.html)
- [Spigot API — World](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/World.html)
- [Spigot API — Block](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/block/Block.html)
- [Spigot API — WorldBorder](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/WorldBorder.html)
- [Spigot API — Entity.teleport](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/entity/Entity.html)
- [Wspólne API w wersji 1.21.11 — World (Paper Javadocs)](https://jd.papermc.io/paper/1.21.11/org/bukkit/World.html) — pomocniczo, bez korzystania z metod specyficznych dla Paper.

Lekcja zachowuje docelowe Spigot 1.21.11 i JDK 21. Aktualna dokumentacja Spigot może opisywać nowsze wydanie. Nie wykonano pełnej kompilacji przeciwko Spigot API 1.21.11 ani prób w grze. Wyniki w sekcji testów są oczekiwaniami do weryfikacji na serwerze lokalnym.

**Następna: Poziom IV — Lekcja 6 (22) — Scheduler, wydajność i wątki.**

Poznamy ticki, zadania opóźnione i cykliczne, główny wątek serwera, podział pracy oraz podstawowe zasady bezpiecznego wykonywania operacji I/O.
