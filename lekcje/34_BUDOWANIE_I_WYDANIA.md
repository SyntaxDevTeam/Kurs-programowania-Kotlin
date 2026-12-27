# Poziom VI — Lekcja 3 (34) — Budowanie i wydania

**Poziom:** VI — Jakość, utrzymanie i publikacja  
**Lekcja:** 3 z 5 w Poziomie VI (34 z 36 w całym kursie)  
**Temat:** Gradle, GitHub Actions, Shadow, kontrola JAR, wersja, changelog i wydanie  
**Czas:** 2 spotkania po 60–90 minut  
**Potrzebujesz:** IntelliJ IDEA, JDK 21, Wrapper Gradle 9.3.0, internet przy pierwszym uruchomieniu, odizolowany Paper 1.21.11 i SimpleWarpX 1.8.2 oraz Git, PowerShell na Windows lub Bash na Linuksie i konto GitHub do próby CI  
**Wymagana wiedza:** Testy jednostkowe i integracyjne, atrapy, diagnostyka wyjątków i przegląd zmian

**Cel lekcji.** Prześledzisz drogę od commitu do paczki, wykryjesz błędy JAR i przygotujesz szkic wydania.

## 1. Dwa pliki o prawie tej samej nazwie

W katalogu wynikowym leżą dwa pliki. Oba mają nazwę SimpleWarpX i ten sam numer wersji. Jeden jest znacznie większy. Wysyłasz koleżance mniejszy, bo szybciej się pobierze. U ciebie testy przechodzą, a ona przy starcie dostaje komunikat o brakującej klasie.

Wróć do tego, co miałaś w trakcie kompilacji. Gradle widział klasy twojego projektu, osobny moduł domeny, biblioteki Kotlina i API Paper. Tymczasem na serwer przeniosłaś tylko jeden plik. Skąd serwer ma wziąć pozostałe klasy? Dzisiaj dla każdej grupy wskażesz konkretne źródło.

Plik, który powstaje w procesie budowania i który chcesz przekazać dalej, nazywamy artefaktem. Może nim być paczka pluginu albo raport testów. W wydaniu interesuje nas konkretna paczka i sposób wykazania, że to właśnie ona przeszła sprawdzenia.

## 2. Co umieszczamy w środku?

Otwórz listę zawartości archiwum. Poszukaj klasy startowej i opisu pluginu. Następnie poszukaj katalogu z regułami nazw. Jeśli brakuje klasy katalogu, masz wskazówkę, dlaczego prosta komenda informacyjna może przestać działać.

W naszym projekcie zadanie Shadow łączy kod pluginu i zależności wykonawcze w jeden plik z końcówką all. W środku spodziewamy się także biblioteki standardowej Kotlina i korutyn. API gry zapewnia serwer. Bibliotekę puli połączeń oraz sterowniki pobiera mechanizm bibliotek opisany w pliku pluginu. Sprawdź więc dostęp do ich źródła również na pierwszym starcie czystego serwera.

Wyobraź sobie bardzo prostą kontrolę. W paczce widzisz opis pluginu i klasę katalogu, a obok nich kopię klasy serwera. Dwa potrzebne wpisy są obecne. Mimo to odrzucasz paczkę. Do poprawnej kontroli potrzebujesz zarówno listy rzeczy wymaganych, jak i tych, które powinny pozostać na zewnątrz.

### Zatrzymaj się przy wyniku

Najpierw zapisz przewidywany wynik. Uruchom program i porównaj go z notatką.

```kotlin-run
fun main() {
    val jar = setOf("plugin.yml", "Directory.class", "org/bukkit/Bukkit.class")
    val missing = setOf("plugin.yml", "Directory.class") - jar
    val forbidden = jar.filter { it.startsWith("org/bukkit/") }
    println(missing)
    println(forbidden)
    println(missing.isEmpty() && forbidden.isEmpty())
}
```

Zobaczysz `[]`, `[org/bukkit/Bukkit.class]` oraz `false`. W prawdziwym archiwum wpis klasy zawiera też pełną ścieżkę pakietu.

