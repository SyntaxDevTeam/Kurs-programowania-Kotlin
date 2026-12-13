# Poziom III — Lekcja 3 (16) — Mój pierwszy plugin Minecraft

**Poziom:** III — Narzędzia, silniki serwerowe i pierwszy plugin  
**Lekcja:** 3 z 3 w Poziomie III (16 z 36 w całym kursie)  
**Temat:** Spigot API, klasa główna, cykl życia pluginu, logger, budowanie JAR, lokalny serwer testowy  
**Czas:** 90–120 minut (pierwsze przygotowanie serwera może wymagać dodatkowego czasu)  
**Potrzebujesz:** projekt Powitanie z lekcji 15, IntelliJ IDEA, JDK 21, Git, internet, Minecraft Java Edition 1.21.11 na własnym koncie  
**Wymagana wiedza:** lekcje 1–15, zwłaszcza dziedziczenie, metody, Gradle i podstawy API

---

> Dzisiaj po raz pierwszy napiszemy własny kod pluginu i sprawdzimy go na prawdziwym serwerze Minecraft. Nie tworzymy kolejnego projektu: otwieramy Powitanie z lekcji 15.
>
> Nasz plugin będzie informował o swoim uruchomieniu i wyłączeniu w konsoli serwera. Powitanie konkretnego gracza po wejściu do gry dodamy w lekcji 17, gdy poznamy zdarzenia.
>
> Pracujemy na lokalnym serwerze testowym, nie na serwerze produkcyjnym. Nie wyłączamy uwierzytelniania kont i nie udostępniamy serwera w internecie. Wszystkie fragmenty zależne od Spigot API są oznaczone jako `kotlin` — nie uruchamiamy ich w przeglądarkowym edytorze Kotlin.

## 1. Co właściwie stworzymy?

Do tej pory pisałaś programy uruchamiane przez funkcję `main()`. Teraz Twój kod będzie wykonywał inny program — serwer Spigot.

Wyobraź sobie, że serwer jest gospodarzem, a plugin jego gościem. Serwer decyduje, kiedy załadować plugin, kiedy go włączyć i kiedy go wyłączyć. Nasz kod określa, co powinno się wydarzyć w tych momentach.

Na koniec dzisiejszego spotkania w konsoli zobaczysz własny komunikat:

```text
[Powitanie] Witaj! Moj pierwszy plugin dziala.
```

A przy poprawnym zatrzymaniu serwera:

```text
[Powitanie] Powitanie zostalo wylaczone.
```

Używamy komunikatów bez polskich znaków, aby łatwo rozpoznawać je niezależnie od kodowania terminala. Kotlin obsługuje polskie znaki — nie jest to ograniczenie języka.

To mały, ale bardzo ważny krok. Będziesz wiedziała, że serwer rzeczywiście znalazł Twój JAR, utworzył obiekt Twojej klasy i wykonał Twoje metody.

## 2. Otwórz projekt z poprzedniej lekcji

W IntelliJ IDEA otwórz katalog Powitanie. Sprawdź najważniejsze parametry:

| Element | Wartość |
|---|---|
| Platforma | Spigot 1.21.11 |
| JDK i docelowa JVM | 21 |
| Kotlin | 2.3.20 |
| Gradle | 9.3.0 |
| Shadow | 9.3.0 |
| Pakiet | pl.nauka.powitanie |
| Klasa główna | Powitanie |
| Wersja pluginu | 1.0.0 |

Nie aktualizuj dziś narzędzi tylko dlatego, że istnieją nowsze wydania. Wersje są takie same jak w lekcji 15. Jeżeli szablon jeszcze się nie buduje, wróć do tamtej lekcji i rozwiąż problem konfiguracji.

W panelu Project odszukaj dwa pliki:

```text
Powitanie/
└── src/main/
    ├── kotlin/pl/nauka/powitanie/Powitanie.kt
    └── resources/plugin.yml
```

Dzisiaj zmieniamy przede wszystkim klasę Powitanie. Pozostałe pliki służą nam jako przygotowane wcześniej środowisko.

## 3. Klasa JavaPlugin — przypominamy sobie dziedziczenie

W lekcji 11 nauczyłaś się, że klasa może dziedziczyć po innej klasie i nadpisywać jej metody.

Spigot API udostępnia klasę `JavaPlugin`. To klasa bazowa typowego pluginu Bukkit/Spigot. Nasza klasa rozszerza ją:

```kotlin
class Powitanie : JavaPlugin()
```

Dwukropek oznacza tutaj dziedziczenie. Nawiasy po JavaPlugin oznaczają wywołanie konstruktora klasy bazowej.

