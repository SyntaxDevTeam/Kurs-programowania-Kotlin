# Poziom V — Lekcja 2 (26) — Komunikaty nowej generacji

**Poziom:** V — Przejście na Paper i bardziej zaawansowane pluginy  
**Lekcja:** 2 z 7 w Poziomie V (26 z 36 w całym kursie)  
**Temat:** Adventure, komponenty tekstowe, MiniMessage i bezpieczne wstawianie danych gracza  
**Czas:** 90–120 minut, w tym próby na serwerze  
**Potrzebujesz:** IntelliJ IDEA, JDK 21, Wrapper Gradle 9.3.0, Paper 1.21.11, klient gry, konto gracza i dostęp do konsoli  
**Wymagana wiedza:** mapy, funkcje, konfiguracja YAML, komendy i projekt SimpleWarpX z lekcji 25

## 1. Kto wybiera kolor wiadomości?

Wpisujesz na serwerze `/swx sklep`. Taka podkomenda nie istnieje. Dotąd plugin odpowiadał tylko „Użyj /swx help”. Przydałoby się zobaczyć, w którym miejscu popełniłaś błąd. Chcesz więc otrzymać taką odpowiedź.

```text
[SimpleWarpX] Nieznana podkomenda: sklep. Użyj /swx help.
```

Administrator wybiera czerwony kolor błędu i żółty kolor wskazówki. A teraz wpisz zamiast słowa `sklep` tekst `<green>TEST</green>`. Czy gracz powinien móc zmienić kolor fragmentu odpowiedzi serwera?

W **SimpleWarpX 1.2.0** pokażemy dokładnie to, co wpisał, razem z nawiasami. Na tym jednym przykładzie nauczysz się tworzyć komponenty, czytać szablony MiniMessage, oddzielać formatowanie od danych i przenosić ustawienia starszej instalacji. Na końcu sprawdzisz też, czy po zmianach nadal działają warpy.

## 2. Co tak naprawdę wysyłasz graczowi?

Zacznij od kartki. Napisz na niej „Cel: rynek”. Podkreśl tylko nazwę miejsca. Gdy przepiszesz te dwa słowa do zwykłego ciągu znaków, zachowasz treść. Gdzie zapisać informację o podkreśleniu?

**Adventure** to zestaw narzędzi do komunikacji z odbiorcami. W Paper możesz używać go bezpośrednio. **Komponent** (`Component`) opisuje treść wraz ze stylem. Może zawierać kolejne komponenty. Każdy z nich może mieć własny kolor, pogrubienie lub informację o tym, co wyświetlić po najechaniu kursorem.

Zobacz, jak można wyobrazić sobie taką wiadomość w zwykłym Kotlinie. Najpierw uruchom program i przeczytaj każdą linię wyniku.

```kotlin-run
data class Fragment(val tekst: String, val kolor: String)

fun main() {
    val czesci = listOf(
        Fragment("Cel: ", "szary"),
        Fragment("rynek", "turkusowy")
    )
    for (czesc in czesci) {
        println("[${czesc.kolor}] ${czesc.tekst.trimEnd()}")
    }
    println(czesci.joinToString("") { it.tekst })
}
```

```text
[szary] Cel:
[turkusowy] rynek
Cel: rynek
```

`trimEnd()` usuwa końcową spację tylko przy wypisywaniu opisu fragmentu. W ostatnim wierszu korzystamy z oryginalnych tekstów. Usuń spację po dwukropku w pierwszym fragmencie i uruchom program ponownie. Widzisz, dlaczego na czacie czasem brakuje odstępu po prefiksie?

Ten model pokazuje dwa sąsiadujące fragmenty. Adventure pozwala również zagnieżdżać elementy. Dziecko może dziedziczyć styl rodzica, o ile nie określisz dla niego własnego ustawienia.

## 3. Pierwsza wiadomość na Paper

W projekcie z poprzedniej lekcji masz już `paper-api` jako `compileOnly`. Pozostaw tę zależność oraz dotychczasowe ustawienia Shadow. Paper dostarcza Adventure. Przykłady z tym API uruchamiaj w pluginie.