## 3. Jak przenieść powtarzalne czynności do CI?

CI oznacza ciągłą integrację. Po przesłaniu zmiany do repozytorium maszyna pobiera wskazaną wersję kodu i wykonuje zapisane kroki. Ważne, żeby mogła sobie poradzić bez twoich ustawień z edytora. Dlatego w projekcie zostawiamy pliki Wrappera i określamy wersję środowiska uruchomieniowego.

Najpierw budujemy projekt i uruchamiamy testy. Potem otwieramy wynikowy plik i sprawdzamy jego zawartość. Dopiero po tych krokach udostępniamy wynik zadania. Gdy test granicy nazwy wykryje błąd, kolejne kroki w tym przebiegu nie powinny opublikować paczki.

Możesz to przećwiczyć na oddzielnej gałęzi we własnym repozytorium. Zmień limit na dwadzieścia trzy i prześlij zmianę. Odszukaj pierwsze nieudane zadanie. Potem przywróć poprawny limit. Porównaj identyfikatory obu zmian. Zielona ikona przy wcześniejszej wersji nie potwierdza jeszcze poprawności tej, którą chcesz dziś wydać.

## 4. Od wyniku do wydania

Pobierz paczkę z udanego przebiegu. Sprawdź jej sumę kontrolną. To sposób na stwierdzenie, czy pobrane bajty zgadzają się z zapisanym wzorcem. Jeżeli ktoś podmieniłby zarówno plik, jak i wzorzec w tym samym miejscu, samo porównanie nie potwierdzi autora. Zachowaj też powiązanie z zaufanym przebiegiem i zmianą w repozytorium.

Ten sam plik przenieś na serwer testowy. Uruchom go w pustym katalogu, a następnie na kopii danych poprzedniej wersji. Jeżeli wszystko się zgadza, przygotuj opis wydania. Administrator chce wiedzieć, co zyska, czy musi zmienić ustawienia i jak wrócić do poprzedniego stanu w razie problemu.

Zanim naciśniesz przycisk publikacji, porównaj numer na paczce, wersję odczytaną przez serwer i oznaczenie zmiany w repozytorium. Jeśli zbudujesz plik jeszcze raz na własnym komputerze, otrzymasz nowego kandydata, którego trzeba ponownie sprawdzić. Najprościej przekazać dalej dokładnie ten egzemplarz, który przed chwilą przetestowałaś.

## Warsztat w SimpleWarpX 1.8.2

Własne repozytorium załóż dla **rozpakowanego** projektu. GitHub nie wykona workflow ukrytego w ZIP. Umieść `.github` obok `gradlew`. Nie dodawaj danych serwera ani sekretów. Ten przykład potrzebuje wyłącznie odczytu kodu.

### Windows — PowerShell

W terminalu IntelliJ IDEA wybierz **PowerShell** i otwórz katalog, w którym są `gradlew.bat` i `verify.ps1`. Wykonuj polecenia pojedynczo. Jeśli zobaczysz błąd, zatrzymaj się na tym kroku.

```powershell
.\gradlew.bat --no-daemon clean :domain:test test build
.\verify.ps1
.\verify.ps1 -Check
```

Po komunikacie `BUILD SUCCESSFUL` pierwsze wywołanie skryptu sprawdza zawartość JAR i zapisuje jego sumę kontrolną w pliku `SHA256SUMS`. Drugie liczy sumę ponownie i porównuje ją z zapisaną wartością. Oczekiwany wynik to `OK - suma SHA-256 jest zgodna.` Przy sprawdzaniu pobranej paczki użyj wyłącznie `-Check`, aby zachować oryginalną sumę.

Żeby samodzielnie obejrzeć listę plików w archiwum, wykonaj `jar tf build/libs/SimpleWarpX-1.8.2-all.jar`. Odszukaj `plugin.yml` na głównym poziomie.

### Linux — Bash

```bash
bash gradlew --no-daemon clean :domain:test test build
bash verify.sh
sha256sum -c SHA256SUMS
jar tf build/libs/SimpleWarpX-1.8.2-all.jar
```