Nie tworzysz obiektu Powitanie za pomocą własnego main ani instrukcji Powitanie(). Zrobi to mechanizm ładowania pluginów serwera. Dzięki dziedziczeniu otrzymasz dostęp między innymi do loggera, konfiguracji i serwera.

Nazwa JavaPlugin jest nazwą klasy w API. Nie oznacza, że musisz zmienić język programowania. Nadal piszemy w Kotlinie.

## 4. Cykl życia pluginu

Cykl życia to kolejne etapy, przez które przechodzi plugin.

```text
Serwer znajduje JAR i plugin.yml
              |
              v
Ładowanie pluginu (onLoad)
              |
              v
Włączanie (onEnable)
              |
              v
Plugin jest aktywny
              |
              v
Wyłączanie (onDisable)
```

*Schemat poglądowy: poprawne ładowanie i normalne wyłączenie. Błąd może zatrzymać proces wcześniej.*

### onLoad()

Metoda wywoływana podczas ładowania pluginu. Na tym etapie nie należy zakładać, że cały serwer i pozostałe pluginy są już gotowe. Dzisiaj jej nie nadpisujemy.

### onEnable()

Metoda wywoływana podczas włączania pluginu. W przyszłości będziemy tutaj rejestrować zdarzenia, przygotowywać komendy i inicjalizować potrzebne elementy.

### onDisable()

Metoda wywoływana podczas normalnego wyłączania aktywnego pluginu. W większych projektach będzie to miejsce na kończenie zadań, zamykanie zasobów i wykonywanie niezbędnych czynności porządkowych.

Nie należy zakładać, że onDisable zostanie wywołane podczas nagłej awarii procesu lub utraty zasilania.

**Ważne:** onEnable nie uruchamia się za każdym razem, gdy gracz wchodzi na serwer. To metoda cyklu życia pluginu. Do reagowania na wejście gracza wykorzystamy w następnej lekcji zdarzenie.

[Dokumentacja JavaPlugin](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/plugin/java/JavaPlugin.html) opisuje dostępne metody.

## 5. Piszemy pierwszy własny kod

Otwórz plik Powitanie.kt. Zastąp pusty szablon następującą klasą:

```kotlin
package pl.nauka.powitanie

import org.bukkit.plugin.java.JavaPlugin

class Powitanie : JavaPlugin() {

    override fun onEnable() {
        logger.info("Witaj! Moj pierwszy plugin dziala.")
    }

    override fun onDisable() {
        logger.info("Powitanie zostalo wylaczone.")
    }
}
```

To cała klasa główna pierwszego pluginu. Przyjrzyjmy się każdej części.

### package

```kotlin
package pl.nauka.powitanie
```

Pakiet porządkuje klasy i pozwala je jednoznacznie identyfikować. Pełna nazwa naszej klasy to pl.nauka.powitanie.Powitanie.

### import

```kotlin
import org.bukkit.plugin.java.JavaPlugin
```

Import wskazuje klasę dostępną dzięki zależności Spigot API. Nie pobiera biblioteki — to Gradle zapewnia ją podczas kompilacji.

### override fun

```kotlin
override fun onEnable() {
    logger.info("Witaj! Moj pierwszy plugin dziala.")
}
```

Słowo override informuje, że nadpisujemy metodę odziedziczoną z klasy bazowej. Znamy już tę konstrukcję z Poziomu II.

Metoda wykonuje czynność, ale nie zwraca żadnego użytecznego wyniku. Ma typ Unit, który możemy tutaj pominąć. Nie potrzebujemy instrukcji return z wartością.

Serwer sam wywoła tę metodę podczas włączania pluginu.

### logger.info()

Logger to narzędzie do zapisywania komunikatów diagnostycznych. JavaPlugin udostępnia własny logger. W Kotlinie możemy odwołać się do niego przez właściwość logger.

Dlaczego nie używamy println? W zwykłym programie było to wystarczające, ale na serwerze działa wiele pluginów. Logger pomaga rozpoznać, który plugin wysłał wiadomość, oraz określić jej poziom.

| Metoda | Zastosowanie |
|---|---|
| logger.info("tekst") | Zwykła informacja o działaniu. |
| logger.warning("tekst") | Ostrzeżenie o problemie. |
| logger.severe("tekst") | Informacja o poważnym błędzie. |

Nie używamy severe tylko po to, aby wyróżnić zwykły komunikat startowy. Logger sam nie zatrzymuje pluginu — poziom opisuje znaczenie komunikatu.

Metoda onDisable działa podobnie, ale zostanie wywołana podczas wyłączania pluginu.

