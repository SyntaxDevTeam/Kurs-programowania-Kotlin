# Poziom III — Lekcja 2 (15) — Przygotowanie IDE do pisania pluginów Minecraft

**Poziom:** III — Narzędzia, silniki serwerowe i pierwszy plugin  
**Lekcja:** 2 z 3 w Poziomie III (15 z 36 w całym kursie)  
**Temat:** Minecraft Development, kreator projektu Spigot, Kotlin, Gradle, budowanie JAR, Git i GitHub  
**Czas:** 60–90 minut (pierwsze pobieranie zależności może wydłużyć ćwiczenie)  
**Potrzebujesz:** IntelliJ IDEA, dostęp do internetu, JDK 21 (możesz zachować również JDK 25 z lekcji 1), Git i opcjonalnie konto GitHub  
**Wymagana wiedza:** lekcje 1–14, w szczególności wybór platformy i API

---

> W tej lekcji przygotujemy projekt **Powitanie** z karty projektu opracowanej w lekcji 14. Zbudujemy jego szablon i odnajdziemy gotowy plik JAR. Jeszcze nie implementujemy powitania ani nie uruchamiamy serwera. Cykl życia pluginu i jego pierwszy start poznasz w lekcji 16, a powitanie gracza po dołączeniu — podczas nauki zdarzeń w lekcji 17.
>
> Kod zależny od API Minecrafta uruchamiamy w odpowiednio skonfigurowanym projekcie IntelliJ IDEA/Gradle. Dlatego przykłady tej lekcji są oznaczone jako `kotlin`, a nie `kotlin-run`.
>
> Ilustracje są rzeczywistymi zrzutami z dokumentacji Minecraft Development i JetBrains, a nie zrzutami wykonanymi podczas budowania naszego projektu. Niektóre przedstawiają starszy kreator, Paper, inny język lub przykładowy projekt. Pod każdym obrazem wyjaśniamy, co należy wybrać w naszym ćwiczeniu. Nazwy przycisków mogą się różnić zależnie od wersji IDE i rozszerzenia. Źródła sprawdzono 11 grudnia 2026.

## 1. Co dzisiaj przygotujemy?

W poprzedniej lekcji ustaliliśmy, że Powitanie będzie pluginem serwera gry korzystającym ze Spigot API. Nie potrzebujemy moda klienta ani proxy.

Dotychczas tworzyłaś zwykłe programy Kotlin. Teraz potrzebujemy projektu, który ma dostęp do API serwera i potrafi przygotować archiwum zrozumiałe dla systemu pluginów Minecrafta.

Zamiast samodzielnie tworzyć wszystkie katalogi i pliki od początku, skorzystamy z rozszerzenia **Minecraft Development** dla IntelliJ IDEA. Kreator przygotuje szkielet projektu, a my nauczymy się rozumieć jego zawartość.

Po tej lekcji będziesz potrafiła:

- zainstalować Minecraft Development i użyć kreatora;
- dobrać platformę, język, system budowania oraz JDK;
- odnaleźć kod, zasoby, metadane i konfigurację Gradle;
- odróżnić API od biblioteki uruchomieniowej Kotlina;
- zbudować szablon i sprawdzić zawartość jego JAR-a;
- zapisać pierwszą wersję projektu w Git i opcjonalnie GitHub.

## 2. Krok pierwszy — instalacja Minecraft Development

Minecraft Development to rozszerzenie środowiska programistycznego. Pomaga tworzyć projekty Minecraft, rozpoznawać ich strukturę i korzystać z ułatwień przy pisaniu kodu. Nie jest pluginem instalowanym na serwerze Minecraft.

Jeśli masz już IntelliJ IDEA z pierwszej lekcji, nie musisz instalować go ponownie. Sprawdź aktualizacje IDE i wybierz stabilną wersję rozszerzenia zgodną z Twoją wersją IntelliJ.

