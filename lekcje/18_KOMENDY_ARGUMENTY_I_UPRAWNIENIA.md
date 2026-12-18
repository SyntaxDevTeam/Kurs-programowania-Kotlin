# Poziom IV — Lekcja 2 (18) — Komendy, argumenty i uprawnienia

**Poziom:** IV — Praktyczne pluginy Spigot  
**Lekcja:** 2 z 8 w Poziomie IV (18 z 36 w całym kursie)  
**Temat:** CommandExecutor, CommandSender, argumenty, uprawnienia, TabCompleter  
**Czas:** 90–120 minut (można podzielić na dwa spotkania)  
**Potrzebujesz:** projektu Powitanie z lekcji 17, IntelliJ IDEA, lokalnego serwera Spigot 1.21.11, JDK 21, zgodnego klienta Minecraft Java Edition  
**Wymagana wiedza:** funkcje, warunki, tablice, kolekcje, interfejsy, null, zdarzenia i budowanie pluginu

---

> Rozwijamy Powitanie. Nie usuwaj działających listenerów z poprzedniej lekcji. Korzystamy z tej samej konfiguracji Gradle, Kotlin 2.3.20 i Shadow z lekcji 15. 
>
> Przykłady zależne od Spigot API uruchamiamy na serwerze i oznaczamy jako `kotlin`. Samodzielne przykłady języka Kotlin oznaczamy jako `kotlin-run`.
>
> Dzisiejszy kod jest edukacyjny. Schematy czatu i podpowiedzi pokazują oczekiwane rezultaty, a nie rzeczywiste zrzuty z uruchomionej gry. Testuj na własnym serwerze lokalnym.

## 1. Od zdarzenia do polecenia

W poprzedniej lekcji plugin sam reagował na wejście gracza i próbę zniszczenia bloku złota. Serwer wywoływał nasze listenery w odpowiednim momencie.

Dzisiaj chcemy, aby gracz mógł sam zdecydować, kiedy uruchomi funkcję pluginu. W tym celu tworzymy **komendy** (polecenia).

W grze wpisujemy komendy z ukośnikiem, np. /help. W konsoli serwera zwykle wpisujemy je bez ukośnika, np. help.

Nasz projekt otrzyma jedną główną komendę powitanie i trzy opcje:

| Polecenie w grze | Zadanie |
|---|---|
| /powitanie | Pomoc dostępna dla nadawcy |
| /powitanie pomoc | Lista dostępnych opcji |
| /powitanie info | Prywatne informacje o własnej postaci |
| /powitanie witaj Alex | Powitanie wskazanego gracza online, z uprawnieniem |
| /pw info | Skrócona forma tej samej komendy |

Słowa pomoc, info i witaj nazywamy tutaj podkomendami. Dla klasycznego API Bukkit będą zwykłymi argumentami jednej zarejestrowanej komendy. To nasz kod zdecyduje, jakie zadanie wykonać.

```text
Gracz wpisuje /powitanie info
             |
             v
     serwer odnajduje komendę
             |
             v
     CommandExecutor.onCommand()
             |
             v
     sprawdzenie argumentów i nadawcy
             |
             v
     wysłanie wiadomości
```

Nie potrzebujemy listenera do obsługi zwykłych komend pluginu. Nie rejestrujemy ich przez registerEvents.

## 2. Deklarujemy komendę w plugin.yml

Otwórz projekt Powitanie. W src/main/resources/plugin.yml zachowaj dotychczasowe metadane. Zmień wersję na 1.2.0, również w build.gradle.kts. Na początek dopisz do plugin.yml poniższą sekcję, na tym samym poziomie wcięć co name i version:

```yaml
commands:
  powitanie:
    description: Komendy pluginu Powitanie
    usage: '/<command> pomoc'
    aliases: [pw]
```

Co oznaczają te pola?

- commands — lista deklarowanych poleceń pluginu;
- powitanie — nazwa komendy, bez ukośnika;
- description — opis;
- usage — instrukcja użycia, którą serwer może wyświetlić po zwróceniu false przez executor;
- aliases — dodatkowe nazwy tej samej komendy, tutaj pw.

W `usage` napis `<command>` jest znacznikiem zastępowanym przez użytą nazwę komendy. Dzięki temu alias również otrzyma właściwą podpowiedź użycia.

YAML rozpoznaje strukturę na podstawie wcięć. Używaj spacji, nie tabulatorów. Wcięcie pola description oznacza, że należy ono do komendy powitanie, nie do głównego opisu pluginu.

Sama deklaracja nie określa jeszcze naszego zachowania. Serwer pozna nazwę, ale musimy dostarczyć kod obsługi.

## 3. Pierwszy CommandExecutor

W pakiecie pl.nauka.powitanie utwórz plik PowitanieCommand.kt (New → Kotlin Class/File). Na początku kod będzie robił tylko jedną rzecz.

```kotlin
package pl.nauka.powitanie

import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender

class PowitanieCommand : CommandExecutor {
    override fun onCommand(
        sender: CommandSender,
        command: Command,
        label: String,
        args: Array<out String>
    ): Boolean {
        sender.sendMessage("Komenda Powitanie dziala!")
        return true
    }
}
```