W `WarpCommand.kt` dodaj na czas próby dwa importy pod linią `package`.

```kotlin
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.NamedTextColor
```

Na początku funkcji `help`, przed pierwszym wywołaniem `plugin.tell`, wstaw trzy linie.

```kotlin
val etykieta = Component.text("Cel: ", NamedTextColor.GRAY)
val cel = Component.text("rynek", NamedTextColor.AQUA)
sender.sendMessage(etykieta.append(cel))
```

Zbuduj projekt i wymień JAR zgodnie z punktem 10. Po `/swx help` nad pomocą powinnaś zobaczyć szarą etykietę i turkusową nazwę. To przykład ze stałą nazwą. Nie wymaga zapisanego warpa.

`CommandSender` reprezentuje nadawcę komendy. W Paper pełni również rolę odbiorcy wiadomości Adventure, czyli `Audience`. W tym miejscu wiadomość możesz wysłać graczowi lub konsoli. Wygląd tekstu w konsoli zależy od terminala.

**Komponenty są niemutowalne.** Sprawdź, co się stanie, gdy ostatnią linię zastąpisz tymi dwiema.

```kotlin
etykieta.append(cel)
sender.sendMessage(etykieta)
```

Zobaczysz jedynie etykietę. Funkcja `append` zwróciła nowy komponent, a Ty wysłałaś poprzedni. Zachowaj wynik w zmiennej albo przekaż go bezpośrednio do `sendMessage`. Po próbie usuń tymczasowe linie i oba importy z `WarpCommand.kt`.

## 4. MiniMessage — zapis stylu w pliku

Administrator chce jutro zmienić kolor nazwy celu. Gdy kolor zapiszesz w Kotlinie, każda taka zmiana wymaga ponownego zbudowania pluginu. **MiniMessage** pozwala opisać komponent tekstem w konfiguracji.

```text
<gray>Cel: </gray><aqua>rynek</aqua>
```

Znacznik `<aqua>` rozpoczyna turkusowy fragment, a `</aqua>` go kończy. Gdy zagnieżdżasz style, zamykaj najpierw ten otwarty ostatnio.

```text
<yellow>Cel: <bold>rynek</bold>. Poczekaj.</yellow>
```

Cała linia jest żółta. Pogrubiona jest tylko nazwa. Zwróć uwagę, po której stronie `</bold>` znajduje się kropka.

```kotlin
val mini = MiniMessage.miniMessage()
val opis = mini.deserialize("<yellow>Cel: <bold>rynek</bold>. Poczekaj.</yellow>")
sender.sendMessage(opis)
```

`deserialize` odczytuje opis i buduje komponent. W drugą stronę działa `serialize`. Równoważny zapis po takiej operacji może mieć inne znaczniki. Samo przekazanie szablonu do `Component.text` pozostawi znaczniki widoczne.

| Dawny zapis | Nowy zapis | Co zobaczysz |
|---|---|---|
| `&cBłąd` | `<red>Błąd</red>` | Czerwony napis |
| `&aGotowe` | `<green>Gotowe</green>` | Zielony napis |
| `&eCzekaj` | `<yellow>Czekaj</yellow>` | Żółty napis |
| `&bRynek` | `<aqua>Rynek</aqua>` | Turkusowy napis |
| `&lStart&r` | `<bold>Start</bold>` | Pogrubiony fragment w zwykłym otoczeniu |

Domyślny parser MiniMessage toleruje wiele pomyłek. Brak wyjątku w konsoli nie dowodzi, że wszystkie style zostały zamknięte poprawnie. Przyjrzyj się również tekstowi po wyróżnionym słowie.

## 5. Dlaczego zwykłe replace może zmienić sens wiadomości?

W lekcji 25 funkcja `tell` zastępowała `{name}` tekstem i tłumaczyła kody kolorów. Spróbuj przewidzieć, co otrzymałby parser, gdybyśmy zachowały tę kolejność.

```kotlin-run
fun main() {
    val szablon = "<red>Nieznana podkomenda: {input}.</red>"
    val wpis = "<green>TEST</green>"
    println(szablon.replace("{input}", wpis))
    println(wpis)
}
```