1. Uruchom IntelliJ IDEA.
2. Otwórz **File → Settings** (Linux/Windows: Ctrl+Alt+S; w macOS użyj ustawień IntelliJ IDEA).
3. Wybierz **Plugins**, następnie **Marketplace** lub wyszukaj w dostępnych rozszerzeniach.
4. Wpisz dokładnie `Minecraft Development`.
5. Sprawdź, czy to rozszerzenie projektu Minecraft Dev. [Oficjalna karta w Marketplace](https://plugins.jetbrains.com/plugin/8327-minecraft-development/).
6. Kliknij **Install**. Jeżeli IDE poprosi o ponowne uruchomienie, wykonaj restart.

![Ustawienia Plugins i przycisk Install w IntelliJ IDEA](https://resources.jetbrains.com/help/img/idea/2026.3/install_plugin_settings.png)

*Rysunek 1. Panel instalowania rozszerzeń — dokumentacja IntelliJ IDEA 2026.3. Na zdjęciu wyszukano inne rozszerzenie; Ty wpisz Minecraft Development. [Źródło: JetBrains](https://www.jetbrains.com/help/idea/managing-plugins.html).*

Po restarcie sprawdź zakładkę Installed. Minecraft Development powinien być zainstalowany i włączony.

Jeśli rozszerzenie nie pojawia się w wynikach, sprawdź połączenie z Marketplace i zgodność wersji IDE. Na [stronie projektu](https://mcdev.io/install/) znajdują się instrukcje instalacji. Nie pobieraj przypadkowych archiwów z nieznanych stron.

## 3. Krok drugi — wybieramy wersje do ćwiczenia

Wybór wersji to decyzja dotycząca całego projektu. W naszym przypadku przyjmujemy:

| Element | Wartość w ćwiczeniu |
|---|---|
| Nazwa projektu | Powitanie |
| Platforma | Spigot |
| Minecraft | 1.21.11 |
| JDK do kompilacji | 21 |
| Docelowa JVM pluginu | 21 |
| Język | Kotlin |
| Kotlin w konfiguracji referencyjnej | 2.3.20 |
| System budowania | Gradle |
| Gradle w konfiguracji referencyjnej | 9.3.0 |
| Pakowanie bibliotek | Shadow 9.3.0 |
| Wersja pluginu | 1.0.0 |

To ustalony zestaw ćwiczeniowy, a nie lista najnowszych wersji. Spigot publikuje API dla Minecraft 1.21.11, a ta linia gry wymaga Java 21. Kotlin 2.3.20 ma udokumentowaną zgodność z Gradle 9.3.0, a Shadow 9.3.0 wymaga co najmniej Gradle 9.0 i Java 17.

W lekcji 1 korzystałaś z JDK 25. Nie musisz go usuwać. Możesz doinstalować JDK 21, np. Eclipse Temurin, przez kreator IntelliJ. Dzisiaj dla uproszczenia wybierzemy JDK 21 zarówno do projektu, jak i uruchamiania Gradle. Jeśli korzystasz z JDK 25 do uruchamiania Gradle, Gradle 9.3.0 je obsługuje, lecz nadal potrzebujesz toolchainu 21 do kompilacji według naszego przykładu.

Nie wybieramy najnowszej wersji gry tylko dlatego, że znajduje się najwyżej na liście. Na następnym spotkaniu uruchomimy serwer Spigot 1.21.11 i klienta zgodnego z tym serwerem.

Źródła: [Spigot Maven](https://www.spigotmc.org/wiki/spigot-maven/), [BuildTools](https://www.spigotmc.org/wiki/buildtools/), [Kotlin 2.3.20](https://kotlinlang.org/docs/whatsnew2320.html), [zgodność Gradle i JDK](https://docs.gradle.org/9.3.0/userguide/compatibility.html), [Shadow](https://gradleup.com/shadow/).

## 4. Krok trzeci — tworzymy projekt w kreatorze

Wybierz **New Project** na ekranie startowym albo **File → New → Project** w otwartym IDE. Na liście generatorów poszukaj pozycji **Minecraft**.

![Kreator Minecraft z grupą Plugin, szablonami Paper, Spigot i Sponge oraz wyborem języka](https://mcdev.io/assets/gettingstarted/paper-creator.png)

*Rysunek 2. Rzeczywisty kreator z dokumentacji Minecraft Development. Zrzut pokazuje przykładową konfigurację Paper i Java dla Minecraft 1.21; dokładna wersja IDE nie została podana. W naszym projekcie zaznacz Spigot oraz Kotlin, zgodnie z poniższą tabelą. [Źródło: Minecraft Dev](https://mcdev.io/docs/create.html).*

Ustaw następujące pola (część może znajdować się w rozwijanych sekcjach):

| Pole kreatora | Wartość |
|---|---|
| Name | Powitanie |
| Location | Własny katalog projektów, np. katalog Projects |
| Create Git repository | Zaznacz, jeśli Git jest dostępny |
| Groups / Platform Type | Plugin |
| Templates / Bukkit Platform | Spigot |
| Build System | Gradle |
| Language | Kotlin |
| Minecraft Version | 1.21.11 |
| Plugin Name | Powitanie |
| Main Class | pl.nauka.powitanie.Powitanie |
| JDK | Temurin 21 lub inny zgodny JDK 21 |

Jeśli kreator udostępnia wybór Gradle DSL, wybierz Kotlin DSL. Nie myl języka kodu pluginu z językiem skryptów Gradle: można tworzyć plugin w Kotlinie nawet z konfiguracją Gradle w innym DSL. W kursie chcemy mieć pliki `.gradle.kts`.

W niektórych wersjach kreatora wybór Spigot znajduje się pod Bukkit, w innych na osobnej liście Templates.

Rozwiń **Build System Properties**.

![Pola Group ID, Artifact ID i Version w kreatorze Minecraft Development](https://mcdev.io/assets/gettingstarted/creator-build-system-properties.png)

*Rysunek 3. Identyfikatory projektu w kreatorze Minecraft Development. Przykładowe wartości na zdjęciu należy zastąpić wartościami z tabeli. Dokładna wersja IDE nie została podana. [Źródło: Minecraft Dev](https://mcdev.io/docs/create.html).*

| Pole | Wartość |
|---|---|
| Group ID | pl.nauka |
| Artifact ID | Powitanie |
| Version | 1.0.0 |
| Description (opcjonalnie) | Pierwszy plugin edukacyjny |

Group ID pomaga identyfikować grupę projektów. Używamy przykładowej nazwy pl.nauka, nie oznacza ona posiadania domeny ani publikacji biblioteki. Artifact ID identyfikuje konkretny projekt, a Version określa jego wersję. Nazwa pakietu porządkuje klasy w kodzie.

Sprawdź pełną nazwę Main Class po zmianie innych pól. W kreatorze część wartości może aktualizować się automatycznie.

Nie zaznaczaj opcji Paper Manifest, jeśli widzisz ją przy alternatywnym szablonie. Potrzebujemy klasycznego plugin.yml.

Kliknij Create i poczekaj na zaimportowanie projektu.

### Jeśli nie widzisz szablonu Spigot

Dostępność szablonów zależy od wydania Minecraft Development. Najpierw sprawdź, czy rozszerzenie jest włączone, czy kreator znajduje się w grupie Plugin i czy lista wersji została pobrana.

Jeśli dana wersja kreatora oferuje wyłącznie Paper, możesz użyć go jako punktu wyjścia: Kotlin, Gradle, klasyczny manifest plugin.yml, bez funkcji specyficznych dla Paper. Następnie dostosuj wygenerowany projekt do konfiguracji Spigot z sekcji 7, usuwając zależność paper-api i ustawienia właściwe wyłącznie Paper. Nie używaj paper-plugin.yml. Jeśli generator nie oferuje wersji 1.21.11, konfigurację API i metadane ustaw według sekcji 7–8.

Jeżeli nie ma generatora Minecraft mimo prawidłowej instalacji, nie twórz przypadkowo projektu Fabric. Sprawdź dokumentację [Minecraft Dev](https://mcdev.io/docs/create.html). Awaryjnie możesz utworzyć zwykły jednomodułowy projekt Kotlin/JVM z Gradle i odtworzyć podaną niżej strukturę, ale główną ścieżką lekcji pozostaje kreator Minecraft Development.

## 5. Krok czwarty — poznajemy strukturę projektu

Po utworzeniu projektu IDE może przez chwilę pobierać Gradle i biblioteki. Nie zaczynaj od usuwania czerwonych podkreśleń — najpierw poczekaj na zakończenie synchronizacji.

![Panel Project i otwarta klasa główna przykładowego pluginu](https://mcdev.io/assets/gettingstarted/paper-blank-project.png)

*Rysunek 4. Przykładowy projekt wygenerowany przez Minecraft Development. Zrzut pokazuje szablon w Java z konfiguracją Gradle Groovy. Służy jedynie do wskazania panelu Project, katalogów src/main/resources i plików Wrappera. W naszym ćwiczeniu kod znajduje się w kotlin, a skrypty mają końcówkę .kts. Dokładna wersja IDE nie została podana. [Źródło: Minecraft Dev](https://mcdev.io/docs/create.html).*

W panelu Project (View → Tool Windows → Project) odszukaj następujące elementy. IDE może wyświetlać pakiet jako jeden zwinięty wpis pl.nauka.powitanie.

```text
Powitanie/
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
├── gradlew.bat
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
└── src/
    └── main/
        ├── kotlin/
        │   └── pl/nauka/powitanie/
        │       └── Powitanie.kt
        └── resources/
            └── plugin.yml
```

| Element | Przeznaczenie |
|---|---|
| src/main/kotlin | Tutaj piszemy kod pluginu. |
| src/main/resources | Pliki dołączane do JAR-a, np. plugin.yml. |
| build.gradle.kts | Konfiguracja budowania i zależności. |
| settings.gradle.kts | Ustawienia projektu Gradle, m.in. jego nazwa. |
| gradlew / gradlew.bat | Skrypty uruchamiające Gradle Wrapper. |
| gradle/wrapper | Pliki określające i uruchamiające wersję Gradle. |
| build | Katalog wygenerowany przez budowanie, nie kod źródłowy. |

Kreator może wygenerować również gradle.properties, .gitignore lub dodatkowe ustawienia IDE. Nie trzeba poznawać wszystkich od razu.

Plik settings.gradle.kts w naszym jednomodułowym projekcie powinien określać nazwę:

```kotlin
rootProject.name = "Powitanie"
```

Jeżeli kreator wygenerował skrypty Groovy zamiast Kotlin DSL, po wykonaniu kopii zmień nazwy skryptów na build.gradle.kts i settings.gradle.kts i użyj odpowiednich treści z lekcji. Nie pozostawiaj jednocześnie dwóch skryptów budowania dla tego samego projektu. Nie usuwaj Wrappera.

## 6. Gradle i Gradle Wrapper — do czego służą?

Gradle automatyzuje budowanie. Pobiera biblioteki, kompiluje kod Kotlina, kopiuje zasoby i tworzy JAR. Nie jest silnikiem Minecrafta. Nie jest też samym kompilatorem.

Wrapper pozwala uruchomić wersję Gradle wskazaną w pliku gradle/wrapper/gradle-wrapper.properties. Dzięki niemu nie musimy instalować Gradle globalnie.

Otwórz terminal IntelliJ IDEA (View → Tool Windows → Terminal). Upewnij się, że bieżący katalog zawiera build.gradle.kts.

Linux/macOS:

```bash
./gradlew --version
```

Windows (PowerShell):

```powershell
.\gradlew.bat --version
```

Jeżeli na Linuksie skrypt nie ma prawa wykonania, użyj `chmod +x gradlew`. Sprawdź wersję Gradle oraz JVM. W ustawieniach **Build, Execution, Deployment → Build Tools → Gradle** wybierz Wrapper projektu i JDK 21 jako Gradle JVM. Warto również sprawdzić ustawienie Project SDK.

Jeśli szablon korzysta z innego zestawu wersji, możemy sprowadzić go do referencyjnego zestawu. W działającym projekcie wykonaj:

```bash
./gradlew wrapper --gradle-version 9.3.0
./gradlew wrapper --gradle-version 9.3.0
```

W Windows użyj .\gradlew.bat. Dwa wywołania pozwalają zaktualizować ustawienie dystrybucji i pliki Wrappera przy użyciu nowej wersji. Jeżeli stary Wrapper nie może wystartować na wybranym JDK, najpierw użyj JDK zgodnego z tym Wrapperem lub utwórz nowy projekt z działającą konfiguracją. Jeżeli stary skrypt budowania powoduje błąd konfiguracji, najpierw dopasuj go do wersji narzędzi zamiast wielokrotnie ponawiać ten sam build.

## 7. Krok piąty — czytamy konfigurację Gradle

Kreator wygenerował ustawienia budowania. Nie będziemy uczyć się ich na pamięć. Chcemy jednak wiedzieć, po co są poszczególne bloki i jak sprawdzić, że plugin rzeczywiście powstaje dla Spigot.

Poniższy skrypt to **referencyjna konfiguracja naszego prostego projektu**, nie dokładny zapis tego, co każda wersja kreatora wygeneruje automatycznie. Jeśli chcesz mieć takie same pliki i nazwy JAR-ów jak w lekcji, zastąp zawartość głównego build.gradle.kts tym skryptem po zapewnieniu kompatybilnego Wrappera. Nie dopisuj drugiego bloku plugins ani drugiej zależności API do istniejącej konfiguracji. Zachowaj potrzebne ustawienia Wrappera i Git.

```kotlin
plugins {
    kotlin("jvm") version "2.3.20"
    id("com.gradleup.shadow") version "9.3.0"
}

group = "pl.nauka"
version = "1.0.0"

repositories {
    mavenCentral()
    maven("https://hub.spigotmc.org/nexus/content/repositories/snapshots/")
}

dependencies {
    compileOnly("org.spigotmc:spigot-api:1.21.11-R0.1-SNAPSHOT")
    implementation(kotlin("stdlib"))
}

kotlin {
    jvmToolchain(21)
}

tasks.shadowJar {
    archiveClassifier.set("all")
}

tasks.build {
    dependsOn(tasks.shadowJar)
}
```

### plugins

To rozszerzenia **Gradle**, a nie pluginy Minecraft.

kotlin("jvm") umożliwia kompilowanie naszego kodu na JVM. Shadow pomaga przygotować JAR zawierający potrzebne biblioteki uruchomieniowe.

### group i version

Opisują nasz projekt. Wersja 1.0.0 jest wersją pluginu Powitanie. Nie jest wersją Minecrafta, Kotlina ani Gradle.

### repositories

Maven Central i repozytorium Spigot to miejsca, z których Gradle pobiera potrzebne zależności. Nie pobieramy ręcznie spigot-api.jar i nie umieszczamy go w katalogu src.

### dependencies — najważniejsza różnica

Z lekcji 14 pamiętasz, że API i serwer to dwie różne rzeczy.

`compileOnly` udostępnia Spigot API przy kompilacji. Nasz plugin może używać jego klas, ale nie powinien pakować API serwera do własnego JAR-a. Serwer Spigot zapewni je podczas działania.

`implementation` udostępnia bibliotekę podczas kompilacji i wykonania. Samo użycie implementation nie pakuje automatycznie biblioteki do zwykłego JAR-a. W naszym projekcie to Shadow dołączy wymagane klasy biblioteki standardowej Kotlina do większego archiwum.

Wtyczka Kotlin/JVM zazwyczaj dodaje stdlib automatycznie. Tutaj zapisujemy ją jawnie, żeby łatwiej zobaczyć, skąd bierze się biblioteka uruchomieniowa. Nie pakujemy do pluginu całego kompilatora Kotlin.

| Zależność | Kiedy jest potrzebna? | Kto ją zapewnia? |
|---|---|---|
| Spigot API | Kompilacja i działanie na serwerze | Gradle przy kompilacji, serwer przy uruchomieniu |
| Kotlin stdlib | Kompilacja i działanie kodu Kotlin | Gradle przy kompilacji, nasz JAR Shadow przy uruchomieniu |

### jvmToolchain

Wybiera JDK do kompilacji i domyślny poziom docelowej JVM dla kodu Kotlina w tej konfiguracji. Chcemy, by nasz plugin mógł działać na JVM 21. Nie ustawiaj wersji 25 tylko dlatego, że masz również zainstalowane JDK 25.

### tasks.shadowJar i tasks.build

Shadow utworzy dodatkowy plik z końcówką -all.jar. Ustawiamy też, aby zwykłe zadanie build wykonało shadowJar. Dzięki temu łatwo będzie odróżnić zwykły JAR od tego zawierającego bibliotekę Kotlina.

Nie musisz jeszcze znać pojęć shading, relocation ani szczegółów classloaderów. Wrócimy do nich w późniejszych lekcjach.

## 8. Klasa główna i plugin.yml

Kreator powinien utworzyć klasę główną. Jeżeli nazwy lub pakiet różnią się od naszego przykładu, dopasuj je teraz. Na razie zostawiamy minimalny szablon — bez własnych funkcjonalności.

```kotlin
package pl.nauka.powitanie

import org.bukkit.plugin.java.JavaPlugin

class Powitanie : JavaPlugin() {
    override fun onEnable() {
        // Tutaj w następnej lekcji dodamy kod uruchamiania.
    }

    override fun onDisable() {
        // Tutaj w następnej lekcji dodamy kod wyłączania.
    }
}
```

Plik powinien znajdować się w src/main/kotlin/pl/nauka/powitanie/Powitanie.kt. Nie dodawaj funkcji main(). W przyszłości to serwer utworzy i uruchomi nasz plugin. Znaczenie JavaPlugin i obu metod omówimy dokładnie w lekcji 16.

W src/main/resources/plugin.yml ustaw:

```yaml
name: Powitanie
version: '1.0.0'
main: pl.nauka.powitanie.Powitanie
api-version: '1.21.11'
description: Pierwszy plugin edukacyjny
```

YAML to tekstowy format danych i konfiguracji. Dzisiaj wystarczy wiedzieć, że wcięcia mają znaczenie, a wartość main musi być pełną nazwą naszej klasy. Nie jest to ścieżka do pliku .kt.

Kreator może zastosować zmienną wersji w pliku plugin.yml i rozwijać ją przez Gradle podczas budowania. W naszym referencyjnym szablonie podajemy wersję wprost; przy zmianie wersji pamiętaj zmienić oba pliki. Nie używamy jeszcze automatyzacji wersjonowania.

Jeśli szablon Paper zawierał paper-plugin.yml, w tym ćwiczeniu zastępujemy go klasycznym plugin.yml. Sprawdź, czy nie pozostała zależność paper-api ani importy specyficzne dla Paper.

Źródło: [Spigot — plugin.yml](https://www.spigotmc.org/wiki/plugin-yml/).

## 9. Krok szósty — synchronizujemy i budujemy projekt

Po zmianie build.gradle.kts IntelliJ może wyświetlić przycisk **Sync Gradle Changes** lub **Load Gradle Changes**. Kliknij go. Możesz także otworzyć panel Gradle i odświeżyć projekt.

Jeżeli pobieranie bibliotek nie powiedzie się, nie ignoruj błędu. Sprawdź adres repozytorium, wersję zależności, połączenie internetowe i czy Gradle nie pracuje w trybie offline.

Gdy synchronizacja się zakończy, klasa JavaPlugin powinna być rozpoznawana. Ustaw kursor na jej nazwie i spróbuj przejść do deklaracji (Ctrl+B w typowym układzie klawiszy). Możesz w ten sposób oglądać dokumentację klas i metod.

W panelu **Gradle** (View → Tool Windows → Gradle) znajdź projekt Powitanie → Tasks → build → build. Dwukrotne kliknięcie zadania uruchamia budowanie.

![Panel Gradle z rozwiniętą grupą build i zadaniem build](https://resources.jetbrains.com/help/img/idea/2026.2/gradle_build_task.png)

*Rysunek 5. Miejsce uruchamiania zadania build, IntelliJ IDEA 2026.2. Na ilustracji jest przykładowy projekt gradle_publish; u Ciebie będzie Powitanie. [Źródło: JetBrains](https://www.jetbrains.com/help/idea/add-a-gradle-library-to-the-maven-repository.html).*

Jeśli nie widzisz listy zadań, możesz użyć terminala. Oba sposoby uruchamiają Gradle.

Linux/macOS:

```bash
./gradlew clean build
```

Windows:

```powershell
.\gradlew.bat clean build
```

clean usuwa stare wyniki budowania. build kompiluje kod, przetwarza zasoby i wykonuje skonfigurowane sprawdzenia. W naszej konfiguracji uruchamia również shadowJar.

![Przykładowy wynik działania Gradle i komunikat BUILD SUCCESSFUL](https://resources.jetbrains.com/help/img/idea/2026.3/gradle_task_run_result.png)

*Rysunek 6. Okno wyniku zadania Gradle — IntelliJ IDEA 2026.3. To wynik innego projektu i zadania testClasses, nie test naszego pluginu. Odszukaj komunikat BUILD SUCCESSFUL w swoim wyniku budowania. [Źródło: JetBrains](https://www.jetbrains.com/help/idea/work-with-gradle-tasks.html).*

Jeżeli widzisz BUILD FAILED, odszukaj pierwszy rzeczywisty błąd. BUILD SUCCESSFUL oznacza, że zadania budowania się powiodły. Nie oznacza jeszcze, że plugin działa poprawnie na serwerze.

## 10. Krok siódmy — odnajdujemy pierwszy JAR

W katalogu build/libs powinny pojawić się dwa archiwa wynikające z naszego referencyjnego skryptu:

```text
build/libs/
├── Powitanie-1.0.0.jar
└── Powitanie-1.0.0-all.jar
```

![Plik JAR widoczny w katalogu build/libs w panelu Project](https://resources.jetbrains.com/help/img/idea/2026.2/gradle_publish_jar.png)

*Rysunek 7. Lokalizacja gotowego JAR-a w IntelliJ IDEA 2026.2. To przykładowa biblioteka gradle_publish, nie zbudowane Powitanie. W naszym projekcie szukaj pliku Powitanie-1.0.0-all.jar. [Źródło: JetBrains](https://www.jetbrains.com/help/idea/add-a-gradle-library-to-the-maven-repository.html).*

Jeśli katalog build jest ukryty w widoku IDE, otwórz katalog projektu w menedżerze plików.

Zwykły JAR zawiera skompilowane klasy i zasoby naszego projektu. Wersja -all.jar zawiera również potrzebną bibliotekę standardową Kotlina. **W lekcji 16 wykorzystamy Powitanie-1.0.0-all.jar**, nie oba pliki jednocześnie.

Aby obejrzeć zawartość archiwum, skorzystaj z narzędzia jar dostępnego w JDK. W terminalu, w katalogu projektu:

```bash
jar tf build/libs/Powitanie-1.0.0-all.jar
```

Na liście odszukaj trzy przykładowe wpisy:

```text
plugin.yml
pl/nauka/powitanie/Powitanie.class
kotlin/Unit.class
```

To wybrane oczekiwane wpisy, nie pełny wydruk. Nie powinno być w nim dołączonej klasy org/bukkit/plugin/java/JavaPlugin.class, ponieważ Spigot API jest zależnością compileOnly.

Nie klikaj dwukrotnie JAR-a, żeby uruchomić plugin. Nie wykonuj też java -jar dla pliku Powitanie. Plugin nie jest samodzielną aplikacją z funkcją main. Zostanie załadowany przez serwer w kolejnej lekcji.

### Jak wygląda budowanie?

```text
Powitanie.kt ── kompilator Kotlin ── Powitanie.class
                                           |
plugin.yml ────────────────────────────────+
                                           |
Kotlin stdlib ─────────────────────────────+
                                           v
                                 JAR pluginu (-all)
```

Spigot API umożliwia kompilację, ale nie jest składnikiem, który dodajemy do naszego JAR-a.

## 11. Krok ósmy — pierwsza wersja w Git

Skoro mamy przygotowany projekt, warto zapisać jego stan. Git będzie przechowywał historię kodu, a nie każdą kopię zbudowanego JAR-a.

W terminalu sprawdź:

```bash
git --version
git status
```

Jeżeli zaznaczyłaś Create Git repository, repozytorium może już istnieć. Jeżeli nie istnieje i katalog nie należy do innego repozytorium, utwórz je:

```bash
git init -b main
```

Sprawdź nazwę gałęzi przez `git branch --show-current`. W dalszej instrukcji zakładamy main. Nie zmieniaj nazw gałęzi w cudzym lub istniejącym współdzielonym projekcie. Dla nowego lokalnego projektu bez origin możesz zmienić nazwę aktualnej gałęzi na main poleceniem git branch -m main, jeśli taka gałąź jeszcze nie istnieje.

Jeśli Git wymaga danych autora, ustaw je lokalnie, zastępując przykładowy adres własnym lub adresem noreply GitHub:

```bash
git config user.name "Ola"
git config user.email "ola@example.com"
```

Utwórz lub uzupełnij .gitignore w katalogu głównym:

```gitignore
.gradle/
.kotlin/
build/
.idea/
*.iml
local.properties
.env
```

Nie ignoruj całego katalogu gradle/ — Wrapper powinien być częścią repozytorium, również jego plik JAR. Nie umieszczaj w historii haseł, tokenów ani lokalnych danych serwera.

Zapisz szablon:

```bash
git status
git add .
git diff --cached --stat
git commit -m "Przygotuj szablon pluginu Powitanie"
git log --oneline -n 3
```

Przed commitem sprawdź listę przygotowanych plików. Powinny zawierać kod, plugin.yml, ustawienia Gradle, Wrapper i .gitignore, a nie katalog build. Jeśli omyłkowo przygotowałaś niepotrzebny plik, przed pierwszym commitem możesz usunąć go z indeksu poleceniem git rm --cached NAZWA_PLIKU (nie usuwa pliku z dysku). W repozytorium z wcześniejszym commitem można użyć git restore --staged NAZWA_PLIKU.

Commit jest lokalnym zapisem historii. Nie wysyła automatycznie projektu do internetu.

## 12. Opcjonalnie — własne repozytorium na GitHub

### Gdzie przećwiczyć Git i GitHub krok po kroku?

**Jeśli to Twoje pierwsze repozytorium**, możesz teraz otworzyć warsztat [38 — konto i pierwsze repozytorium](https://github.com/SyntaxDevTeam/Kurs-programowania-Kotlin/blob/main/lekcje/38_GIT_GITHUB_PIERWSZE_REPOZYTORIUM.md), a potem [39 — codzienna praca w IntelliJ IDEA](https://github.com/SyntaxDevTeam/Kurs-programowania-Kotlin/blob/main/lekcje/39_GIT_CLONE_FETCH_PULL_I_INTELLIJ.md). Zobaczysz tam zrzuty ekranu, konfigurację bezpiecznego logowania oraz ćwiczenie z dwiema kopiami projektu. Wróć tutaj, gdy na GitHubie zobaczysz pierwszy commit.

Pracuj dalej w katalogu **Powitanie**. W przykładach warsztatu zastąp nazwę SimpleWarpX-lab nazwą Powitanie. Zachowaj istniejący commit z kroku ósmego. Jeżeli połączyłaś już projekt z GitHubem w warsztacie, pomiń poniższe dodawanie origin i przejdź do kontroli wyniku. Nie musisz jeszcze znać kodu SimpleWarpX.

**Na później** zachowaj kolejne części warsztatu. Gdy zechcesz bezpiecznie wypróbować zmianę, zajrzyj do lekcji [40 — gałęzie i konflikty](https://github.com/SyntaxDevTeam/Kurs-programowania-Kotlin/blob/main/lekcje/40_GALEZIE_KONFLIKTY_I_ODZYSKIWANIE.md). Do współpracy z innymi przydadzą Ci się [41 — Pull Request i Code Review](https://github.com/SyntaxDevTeam/Kurs-programowania-Kotlin/blob/main/lekcje/41_PULL_REQUEST_CODE_REVIEW_I_FORK.md) oraz [42 — Issues, Projects i uprawnienia](https://github.com/SyntaxDevTeam/Kurs-programowania-Kotlin/blob/main/lekcje/42_ISSUES_PROJECTS_I_ORGANIZACJE.md). Kiedy będziesz przygotowywać plugin do wydania, wróć do lekcji [43 — CI i wydania](https://github.com/SyntaxDevTeam/Kurs-programowania-Kotlin/blob/main/lekcje/43_GITHUB_README_BEZPIECZENSTWO_CI_I_RELEASE.md).

### Szybka ścieżka dla projektu Powitanie

Jeżeli masz konto GitHub, utwórz nowe prywatne repozytorium o nazwie Powitanie. Nie dodawaj w kreatorze README, .gitignore ani licencji, jeśli masz już lokalny commit.

W terminalu sprawdź, czy origin nie jest już ustawione:

```bash
git remote -v
```

Jeśli nie ma zdalnego repozytorium, połącz projekt z własnym adresem i wyślij zmiany:

```bash
git remote add origin https://github.com/TWOJ_LOGIN/Powitanie.git
git push -u origin main
```

Zastąp TWOJ_LOGIN własnym loginem. Jeżeli origin istnieje, najpierw zweryfikuj jego adres. Nie wysyłaj zmian do repozytorium kursu.

Skorzystaj z logowania GitHub w IntelliJ IDEA, Git Credential Manager, GitHub CLI lub skonfigurowanego SSH. Hasło konta GitHub nie służy do uwierzytelnienia Git przez HTTPS. Nie zapisuj tokenu w kodzie ani w adresie origin.

Po udanym push odśwież stronę repozytorium. Zobaczysz kod i commit. Nie publikujemy jeszcze wersji pluginu jako Release — na razie zapisujemy jego szablon.

Jeżeli nie masz konta GitHub, wystarczy lokalny commit. Do tego etapu możesz wrócić później.

## 13. Co zrobić, kiedy projekt nie chce się zbudować?

| Objaw | Co sprawdzić? |
|---|---|
| Brak generatora Minecraft | Czy Minecraft Development jest zainstalowany, włączony i zgodny z IDE? |
| Nie ma szablonu Spigot | Sprawdź grupę Plugin; zastosuj opisaną alternatywę z sekcji 4. |
| Gradle nie startuje | Wersję Wrappera i ustawienie Gradle JVM. |
| Brak JDK 21 | Doinstaluj JDK i wybierz je jako toolchain. |
| Unresolved reference: bukkit | Repozytorium Spigot, zależność compileOnly oraz synchronizację. |
| Błąd pobierania zależności | Internet, tryb offline, adres repozytorium i wersję artefaktu. |
| Brak JAR-a -all | Sprawdź konfigurację Shadow i wykonaj zadanie shadowJar. |
| Brak plugin.yml w JAR | Sprawdź src/main/resources/plugin.yml i buduj ponownie. |
| Nazwa pliku JAR jest inna | Sprawdź rootProject.name, version i archiveClassifier. |
| Git nie pozwala wykonać push | Sprawdź origin, nazwę gałęzi i uwierzytelnienie. |

Jeżeli nie rozumiesz komunikatu, zapisz jego treść wraz z wersjami Gradle, JDK i API. Ułatwi to znalezienie przyczyny. Nie zmieniaj losowo wszystkich zależności.

## 14. Zadania do samodzielnego wykonania

### Zadanie 1 — Instalacja (łatwe)

Zainstaluj Minecraft Development i sprawdź, czy jest włączone. Wyjaśnij różnicę między rozszerzeniem IntelliJ a pluginem serwerowym.

### Zadanie 2 — Kreator (łatwe)

Utwórz Powitanie zgodnie z sekcją 4. Odszukaj Group ID, Artifact ID, wersję i pełną nazwę klasy głównej.

### Zadanie 3 — Struktura projektu (łatwe)

Wskaż, gdzie umieszczasz kod Kotlin, gdzie plugin.yml, gdzie ustawienia Gradle oraz gdzie znajdziesz wyniki budowania.

### Zadanie 4 — Zależności (średnie)

Odszukaj spigot-api i kotlin-stdlib w konfiguracji. Wyjaśnij, dlaczego pierwszej zależności nie pakujemy do JAR-a, ale drugą dołączamy za pomocą Shadow.

### Zadanie 5 — Wersje (średnie)

Wykonaj gradlew --version (lub gradlew.bat na Windows). Zanotuj wersję Gradle i JVM. Odszukaj jvmToolchain w skrypcie i wyjaśnij, dlaczego przyjęliśmy wartość 21.

### Zadanie 6 — Sprawdzenie metadanych (średnie)

Odszukaj pole main w plugin.yml. Porównaj je z pakietem i nazwą klasy głównej. Czy odpowiadają sobie znak po znaku? Nie dodawaj rozszerzenia .kt do wartości main.

### Zadanie 7 — Pierwszy commit (średnie)

Zapisz działający szablon w Git. Jeżeli masz już pierwszy commit, dodaj krótki README.md z opisem projektu i wykonaj kolejny. Upewnij się, że build/ nie jest śledzony.

### Zadanie 8 — Gotowość do następnej lekcji (zaliczeniowe)

Wykonaj clean build. Odszukaj Powitanie-1.0.0-all.jar i sprawdź zawartość archiwum. Potwierdź obecność plugin.yml, klasy Powitanie i klasy kotlin/Unit.class oraz brak spakowanej klasy JavaPlugin. Zapisz poprawną konfigurację w Git. Jeśli masz konto GitHub, możesz wysłać ją do własnego prywatnego repozytorium.

Nie instaluj jeszcze pluginu na serwerze produkcyjnym. Na następnym spotkaniu przygotujemy serwer testowy i sprawdzimy działanie kodu.

## 15. Mini-test

1. Czym jest Minecraft Development?
2. Dlaczego wybieramy Spigot API, a nie Fabric?
3. Gdzie umieszczamy plik plugin.yml?
4. Co robi Gradle Wrapper?
5. Czym różnią się group, artifact ID i version?
6. Co oznacza compileOnly?
7. Czy implementation automatycznie dołącza bibliotekę do zwykłego JAR-a?
8. Który JAR przygotowanego projektu zabierzemy na następną lekcję?
9. Czy BUILD SUCCESSFUL potwierdza działanie pluginu na serwerze?
10. Czym różni się git commit od git push?

## 16. Podsumowanie

Masz przygotowane środowisko i projekt. Wiesz, gdzie znajduje się kod, jak Gradle uzyskuje dostęp do API, po co potrzebujemy Kotlin runtime i gdzie szukać gotowego archiwum. Wiesz również, jak zapisać jego kod w historii Git.

Dzisiaj nie musisz rozumieć każdej metody klasy JavaPlugin. Właśnie tym zajmiemy się w kolejnej lekcji. Nie twórz kolejnego projektu — zachowaj Powitanie.

---

## 17. Odpowiedzi i przykładowe rozwiązania

### Zadanie 1 — instalacja

Minecraft Development to rozszerzenie IDE, które pomaga tworzyć projekty. Plugin serwerowy jest ładowany przez serwer Minecraft.

### Zadanie 2 — kreator

Group ID: pl.nauka, Artifact ID: Powitanie, wersja: 1.0.0, klasa główna: pl.nauka.powitanie.Powitanie. Platforma: Spigot, język: Kotlin, system budowania: Gradle.

### Zadanie 3 — struktura

Kod: src/main/kotlin. Zasoby i plugin.yml: src/main/resources. Konfiguracja: build.gradle.kts i settings.gradle.kts. Wyniki: build/libs.

### Zadanie 4 — zależności

Spigot API jest potrzebne do kompilacji i zostanie udostępnione przez serwer podczas działania, dlatego stosujemy compileOnly. Kotlin stdlib jest potrzebna także przy wykonywaniu kodu Kotlin. Shadow zapewni jej klasy w archiwum -all.jar.

### Zadanie 5 — wersje

Referencyjny zestaw: Gradle 9.3.0, JDK/toolchain 21, Kotlin 2.3.20. Wybór JDK 21 odpowiada docelowej JVM serwera 1.21.11. Gradle JVM może być nowsza, jeśli Wrapper ją obsługuje, lecz to nie zmienia docelowego toolchainu.

### Zadanie 6 — metadane

Wartość main powinna być pl.nauka.powitanie.Powitanie. Składa się z nazwy pakietu i klasy. Nie zawiera rozszerzenia pliku.

### Zadanie 7 — commit

Przykładowy README.md:

```markdown
# Powitanie

Projekt edukacyjny pluginu Kotlin dla Spigot 1.21.11.
Na razie zawiera szablon przygotowany w lekcji 15.
```

```bash
git add README.md
git commit -m "Dodaj opis projektu"
git log --oneline -n 3
```

Sprawdź git status oraz `git ls-files build` — ostatnie polecenie nie powinno wskazywać śledzonych plików w build.

### Zadanie 8 — gotowość

```bash
./gradlew clean build
jar tf build/libs/Powitanie-1.0.0-all.jar
```

W Windows użyj .\gradlew.bat. Oczekujemy BUILD SUCCESSFUL oraz pliku w build/libs. Sprawdź trzy wpisy opisane w sekcji 10. Sama kompilacja nie jest testem działania na serwerze.

### Mini-test — odpowiedzi

1. Rozszerzenie IntelliJ IDEA wspierające tworzenie projektów Minecraft.
2. Tworzymy plugin serwera gry zgodny z modelem Bukkit/Spigot, a nie mod.
3. src/main/resources.
4. Uruchamia ustaloną wersję Gradle, pobierając ją w razie potrzeby.
5. Group identyfikuje grupę projektów, Artifact ID konkretny artefakt, version jego wersję.
6. Zależność jest dostępna do kompilacji, ale nie jest automatycznie zapewniana jako zależność uruchomieniowa.
7. Nie.
8. Powitanie-1.0.0-all.jar.
9. Nie. Potwierdza pomyślne wykonanie skonfigurowanych zadań budowania.
10. Commit zapisuje zmianę lokalnie, push wysyła commity do zdalnego repozytorium.

---

## Materiały referencyjne i ilustracje

- [Minecraft Development — Marketplace](https://plugins.jetbrains.com/plugin/8327-minecraft-development/)
- [Minecraft Dev — instalacja](https://mcdev.io/install/)
- [Minecraft Dev — tworzenie projektu](https://mcdev.io/docs/create.html) — rysunki 2–4.
- [JetBrains — Plugins](https://www.jetbrains.com/help/idea/managing-plugins.html) — rysunek 1.
- [JetBrains — Gradle tasks](https://www.jetbrains.com/help/idea/work-with-gradle-tasks.html) — rysunek 6.
- [JetBrains — budowanie biblioteki Gradle](https://www.jetbrains.com/help/idea/add-a-gradle-library-to-the-maven-repository.html) — rysunki 5 i 7.
- [Gradle Wrapper](https://docs.gradle.org/current/userguide/gradle_wrapper.html)
- [Kotlin — konfiguracja Gradle](https://kotlinlang.org/docs/gradle-configure-project.html)
- [GradleUp Shadow](https://gradleup.com/shadow/)
- [Spigot Maven](https://www.spigotmc.org/wiki/spigot-maven/)
- [Spigot — plugin.yml](https://www.spigotmc.org/wiki/plugin-yml/)
- [GitHub — dodawanie lokalnego projektu](https://docs.github.com/en/migrations/importing-source-code/using-the-command-line-to-import-source-code/adding-locally-hosted-code-to-github)

Ilustracje są osadzone z adresów źródłowych, z podaniem ich autorstwa. Referencyjna konfiguracja została opracowana na podstawie dokumentacji; nie jest zapisem rzeczywiście przeprowadzonego budowania w IDE. Wykonaj ćwiczenie na własnym komputerze i potwierdź oczekiwane wyniki.

**Następna: Poziom III — Lekcja 3 (16) — Mój pierwszy plugin.**

Wykorzystamy Powitanie, poznamy JavaPlugin, onEnable() i onDisable(), dodamy komunikaty, zbudujemy właściwy plik JAR oraz uruchomimy go na lokalnym serwerze Spigot 1.21.11.