CommandExecutor to interfejs, który wymaga implementacji onCommand. Podobnie jak przy JavaPlugin stosujemy override. W tym przypadku implementujemy metodę interfejsu.

Parametry mogą wyglądać na skomplikowane, ale każdy ma konkretne zadanie:

| Parametr | Znaczenie |
|---|---|
| sender: CommandSender | Źródło polecenia, np. gracz lub konsola. |
| command: Command | Obiekt zarejestrowanej komendy. |
| label: String | Nazwa lub alias użyty przez nadawcę. |
| args: Array<out String> | Tablica argumentów po nazwie komendy. |

Nie musisz jeszcze używać wszystkich parametrów. Sygnaturę narzuca API.

W args zapis out oznacza tutaj, że traktujemy przekazaną tablicę jako źródło napisów do odczytu. Nie musimy jej modyfikować. Do tematu wariancji typów nie wracamy dziś szczegółowo.

Metoda zwraca Boolean. W naszym przypadku true oznacza, że obsłużyliśmy polecenie i nie chcemy, aby serwer dodatkowo wysyłał usage. False pozwala mechanizmowi PluginCommand wysłać instrukcję użycia z plugin.yml, jeżeli została skonfigurowana.

Nie oznacza to, że każda odmowa ma zwracać false. Jeśli już przekazaliśmy czytelny komunikat błędu, często zwrócimy true, żeby nie wysyłać drugiej wiadomości.

## 4. Łączymy komendę z executorem

W klasie Powitanie dodaj na początku istniejącego onEnable:

```kotlin
val komenda = checkNotNull(getCommand("powitanie")) {
    "Brak komendy powitanie w plugin.yml"
}
komenda.setExecutor(PowitanieCommand())
```

Zachowaj rejestrację GraczListener i OchronaListener oraz onDisable. Nie twórz drugiego onEnable.

getCommand zwraca obiekt PluginCommand albo null, gdy plugin nie ma takiej komendy. Funkcja checkNotNull sprawdza, czy wynik istnieje, i zwraca wartość bez typu nullable. Jeżeli nazwa w kodzie nie pasuje do plugin.yml, zgłasza IllegalStateException z naszym komunikatem. W tym miejscu brak komendy jest błędem konfiguracji projektu, nie zwykłym błędem użytkownika.

Moglibyśmy napisać getCommand("powitanie")?.setExecutor(...), ale wtedy brak deklaracji zostałby po cichu pominięty. Chcemy łatwo zauważyć pomyłkę podczas włączania pluginu.

### Próba 1

Zbuduj projekt jak w poprzedniej lekcji:

```bash
./gradlew clean build
```

Windows:

```powershell
.\gradlew.bat clean build
```

Zatrzymaj serwer poleceniem stop. Wymień poprzedni JAR Powitanie na Powitanie-1.2.0-all.jar i uruchom serwer ponownie. Nie zostawiaj kilku wersji w plugins.

W grze wpisz /powitanie, a później /pw. Obie powinny wysłać:

```text
Komenda Powitanie dziala!
```

W konsoli wpisz powitanie. Powinien pojawić się taki sam tekst. To pierwsza działająca komenda, która nie wymaga jeszcze argumentów. Listener wejścia i ochrona złota nadal mają działać.

## 5. Argumenty — jak serwer przekazuje wpisany tekst?

Rozważmy polecenie /powitanie witaj Alex.

```text
/powitanie     witaj       Alex
    |            |           |
  label       args[0]     args[1]

args.size = 2
```

*Schemat 1. Nazwa komendy nie jest pierwszym argumentem. Dla /pw witaj Alex label będzie zwykle pw, lecz argumenty pozostaną takie same.*

Jeżeli wpiszesz tylko /powitanie, tablica args będzie pusta. Próba odczytania args[0] bez sprawdzenia rozmiaru może zgłosić wyjątek.

Wykonaj niezależny przykład Kotlin:

```kotlin-run
fun main() {
    val argumenty = arrayOf("witaj", "Alex")

    println(argumenty.size)
    println(argumenty.getOrNull(0))
    println(argumenty.getOrNull(1))
    println(argumenty.getOrNull(2))
    println(emptyArray<String>().firstOrNull())
}
```

Wynik:

```text
2
witaj
Alex
null
null
```

getOrNull zwraca null zamiast zgłaszać wyjątek, gdy indeks nie istnieje. firstOrNull zwraca pierwszy element lub null. Obie funkcje pomagają bezpiecznie odczytać argumenty. Możemy też używać isEmpty i size.

W docelowym projekcie sprawdzimy dokładną liczbę argumentów. Polecenie /powitanie info Alex jest błędne, bo opcja info nie potrzebuje nicku. Polecenie /powitanie witaj bez nicku również jest niepełne.

Do rozpoznawania nazw podkomend użyjemy lowercase albo equals z ignoreCase, aby INFO i info oznaczały to samo. Nie zmieniamy przez to nazwy gracza na siłę.

## 6. CommandSender — gracz nie jest jedynym nadawcą