```text
<red>Nieznana podkomenda: <green>TEST</green>.</red>
<green>TEST</green>
```

Program tylko wypisał dwa ciągi znaków. W pierwszym wierszu spróbuj wskazać, które znaczniki dodała administratorka, a które wpisał gracz. Znasz odpowiedź, bo widziałaś kod. Parser dostanie jedną całość. Jeśli przekażesz mu pierwszy wiersz, potraktuje zielony fragment jak część szablonu.

W MiniMessage możesz przekazać oddzielnie szablon i regułę wypełnienia danego miejsca. Taką regułę nazywamy **resolverem**. Nazwa w nawiasach ostrych wskazuje miejsce wstawienia wartości.

```kotlin
val wpis = "<green>TEST</green>"
val wynik = mini.deserialize(
    "<red>Nieznana podkomenda: <input>.</red>",
    Placeholder.unparsed("input", wpis)
)
sender.sendMessage(wynik)
```

W wiadomości zobaczysz dosłowne `<green>TEST</green>` w czerwonym otoczeniu. `unparsed` wstawia zawartość jako tekst. Nazwę `input` w kodzie zapisujesz bez nawiasów ostrych.

| Źródło | Jak je traktujemy |
|---|---|
| Szablon administratora | `mini.deserialize` odczytuje dozwolone przez parser znaczniki |
| Gotowy, sformatowany prefiks | `Placeholder.component` wstawia komponent |
| Dane z argumentu, nazwa, lista, czas | `Placeholder.unparsed` wstawia dosłowną wartość |
| Zaufany fragment składni | `Placeholder.parsed` pozwala interpretować znaczniki i wpływać na dalszy tekst. W tym projekcie go nie potrzebujemy |

Dostęp do edycji szablonów pozostaw zaufanej administracji. Samo `unparsed` nie ogranicza długości wpisu, nie przyznaje uprawnień i nie sprawdza poprawności nazwy. Funkcja `warpName` nadal wymaga od 1 do 24 znaków po zamianie liter na małe. Dlatego próbę ze znacznikami wykonamy na nieznanej podkomendzie. Przy `/swx set` walidacja nazwy wcześniej odrzuciłaby nawiasy.

## 6. Przygotowanie SimpleWarpX 1.2.0

Zrób kopię projektu 1.1.0 i pracuj w osobnym katalogu. Zatrzymaj serwer testowy, zachowaj dotychczasowy JAR i kopię katalogu `plugins/SimpleWarpX/`. Zanotuj listę warpów oraz czas odliczania przed zmianą. Jeśli zaczynasz od gotowego projektu 1.2.0, możesz od razu porównać pliki i przejść do instalacji.

1. W `build.gradle.kts` ustaw `version = "1.2.0"`.
2. W `src/main/resources/plugin.yml` wpisz `version: '1.2.0'`. Zachowaj `api-version: '1.21.11'`.
3. Kod znajdziesz w `src/main/kotlin/pl/nauka/simplewarpx/`. Zmienimy klasę główną i jedną gałąź obsługi komendy.
4. Zachowaj Kotlin 2.3.20, Shadow 9.3.0 i narzędzia JDK 21 z poprzedniego projektu.

## 7. Jedno miejsce do budowania odpowiedzi

Otwórz `SimpleWarpX.kt`. Usuń import `org.bukkit.ChatColor`. Poniżej znajdziesz kompletny plik, żebyś mogła sprawdzić, gdzie umieścić nowe pole i funkcję.

