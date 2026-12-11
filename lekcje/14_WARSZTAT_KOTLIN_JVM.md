# Poziom III — Lekcja 1 (14) — Warsztat Kotlin/JVM: Gradle, JAR, Git i GitHub

**Poziom:** III — Narzędzia, silniki serwerowe i pierwszy plugin  
**Lekcja:** 1 z 3 w Poziomie III (14 z 36 w całym kursie)  
**Temat:** projekt Kotlin/JVM, JDK, Gradle i Kotlin DSL, biblioteki, Gradle Wrapper, budowanie JAR, debugger, Git i GitHub  
**Czas:** około 90–120 minut (można podzielić na dwa spotkania)  
**Potrzebujesz:** IntelliJ IDEA, JDK 25 (jak w lekcji 1), dostęp do internetu do pobrania narzędzi i zależności, Git; konto GitHub do ostatniej części  
**Wymagana wiedza:** lekcje 1–13, w szczególności funkcje, klasy, kolekcje i podstawy debugowania

---

> Dzisiaj uczymy się obsługi narzędzi, a nie nowych trudnych konstrukcji języka. Jeszcze nie tworzymy pluginu. Lekcja 15 wyjaśni silniki i API, a w lekcji 16 uruchomimy pierwszy plugin Spigot.
>
> Samodzielne programy bez dodatkowych zależności oznaczamy jako `kotlin-run`. Kod wymagający specjalnie skonfigurowanego projektu Gradle ma oznaczenie `kotlin` — należy uruchamiać go w IntelliJ IDEA lub przez terminal. Nie uruchamiaj go w edytorze przeglądarkowym, który nie musi obsługiwać zewnętrznych bibliotek.
>
> Będziemy tworzyć **osobny projekt WarsztatKotlin**. Nie modyfikuj działającego rejestru z lekcji 13.

## 1. Co dzieje się pomiędzy napisaniem kodu a jego uruchomieniem?

Do tej pory pisałaś kod i klikałaś zieloną strzałkę w IntelliJ IDEA. Program uruchamiał się, a w konsoli pojawiał się wynik. Za tą jedną czynnością kryje się kilka etapów.

Kod zapisujemy w plikach z rozszerzeniem `.kt`. Kompilator Kotlina zamienia go na postać zrozumiałą dla maszyny wirtualnej JVM, czyli kod bajtowy. Taki kod może znaleźć się w plikach `.class`. JVM wykonuje go podczas uruchamiania programu.

```text
Kod Kotlin (.kt)
       |
   kompilator
       |
Kod bajtowy (.class)
       |
      JVM
       |
Działający program
```

Plik JAR jest archiwum, w którym możemy umieścić skompilowane klasy i inne zasoby programu. Nie każdy JAR jest samodzielnie uruchamialny. Do tego jeszcze wrócimy.

| Narzędzie | Za co odpowiada? |
|---|---|
| IntelliJ IDEA | Pisanie kodu, nawigacja, uruchamianie, debugger. |
| JDK | Narzędzia do pracy na platformie JVM, m.in. polecenia java i jar. |
| Kompilator Kotlin | Zamienia kod źródłowy Kotlina na kod bajtowy. |
| JVM | Wykonuje skompilowany kod. |
| Gradle | Automatyzuje kompilację, pobieranie bibliotek i budowanie projektu. |
| Git | Zapisuje historię zmian plików. |
| GitHub | Pozwala przechowywać i współdzielić repozytorium Git przez internet. |

IntelliJ IDEA nie jest Gradle, a Gradle nie jest kompilatorem. Gradle uruchamia odpowiednie narzędzia według konfiguracji projektu.

## 2. Tworzymy projekt WarsztatKotlin

Utwórz nowy projekt w IntelliJ IDEA, tak jak w lekcji 1.

1. Wybierz **New Project** i język Kotlin z platformą JVM.
2. Nazwij projekt `WarsztatKotlin`.
3. Wybierz Gradle jako system budowania oraz Kotlin DSL jako język skryptu.
4. Wybierz JDK 25. Jeśli go nie masz, pobierz JDK przez kreator.
5. Otwórz projekt i poczekaj na zakończenie synchronizacji Gradle.

Nazwy przycisków mogą się nieco różnić zależnie od wersji IntelliJ IDEA. Wybierz zwykły projekt z jednym modułem, nie projekt wieloplatformowy ani Android. Jeśli kreator utworzył osobny podprojekt `app`, nie mieszaj jego konfiguracji z naszym przykładem: wybierz prosty projekt JVM z jednym głównym plikiem budowania.

Dzisiaj będziemy pracować z następującą strukturą:

```text
WarsztatKotlin/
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
        └── kotlin/
            └── Main.kt
```