Zdarzenie PlayerJoinEvent zawsze dotyczy gracza. Komenda może jednak pochodzić również z konsoli lub innego źródła.

CommandSender udostępnia wspólne operacje, np. sendMessage i hasPermission. Nie każdy CommandSender jest Player. Konsola nie posiada świata, pozycji ani UUID gracza.

Pamiętasz sprawdzanie typów z lekcji 11? Użyjemy warunku sender !is Player. Jeśli nadawca nie jest graczem, wyślemy czytelny komunikat i zakończymy obsługę. Kotlin rozpozna, że po takim warunku sender jest już Player (smart cast).

Dodaj do PowitanieCommand.kt import:

```kotlin
import org.bukkit.entity.Player
```

Zastąp wyłącznie metodę onCommand poniższym fragmentem:

```kotlin
override fun onCommand(
    sender: CommandSender,
    command: Command,
    label: String,
    args: Array<out String>
): Boolean {
    if (args.isEmpty() || (args.size == 1 && args[0].equals("pomoc", ignoreCase = true))) {
        sender.sendMessage("Uzyj /$label info")
        return true
    }

    if (args.size != 1 || !args[0].equals("info", ignoreCase = true)) {
        return false
    }

    if (sender !is Player) {
        sender.sendMessage("Ta opcja jest dostepna tylko w grze.")
        return true
    }

    sender.sendMessage("Nick: ${sender.name}")
    sender.sendMessage("UUID: ${sender.uniqueId}")
    sender.sendMessage("Swiat: ${sender.world.name}")
    return true
}
```

Nie usuwaj deklaracji klasy ani pozostałych importów.

### Próba 2

Zbuduj i wdróż nową wersję JAR. Sprawdź:

| Polecenie | Oczekiwany efekt |
|---|---|
| /powitanie lub /powitanie pomoc | Podpowiedź użycia info |
| /powitanie info | Nick, UUID i świat nadawcy |
| powitanie info w konsoli | Informacja, że opcja jest dostępna tylko w grze |
| /pw INFO | Informacje o graczu |
| /powitanie info Alex | Usage z plugin.yml |
| /powitanie xyz | Usage z plugin.yml |

Przykładowy wynik w czacie:

```text
Nick: Alex
UUID: 123e4567-e89b-12d3-a456-426614174000
Swiat: world
```

UUID jest przykładowy. W rzeczywistej grze API zwróci identyfikator Twojego konta.

Zauważ, że nie używamy sender as Player bez sprawdzenia typu. Gdyby polecenie wykonała konsola, takie rzutowanie mogłoby zakończyć się ClassCastException.

## 7. Uprawnienia — kto może używać funkcji?

Chcemy, aby każdy zwykły gracz mógł sprawdzić informacje o sobie, ale wysyłanie powitania innemu graczowi było funkcją administracyjną.

Uprawnienie (permission) jest nazwanym warunkiem dostępu do funkcji. Nasze uprawnienia mają nazwy powitanie.uzyj oraz powitanie.witaj. Używamy własnego prefiksu, aby ograniczyć konflikty z innymi pluginami.

Do deklaracji komendy powitanie dodaj pole permission. Na głównym poziomie plugin.yml utwórz sekcję permissions. Pełny plik:

```yaml
name: Powitanie
version: '1.2.0'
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
```

Powitanie.uzyj domyślnie otrzymują wszyscy. Powitanie.witaj domyślnie otrzymują operatorzy (OP). Administrator lub plugin zarządzania uprawnieniami może zmienić te ustawienia. Default to reguła początkowa, nie niezmienny zakaz czy nakaz.

| default | Znaczenie |
|---|---|
| true | Domyślnie dla wszystkich |
| false | Domyślnie brak |
| op | Domyślnie dla operatorów |
| not op | Domyślnie dla nieoperatorów (w YAML najlepiej w cudzysłowie) |

Pole permission w commands pozwala serwerowi sprawdzić dostęp do głównej komendy przed wywołaniem naszego executora. Sekcja permissions opisuje węzły i wartości domyślne. Samo umieszczenie powitanie.witaj w permissions nie sprawdza jeszcze prawa do podkomendy witaj.

Potrzebujemy sprawdzenia w kodzie:

```kotlin
if (!sender.hasPermission("powitanie.witaj")) {
    sender.sendMessage("Nie masz uprawnienia powitanie.witaj.")
    return true
}
```

Nie sprawdzamy tylko isOp. Dzięki hasPermission można później nadać dostęp konkretnej randze bez przyznawania pełnych praw operatora.

W końcowej wersji sprawdzimy także powitanie.uzyj w executorze i podpowiedziach. To jawne, edukacyjne zabezpieczenie, nawet jeśli normalna ścieżka komendy już sprawdza permission z plugin.yml.

## 8. Wyszukiwanie odbiorcy powitania

Dodamy opcję /powitanie witaj Alex. W odróżnieniu od info może ją wykonać również konsola. Nie potrzebujemy informacji o świecie nadawcy.

Najpierw kontrolujemy uprawnienie, potem liczbę argumentów, a dopiero później próbujemy odnaleźć wskazanego gracza.

```kotlin
val cel = Bukkit.getPlayerExact(nick)
```