```kotlin
package pl.nauka.simplewarpx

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
        server.pluginManager.registerEvents(WarpListener(loaded), this)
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

Prześledź wywołanie dla odliczania. W `WarpService.go` masz już ten kod.

```kotlin
plugin.tell(player, "waiting", mapOf("name" to name, "seconds" to seconds.toString()))
```

1. `key` ma wartość `waiting`. W konfiguracji odczytujemy `messages-mm.waiting`. Gdy klucza nie ma ani w pliku, ani w wartościach domyślnych, odbiorca dostaje prostą informację diagnostyczną.
2. Prefiks odczytujemy osobno. Dzięki temu kolor ostatniej litery prefiksu nie przechodzi na resztę komunikatu. Prefiks powinien być kompletnym fragmentem bez własnych pól dynamicznych.
3. `TagResolver.builder()` rozpoczyna zbieranie reguł. Pierwsza z nich przypisuje gotowy komponent do `<prefix>`.
4. Pętla dodaje reguły dla `name` oraz `seconds`. Nazwy pól wybiera kod pluginu. Gracz dostarcza wyłącznie wartość. Klucz `prefix` rezerwujemy dla prefiksu.
5. `build()` kończy tworzenie zestawu reguł. Parser czyta szablon, a wynik trafia do odbiorcy.

Przy wiadomości `moved` nie przekazujesz mapy. Kotlin użyje domyślnej pustej mapy, pętla nie wykona ani jednego obrotu, a prefiks nadal będzie dostępny. Obiekt MiniMessage tworzymy raz. Teksty pobieramy przy każdym wywołaniu, aby po przeładowaniu zobaczyć zmiany.

## 8. Jak pokazać błędny wpis gracza?

W `WarpCommand.kt` znajdź `when (sub)` w `onCommand`. Zamień wyłącznie jego końcowe `else -> return usage(sender)` na poniższą gałąź.

```kotlin
else -> plugin.tell(sender, "unknown", mapOf("input" to args[0].take(48)))
```

Dlaczego `args[0]` jest tutaj dostępne? Gdy tablica jest pusta, wyrażenie `args.firstOrNull()?.lowercase() ?: "help"` wybiera pomoc. Do gałęzi `else` dochodzimy z nierozpoznanym argumentem. Do porównania używamy małych liter, a w odpowiedzi pokazujemy oryginalną pisownię. `take(48)` ogranicza długość cytowanego fragmentu.

Porównaj `/swx GO` i `/swx GOX`. Pierwszy zapis prowadzi do znanej podkomendy bez wymaganej nazwy. Drugi zawiera nieznaną podkomendę. Dzięki osobnym komunikatom od razu widzisz, co poprawić.

## 9. Nowa konfiguracja i zachowanie ustawień

Oto pełna zawartość `src/main/resources/config.yml`. Używamy nowej sekcji `messages-mm`, żeby stare wpisy z kolorami `&` nie trafiły przypadkiem do parsera MiniMessage.

```yaml
# Czas w sekundach przy 20 TPS. Zakres 1–30.
teleport-delay-seconds: 3

messages-mm:
  prefix: '<dark_gray>[<aqua>SimpleWarpX</aqua>]</dark_gray> '
  no-permission: '<prefix><red>Brak uprawnień.</red>'
  player-only: '<prefix><red>Tej komendy może użyć tylko gracz.</red>'
  usage: '<prefix><yellow>Użyj /swx help.</yellow>'
  unknown: '<prefix><red>Nieznana podkomenda: <input>.</red> <yellow>Użyj /swx help.</yellow>'
  invalid-name: '<prefix><red>Nazwa musi mieć od 1 do 24 znaków z zestawu a-z, 0-9, _ lub -.</red>'
  limit: '<prefix><red>Osiągnięto limit 128 warpów.</red>'
  unsafe: '<prefix><red>Cel jest niedostępny lub nie spełnia warunków bezpieczeństwa.</red>'
  missing: '<prefix><red>Warp <name> nie istnieje.</red>'
  saving: '<prefix><gray>Trwa zapis danych…</gray>'
  busy: '<prefix><yellow>Inny zapis w toku. Spróbuj ponownie.</yellow>'
  save-error: '<prefix><red>Zapis nie powiódł się. Sprawdź konsolę.</red>'
  saved: '<prefix><green>Zapisano warp <white><name></white>.</green>'
  deleted: '<prefix><green>Usunięto warp <name>.</green>'
  empty: '<prefix><gray>Nie ma żadnych warpów.</gray>'
  list: '<prefix><white>Warpy: <aqua><names></aqua></white>'
  waiting: '<prefix><yellow>Teleportacja do punktu <aqua><name></aqua> za około <seconds> s przy 20 TPS. Nie zmieniaj bloku.</yellow>'
  already-waiting: '<prefix><yellow>Masz już oczekującą teleportację.</yellow>'
  moved: '<prefix><red>Teleportacja anulowana z powodu ruchu lub innej teleportacji.</red>'
  changed: '<prefix><red>Warp został zmieniony lub usunięty. Spróbuj ponownie.</red>'
  cancelled: '<prefix><yellow>Anulowano teleportację.</yellow>'
  nothing-to-cancel: '<prefix><gray>Nie masz oczekującej teleportacji.</gray>'
  teleported: '<prefix><green>Teleportowano do warpa <name>.</green>'
  teleport-failed: '<prefix><red>Serwer nie wykonał teleportacji.</red>'
  reloaded: '<prefix><green>Przeładowano ustawienia.</green>'
  help-list: '<gray>/swx list</gray> — lista warpów'
  help-go: '<gray>/swx go [nazwa]</gray> — teleportacja'
  help-cancel: '<gray>/swx cancel</gray> — anulowanie teleportacji'
  help-set: '<gray>/swx set [nazwa]</gray> — utworzenie lub aktualizacja'
  help-delete: '<gray>/swx delete [nazwa]</gray> — usuwanie'
  help-reload: '<gray>/swx reload</gray> — przeładowanie ustawień'