Dodatkowe pliki wygenerowane przez IDE mogą pozostać. Katalog `build/` pojawi się po zbudowaniu projektu. Nie służy do pisania kodu — zawiera wyniki pracy Gradle.

W pliku Main.kt umieść prosty program (bez deklaracji package):

```kotlin-run
fun main() {
    val imie = "Ola"
    println("Witaj w warsztacie, $imie!")
}
```

Wynik:

```text
Witaj w warsztacie, Ola!
```

Uruchom program w IDE. To nasz punkt kontrolny: zanim zmienimy konfigurację, upewniamy się, że podstawowe środowisko działa.

## 3. Gradle Wrapper — ta sama wersja Gradle dla całego projektu

Gradle ma własne wersje. Aby projekt nie zależał od przypadkowej wersji zainstalowanej na komputerze, korzystamy z Gradle Wrappera.

Plik `gradlew` to skrypt uruchamiający Gradle w systemach Linux i macOS, a `gradlew.bat` jego odpowiednik dla Windows. Plik `gradle-wrapper.properties` określa wersję dystrybucji. Wrapper pobiera ją, jeśli nie jest jeszcze dostępna lokalnie.

Otwórz terminal IntelliJ IDEA w katalogu głównym projektu.

Linux i macOS:

```bash
./gradlew --version
```

Windows (PowerShell):

```powershell
.\gradlew.bat --version
```

Zobaczysz m.in. wersję Gradle i informacje o JVM używanej przez Gradle. Nie oczekuj identycznego wydruku na każdym komputerze.

Jeśli terminal nie odnajduje pliku gradlew, sprawdź, czy jesteś w katalogu z build.gradle.kts. Na Linuksie lub macOS, jeśli skrypt nie ma prawa wykonania, nadaj je przez `chmod +x gradlew`.

### Wersje używane w dzisiejszym ćwiczeniu

Dla powtarzalności wybieramy zestaw: **JDK 25, Gradle 9.3.0 i Kotlin 2.3.20**. Nie muszą to być najnowsze dostępne wersje. Gradle obsługuje uruchamianie na JDK 25 od wersji 9.1.0, a Kotlin 2.3.20 ma udokumentowaną zgodność z Gradle 9.3.0.

Jeżeli masz już projekt z nowszym, prawidłowo dobranym zestawem wersji, nie musisz go zmieniać tylko dla ćwiczenia. Aby odtworzyć podany zestaw, w nowym projekcie z działającym Wrapperem wykonaj:

```bash
./gradlew wrapper --gradle-version 9.3.0
./gradlew wrapper --gradle-version 9.3.0
```

W Windows zamiast ./gradlew używaj .\gradlew.bat. Drugie uruchomienie aktualizuje również pliki Wrappera przy użyciu wybranej wersji. Jeśli stary Gradle nie uruchamia się na JDK 25, nie próbuj wykonywać tej komendy na niedziałającym środowisku: utwórz nowy projekt z kompatybilnym Wrapperem albo uruchom aktualizację pod JDK wspieranym przez starą wersję Gradle.

Sprawdź też ustawienia Gradle w IntelliJ IDEA: **Settings → Build, Execution, Deployment → Build Tools → Gradle**. Wybierz Wrapper projektu i zgodne JDK 25 jako Gradle JVM. JDK projektu, JVM używana do uruchomienia Gradle i docelowa wersja skompilowanego kodu to powiązane, ale różne ustawienia.

## 4. Czytamy build.gradle.kts

W pierwszej lekcji Gradle był dla nas narzędziem w tle. Dzisiaj nauczymy się czytać jego konfigurację. Rozszerzenie `.kts` oznacza skrypt Kotlin. Kotlin DSL pozwala opisywać zadania i ustawienia Gradle za pomocą składni Kotlina.

W naszym jednoczęściowym projekcie plik settings.gradle.kts powinien zawierać:

```kotlin
rootProject.name = "WarsztatKotlin"
```

Zachowaj inne poprawne ustawienia kreatora, jeśli są potrzebne, ale nie pozostawiaj deklaracji nieistniejących podprojektów. W głównym build.gradle.kts umieść następującą konfigurację:

```kotlin
plugins {
    kotlin("jvm") version "2.3.20"
    application
}

group = "pl.nauka"
version = "1.0.0"

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(25)
}

application {
    mainClass.set("MainKt")
}
```

Co oznaczają kolejne części?

- `plugins` — wybieramy rozszerzenia Gradle. Kotlin/JVM umożliwia kompilowanie naszego kodu, a application pozwala uruchamiać i pakować zwykłą aplikację.
- `group` — identyfikator projektu, tutaj pl.nauka.
- `version` — wersja naszego programu, nie wersja Kotlina.
- `repositories` — miejsca, z których Gradle może pobierać biblioteki. Maven Central to publiczne repozytorium pakietów.
- `jvmToolchain(25)` — wybieramy JDK 25 do pracy z projektem i ustalamy domyślny docelowy poziom JVM, jeśli nie nadpisujemy go innymi ustawieniami kompilatora.
- `mainClass` — wskazujemy klasę startową aplikacji. Funkcja main zadeklarowana na najwyższym poziomie w Main.kt bez package jest kompilowana do klasy MainKt.