Bukkit to klasa udostępniająca operacje serwera. getPlayerExact szuka gracza online po pełnej nazwie, bez dopasowania samego początku nicku (porównanie nie rozróżnia wielkości liter). Jeśli nikogo nie znajdzie, zwraca null. Nie używamy getOfflinePlayer, bo nie możemy wysłać zwykłej wiadomości na czat odłączonego klienta.

W końcowym kodzie metoda przywitaj sprawdzi też, czy gracz wysyłający polecenie widzi odbiorcę, przez sender.canSee(cel). Jeśli odbiorca jest ukryty dla nadawcy, zachowujemy się tak samo, jakby nie był dostępny. Konsola nie ma tego ograniczenia widoczności. To mały przykład dbania o spójność z mechanizmami innych pluginów, nie pełny system prywatności.

Przykład: konsola wpisuje powitanie witaj Alex, gdy Alex jest online.

```text
CZAT ALEXA:
Witaj, Alex! Pozdrowienia od CONSOLE.

KONSOLA:
Wyslano powitanie do Alex.
```

Nazwa nadawcy konsolowego może zależeć od implementacji. Jeżeli Alex sam wyśle powitanie do siebie, zobaczy obie wiadomości. W tym ćwiczeniu nie zabrania tego żadna reguła.

Jeżeli gracz nie istnieje lub jest offline, nadawca otrzyma informację „Nie znaleziono gracza online.”. Jeśli nie ma uprawnienia, odmowa nastąpi przed wyszukaniem. Nie wywołujemy sendMessage na null.

## 9. TabCompleter — podpowiedzi podczas pisania

W Minecraft możemy nacisnąć TAB, aby uzyskać podpowiedzi podczas wpisywania polecenia. Spigot API udostępnia interfejs TabCompleter.

Nasza klasa może implementować dwa interfejsy:

```kotlin
class PowitanieCommand : CommandExecutor, TabCompleter
```

Metoda onCommand wykonuje akcję, a onTabComplete zwraca możliwe dokończenia bieżącego argumentu. Podczas podpowiadania nie wykonujemy powitania ani nie zmieniamy stanu graczy.

Wyobraź sobie takie sytuacje:

| Wpisany tekst (przed TAB) | Przykładowe podpowiedzi |
|---|---|
| /powitanie [spacja] | pomoc, info, witaj — stosownie do uprawnień i nadawcy |
| /powitanie i | info |
| /powitanie witaj A | Alex, jeśli jest online, widoczny i nadawca ma dostęp |
| /powitanie witaj Alex [spacja] | brak podpowiedzi |

```text
Przykładowa podpowiedź dla gracza z uprawnieniem:

/powitanie w
           └─ witaj

/powitanie witaj A
                 └─ Alex
```

*Schemat 2. Podpowiedź zależy od bieżącego argumentu i listy online. Wygląd i kolejność okna zależą od klienta.*

W onTabComplete tablica args obejmuje także ostatni, częściowo wpisany argument. Po wpisaniu spacji i rozpoczęciu kolejnego argumentu może to być pusty napis. Sprawdź size przed użyciem indeksu.

Wykorzystamy funkcje z lekcji 12: filter odrzuci nazwy niepasujące do wpisanego początku, map zmieni obiekty Player w nicki, sorted uporządkuje wynik. startsWith z ignoreCase pozwala wpisać małą lub wielką literę.

Drugi niezależny przykład:

```kotlin-run
fun main() {
    val opcje = listOf("pomoc", "info", "witaj")
    println(opcje.filter { it.startsWith("W", ignoreCase = true) })
    println(opcje.filter { it.startsWith("x", ignoreCase = true) })
}
```

Wynik:

```text
[witaj]
[]
```

Zwracamy pustą listę, jeśli nie ma naszych podpowiedzi. Null ma inne znaczenie w API: może uruchomić domyślny mechanizm podpowiadania, np. delegować do executora lub zwrócić podpowiedzi graczy. W tej lekcji chcemy samodzielnie zdecydować, co pokazać, więc zwracamy List<String> bez null.

**Ukrycie podpowiedzi nie jest zabezpieczeniem.** Gracz zawsze może próbować wpisać polecenie ręcznie. Dlatego onCommand niezależnie sprawdza uprawnienia.

## 10. Kompletna klasa PowitanieCommand

Czas połączyć poznane elementy. Zastąp cały plik PowitanieCommand.kt poniższą wersją. Nie doklejaj jej do poprzedniego przykładu.