```

Zwróć uwagę na spację przed końcowym apostrofem w prefiksie. W pomocy zapisujemy `[nazwa]` jako czytelne oznaczenie miejsca na argument. W poleceniu wpisujesz samą nazwę, na przykład `/swx go rynek`. Nie wpisuj nawiasów kwadratowych.

### Dwa pliki o tej samej nazwie

`src/main/resources/config.yml` trafia do JAR-a. `plugins/SimpleWarpX/config.yml` leży na serwerze i zawiera ustawienia konkretnej instalacji. `saveDefaultConfig()` tworzy plik przy pierwszym uruchomieniu, gdy pliku jeszcze nie ma. Istniejąca instalacja zachowuje własną konfigurację.

Na kopii starszej instalacji dopisz całą sekcję `messages-mm` na najwyższym poziomie. Pozostaw ustawione wcześniej `teleport-delay-seconds`. Jeżeli było tam 8, po migracji wciąż powinno być 8. Stare `prefix` i `messages` nie są już odczytywane przez `tell`. Możesz je usunąć po sprawdzeniu migracji i zachowaniu kopii. Pliku `warps.yml` nie zmieniaj.

Jeśli pominiesz nową sekcję, odczyt może zwrócić domyślne teksty z JAR-a. To wyjaśnia, dlaczego po aktualizacji widzisz działające wiadomości, choć nie znajdujesz ich we własnym pliku. Zmiana starego klucza `messages.waiting` nic wtedy nie da.

## 10. Budowanie i próby na serwerze

Otwórz katalog zawierający `settings.gradle.kts`. W IntelliJ IDEA ustaw Gradle JVM na JDK 21 i wybierz Wrapper projektu. Przy pierwszym pobieraniu zależności potrzebujesz dostępu do sieci.

Linux i macOS

```bash
./gradlew --version
./gradlew clean build
jar tf build/libs/SimpleWarpX-1.2.0-all.jar
```

Windows PowerShell

```powershell
.\gradlew.bat --version
.\gradlew.bat clean build
jar tf build/libs/SimpleWarpX-1.2.0-all.jar
```

Jeśli po rozpakowaniu na Linuksie brakuje prawa do wykonania, użyj `chmod +x gradlew`. Przy tymczasowej próbie z punktu 3 przed zmianą wersji JAR ma jeszcze numer 1.1.0.

Po `BUILD SUCCESSFUL` sprawdź obecność `plugin.yml`, `config.yml`, `pl/nauka/simplewarpx/SimpleWarpX.class` i `kotlin/Unit.class`. Na wyłączonym serwerze przenieś poprzedni JAR poza `plugins/`. Wstaw jeden plik z końcówką `-all.jar`. Uruchom serwer, w `logs/latest.log` sprawdź wersję pluginu i odszukaj `SimpleWarpX gotowy`. Porównaj liczbę warpów ze stanem sprzed migracji.

### Zgłoszenie, które możesz odtworzyć

1. Wpisz `/swx sklep`. Sprawdź, czy podano błędną podkomendę i wskazówkę.
2. Wpisz `/swx <green>TEST</green>`. Oczekujesz poniższej treści. Nawiasy mają być widoczne, a słowo TEST ma zachować kolor błędu.

```text
[SimpleWarpX] Nieznana podkomenda: <green>TEST</green>. Użyj /swx help.
```

3. Wpisz `/swx <prefix>`. Na początku pojawi się jeden sformatowany prefiks, w środku dosłowny napis `<prefix>`. To próba, czy wstawione dane są ponownie interpretowane.
4. Jako operatorka zapisz `rynek` na bezpiecznej platformie, jeśli jeszcze go nie masz. Poczekaj na potwierdzenie zapisu. Odejdź i wpisz `/swx go rynek`. Przy ustawieniu 3 zobaczysz poniższą zapowiedź.

```text
[SimpleWarpX] Teleportacja do punktu rynek za około 3 s przy 20 TPS. Nie zmieniaj bloku.
```

5. Powtórz próbę z obrotem głowy, a potem z przejściem na sąsiedni blok i powrotem. Obrót pozwala dokończyć teleportację, przejście przerywa ją od razu.
6. Zmień `messages-mm.prefix` w pliku serwera na `'<gold>[Warpy]</gold> '`. Jako operatorka wpisz `/swx reload`. Już potwierdzenie powinno mieć nowy prefiks. Po pełnym restarcie sprawdź `/swx list`.
7. Na zwykłym koncie sprawdź pomoc. W konsoli wykonaj `swx list` i `swx go rynek`. Konsola może wypisać listę, ale sama nie może się teleportować.

W załączonym samodzielnym projekcie znajdziesz `TESTY.md`. Przy każdej próbie zanotuj faktyczny wynik. Jeśli wycofujesz migrację, zatrzymaj serwer i przywróć razem poprzedni JAR i odpowiadający mu plik ustawień.

## 11. Gdy coś wygląda inaczej

| Objaw | Gdzie zajrzeć |
|---|---|
| Na czacie widzę `&c` | Odszukaj stary kod koloru w nowej sekcji. Przepisz go na znaczniki MiniMessage. |
| Widzę `<name>` w liście | Lista przekazuje pole `names`. Porównaj klucze mapy z szablonem. |
| TEST zrobił się zielony | Sprawdź, czy przed `deserialize` nie skleiłaś szablonu z argumentem i czy używasz `unparsed`. |
| Zmiana tekstu nie działa | Sprawdź katalog działającego serwera, sekcję `messages-mm` i wynik `/swx reload`. |
| Kolor obejmuje następne zdanie | Odszukaj brakujący znacznik zamykający lub niewłaściwą kolejność zamknięć. |
| Po zmianie YAML pojawiły się domyślne teksty | Sprawdź w logu pierwszą informację o błędzie konfiguracji. Porównaj wcięcia, apostrofy i położenie sekcji z kopią. |
| IDE nie rozpoznaje `MiniMessage` | Sprawdź importy, `paper-api` i wynik synchronizacji Gradle. |

Przy błędzie w Kotlinie popraw kod i ponownie zbuduj JAR. Przy zmianie treści w poprawnym pliku serwera wystarczy przeładować konfigurację pluginu. Jeśli próba się nie udała, zanotuj pierwszą zmianę, po której zachowanie odbiegło od oczekiwań.

## 12. Osiem zadań do samodzielnego wykonania

### Zadanie 1. Gdzie podziała się spacja?

Przewidź wynik i popraw go bez zmieniania imienia.

```kotlin
val prefiks = "[Warpy]"
val imie = "Ola"
println(prefiks + imie)
```

### Zadanie 2. Dwa kolory

Przepisz `&eCel: &brynek&e.` na MiniMessage. Żółte mają być etykieta i kropka, turkusowa tylko nazwa.

### Zadanie 3. Zaginiona nazwa

Wytłumacz wynik poniższego fragmentu i popraw go tak, aby wysłać całość.

```kotlin
val tekst = Component.text("Cel: ")
tekst.append(Component.text("rynek"))
sender.sendMessage(tekst)
```

### Zadanie 4. Jakie pola są dostępne?

Napisz samodzielny program w Kotlinie. Utwórz mapę z nazwą `rynek` i czasem `3`. Dla kluczy `name`, `seconds` i `names` wypisz wartość lub napis „brak”. Wyjaśnij ostatni wynik.

### Zadanie 5. Własny komunikat

Zmień `waiting` tak, aby tylko liczba sekund była pogrubiona, nazwa celu turkusowa, a prefiks pozostał na początku. Zachowaj ostrzeżenie o ruchu. Sprawdź Twoją wersję po przeładowaniu.

### Zadanie 6. Dosłowny wpis

Oceń poniższy fragment. Zmień go tak, żeby `<bold>Ola</bold>` pojawiło się w odpowiedzi razem ze znacznikami. Wymień dwa przypadki testowe.

```kotlin
val wpis = "<bold>Ola</bold>"
val wiadomosc = mini.deserialize("<yellow>Wpis: " + wpis + "</yellow>")
```

### Zadanie 7. Aktualizacja istniejącej instalacji

Administrator ma `teleport-delay-seconds: 8`, stary prefiks `&6[Port]&r ` i zapisany warp `port`. Opisz kolejność migracji oraz test, który odróżni jego konfigurację od wartości domyślnych.

### Zadanie 8. Mini-projekt — pomoc po błędzie

Rozbuduj wiadomość `unknown`. Po błędnym wpisie ma podpowiadać `/swx help` i `/swx list` w dwóch różnych kolorach. Zachowaj oryginalną pisownię wpisu i ochronę przed interpretacją znaczników. Nie zmieniaj uprawnień. Udokumentuj próbę z graczem, konsolą i po restarcie.

## 13. Mini-test

1. Co oprócz tekstu może zawierać komponent?
2. Co zwraca `append`?
3. Jaką rolę pełni `Audience`?
4. Co robi `deserialize`?
5. Czym różnią się `Component.text("<red>X</red>")` i `mini.deserialize("<red>X</red>")`?
6. Który rodzaj placeholdera wybierzesz dla gotowego prefiksu?
7. Jak wstawisz zwykły tekst użytkownika?
8. Dlaczego ograniczenie długości wpisu nie wystarcza do wyłączenia formatowania?
9. Jakie dwa pola dynamiczne obok prefiksu otrzymuje `waiting`?
10. Dlaczego testu z nawiasami nie wykonujemy przez `/swx set`?
11. Który plik edytujesz na działającym serwerze, aby zmienić prefiks?
12. Co trzeba zrobić po zmianie kodu funkcji `tell`?

## 14. Odpowiedzi i przykładowe rozwiązania

### Zadanie 1

Pierwotnie zobaczysz `[Warpy]Ola`. Dodaj odstęp w miejscu łączenia.

```kotlin-run
fun main() {
    val prefiks = "[Warpy]"
    val imie = "Ola"
    println("$prefiks $imie")
}
```

```text
[Warpy] Ola
```

### Zadanie 2

```text
<yellow>Cel: <aqua>rynek</aqua>.</yellow>
```

Po zamknięciu `aqua` wracasz do żółtego koloru rodzica. Kropka nadal jest w jego zakresie.

### Zadanie 3

Zmienna `tekst` zachowała samą etykietę. Wyślij wynik połączenia.

```kotlin
val tekst = Component.text("Cel: ")
val calosc = tekst.append(Component.text("rynek"))
sender.sendMessage(calosc)
```

### Zadanie 4

```kotlin-run
fun main() {
    val pola = mapOf("name" to "rynek", "seconds" to "3")
    for (klucz in listOf("name", "seconds", "names")) {
        val wartosc = pola[klucz] ?: "brak"
        println("$klucz = $wartosc")
    }
}
```

```text
name = rynek
seconds = 3
names = brak
```

Mapa zawiera jeden cel i czas. `names` jest osobnym kluczem używanym przy wypisywaniu listy. Ten program sprawdza zawartość mapy. Napis „brak” pochodzi z naszego operatora `?:`.

### Zadanie 5

W sekcji `messages-mm` zastąp istniejący wpis.

```yaml
  waiting: '<prefix><yellow>Cel: <aqua><name></aqua>. Czas: około <bold><seconds></bold> s przy 20 TPS. Nie zmieniaj bloku.</yellow>'