Jeśli Main.kt znajduje się w pakiecie pl.nauka, a kod zaczyna się od `package pl.nauka`, trzeba podać `pl.nauka.MainKt`. W dzisiejszym ćwiczeniu używamy pliku bez package.

Po zmianie konfiguracji zsynchronizuj Gradle w IDE. Możesz użyć przycisku odświeżania w oknie Gradle.

> Nie wpisujemy do build.gradle.kts funkcji main z naszego programu. Kod aplikacji trafia do src/main/kotlin, a ustawienia budowania do skryptu Gradle.

## 5. Pierwsze zadania Gradle

Gradle wykonuje zadania, czyli tasks. Możemy je wywoływać bez klikania zielonej strzałki.

Linux/macOS (Windows: zamień ./gradlew na .\gradlew.bat):

```bash
./gradlew tasks
./gradlew run
./gradlew build
```

Polecenie tasks pokazuje dostępne zadania. Zadanie run kompiluje program w razie potrzeby i uruchamia go wraz z wymaganymi bibliotekami. Build buduje projekt oraz wykonuje przewidziane w konfiguracji sprawdzenia, w tym testy, jeśli zostały zdefiniowane. Nie oznacza automatycznie, że sprawdzono całą logikę programu.

Przy run zobaczysz nasz wynik:

```text
Witaj w warsztacie, Ola!
```

Pojawią się także komunikaty Gradle. `BUILD SUCCESSFUL` oznacza, że zadanie zakończyło się pomyślnie. `UP-TO-DATE` oznacza, że Gradle nie musiał ponownie wykonywać zadania, ponieważ jego wyniki są aktualne.

Przydatne zadania:

| Zadanie | Znaczenie |
|---|---|
| run | Uruchamia aplikację. |
| build | Buduje projekt i wykonuje skonfigurowane sprawdzenia. |
| jar | Tworzy archiwum klas i zasobów projektu. |
| clean | Usuwa wygenerowany katalog build. |
| installDist | Przygotowuje katalog gotowej dystrybucji aplikacji. |

Nie trzeba wykonywać clean przed każdym build. Gradle potrafi wykorzystywać wyniki wcześniejszych zadań. Gdy chcesz sprawdzić, czy projekt daje się zbudować od nowa, użyj `./gradlew clean build`.

## 6. Biblioteki — nie wszystko musimy pisać samodzielnie

Wiesz już, że Kotlin udostępnia funkcje takie jak filter, map czy uppercase. Pochodzą one z biblioteki standardowej Kotlina. Możemy także korzystać z kodu stworzonego przez innych programistów.

Zewnętrzna biblioteka to gotowy zestaw funkcji lub klas. W Gradle nazywamy ją zależnością projektu.

Wypróbujemy niewielki przykład z biblioteki Apache Commons Lang. Udostępnia m.in. funkcję pozwalającą wyśrodkować napis, dodając znaki po obu stronach.

Do build.gradle.kts, poza istniejącymi blokami, dopisz:

```kotlin
dependencies {
    implementation("org.apache.commons:commons-lang3:3.20.0")
}
```

Współrzędne biblioteki składają się z trzech części: identyfikatora grupy, nazwy artefaktu i wersji. W tym przypadku grupa to org.apache.commons, nazwa to commons-lang3, a wersja to 3.20.0. Nie musisz ręcznie pobierać JAR-a i przeklejać go do projektu. Gradle pobierze zależność z Maven Central.

Ważne jest rozróżnienie dwóch czynności: wpis w dependencies udostępnia bibliotekę projektowi, a import pozwala korzystać z konkretnej klasy w pliku źródłowym.

Zsynchronizuj Gradle. Zastąp Main.kt następującym kodem:

```kotlin
import org.apache.commons.lang3.StringUtils

fun main() {
    val naglowek = StringUtils.center("Kotlin", 10, '=')
    println(naglowek)
}
```

Uruchom przez Gradle run. Oczekiwany wynik:

```text
==Kotlin==
```

Słowo Kotlin ma sześć znaków. Chcemy otrzymać napis o długości dziesięciu znaków, więc biblioteka dodaje dwa znaki równości z lewej i dwa z prawej.

Zmień liczbę 10 na 14. Oczekiwany wynik:

```text
====Kotlin====
```

To niewielkie ćwiczenie pokazuje dokładnie ten sam mechanizm, którego później użyjemy, aby udostępnić projektowi API serwera Minecraft.