```kotlin
package pl.nauka.powitanie

import org.bukkit.Bukkit
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.command.TabCompleter
import org.bukkit.entity.Player

class PowitanieCommand : CommandExecutor, TabCompleter {

    override fun onCommand(
        sender: CommandSender,
        command: Command,
        label: String,
        args: Array<out String>
    ): Boolean {
        if (!sender.hasPermission("powitanie.uzyj")) {
            sender.sendMessage("Nie masz uprawnienia do tej komendy.")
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
                    sender.sendMessage("Nie masz uprawnienia powitanie.witaj.")
                    return true
                }
                if (args.size != 2) return false
                przywitaj(sender, args[1])
                true
            }
            else -> false
        }
    }

    private fun pokazPomoc(sender: CommandSender, label: String) {
        sender.sendMessage("/$label pomoc - lista komend")
        if (sender is Player) {
            sender.sendMessage("/$label info - informacje o graczu")
        }
        if (sender.hasPermission("powitanie.witaj")) {
            sender.sendMessage("/$label witaj <nick> - przywitaj gracza")
        }
    }

    private fun pokazInfo(sender: CommandSender) {
        if (sender !is Player) {
            sender.sendMessage("Ta opcja jest dostepna tylko w grze.")
            return
        }

        sender.sendMessage("Nick: ${sender.name}")
        sender.sendMessage("UUID: ${sender.uniqueId}")
        sender.sendMessage("Swiat: ${sender.world.name}")
    }

    private fun przywitaj(sender: CommandSender, nick: String) {
        val cel = Bukkit.getPlayerExact(nick)

        if (cel == null || (sender is Player && !sender.canSee(cel))) {
            sender.sendMessage("Nie znaleziono gracza online.")
            return
        }

        cel.sendMessage("Witaj, ${cel.name}! Pozdrowienia od ${sender.name}.")
        sender.sendMessage("Wyslano powitanie do ${cel.name}.")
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

Prześledź działanie:

1. Sprawdzamy podstawowe uprawnienie.
2. Pobieramy pierwszy argument przez firstOrNull i normalizujemy jego wielkość liter.
3. When wybiera opcję. Brak argumentu albo pomoc wywołuje pokazPomoc.
4. Info sprawdza liczbę argumentów i wywołuje pokazInfo, które weryfikuje typ nadawcy.
5. Witaj wymaga dodatkowego uprawnienia i dokładnie dwóch argumentów. Metoda przywitaj odnajduje odbiorcę, a następnie wysyła wiadomości.
6. Nieznana opcja lub nieprawidłowa liczba argumentów daje false.
7. OnTabComplete zwraca podpowiedzi właściwe dla nadawcy i wpisanego tekstu.

Każda prywatna metoda wykonuje konkretne zadanie. Metody pokazInfo i przywitaj mają typ Unit. Nie zwracają Boolean; decyzję, czy pokazać instrukcję użycia, podejmuje onCommand.

W Kotlinie when może zwracać wartość. Tutaj return when zwraca Boolean z wybranej gałęzi. Wewnątrz gałęzi wcześniejsze return false lub return true kończą całą metodę onCommand.

## 11. Rejestrujemy obie funkcje komendy

Zastąp Powitanie.kt końcową wersją:

```kotlin
package pl.nauka.powitanie

import org.bukkit.plugin.java.JavaPlugin

class Powitanie : JavaPlugin() {
    override fun onEnable() {
        val komenda = checkNotNull(getCommand("powitanie")) {
            "Brak komendy powitanie w plugin.yml"
        }
        val obsluga = PowitanieCommand()
        komenda.setExecutor(obsluga)
        komenda.tabCompleter = obsluga

        server.pluginManager.registerEvents(GraczListener(), this)
        server.pluginManager.registerEvents(OchronaListener(), this)
        logger.info("Listenery i komenda zostaly zarejestrowane.")
    }

    override fun onDisable() {
        logger.info("Powitanie zostalo wylaczone.")
    }
}
```

Zwróć uwagę na obsluga. Tworzymy jeden obiekt i przekazujemy go jako executor oraz tabCompleter. Nie musimy tworzyć dwóch instancji klasy. Metoda setExecutor i właściwość tabCompleter (odpowiada metodzie setTabCompleter) łączą kod z komendą z plugin.yml.

Wszystkie listenery pozostają zarejestrowane. Pełny plugin.yml znajduje się w sekcji 7. Pozostaw GraczListener.kt i OchronaListener.kt z lekcji 17 bez zmian.

```text
src/main/
├── kotlin/pl/nauka/powitanie/
│   ├── Powitanie.kt
│   ├── GraczListener.kt
│   ├── OchronaListener.kt
│   └── PowitanieCommand.kt
└── resources/
    └── plugin.yml