## 6. Sprawdź plugin.yml — wizytówkę pluginu

Otwórz plik src/main/resources/plugin.yml. Powinien zawierać metadane przygotowane wcześniej:

```yaml
name: Powitanie
version: '1.0.0'
main: pl.nauka.powitanie.Powitanie
api-version: '1.21.11'
description: Pierwszy plugin edukacyjny
```

| Pole | Co oznacza? |
|---|---|
| name | Nazwa pluginu widoczna dla serwera. |
| version | Wersja naszego pluginu. |
| main | Pełna nazwa klasy, którą ma załadować serwer. |
| api-version | Deklarowana wersja API. |
| description | Krótki opis pluginu. |

Pole main musi odpowiadać pakietowi i nazwie klasy znak po znaku, wraz z wielkością liter. Nie wpisujemy tu rozszerzenia .kt ani ścieżki do katalogu.

Dla naszego Spigot 1.21.11 zachowujemy api-version z poprzedniego ćwiczenia. Pole to nie określa wersji JVM i nie zastępuje testowania kompatybilności. Wersja pluginu musi być spójna z version w build.gradle.kts.

Nie dodajemy jeszcze sekcji commands ani permissions. Wprowadzimy je później, kiedy rzeczywiście będą potrzebne.

Źródło: [Spigot — plugin.yml](https://www.spigotmc.org/wiki/plugin-yml/).

## 7. Budujemy plugin ponownie

Zapisz oba pliki. Upewnij się, że Gradle jest zsynchronizowany i nadal zawiera konfigurację z lekcji 15:

```kotlin
dependencies {
    compileOnly("org.spigotmc:spigot-api:1.21.11-R0.1-SNAPSHOT")
    implementation(kotlin("stdlib"))
}
```

Nie zastępuj całego build.gradle.kts tym fragmentem. To tylko przypomnienie dwóch zależności. Spigot API zapewnia serwer, a bibliotekę standardową Kotlin dołączamy za pomocą skonfigurowanego wcześniej Shadow.

W terminalu IntelliJ IDEA w katalogu projektu:

Linux/macOS:

```bash
./gradlew clean build
```

Windows (PowerShell):

```powershell
.\gradlew.bat clean build
```

![Przykładowe okno wyniku zadania Gradle](https://resources.jetbrains.com/help/img/idea/2026.3/gradle_task_run_result.png)

*Rysunek 1. Okno Run w IntelliJ IDEA 2026.3. Zrzut z dokumentacji JetBrains przedstawia inne zadanie i projekt. Odszukaj BUILD SUCCESSFUL we własnym wyniku. [Źródło](https://www.jetbrains.com/help/idea/work-with-gradle-tasks.html).*

Po udanym budowaniu przejdź do build/libs i wybierz **Powitanie-1.0.0-all.jar**. To archiwum zawierające Kotlin runtime. Nie kopiuj równocześnie zwykłego JAR-a.

Możesz potwierdzić jego zawartość:

```bash
jar tf build/libs/Powitanie-1.0.0-all.jar
```

Szukaj plugin.yml, pl/nauka/powitanie/Powitanie.class i kotlin/Unit.class. Spigot API nie powinno być spakowane do tego archiwum.

Sukces budowania potwierdza przygotowanie pliku, ale nie potwierdza działania na serwerze. Właśnie dlatego kolejne kroki są częścią lekcji.

## 8. Przygotowujemy lokalny serwer Spigot

Potrzebujemy działającego Spigot 1.21.11, a nie samego spigot-api. Oficjalnym narzędziem do budowania serwera jest BuildTools.

**Uwaga:** nie pobieraj przypadkowych gotowych serwerowych JAR-ów. Korzystaj z oficjalnych narzędzi i przestrzegaj [Minecraft EULA](https://www.minecraft.net/en-us/eula). Serwera ani plików gry nie publikujemy w repozytorium projektu.

Utwórz obok projektu dwa osobne katalogi:

```text
MojeProjekty/
├── Powitanie/          (kod pluginu)
├── BuildTools/         (budowanie serwera)
└── SerwerTestowy/     (uruchamianie gry)
```

Nie umieszczaj serwera w repozytorium Powitanie. Dzięki temu świat i logi nie trafią przypadkowo do GitHub.

### Krok 1 — sprawdź narzędzia

W terminalu:

```bash
java -version
git --version
```

Dla naszego ćwiczenia wybieramy Java 21. Jeśli terminal pokazuje inną wersję niż ustawiona w IDE, pamiętaj, że ustawienie Gradle JVM nie zmienia automatycznie Javy dostępnej w systemowym terminalu. Skorzystaj z pełnej ścieżki do java z JDK 21 albo popraw ustawienia PATH/JAVA_HOME według instrukcji instalatora JDK.

BuildTools wymaga też działającego Git. W Windows korzystaj z Git Bash przy budowaniu serwera, zgodnie z instrukcją Spigot. W Linux/macOS możesz użyć zwykłego terminala. Na macOS może być potrzebny pakiet narzędzi deweloperskich.

### Krok 2 — pobierz BuildTools

Pobierz plik [BuildTools.jar z oficjalnego serwera SpigotMC](https://hub.spigotmc.org/jenkins/job/BuildTools/lastSuccessfulBuild/artifact/target/BuildTools.jar) i zapisz go w katalogu BuildTools.

Otwórz terminal właśnie w tym katalogu. Sprawdź, czy widzisz pobrany plik. Wykonaj:

```bash
java -jar BuildTools.jar --rev 1.21.11
```

Opcja --rev wskazuje wersję Minecrafta, którą chcemy zbudować. Nie pomijaj jej, ponieważ wtedy narzędzie może wybrać inne wydanie.

BuildTools pobiera potrzebne pliki, przygotowuje źródła i buduje serwer. Proces może potrwać i wymaga dostępu do internetu oraz wolnego miejsca na dysku. Nie oznacza to błędu tylko dlatego, że widzisz dużo komunikatów.

Po udanym zakończeniu szukaj pliku spigot-1.21.11.jar. Nie wybieraj craftbukkit ani spigot-api. Jeżeli budowanie się nie uda, zapoznaj się z pierwszym błędem oraz BuildTools.log.txt i oficjalną instrukcją. Nie wyłączaj kontroli wersji Javy ani nie instaluj przypadkowych plików.

Źródła: [BuildTools](https://www.spigotmc.org/wiki/buildtools/), [ogłoszenie wydania Spigot 1.21.11](https://www.spigotmc.org/threads/spigot-bungeecord-1-21-11.715386/).

### Krok 3 — przygotuj katalog serwera

Skopiuj spigot-1.21.11.jar do pustego katalogu SerwerTestowy. Otwórz terminal w tym katalogu.

Uruchom:

```bash
java -Xms1G -Xmx2G -jar spigot-1.21.11.jar nogui
```

Xms określa początkową wielkość pamięci sterty, a Xmx jej maksymalny rozmiar. Dwa gigabajty to przykładowy limit dla niewielkiego lokalnego testu, nie gwarancja wystarczającej pamięci. Zostaw pamięć dla systemu, IDE i klienta gry. W razie potrzeby zamknij nieużywane aplikacje lub dopasuj limit do możliwości komputera.

nogui oznacza pracę bez dodatkowego graficznego okna serwera. Konsolą będzie terminal.

## 9. Pierwsze uruchomienie i konfiguracja

Przy pierwszej próbie serwer zwykle utworzy plik eula.txt i zakończy działanie, ponieważ nie zaakceptowano jeszcze warunków.

Przeczytaj [Minecraft EULA](https://www.minecraft.net/en-us/eula). Jeżeli akceptujesz warunki i masz prawo uruchomić serwer, otwórz eula.txt i zmień wartość na:

```properties
eula=true
```

To oświadczenie akceptacji warunków, nie sposób obejścia zabezpieczeń. Jeśli ich nie akceptujesz, nie kontynuuj uruchamiania.

Odszukaj server.properties. Jeżeli plik nie powstał podczas pierwszej próby, utwórz go w katalogu serwera z trzema ustawieniami poniżej. Serwer uzupełni pozostałe opcje.

```properties
server-ip=127.0.0.1
server-port=25565
online-mode=true
```

127.0.0.1 to adres lokalny komputera. Dzięki ustawieniu server-ip serwer nasłuchuje na interfejsie lokalnym, zamiast udostępniać port wszystkim urządzeniom w sieci. Nie przekierowuj portów routera i nie zmieniaj online-mode na false. Użyj zwykłego uwierzytelnionego konta Minecraft Java Edition.

Jeśli port 25565 jest zajęty, wybierz np. 25566 i później użyj tego samego portu w kliencie.

Ponownie uruchom serwer:

```bash
java -Xms1G -Xmx2G -jar spigot-1.21.11.jar nogui
```

Przy pierwszym pełnym starcie serwer utworzy świat oraz potrzebne katalogi. Oczekuj komunikatu Done, informującego o zakończeniu startu. Dokładne czasy i pozostałe logi będą zależały od komputera.

W konsoli serwera wpisz:

```text
stop
```

Poczekaj, aż serwer zapisze świat i zakończy proces. Nie zamykaj terminala na siłę.

Po normalnym starcie i zatrzymaniu katalog powinien zawierać między innymi:

```text
SerwerTestowy/
├── spigot-1.21.11.jar
├── eula.txt
├── server.properties
├── plugins/
├── logs/
│   └── latest.log
└── world/
```

To uproszczona struktura. Serwer może utworzyć również inne pliki i światy.

## 10. Instalujemy pierwszy plugin

Serwer powinien być zatrzymany. Otwórz w menedżerze plików katalog projektu Powitanie/build/libs, a w drugim oknie SerwerTestowy/plugins.

Skopiuj **Powitanie-1.0.0-all.jar** do plugins.

```text
PROJEKT POWITANIE                       SERWER TESTOWY
build/libs/                            plugins/
  Powitanie-1.0.0-all.jar  -- kopiuj -->  Powitanie-1.0.0-all.jar
```

*Rysunek 2. Schemat wdrożenia pluginu. Kopiujemy jeden wynik budowania do katalogu plugins zatrzymanego serwera.*

Nie kopiujemy do plugins pliku spigot-api, źródeł Kotlin ani całego katalogu build. Jeżeli wcześniej skopiowałaś zwykły JAR tej samej wersji pluginu, usuń z plugins tylko tę zbędną kopię. Powinna znajdować się tam jedna wersja Powitanie.

Uruchom serwer ponownie tym samym poleceniem java -jar dla spigot-1.21.11.jar.

## 11. Sprawdzamy, czy kod naprawdę działa

Podczas uruchamiania szukaj komunikatów podobnych do:

```text
[INFO]: [Powitanie] Enabling Powitanie v1.0.0
[INFO]: [Powitanie] Witaj! Moj pierwszy plugin dziala.
```

Pierwszy komunikat pochodzi z mechanizmu serwera, drugi z naszej metody onEnable.

To przykładowe oczekiwane linie, nie zapis rzeczywistego uruchomienia wykonanego przez autora lekcji. Serwer może stosować inne formatowanie, daty i prefiksy.

Po pełnym starcie wpisz w konsoli:

```text
plugins
```

Serwer powinien pokazać Powitanie na liście włączonych pluginów. W grze odpowiednikiem jest /plugins, ale zwykły gracz może nie mieć wymaganego uprawnienia. Na potrzeby lekcji wystarczy konsola. Sama obecność nazwy na liście nie wystarcza: sprawdź również, czy plugin jest włączony i nie zgłosił wyjątku.

### Połącz się z serwerem

Uruchom Minecraft Java Edition w wersji 1.21.11, zalogowany na swoim koncie. Wybierz Multiplayer, następnie Direct Connection (Połączenie bezpośrednie) lub Add Server.

![Ekran gry wieloosobowej Java Edition](https://www.minecraft.net/content/dam/minecraftnet/games/minecraft/screenshots/joinserver-java1.jpg?v=1712645186387)

*Rysunek 3. Ekran Multiplayer z oficjalnego poradnika Minecraft (2023, starsza wersja interfejsu). W naszej lekcji korzystamy z własnego adresu lokalnego. [Źródło i alternatywny podgląd](https://www.minecraft.net/en-us/article/how-play-minecraft-server#how-to-connect-to-a-java-edition-server).*

W polu Server Address wpisz:

```text
127.0.0.1:25565
```

Jeśli wybrałaś inny port, wpisz go zamiast 25565. Połącz się z serwerem i sprawdź, czy możesz wejść do świata.

Nie oczekuj wiadomości powitalnej w czacie. Nasz kod wypisuje ją w konsoli serwera przy włączeniu pluginu, nie przy wejściu gracza. Zdarzenie dołączania do serwera poznamy w lekcji 17.

### Sprawdź wyłączanie

Wróć do konsoli i wpisz stop. Oczekuj między innymi:

```text
[INFO]: [Powitanie] Disabling Powitanie v1.0.0
[INFO]: [Powitanie] Powitanie zostalo wylaczone.
```

Teraz udało Ci się sprawdzić obie metody cyklu życia.

## 12. Pierwsza samodzielna zmiana — udowodnij, że to Twój kod

Sama kompilacja gotowego przykładu nie wystarcza. Zmień komunikat w onEnable na:

```kotlin
logger.info("Druga wersja mojego pierwszego pluginu!")
```

W build.gradle.kts zmień version na 1.0.1, a w plugin.yml version na '1.0.1'. Pozostałe parametry pozostaw bez zmian.

Zapisz pliki, wykonaj clean build i odszukaj Powitanie-1.0.1-all.jar.

Jeżeli serwer działa, zatrzymaj go komendą stop. Usuń z katalogu plugins stary JAR Powitanie-1.0.0-all.jar i skopiuj nową wersję. Nie usuwaj świata ani plików innych pluginów.

Uruchom ponownie. Sprawdź oczekiwane komunikaty:

```text
[INFO]: [Powitanie] Enabling Powitanie v1.0.1
[INFO]: [Powitanie] Druga wersja mojego pierwszego pluginu!
```

Jeśli widzisz poprzednią wiadomość, sprawdź, czy zbudowałaś aktualny kod, czy skopiowałaś właściwy plik i czy nie pozostały dwie wersje pluginu.

Zauważ, że zmiana kodu w IntelliJ nie zmienia automatycznie kodu działającego serwera. Nasz cykl pracy wygląda tak:

```text
Zmień kod -> zbuduj JAR -> zatrzymaj serwer
          -> wymień JAR -> uruchom serwer -> sprawdź logi
```

Nie stosuj /reload do podmieniania kodu. Pełne zatrzymanie i ponowny start są w tym ćwiczeniu najprostszą, przewidywalną metodą.

## 13. Jak czytać błędy serwera?

W katalogu logs znajdziesz latest.log. To zapis komunikatów z aktualnej sesji serwera. Po zatrzymaniu możesz go otworzyć w edytorze tekstu.

Najpierw szukaj nazwy Powitanie oraz wpisów dotyczących włączenia lub wyłączenia. Jeśli wystąpił błąd, sprawdź jego rodzaj, komunikat i kolejne przyczyny (Caused by). Nie każdy komunikat WARN dotyczy Twojego pluginu.

| Objaw | Co sprawdzić? |
|---|---|
| Unable to access jarfile | Katalog roboczy i nazwę pliku wskazanego po -jar. |
| Serwer przypomina o EULA | Czy przeczytałaś i świadomie zaakceptowałaś warunki w eula.txt? |
| Address already in use | Czy inny proces zajmuje port? |
| InvalidDescriptionException | Czy plugin.yml jest poprawny i znajduje się wewnątrz JAR? |
| Cannot find main class | Czy main odpowiada pakietowi i nazwie klasy? |
| Unsupported API version | Czy wersja API pasuje do serwera? |
| UnsupportedClassVersionError | Czy serwer korzysta ze zgodnej JVM? |
| NoClassDefFoundError: kotlin/... | Czy używasz właściwego JAR-a z Kotlin runtime? |
| Plugin nie pojawia się na liście | Czy JAR znajduje się w plugins właściwego serwera? Czy został załadowany bez błędów? |
| Nadal stary komunikat | Czy nowy build został skopiowany, a serwer ponownie uruchomiony? |
| Klient nie może się połączyć | Czy serwer zakończył start, adres i port są poprawne, a wersja klienta zgodna? |

Nie usuwaj całego serwera, żeby naprawić pojedynczy błąd. Najpierw ustal, czy dotyczy środowiska, konfiguracji, budowania, ładowania pluginu czy połączenia klienta.

## 14. Zapisujemy pierwszą działającą wersję w Git

W terminalu projektu Powitanie, nie katalogu serwera, wykonaj:

```bash
git status
git diff
git add src/main/kotlin/pl/nauka/powitanie/Powitanie.kt src/main/resources/plugin.yml build.gradle.kts
git commit -m "Dodaj pierwszy cykl zycia pluginu"
```

Jeżeli repozytorium zostało już przygotowane w lekcji 15, zapiszesz kolejną wersję historii. Jeśli nie, wróć do instrukcji Git z poprzedniej lekcji.

Opcjonalnie użyj git push, jeżeli masz własne repozytorium GitHub i prawidłowo ustawiony upstream. Nie dodawaj świata gry, serwerowego JAR-a, logów, sekretów ani całego katalogu build.

Zachowaj projekt i lokalny serwer do kolejnej lekcji. Nie musisz ponownie uruchamiać BuildTools przed każdą zmianą pluginu.

## 15. Zadania do samodzielnego wykonania

### Zadanie 1 — Klasa główna (łatwe)

Wskaż klasę bazową, słowo oznaczające nadpisywanie metody i typ wyniku onEnable. Wyjaśnij, kto tworzy obiekt Powitanie.

### Zadanie 2 — Metadane (łatwe)

Odszukaj pole main i wyjaśnij, z jakich dwóch części składa się jego wartość. Sprawdź zgodność z plikiem Kotlin.

### Zadanie 3 — Komunikaty (łatwe)

Ustaw własny tekst informujący o uruchomieniu pluginu i osobny tekst informujący o jego wyłączeniu. Zbuduj JAR i sprawdź oba komunikaty.

### Zadanie 4 — Logger (średnie)

Dodaj w onEnable drugą informację: "Test loggera". Następnie dodaj ostrzeżenie "Przykladowe ostrzezenie edukacyjne". Porównaj poziomy logów, a po teście usuń demonstracyjne ostrzeżenie.

### Zadanie 5 — Własna metoda (średnie)

W klasie Powitanie utwórz prywatną metodę pokazInformacje(), która wypisze przez logger tekst "Projekt edukacyjny Kotlin". Wywołaj ją w onEnable. Nie wywołuj samodzielnie onEnable.

### Zadanie 6 — Analiza logów (średnie)

Znajdź w latest.log komunikat włączenia, komunikat własny i komunikat wyłączenia z jednej sesji. Zapisz te linie oraz wyjaśnij, dlaczego samo wejście gracza nie powtarza komunikatu onEnable.

### Zadanie 7 — Samodzielna diagnoza (średnie)

Bez psucia działającego projektu wyjaśnij, co sprawdziłabyś przy błędzie NoClassDefFoundError: kotlin/jvm/internal/Intrinsics oraz przy błędzie nieznalezionej klasy głównej. Zapisz odpowiedź w notatniku.

### Zadanie 8 — Pierwszy plugin (zaliczeniowe)

Wykonaj pełny cykl samodzielnie: zmień tekst startowy, ustaw wersję 1.0.2 w obu plikach, zbuduj JAR, zatrzymaj serwer, wymień poprzedni JAR, uruchom serwer i sprawdź nowy komunikat oraz wersję. Połącz się klientem, zatrzymaj serwer przez stop i sprawdź komunikat wyłączenia. Zapisz zmianę w Git. Jeśli klient gry chwilowo jest niedostępny, odnotuj, że sprawdziłaś jedynie start i stop w konsoli, a próbę połączenia wykonaj, gdy będzie dostępny.

## 16. Mini-test

1. Dlaczego plugin nie potrzebuje własnej funkcji main?
2. Po jakiej klasie dziedziczy Powitanie?
3. Kiedy serwer wywołuje onEnable?
4. Czy wejście gracza wywołuje onEnable?
5. Czym różnią się logger.info i logger.warning?
6. Co określa pole main w plugin.yml?
7. Który JAR kopiujemy do plugins?
8. Czy BUILD SUCCESSFUL dowodzi poprawnego załadowania pluginu?
9. Dlaczego zatrzymujemy serwer przed wymianą JAR-a?
10. Gdzie szukać logów z aktualnej sesji?

---

## 17. Odpowiedzi i przykładowe rozwiązania

### Zadanie 1 — klasa główna

Klasa bazowa to JavaPlugin. Override oznacza nadpisywanie metody. onEnable ma typ Unit. Obiekt pluginu tworzy mechanizm ładowania serwera.

### Zadanie 2 — metadane

Pełna nazwa pl.nauka.powitanie.Powitanie składa się z pakietu pl.nauka.powitanie oraz klasy Powitanie.

### Zadanie 3 — komunikaty

W klasie Powitanie możesz użyć:

```kotlin
override fun onEnable() {
    logger.info("Moj plugin jest gotowy!")
}

override fun onDisable() {
    logger.info("Do zobaczenia na serwerze!")
}
```

Zbuduj i wdróż plik zgodnie z lekcją. Sprawdź teksty podczas startu i normalnego zatrzymania.

### Zadanie 4 — logger

```kotlin
override fun onEnable() {
    logger.info("Witaj! Moj pierwszy plugin dziala.")
    logger.info("Test loggera")
    logger.warning("Przykladowe ostrzezenie edukacyjne")
}
```

W konsoli powinny pojawić się dwa komunikaty informacyjne i ostrzeżenie. Dokładna prezentacja zależy od konfiguracji logów. Usuń demonstracyjne ostrzeżenie po próbie.

### Zadanie 5 — własna metoda

Poniższy fragment umieść wewnątrz klasy Powitanie, zastępując jej wcześniejsze onEnable:

```kotlin
override fun onEnable() {
    logger.info("Witaj! Moj pierwszy plugin dziala.")
    pokazInformacje()
}

private fun pokazInformacje() {
    logger.info("Projekt edukacyjny Kotlin")
}
```

Serwer wywołuje onEnable, a onEnable wywołuje naszą własną metodę. Nie ma potrzeby ręcznie uruchamiać metod cyklu życia.

### Zadanie 6 — analiza logów

Oczekujemy linii Enabling Powitanie, własnego komunikatu i linii Disabling Powitanie oraz komunikatu wyłączenia. onEnable jest związane z włączeniem pluginu, a nie z graczem.

### Zadanie 7 — diagnoza

Brak klasy Kotlin sugeruje problem z bibliotekami dostępnymi podczas wykonywania. Sprawdź właściwy JAR Shadow i jego zawartość. Brak klasy głównej sugeruje problem z plugin.yml, nazwą pakietu, klasy lub zawartością archiwum.

### Zadanie 8 — zaliczenie

Oczekujemy Powitanie-1.0.2-all.jar, wersji 1.0.2 w logu włączania, własnego nowego komunikatu i poprawnego wyłączenia. W katalogu plugins ma zostać jedna wersja pluginu. Commit zapisuje zmiany źródłowe. Próba połączenia klientem sprawdza dodatkowo dostęp do testowego świata.

### Mini-test — odpowiedzi

1. Jest ładowany i uruchamiany przez serwer.
2. JavaPlugin.
3. Podczas włączania pluginu.
4. Nie.
5. Info jest informacją, warning ostrzeżeniem.
6. Pełną nazwę klasy głównej.
7. W naszym projekcie plik z końcówką -all.jar.
8. Nie, tylko pomyślne wykonanie zadań budowania.
9. Aby bezpiecznie zakończyć poprzedni proces i uruchomić nowy kod w nowej sesji.
10. logs/latest.log w katalogu serwera.

---

## 18. Zaliczenie Poziomu III

Poziom III możesz uznać za opanowany, jeśli potrafisz:

- wyjaśnić wybór Spigot API (lekcja 14);
- przygotować projekt w IDE, skonfigurować i zbudować go (lekcja 15);
- samodzielnie zmienić kod, uruchomić lokalny serwer, zainstalować plugin i odczytać jego komunikaty (lekcja 16).

Nie musisz jeszcze znać wszystkich metod API. Najważniejsze, że rozumiesz, jak kod trafia do serwera i jak potwierdzić jego działanie.

**Gotowy kod referencyjny:** [Powitanie.kt](../projekty/16_powitanie/src/main/kotlin/pl/nauka/powitanie/Powitanie.kt) oraz [plugin.yml](../projekty/16_powitanie/src/main/resources/plugin.yml). To pliki wersji 1.0.0 do wykorzystania w projekcie Gradle przygotowanym w lekcji 15, nie samodzielny projekt z Wrapperem ani gotowy JAR.

## Źródła i uwagi

- [Spigot 1.21.11 — ogłoszenie wydania](https://www.spigotmc.org/threads/spigot-bungeecord-1-21-11.715386/)
- [Spigot — BuildTools](https://www.spigotmc.org/wiki/buildtools/)
- [Spigot — instalacja](https://www.spigotmc.org/wiki/spigot-installation/)
- [Spigot API — JavaPlugin](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/plugin/java/JavaPlugin.html) — dokumentacja aktualnego API, podstawowe metody cyklu życia.
- [Spigot — Maven](https://www.spigotmc.org/wiki/spigot-maven/)
- [Spigot — plugin.yml](https://www.spigotmc.org/wiki/plugin-yml/)
- [Minecraft EULA](https://www.minecraft.net/en-us/eula)
- [Minecraft — połączenie z serwerem Java Edition](https://help.minecraft.net/hc/en-us/articles/32899741198989-Play-Minecraft-Java-Edition-Online-in-a-Multiplayer-Server)
- [Minecraft — ilustrowany poradnik multiplayer](https://www.minecraft.net/en-us/article/how-play-minecraft-server)
- [JetBrains — Gradle tasks](https://www.jetbrains.com/help/idea/work-with-gradle-tasks.html)

Konfiguracja i instrukcje zostały sprawdzone na podstawie dokumentacji dostępnej w dniu 13 grudnia 2026. Autor materiału nie wykonał rzeczywistego uruchomienia Spigot ani pełnego budowania Gradle w środowisku testowym. Przykładowe logi to oczekiwane wyniki do samodzielnego zweryfikowania. Ilustracje zewnętrzne przedstawiają przykłady z dokumentacji, nie własną sesję testową.

**Koniec Poziomu III — gratulacje!**

**Następna: Poziom IV — Lekcja 1 (17) — Zdarzenia i gracze.**

Poznamy Listener, @EventHandler, Player i UUID. Wtedy nasz plugin Powitanie będzie mógł faktycznie zareagować na wejście gracza do gry.