```

Jednostka znajduje się poza pogrubieniem. Zmień czas z 3 na 8 i rozpocznij nowe odliczanie. Po próbie przywróć poprzednią wartość.

### Zadanie 6

Sklejenie tekstów przed parsowaniem pozwala wprowadzić styl do wiadomości. Wykorzystaj osobną wartość.

```kotlin
val wpis = "<bold>Ola</bold>"
val wiadomosc = mini.deserialize(
    "<yellow>Wpis: <input></yellow>",
    Placeholder.unparsed("input", wpis)
)
sender.sendMessage(wiadomosc)
```

Dla `Ola` oczekuj zwykłego imienia. Dla `<bold>Ola</bold>` oczekuj widocznych nawiasów i braku dodatkowego pogrubienia.

### Zadanie 7

Po wykonaniu kopii wymień JAR na zatrzymanym serwerze, zachowaj wartość 8 i dodaj pełną sekcję `messages-mm`. W niej ustaw `prefix: '<gold>[Port]</gold> '`. Pozostaw `warps.yml`. Po uruchomieniu sprawdź listę, a na załadowanym, bezpiecznym celu wykonaj `/swx go port`. Złoty prefiks i zapowiedź ośmiu sekund potwierdzą obie własne wartości. Ponów próbę po restarcie.

### Zadanie 8

```yaml
  unknown: '<prefix><red>Nie znam podkomendy <input>.</red> Pomoc: <yellow>/swx help</yellow> Lista: <aqua>/swx list</aqua>'