`compileOnly` pozostawia API poza paczką. `implementation` zasila ścieżkę wykonawczą, którą zbiera Shadow. `testImplementation` służy testom. Przeniesienie sterownika do Shadow wymagałoby przemyślenia deklaracji `libraries` i deskryptorów usług. Relokacja zmienia nazwy pakietów, co może zepsuć integracje korzystające z nazw klas. Nie relokuj publicznego WarpPolicy.

**Próba wydania.** Otwórz Actions w repozytorium pluginu. Pobierz artefakt z właściwego SHA i rozpakuj, zachowując ścieżki z `SHA256SUMS`. Po próbach uruchomieniowych w Releases utwórz szkic, jako cel wskaż zweryfikowany commit, zaproponuj tag `v1.8.2`, dołącz JAR all i jego sumę, wklej zmiany z CHANGELOG.md. Na potrzeby ćwiczenia zostaw szkic. Wydanie produkcyjne wymaga decyzji po próbach. Workflow nie publikuje Release automatycznie.

### build.yml

Przyjrzyj się kolejności kroków i uprawnieniom. Standardowe zachowanie zatrzymuje kolejne kroki po błędzie.

Plik `.github/workflows/build.yml`

```yaml
name: SimpleWarpX build
on: [push, pull_request]
permissions:
  contents: read
jobs:
  verify:
    runs-on: ubuntu-latest
    timeout-minutes: 15
    steps:
      - uses: actions/checkout@v4
        with:
          persist-credentials: false
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '21'
      - run: bash gradlew --no-daemon clean :domain:test test build
      - run: bash verify.sh
      - uses: actions/upload-artifact@v4
        with:
          name: SimpleWarpX
          path: |
            build/libs/*-all.jar
            SHA256SUMS
          if-no-files-found: error
```

### Jak działa kontrola paczki?

Na Windows korzystasz z dołączonego `verify.ps1`. Poniższy `verify.sh` wykonuje analogiczną kontrolę na Ubuntu w GitHub Actions. Nie musisz instalować Bash na Windows. Oba skrypty sprawdzają m.in. obecność opisu pluginu, klasy głównej i bibliotek Kotlin oraz zgodność wersji z nazwą pliku. Dopiero uruchomienie na Paper pokaże, czy plugin działa na serwerze testowym.

### verify.sh

Skrypt dla Bash na Linuksie sprawdza konkretne wpisy i prefiksy. To kontrola wybranych błędów pakowania, bez uruchamiania pluginu.

Plik `verify.sh`

```bash
#!/usr/bin/env bash
set -euo pipefail
shopt -s nullglob
jars=(build/libs/*-all.jar)
[[ ${#jars[@]} == 1 ]]
jarfile=${jars[0]}
entries=$(jar tf "$jarfile")
for key in plugin.yml config.yml pl/nauka/simplewarpx/SimpleWarpX.class pl/nauka/simplewarpx/Directory.class kotlin/Unit.class kotlinx/coroutines/Job.class; do
  [[ $(grep -Fxc "$key" <<< "$entries") == 1 ]] || { echo "Sprawdź $key"; exit 1; }
done
if grep -Eq '^(org/bukkit|io/papermc|com/zaxxer/hikari|org/sqlite|com/mysql|org/mariadb)/' <<< "$entries"; then exit 1; fi
version=$(unzip -p "$jarfile" plugin.yml | awk '/^version:/ {print $2}' | tr -d "'")
[[ "$jarfile" == "build/libs/SimpleWarpX-$version-all.jar" ]]
sha256sum "$jarfile" > SHA256SUMS
```

## Uruchomienie i próba odbiorowa