```

*Schemat 3. Nowa klasa jest kolejnym elementem pluginu, a nie kolejnym pluginem.*

Nie potrzebujemy dodatkowej biblioteki ani nowej konfiguracji Gradle. Wersja w skrypcie i plugin.yml: 1.2.0. Zbuduj Powitanie-1.2.0-all.jar i zainstaluj go na zatrzymanym serwerze.

## 12. Testujemy komendy i uprawnienia

Do prób wykorzystaj lokalny serwer z lekcji 16, z online-mode=true i lokalnym adresem. Po uruchomieniu sprawdź komunikat „Listenery i komenda zostaly zarejestrowane.” oraz brak błędów. 

Zastąp Alex swoim rzeczywistym nickiem. Możesz wykonać wszystkie podstawowe próby nawet z jednym zalogowanym kontem — powitanie do samego siebie lub z konsoli wystarczy. Nie musisz zakładać drugiego konta.

### Test A — zwykły gracz

Jeżeli Twoje konto ma OP, w konsoli testowego serwera wykonaj deop Alex. Upewnij się, że nie ma dodatkowych nadań powitanie.witaj przez system uprawnień. Zapisz pierwotny stan OP, aby przywrócić go po ćwiczeniu.

| Próba | Oczekiwany rezultat |
|---|---|
| /powitanie | Pomoc: pomoc i info |
| /pw info | Nick, UUID, świat |
| /powitanie witaj Alex | Brak uprawnienia |
| /powitanie witaj NieMaTakiegoGracza | Brak uprawnienia, bez wyszukiwania |
| /powitanie + spacja + TAB | pomoc i info, bez witaj |
| /powitanie witaj A + TAB | Brak własnych podpowiedzi |

### Test B — operator

W konsoli własnego serwera nadaj sobie na czas ćwiczenia OP przez op Alex. Nie rób tego na serwerze produkcyjnym. Powtórz testy. Operator bez dodatkowych odmów powinien mieć powitanie.witaj.

| Próba | Oczekiwany rezultat |
|---|---|
| /powitanie | Pomoc: pomoc, info i witaj |
| /powitanie witaj Alex | Powitanie i potwierdzenie |
| /powitanie witaj NieMaTakiegoGracza | Nie znaleziono gracza online |
| /powitanie witaj | Instrukcja użycia z plugin.yml |
| /powitanie witaj Alex dodatkowy | Instrukcja użycia |
| /powitanie nieznana | Instrukcja użycia |
| /powitanie INFO | Informacje o graczu |
| /powitanie w + TAB | witaj |
| /powitanie witaj A + TAB | Alex, o ile jego nick zaczyna się na A |

### Test C — konsola

| Próba w konsoli (bez /) | Oczekiwany rezultat |
|---|---|
| powitanie | Pomoc bez opcji info |
| powitanie info | Opcja dostępna tylko w grze |
| powitanie witaj Alex | Powitanie dla Alexa i potwierdzenie w konsoli, jeśli uprawnienie jest dostępne |
| powitanie witaj | Instrukcja użycia |

Konsola w standardowym lokalnym Spigot zwykle ma dostęp do uprawnień administracyjnych. Jeśli stosujesz dodatkową konfigurację uprawnień, wynik może być inny.

Po zakończeniu przywróć pierwotny status OP konta. Sprawdź też, czy poprzednie funkcje z lekcji 17 działają: wyjdź i wejdź ponownie, a następnie spróbuj zniszczyć testowy blok złota.

## 13. Typowe problemy

| Objaw | Co sprawdzić? |
|---|---|
| Unknown command | Czy plugin jest włączony i czy deklaracja commands jest poprawna? |
| Błąd Brak komendy powitanie | Nazwę w getCommand, wcięcia YAML, zawartość JAR. |
| Alias pw wywołuje inny plugin | Konflikt nazw; użyj /powitanie lub /powitanie:powitanie. |
| ArrayIndexOutOfBoundsException | Czy rozmiar args sprawdzasz przed użyciem indeksu? |
| ClassCastException | Czy sprawdzono typ CommandSender przed użyciem Player? |
| Konsola nie otrzymuje info | To zamierzone ograniczenie tej opcji. |
| Każdy może użyć witaj | Czy w onCommand sprawdzasz powitanie.witaj i czy testujesz bez OP? |
| Podpowiedzi pokazują niedostępną opcję | Sprawdź uprawnienia w onTabComplete i rejestrację completera. |
| Gracz online nie został znaleziony | Czy wpisano pełny aktualny nick i czy nadawca widzi gracza? |
| Nie widać nowych zmian | Czy wymieniono aktualny -all.jar i zrestartowano serwer? |

Zawsze zacznij od logs/latest.log. Podczas podpowiadania i wykonywania komendy nie wykonuj długich zapytań sieciowych ani blokujących operacji dyskowych. Do wątków wrócimy w lekcji 22.

## 14. Zadania do samodzielnego wykonania

Przed ćwiczeniami zapisz działający projekt w Git. Każde zadanie wykonuj na lokalnym serwerze, sprawdzając działanie i błędne przypadki. Zadania 1–7 są niezależnymi rozszerzeniami końcowej wersji; zadanie 8 łączy wybrane rozwiązania.

### Zadanie 1 — Alias (łatwe)

Dodaj drugi alias pow do plugin.yml, zachowując pw. Sprawdź /pow info.

### Zadanie 2 — Argumenty (łatwe)

Przewidź wynik bez uruchamiania:

```kotlin
fun main() {
    val args = arrayOf("witaj")
    println(args.size)
    println(args.getOrNull(1))
    println(args.firstOrNull())
}
```

### Zadanie 3 — Informacja o trybie gry (łatwe)

Rozbuduj pokazInfo o prywatną wiadomość z aktualnym trybem gry nadawcy. Nie usuwaj sprawdzenia Player.

### Zadanie 4 — Nowa podkomenda (średnie)

Dodaj /powitanie online, pokazującą liczbę aktualnie połączonych graczy przez Bukkit.getOnlinePlayers().size. Ma działać także z konsoli, wymagać tylko powitanie.uzyj i dokładnie jednego argumentu. Dodaj ją do pomocy i podpowiedzi.

### Zadanie 5 — Liczba jako argument (średnie)

Dodaj /powitanie powtorz <liczba>. Ma wysłać nadawcy prywatny tekst „Witaj!” tyle razy, ile podał. Dopuszczaj liczby od 1 do 5, użyj toIntOrNull. Nie wywołuj pętli dla błędnej wartości. Dodaj wpis do pomocy i podpowiedzi podkomend. Drugi argument nie musi mieć podpowiedzi.

### Zadanie 6 — Osobne uprawnienie (średnie)

W wariancie z zadania 5 dodaj uprawnienie powitanie.powtorz z default: op. Sprawdź je podczas wykonywania, a w pomocy i TAB pokazuj powtorz tylko uprawnionym. Sprawdź brak dostępu bez OP i dostęp z OP.

### Zadanie 7 — Podpowiedzi liczb (średnie)

W wariancie z zadania 6 dodaj podpowiedzi 1, 2, 3, 4, 5 dla drugiego argumentu powtorz, dopasowując je do wpisanego początku. Nie zwracaj podpowiedzi bez odpowiednich uprawnień.

### Zadanie 8 — Rozbudowa Powitanie (zaliczeniowe)

Przygotuj wersję 1.2.1: dodaj tryb gry w info, podkomendę online oraz powtorz z uprawnieniem i podpowiedziami. Zachowaj wszystkie wcześniejsze funkcje. Zmień wersję w obu plikach. Przetestuj gracza, konsolę, wartości 1 i 5, błędy kot, 0, 6, brak liczby i dodatkowy argument. Sprawdź odmowę bez OP i podpowiedzi. Zapisz wynik testów oraz kod w Git.

## 15. Mini-test

1. Czym różni się CommandExecutor od Listener?
2. Gdzie deklarujemy klasyczną komendę Spigot?
3. Co otrzymuje args dla /powitanie witaj Alex?
4. Dlaczego args[1] może spowodować błąd?
5. Czym różnią się CommandSender i Player?
6. Co oznacza false zwrócone przez onCommand?
7. Czy deklaracja permission w sekcji permissions automatycznie zabezpiecza podkomendę?
8. Po co sprawdzamy hasPermission zamiast wyłącznie isOp?
9. Czym różni się zwrócenie emptyList od null w onTabComplete?
10. Czy brak podpowiedzi TAB uniemożliwia ręczne wpisanie komendy?

---

## 16. Odpowiedzi i przykładowe rozwiązania

### Zadanie 1 — alias

W commands → powitanie:

```yaml
aliases: [pw, pow]
```

Alias może kolidować z nazwą innego pluginu. Sprawdź zachowanie na własnym serwerze.

### Zadanie 2 — argumenty

```text
1
null
witaj
```

### Zadanie 3 — tryb gry

Na końcu pokazInfo, po sprawdzeniu typu Player:

```kotlin
sender.sendMessage("Tryb gry: ${sender.gameMode}")
```

### Zadanie 4 — online

Do when w onCommand dodaj gałąź przed else:

```kotlin
"online" -> {
    if (args.size != 1) return false
    sender.sendMessage("Gracze online: ${Bukkit.getOnlinePlayers().size}")
    true
}
```

W pokazPomoc dopisz:

```kotlin
sender.sendMessage("/$label online - liczba graczy online")
```

W onTabComplete, przed filtrowaniem opcji pierwszego argumentu, dodaj:

```kotlin
opcje.add("online")
```

Liczba online nie oznacza liczby wszystkich graczy, którzy odwiedzili serwer od startu. Na serwerze z ukrywaniem graczy taka ogólna liczba może ujawniać obecność ukrytych osób; w większym projekcie należy dostosować ją do polityki widoczności. Tutaj testujemy prosty lokalny serwer bez systemu vanish.

### Zadanie 5 — powtorz

Dodaj gałąź w onCommand:

```kotlin
"powtorz" -> {
    if (args.size != 2) return false

    val liczba = args[1].toIntOrNull()
    if (liczba == null || liczba !in 1..5) {
        sender.sendMessage("Podaj liczbe od 1 do 5.")
        return true
    }

    repeat(liczba) {
        sender.sendMessage("Witaj!")
    }
    true
}
```

Repeat wykonuje przekazany blok podaną liczbę razy. Walidacja przed pętlą chroni przed niepotrzebną lub bardzo dużą liczbą wiadomości. W pokazPomoc dopisz sender.sendMessage("/$label powtorz <liczba> - powtorz wiadomosc"), a w liście opcji TAB dodaj opcje.add("powtorz").

### Zadanie 6 — osobne uprawnienie

W istniejącej sekcji permissions, obok pozostałych uprawnień:

```yaml
  powitanie.powtorz:
    description: Powtarzanie wiadomosci
    default: op