```

Wystarczy podmiana istniejącego pola, ponieważ `WarpCommand` już przekazuje wpis. Gracz wpisuje `/swx SkLeP`. Sprawdź wielkość liter. W konsoli użyj `swx <green>TEST</green>` i sprawdź dosłowny zapis. Po restarcie powtórz oba testy oraz sprawdź, czy konto bez `manage` nadal nie może utworzyć warpa. W raporcie oddziel oczekiwania od swoich obserwacji.

### Odpowiedzi do mini-testu

1. Na przykład styl, elementy potomne i tekst wyświetlany po najechaniu.
2. Nowy komponent z dołączonym elementem.
3. Reprezentuje odbiorcę lub grupę odbiorców.
4. Buduje komponent na podstawie opisu MiniMessage.
5. Pierwsze wyświetli cały zapis dosłownie, drugie czerwone X.
6. `Placeholder.component`.
7. Przez `Placeholder.unparsed`.
8. Nawet krótki napis może zawierać poprawny znacznik.
9. `name` oraz `seconds`.
10. Walidator nazwy warpa odrzuci nawiasy.
11. `plugins/SimpleWarpX/config.yml`, pole `messages-mm.prefix`.
12. Zbudować JAR, zatrzymać serwer, wymienić plik, uruchomić serwer i sprawdzić wynik.

## 15. Podsumowanie

Wróć do pierwszego zgłoszenia. Gracz widzi swoją pomyłkę i wskazówkę. Administratorka może zmienić wygląd odpowiedzi w YAML. Ty potrafisz wskazać w kodzie miejsce, które decyduje, czy napis zostanie potraktowany jako składnia, czy jako dosłowna wartość.

W lekcji 27 przyjrzymy się możliwościom Paper związanym ze zdarzeniami, rejestracją komend i inicjalizacją pluginu.

## Dokumentacja

- [Adventure — komponenty](https://docs.papermc.io/adventure/text/)
- [MiniMessage — składnia](https://docs.papermc.io/adventure/minimessage/format/)
- [MiniMessage — dynamiczne wartości](https://docs.papermc.io/adventure/minimessage/dynamic-replacements/)
- [Paper 1.21.11 — CommandSender](https://jd.papermc.io/paper/1.21.11/org/bukkit/command/CommandSender.html)