### Co oznacza implementation?

`implementation` oznacza, że biblioteka jest potrzebna do kompilacji i wykonywania kodu naszego projektu. Nie oznacza automatycznie, że Gradle umieści jej klasy w naszym zwykłym JAR-ze.

W przyszłych pluginach poznamy też `compileOnly`. Taka zależność jest dostępna przy kompilacji, ale musi zostać zapewniona w czasie działania przez środowisko uruchomieniowe albo w inny sposób. Przykładowo API Spigot udostępnia serwer, więc nie będziemy pakować całego silnika do pluginu.

Dzisiaj nie zmieniaj commons-lang3 na compileOnly: zwykły program nie ma serwera, który dostarczyłby mu tę bibliotekę.

## 7. Mini-projekt — raport wyników

Znamy już narzędzia potrzebne do wykonania małego zadania. Zamiast budować kolejny duży rejestr graczy, przygotujemy krótką aplikację, którą łatwo skompilować, debugować i spakować.

Zastąp Main.kt poniższym kodem. Zachowaj skonfigurowaną zależność z poprzedniego etapu.

```kotlin
import org.apache.commons.lang3.StringUtils

data class Gracz(val nick: String, val punkty: Int)

fun main() {
    val gracze = listOf(
        Gracz("Alex", 20),
        Gracz("Maja", 15),
        Gracz("Lena", 5)
    )

    val suma = gracze.sumOf { it.punkty }
    val najlepszy = gracze.maxByOrNull { it.punkty }

    println(StringUtils.center("WYNIKI", 14, '='))
    for (gracz in gracze) {
        println("${gracz.nick}: ${gracz.punkty} pkt.")
    }
    println("Suma: $suma")
    println("Najlepszy wynik: ${najlepszy?.nick ?: "brak"}")
}
```

Wynik:

```text
====WYNIKI====
Alex: 20 pkt.
Maja: 15 pkt.
Lena: 5 pkt.
Suma: 40
Najlepszy wynik: Alex
```

Wszystkie najważniejsze konstrukcje programu już znamy. Jedyna nowa funkcja kolekcji to maxByOrNull: wybiera element o największej wartości wskazanej przez lambdę, a dla pustej kolekcji zwraca null. Tutaj wybieramy gracza z największą liczbą punktów.

Do sumowania używamy Int, ponieważ dane w tym krótkim ćwiczeniu są niewielkie i ustalone przez nas. Przy dużych wartościach zastosuj sumowanie Long z lekcji 13.

## 8. Debugger — sprawdzamy, co dzieje się przed wypisaniem wyniku

Przypomnij sobie debugger z lekcji 8. W projekcie z biblioteką nadal działa tak samo.

1. Otwórz Main.kt z raportem wyników.
2. Ustaw breakpoint przy instrukcji `val suma = gracze.sumOf { it.punkty }`, klikając lewy margines edytora.
3. Uruchom funkcję main opcją Debug w IntelliJ IDEA.
4. Kiedy program się zatrzyma, rozwiń zmienną gracze w panelu zmiennych. Sprawdź nicki i punkty.
5. Użyj Step Over, aby przejść do następnej instrukcji. Sprawdź wartość suma: powinna wynosić 40.
6. Wykonaj kolejną instrukcję i sprawdź najlepszy: powinien wskazywać Alexa z 20 punktami.
7. Wznów program przez Resume Program.

Jeżeli zmienisz punkty Leny na 30, suma powinna wynosić 65, a najlepszym graczem będzie Lena. Sprawdź to zarówno w debuggerze, jak i w konsoli, a potem przywróć 5 punktów.

Debugowanie nie jest tylko dla błędów. Pomaga też zrozumieć, jak działa kod, którego jeszcze dobrze nie znasz.

## 9. Budujemy JAR — co znajduje się w środku?

Uruchom:

```bash
./gradlew jar
```

W katalogu build/libs powinien pojawić się plik `WarsztatKotlin-1.0.0.jar`, zakładając dokładną konfigurację z lekcji. Otwórz ten katalog w IDE.

JAR zawiera skompilowane klasy aplikacji i ewentualne zasoby, np. MainKt.class i Gracz.class. Możesz obejrzeć jego zawartość za pomocą narzędzia jar z JDK:

```bash
jar tf build/libs/WarsztatKotlin-1.0.0.jar
```

Polecenie wyświetla zawartość archiwum. Nazwy i dodatkowe wpisy mogą zależeć od kompilatora.

### Dlaczego nie każdy JAR działa po wpisaniu java -jar?

Zwykły JAR z zadania jar nie musi zawierać wpisu Main-Class w pliku manifestu ani kodu zależności. W naszym przykładowym projekcie nie skonfigurowaliśmy manifestu uruchomieniowego. Nie oczekuj, że polecenie `java -jar build/libs/WarsztatKotlin-1.0.0.jar` uruchomi aplikację.