```

Na początku gałęzi powtorz, jeszcze przed sprawdzeniem liczby argumentów:

```kotlin
if (!sender.hasPermission("powitanie.powtorz")) {
    sender.sendMessage("Nie masz uprawnienia powitanie.powtorz.")
    return true
}
```

Zastąp bezwarunkowo dodany wpis w pokazPomoc:

```kotlin
if (sender.hasPermission("powitanie.powtorz")) {
    sender.sendMessage("/$label powtorz <liczba> - powtorz wiadomosc")
}
```

W onTabComplete zastąp bezwarunkowe opcje.add:

```kotlin
if (sender.hasPermission("powitanie.powtorz")) {
    opcje.add("powtorz")
}
```

### Zadanie 7 — podpowiedzi liczb

W onTabComplete, bezpośrednio przed ostatnim return emptyList() na końcu metody (nie przed sprawdzeniem podstawowego uprawnienia):

```kotlin
if (args.size == 2 &&
    args[0].equals("powtorz", ignoreCase = true) &&
    sender.hasPermission("powitanie.powtorz")
) {
    return (1..5)
        .map { it.toString() }
        .filter { it.startsWith(args[1]) }
}
```

Przy pustym drugim argumencie otrzymujemy wszystkie pięć liczb. Wpisanie 6 nie daje podpowiedzi, ale nadal potrzebujemy walidacji wykonania komendy.

### Zadanie 8 — zaliczenie

Połącz rozwiązania 3–7 i zachowaj pozostałe metody. Oczekujemy JAR Powitanie-1.2.1-all.jar, zachowania poprzednich funkcji i poprawnych wyników poniższych prób.

| Polecenie uprawnionego nadawcy | Wynik |
|---|---|
| /powitanie powtorz 1 | Jedno Witaj! |
| /powitanie powtorz 5 | Pięć wiadomości Witaj! |
| /powitanie powtorz kot | Podaj liczbe od 1 do 5. |
| /powitanie powtorz 0 | Podaj liczbe od 1 do 5. |
| /powitanie powtorz 6 | Podaj liczbe od 1 do 5. |
| /powitanie powtorz | Instrukcja użycia |
| /powitanie powtorz 2 x | Instrukcja użycia |
| /powitanie online | Aktualna liczba online |

Osoba bez powitanie.powtorz otrzymuje odmowę i nie dostaje podpowiedzi tej podkomendy. Zapisz wersję i wyniki prób.

### Mini-test — odpowiedzi

1. Executor obsługuje polecenia, listener obsługuje zdarzenia.
2. W sekcji commands w plugin.yml.
3. Dwa napisy: witaj i Alex.
4. Tablica może nie zawierać drugiego elementu.
5. CommandSender reprezentuje źródło komendy; Player to gracz z dodatkowymi możliwościami.
6. Mechanizm PluginCommand może wyświetlić skonfigurowaną instrukcję usage.
7. Nie. Trzeba sprawdzić uprawnienie dla konkretnej operacji.
8. Aby przyznawać uprawnienia niezależnie od pełnego OP.
9. Pusta lista oznacza brak własnych podpowiedzi; null pozwala zastosować mechanizm domyślny.
10. Nie. Uprawnienia i argumenty muszą być sprawdzane podczas wykonania.

---

## 17. Podsumowanie

Dzisiaj Twój plugin otrzymał własne polecenia. Potrafisz rozdzielić deklarację komendy, executor i podpowiedzi, a także świadomie sprawdzać argumenty oraz uprawnienia. Wykorzystałaś poznane już tablice, warunki, null, interfejsy i funkcje kolekcji.

Zapisz działającą wersję:

```bash
git status
git add src build.gradle.kts
git commit -m "Dodaj komendy i uprawnienia Powitanie"
```

Nie dodawaj plików serwera ani wygenerowanych JAR-ów. Kod referencyjny wersji 1.2.0: [projekt ZIP (18_powitanie.zip)](../projekty/18_powitanie.zip). Zawiera źródła i plugin.yml do istniejącego projektu Gradle, a nie kompletny Wrapper, serwer lub gotowy JAR.

## Dokumentacja

- [Spigot API — CommandExecutor](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/command/CommandExecutor.html)
- [Spigot API — CommandSender](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/command/CommandSender.html)
- [Spigot API — PluginCommand](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/command/PluginCommand.html)
- [Spigot API — TabCompleter](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/command/TabCompleter.html)
- [Spigot — plugin.yml](https://www.spigotmc.org/wiki/plugin-yml/)
- [Spigot API — Bukkit](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/Bukkit.html)
- [Wersjonowana dokumentacja wspólnego API 1.21.11 — CommandExecutor](https://jd.papermc.io/paper/1.21.11/org/bukkit/command/CommandExecutor.html) (pomocniczo, bez metod specyficznych dla Paper).

Sygnatury i zachowanie API sprawdzono w dokumentacji 15 grudnia 2026. Aktualne Javadocs Spigot mogą przedstawiać nowsze wydanie niż wersja kursu. Nie przeprowadzono kompilacji całego projektu przeciw artefaktowi Spigot ani rzeczywistego testu w grze w środowisku autora. Oczekiwane rezultaty są scenariuszami do samodzielnego zweryfikowania.

**Następna: Poziom IV — Lekcja 3 (19) — Konfiguracja YAML i komunikaty.**

Przeniesiemy ustawienia i teksty z kodu do config.yml, nauczymy się odczytu konfiguracji oraz jej odświeżania.