1. Rozpakuj projekt do nowego katalogu. Otwórz w nim PowerShell i wykonaj `.\gradlew.bat clean build`. Na Linuksie użyj `./gradlew clean build`. Przy błędzie zatrzymaj się na pierwszym nieudanym zadaniu i odczytaj jego przyczynę.
2. Zatrzymaj serwer testowy, skopiuj katalog danych i poprzedni JAR poza `plugins`. Zostaw w `plugins` tylko jedną wersję SimpleWarpX, plik `build/libs/SimpleWarpX-1.8.2-all.jar`. Uruchom serwer i poczekaj na log gotowości.
3. Jeżeli potrzebujesz punktu, stań na kamieniu z dwoma blokami powietrza nad nim i jako operator użyj `/swx set rynek`. Zaczekaj na potwierdzenie zapisu. Podczas prób trzymaj docelowy chunk załadowany.
4. Na kopii projektu zmień w `src/main/resources/plugin.yml` wersję z `1.8.2` na `1.8.3`. Pozostaw wersję Gradle bez zmian. Powtórz budowanie i kontrolę paczki dla swojego systemu. Skrypt powinien zgłosić niezgodność wersji z nazwą JAR. Przywróć `1.8.2`, przebuduj i ponownie sprawdź paczkę.

Zapisz konkretny build serwera, użyte konto, wynik i jeden dowód. Jeśli czegoś nie uruchomiłaś, wpisz „nie sprawdzono”.

## Zadania do samodzielnego wykonania

1. Znajdź w paczce plik startowy.
2. Uzasadnij wybór końcówki all.
3. Zmień samą wersję plugin.yml na kopii.
4. Sprawdź, co zrobi CI z limitem 23.
5. Wskaż źródło sterownika SQLite.
6. Przygotuj jednozdaniowy changelog.
7. Wskaż sposób powrotu do 1.8.1.
8. Zbuduj kontrolę dokładnie jednego wpisu plugin.yml w liście.

## Mini-test

1. Co jest artefaktem?
2. Czy build zastępuje test na Paper?
3. Skąd pochodzi API gry przy starcie?
4. Co robi clean?
5. Czy suma dowodzi autorstwa?
6. Po co SHA commitu?
7. Czy upload-artifact tworzy Release?
8. Gdzie umieścić workflow?

## Odpowiedzi i przykładowe rozwiązania

### Ćwiczenia

1. jar tf powinno pokazać plugin.yml na głównym poziomie i klasę SimpleWarpX pod ścieżką pakietu.
2. Zadanie Shadow dołącza domenę, bibliotekę standardową i korutyny.
3. Po ponownym build nazwa artefaktu nie zgodzi się z opisem i verify.sh zakończy się błędem.
4. Test graniczny upadnie, a krok przesyłania artefaktu zostanie pominięty.
5. Deklaracja libraries w plugin.yml. Sprawdź log pobierania na czystym serwerze.
6. Wersja 1.8.2 dodaje kontrolę zawartości JAR bez zmiany schematu danych.
7. Zatrzymaj serwer, przywróć stary JAR i spójną kopię danych, sprawdź wersję i punkty.
8. Policz wystąpienia w liście przed zmianą na zbiór, który zgubi duplikaty.

### Uruchamialne rozwiązanie zadania 8


```kotlin-run
fun main() {
    fun valid(entries: List<String>) = entries.count { it == "plugin.yml" } == 1
    check(!valid(emptyList()))
    check(!valid(listOf("plugin.yml", "plugin.yml")))
    println(valid(listOf("plugin.yml", "config.yml")))
}
```

### Mini-test

1. Wynik pracy procesu budowania, np. JAR.
2. Nie.
3. Z serwera.
4. Usuwa poprzednie wyniki budowania danego projektu.
5. Nie. Pozwala porównać zawartość ze wzorcem.
6. Identyfikuje konkretny stan źródeł.
7. Nie. Zachowuje wynik przebiegu.
8. W .github/workflows w repozytorium rozpakowanego pluginu.

## Podsumowanie

Potrafisz wskazać egzemplarz pluginu, który przeszedł kontrolę. Następna lekcja sprawdzi jego zachowanie przy częstych żądaniach i błędnych danych.

## Dokumentacja

- <https://gradleup.com/shadow/>
- <https://docs.github.com/en/actions>
- <https://docs.papermc.io/paper/dev/plugin-yml/>