Jeśli konsola wyświetli informację o braku głównego atrybutu manifestu, nie oznacza to, że Kotlin został źle skompilowany. JAR jest archiwum, a nie zawsze samodzielną aplikacją.

Nawet wskazanie klasy startowej w manifeście nie wystarcza, jeśli program nie ma dostępu do potrzebnych bibliotek.

## 10. Uruchamianie programu poza IntelliJ IDEA

Skorzystamy z najprostszego rozwiązania dla zwykłej aplikacji: wtyczki Gradle application.

```bash
./gradlew installDist
```

W katalogu build/install/WarsztatKotlin powstaną m.in.:

```text
WarsztatKotlin/
├── bin/
│   ├── WarsztatKotlin
│   └── WarsztatKotlin.bat
└── lib/
    ├── WarsztatKotlin-1.0.0.jar
    └── pozostałe wymagane biblioteki JAR
```

Katalog lib będzie zawierał również bibliotekę standardową Kotlina oraz Commons Lang. Skrypty w bin ustawią potrzebną ścieżkę klas i uruchomią nasz program.

Linux/macOS:

```bash
./build/install/WarsztatKotlin/bin/WarsztatKotlin
```

Windows (PowerShell):

```powershell
.\build\install\WarsztatKotlin\bin\WarsztatKotlin.bat
```

Oczekujemy identycznego raportu jak w sekcji 7, w tym sumy 40 i najlepszego wyniku Alexa.

Możesz skopiować cały katalog dystrybucji do innego miejsca i uruchomić znajdujący się w nim skrypt. Na komputerze nadal musi być dostępna zgodna JVM, w naszym przykładzie JDK lub środowisko uruchomieniowe w wersji 25 albo zgodnej nowszej wersji. Dystrybucja nie zawiera automatycznie samej JVM.

**Po co biblioteka standardowa Kotlina?** Skompilowany kod może korzystać z jej klas i funkcji także podczas wykonania. Gradle zwykle dodaje ją automatycznie do projektu Kotlin/JVM. Jeśli potrzebnej biblioteki zabraknie w czasie działania, możesz zobaczyć np. NoClassDefFoundError.

Istnieją sposoby łączenia klas projektu i zależności w jeden większy JAR (fat JAR, shading). Dzisiaj wystarczy rozumieć, dlaczego bywają potrzebne. Nie będziemy jeszcze tworzyć własnego fat JAR-a ani kopiować w ciemno konfiguracji pluginów. W lekcji 16 dobierzemy sposób pakowania do pierwszego pluginu Spigot.

## 11. Git — historia kodu na Twoim komputerze

Wyobraź sobie, że zmieniłaś kilka plików, a program przestał działać. Pamiętasz, że wczoraj wszystko było dobrze. Nie chcesz zapisywać kopii Main-final.kt, Main-final2.kt i Main-final-naprawiony.kt.

Git pozwala zapisywać kolejne wersje projektu jako commity. Każdy commit ma identyfikator i opis.

Git to narzędzie lokalne. GitHub to serwis, do którego możesz wysłać repozytorium. Nie potrzebujesz konta GitHub, aby tworzyć commity na swoim komputerze.

Sprawdź w terminalu:

```bash
git --version
```

Jeśli Git nie jest zainstalowany, pobierz go z [git-scm.com](https://git-scm.com/downloads) i otwórz ponownie terminal.

Zanim rozpoczniesz, upewnij się, że znajdujesz się w katalogu WarsztatKotlin, a nie w katalogu całego kursu lub innego projektu. Sprawdź `git status`. Jeśli projekt jest już repozytorium, nie twórz drugiego — kontynuuj w istniejącym, pod warunkiem że to Twój projekt ćwiczeniowy.

Jeżeli projekt nie ma jeszcze repozytorium i nie leży wewnątrz innego, wykonaj:

```bash
git init -b main
```

Jeżeli korzystasz z istniejącego repozytorium ćwiczeniowego, sprawdź nazwę gałęzi przez `git branch --show-current`. W dalszej instrukcji zakładamy gałąź `main`. Jeżeli Twój nowy, lokalny projekt używa innej nazwy i nie ma jeszcze zdalnego repozytorium, możesz zmienić nazwę bieżącej gałęzi przez `git branch -m main` (tylko jeśli gałąź main jeszcze nie istnieje).

Ustaw nazwę autora i adres e-mail dla tego repozytorium, zastępując przykładowe dane własnymi (możesz użyć adresu noreply dostępnego w ustawieniach GitHub):

```bash
git config user.name "Ola"
git config user.email "ola@example.com"
```

Nie są to dane logowania. To informacje o autorze commita.

### Czego nie zapisujemy w repozytorium?

W katalogu głównym utwórz lub uzupełnij plik .gitignore:

```gitignore
.gradle/
build/
.idea/
*.iml
local.properties
.env
```

Zapisujemy kod, ustawienia Gradle i pliki Wrappera, w tym gradle-wrapper.jar. Nie potrzebujemy przechowywać wyników kompilacji ani lokalnych ustawień IDE. Nie dodajemy do repozytorium haseł i tokenów. Plik .gitignore nie usuwa automatycznie plików, które były już wcześniej śledzone przez Git.

### Pierwszy commit

```bash
git status
git add .
git diff --cached --stat
git commit -m "Pierwsza wersja raportu wynikow"
git log --oneline -n 3
```

git status pokazuje stan plików. git add przygotowuje zmiany do commita. git diff --cached --stat pozwala zobaczyć, co przygotowaliśmy. Commit zapisuje przygotowaną wersję lokalnie. Log pokazuje historię.

Przed commitem sprawdź, czy nie dodajesz przypadkowych prywatnych plików. Jeżeli po git add zauważysz niepotrzebny plik, usuń go z przygotowanych zmian przed commitem, np. `git restore --staged nazwa_pliku` dla istniejącego repozytorium z wcześniejszym commitem. Przed pierwszym commitem możesz usunąć plik z indeksu bez usuwania go z dysku przez `git rm --cached nazwa_pliku`. Jeśli to plik lokalny, dopisz go także do .gitignore.

### Drugi commit

Zmień w raporcie nagłówek WYNIKI na RAPORT, uruchom program i sprawdź:

```text
====RAPORT====
Alex: 20 pkt.
Maja: 15 pkt.
Lena: 5 pkt.
Suma: 40
Najlepszy wynik: Alex
```

W terminalu:

```bash
git diff
git add src/main/kotlin/Main.kt
git commit -m "Zmien naglowek raportu"
git log --oneline -n 3
```

Masz dwie wersje programu. git diff przed dodaniem zmiany pokazuje, co zmieniłaś. Log wyświetli różne identyfikatory i opisy commitów. Nie wpisuj poleceń reset --hard ani push --force, żeby eksperymentować z historią — nie są potrzebne w tej lekcji.

## 12. GitHub — wysyłamy własny projekt

Jeżeli masz konto GitHub, możesz przejść do ostatniego kroku. Jeśli nie, część lokalna lekcji nadal jest kompletna, a ten etap możesz wykonać później.

1. Zaloguj się do GitHub i utwórz nowe prywatne repozytorium o nazwie WarsztatKotlin.
2. Nie dodawaj w kreatorze README, licencji ani .gitignore, ponieważ mamy już własne lokalne repozytorium i historię.
3. Skopiuj adres HTTPS nowego repozytorium.
4. W terminalu lokalnego projektu sprawdź `git remote -v`. Jeżeli nie ma zdalnego repozytorium origin, dodaj je, zastępując TWOJ_LOGIN własnym loginem.

```bash
git remote add origin https://github.com/TWOJ_LOGIN/WarsztatKotlin.git
git push -u origin main
```

Jeżeli origin już istnieje, nie nadpisuj go bez sprawdzenia. Adres powinien wskazywać Twoje nowe repozytorium, nie repozytorium kursu.

GitHub wymaga uwierzytelnienia do wysyłania zmian. Skorzystaj z obsługi logowania przez GitHub w IntelliJ IDEA, Git Credential Manager, GitHub CLI lub skonfigurowanego SSH. Hasło konta GitHub nie działa jako hasło Git do operacji HTTPS. Nie umieszczaj tokenu w kodzie ani w adresie repozytorium.

Po udanym push odśwież stronę repozytorium. Powinnaś zobaczyć kod, konfigurację Gradle i historię commitów.

Push wysyła lokalne commity. Pull pobiera i integruje zmiany ze zdalnego repozytorium. Clone tworzy lokalną kopię istniejącego repozytorium. Tych pojęć będziemy używać w kolejnych lekcjach.

## 13. Typowe problemy

| Objaw | Co sprawdzić? |
|---|---|
| Gradle nie startuje na JDK 25 | Wersję Wrappera oraz ustawienie Gradle JVM. |
| Unresolved reference: StringUtils | Zależność, Maven Central, import i synchronizację Gradle. |
| Could not resolve... | Połączenie internetowe, współrzędne biblioteki i repozytorium. |
| Main class not found | Nazwę Main.kt, deklarację package i ustawienie mainClass. |
| No main manifest attribute | Zwykły JAR nie ma skonfigurowanej klasy startowej; użyj installDist. |
| NoClassDefFoundError | Sprawdź, czy podczas uruchomienia dostępne są wymagane biblioteki. |
| UnsupportedClassVersionError | Środowisko uruchomieniowe może być starsze od docelowej wersji kodu. |
| Git nie pozwala wykonać commita | Sprawdź ustawienia autora i czy są przygotowane zmiany. |
| Push nie działa | Sprawdź adres zdalny, nazwę gałęzi, uprawnienia i logowanie. |

Nie naprawiaj problemów przez przypadkowe zmiany wersji wszystkich bibliotek. Najpierw przeczytaj komunikat, ustal, którego etapu dotyczy, i zmień jedną rzecz.

## 14. Zadania do samodzielnego wykonania

### Zadanie 1 — Narzędzia (łatwe)

Wyjaśnij własnymi słowami różnicę między IntelliJ IDEA, JVM, JDK i Gradle.

### Zadanie 2 — Sprawdzenie Wrappera (łatwe)

Uruchom polecenie --version przez Wrapper. Odczytaj wersję Gradle i JVM. Wyjaśnij, dlaczego nie trzeba instalować Gradle globalnie, jeśli projekt zawiera Wrapper.

### Zadanie 3 — Odczytaj konfigurację (łatwe)

W poniższym fragmencie wskaż wersję programu, wersję Kotlina i repozytorium bibliotek.

```kotlin
plugins {
    kotlin("jvm") version "2.3.20"
}
version = "1.0.0"
repositories {
    mavenCentral()
}
```

### Zadanie 4 — Zmiana nagłówka (średnie)

W projekcie Gradle wyśrodkuj napis TEST za pomocą StringUtils.center. Docelowa długość to 10, znak wypełnienia to gwiazdka. Sprawdź wynik.

### Zadanie 5 — Debugowanie (średnie)

W raporcie zmień punkty Mai na 25. Przed uruchomieniem przewidź sumę oraz najlepszego gracza. Sprawdź te wartości w debuggerze, a potem przywróć 15 punktów.

### Zadanie 6 — Budowanie (średnie)

Wykonaj clean build, odszukaj JAR i wyświetl jego zawartość. Sprawdź, czy znajduje się w nim MainKt.class. Wykonaj installDist i znajdź skrypt uruchomieniowy oraz katalog lib.

### Zadanie 7 — Historia zmian (średnie)

Utwórz README.md z krótkim opisem aplikacji. Sprawdź git status, przygotuj plik do commita i zapisz nowy commit. Sprawdź historię.

### Zadanie 8 — Samodzielne wydanie aplikacji (zaliczeniowe)

Przywróć dane z raportu: Alex 20, Maja 15, Lena 5. Dodaj do raportu informację o liczbie graczy. Zbuduj projekt, wykonaj installDist, skopiuj cały katalog dystrybucji do nowego miejsca i uruchom skrypt poza IDE. Sprawdź sumę 40, najlepszego gracza Alexa i liczbę graczy 3. Zapisz zmianę w Git. Jeśli wykonałaś sekcję 12, wyślij commit do własnego repozytorium GitHub.

## 15. Mini-test

1. Co wykonuje kod bajtowy?
2. Do czego służy build.gradle.kts?
3. Co zapewnia Gradle Wrapper?
4. Po co podajemy repozytorium mavenCentral?
5. Czym różni się zależność od importu?
6. Czy implementation automatycznie pakuje bibliotekę do zwykłego JAR-a?
7. Dlaczego zwykły JAR nie zawsze daje się uruchomić przez java -jar?
8. Co przygotowuje installDist?
9. Czym różni się commit od push?
10. Dlaczego nie zapisujemy haseł, tokenów i katalogu build w repozytorium?

## 16. Podsumowanie

Potrafisz już nie tylko napisać program, ale także skonfigurować jego projekt, dodać bibliotekę, zbudować JAR i przygotować dystrybucję. Wiesz, czym różnią się Git i GitHub oraz jak zapisać historię kodu.

Nie musisz pamiętać całego skryptu Gradle. Ważne, żeby rozumieć rolę każdego bloku i umieć znaleźć przyczynę podstawowych błędów. W kolejnej lekcji ustalimy, czym są silniki serwerowe, API, pluginy i mody, a później zastosujemy ten warsztat do prawdziwego pluginu.

---

## 17. Odpowiedzi i przykładowe rozwiązania

### Zadanie 1 — narzędzia

IntelliJ IDEA pomaga tworzyć kod, JVM go wykonuje, JDK dostarcza narzędzia i środowisko do pracy na JVM, Gradle automatyzuje budowanie i uruchamianie projektu.

### Zadanie 2 — Wrapper

Linux/macOS:

```bash
./gradlew --version
```

Windows:

```powershell
.\gradlew.bat --version
```

Wrapper wykorzystuje wersję Gradle wskazaną w gradle-wrapper.properties. Może pobrać tę wersję bez globalnej instalacji. Dla zestawu z lekcji oczekujemy Gradle 9.3.0 i JVM 25.

### Zadanie 3 — konfiguracja

Wersja programu: 1.0.0. Wersja wtyczki Kotlin/JVM: 2.3.20. Repozytorium bibliotek: Maven Central.

### Zadanie 4 — nagłówek

Uruchom jako osobny wariant Main.kt w projekcie ze skonfigurowaną biblioteką:

```kotlin
import org.apache.commons.lang3.StringUtils

fun main() {
    println(StringUtils.center("TEST", 10, '*'))
}
```

Wynik:

```text
***TEST***
```

### Zadanie 5 — debugowanie

Alex ma 20 punktów, Maja 25, Lena 5. Suma wynosi 50, a najlepszy wynik ma Maja. Sprawdź to po obliczeniu sumy i po odczytaniu najlepszego obiektu. Przywróć oryginalną listę.

### Zadanie 6 — budowanie

```bash
./gradlew clean build
jar tf build/libs/WarsztatKotlin-1.0.0.jar
./gradlew installDist
```

W Windows użyj .\gradlew.bat zamiast ./gradlew. Szukaj JAR-a w build/libs oraz dystrybucji w build/install/WarsztatKotlin. Katalog lib zawiera JAR aplikacji i wymagane biblioteki.

### Zadanie 7 — historia zmian

Przykładowa treść README.md:

```markdown
# WarsztatKotlin

Aplikacja konsolowa pokazuje listę graczy, sumę punktów
i najlepszy wynik. Projekt służy do nauki Gradle i Git.
```

```bash
git status
git add README.md
git commit -m "Dodaj opis projektu"
git log --oneline -n 3
```

### Zadanie 8 — wydanie aplikacji

Do programu z sekcji 7 (lub wersji z nagłówkiem RAPORT) dodaj na końcu main:

```kotlin
println("Liczba graczy: ${gracze.size}")
```

Oczekiwane dodatkowe wyjście:

```text
Liczba graczy: 3
```

Następnie zbuduj i przygotuj dystrybucję:

```bash
./gradlew build installDist
```

Skopiuj cały katalog build/install/WarsztatKotlin przy pomocy menedżera plików. Uruchom skrypt z bin w skopiowanym katalogu. Zapisz zmianę:

```bash
git add src/main/kotlin/Main.kt
git commit -m "Dodaj liczbe graczy do raportu"
```

Jeśli skonfigurowałaś GitHub i masz już ustawiony upstream, wykonaj `git push`. Nie wysyłaj wygenerowanych plików build do repozytorium.

### Mini-test — odpowiedzi

1. JVM.
2. Opisuje sposób budowania projektu, wtyczki, zależności i ustawienia.
3. Uruchamia określoną wersję Gradle, pobierając ją w razie potrzeby.
4. Aby Gradle wiedział, skąd pobierać biblioteki.
5. Zależność udostępnia bibliotekę projektowi; import wskazuje, z której klasy chcemy korzystać w kodzie.
6. Nie.
7. Może brakować klasy startowej w manifeście lub bibliotek wymaganych do działania.
8. Katalog dystrybucji z aplikacją, zależnościami i skryptami uruchomieniowymi.
9. Commit zapisuje zmianę lokalnie, push wysyła commity do zdalnego repozytorium.
10. Sekrety nie powinny trafiać do historii projektu, a build zawiera pliki generowane automatycznie.

---

## Dodatkowe źródła (dla chętnych)

- [Kotlin — konfiguracja Gradle](https://kotlinlang.org/docs/gradle-configure-project.html)
- [Kotlin 2.3.20 — zgodność z Gradle](https://kotlinlang.org/docs/whatsnew2320.html)
- [Gradle — tabela zgodności JVM](https://docs.gradle.org/current/userguide/compatibility.html)
- [Gradle — Wrapper](https://docs.gradle.org/current/userguide/gradle_wrapper.html)
- [Gradle — Application Plugin](https://docs.gradle.org/current/userguide/application_plugin.html)
- [Apache Commons Lang — StringUtils](https://commons.apache.org/proper/commons-lang/apidocs/org/apache/commons/lang3/StringUtils.html)
- [Maven Central — Commons Lang 3.20.0](https://central.sonatype.com/artifact/org.apache.commons/commons-lang3/3.20.0)
- [Git — podstawy](https://git-scm.com/book/en/v2/Git-Basics-Recording-Changes-to-the-Repository)
- [GitHub — dodawanie lokalnego projektu](https://docs.github.com/en/migrations/importing-source-code/using-the-command-line-to-import-source-code/adding-locally-hosted-code-to-github)

**Koniec lekcji 1 (14). Następna: Poziom III — Lekcja 2 (15) — Rodzaje silników Minecraft i świadomy wybór API.**
