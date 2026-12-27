# Git i GitHub — lekcja 6 (43) — Od README do sprawdzonego wydania

**Poziom:** warsztat dodatkowy po kursie Kotlin  
**Lekcja:** 6 z 6 w module Git i GitHub, poza numeracją egzaminu podstawowego  
**Temat:** Dokumentacja repozytorium, licencje, bezpieczeństwo, GitHub Actions, artefakty, tagi i Releases  
**Czas:** 60–90 minut na teorię i praktykę, dodatkowo czas na pracę w parze lub CI  
**Potrzebujesz:** Git, PowerShell lub Bash, przeglądarka, konto GitHub do części zdalnej i projekt ćwiczeniowy. Do budowania pluginu używamy JDK 21 i Wrappera projektu.  
**Punkt startowy:** Repozytorium po lekcji 42. Osobna paczka 43 zawiera już aktywny workflow. Przed jej wysłaniem zapoznaj się z kosztami i ustawieniami Actions.

**Cel.** Przygotujesz instrukcje, prześledzisz drogę paczki od commitu do wydania i uzasadnisz decyzję o publikacji.

## 1. Który plik dostanie administratorka?

W katalogu wynikowym masz paczkę z wczoraj i paczkę z dzisiaj. Obie mają ten sam numer wersji. Na stronie repozytorium widzisz zielony znak przy ostatniej poprawce instrukcji. Administratorka pyta, który plik ma pobrać i jak sprawdzić, czy to właściwy egzemplarz.

Zacznij od końca. Potrzebujesz wydania wskazującego konkretną wersję źródeł. Do wydania chcesz dołączyć sprawdzony plik. Żeby go rozpoznać, trzeba znać wynik budowania i sumę kontrolną. Żeby stwierdzić, co naprawdę sprawdzono, trzeba zajrzeć do przebiegu automatyzacji.

W tej lekcji przejdziesz całą drogę do szkicu wydania. Publikacja będzie osobną decyzją. Jeśli nie uruchomiłaś jeszcze serwera, zapisz, której próby brakuje. To uczciwa i przydatna informacja dla osoby oczekującej na paczkę.

## 2. Pierwsze pięć minut w repozytorium

Otwórz główną stronę i spróbuj zapomnieć, że jesteś autorką projektu. Czy potrafisz powiedzieć, do czego służy plugin? Czy wiesz, jakiego serwera potrzebujesz? Czy potrafisz znaleźć instrukcję instalacji, sposób zgłaszania problemu i warunki korzystania z kodu?

Przyjrzyj się plikowi z licencją. W warsztacie zachowujemy licencję materiału źródłowego i informację o autorze. Kiedy dodajesz cudzą bibliotekę, sprawdź jej własne warunki. Sam fakt, że kod można przeczytać na stronie, nie rozstrzyga, co wolno dołączyć do własnej paczki.

Pomyśl również o osobie, która odkryje problem bezpieczeństwa. Powinna wiedzieć, jak opisać go prywatnie, których wersji dotyczy wsparcie i czego nie wklejać do zgłoszenia. Nie deklaruj adresu kontaktowego, którego nikt nie sprawdza.

## 3. Kiedy uruchamia się automatyzacja?

Do tej pory plik z instrukcjami budowania leżał w katalogu szkoleniowym jako tekst. Za chwilę umieścisz go w miejscu, w którym GitHub szuka definicji pracy. Przed wysłaniem przeczytaj kroki, które wykona maszyna. Upewnij się, że nie wymagają prywatnych danych i nie próbują publikować czegokolwiek na twoim serwerze.

W naszym ćwiczeniu sprawdzenia mogą rozpocząć się po wysłaniu zmian oraz przy pracy nad propozycją połączenia. Dlatego czasami zobaczysz dwa przebiegi. Sprawdź rodzaj zdarzenia i identyfikator wersji. Przy próbie wydania interesuje nas konkretny zapis znajdujący się już na głównej gałęzi.

Zwróć uwagę na różnicę między ciągłą integracją a dostarczaniem zmian. Automatyczne testy i zbudowanie pliku to jedna część procesu. Przygotowanie zweryfikowanej paczki do wydania to kolejna. Automatyczne wdrożenie jej na działającym serwerze wymagałoby dalszych zasad, kontroli dostępu i możliwości powrotu. W tym ćwiczeniu serwer produkcyjny pozostaje poza zasięgiem automatyzacji.

## 4. Jak rozpoznać właściwy wynik?

Na stronie przebiegu sprawdź najpierw, czy testy rzeczywiście się uruchomiły. Jeśli narzędzie nie zdołało pobrać biblioteki i zakończyło pracę podczas konfiguracji, nadal nic nie wiesz o wyniku testów programu. Odszukaj pierwszy nieudany krok, a potem przyczynę w jego dzienniku.

Po sukcesie pobierz artefakt i sprawdź sumę kontrolną. Do instalacji wybierz paczkę pluginu z zależnościami. Archiwum źródeł dołączane automatycznie przez GitHub ma inne przeznaczenie. Ktoś, kto chce tylko uruchomić plugin, potrzebuje jasnej informacji, który plik umieścić na serwerze.

Sprawdź ten sam egzemplarz na czystym środowisku i na kopii dotychczasowych danych. Zapisz wynik odczytu punktów po restarcie i próbę anulowania. Jeżeli któraś z prób nie przeszła, powstrzymaj wydanie. Po zmianie kodu i ponownym budowaniu zacznij weryfikację nowego egzemplarza.

## 5. Ostatnia decyzja

Zanim uznasz zadanie za zakończone, poproś drugą osobę, żeby spróbowała znaleźć drogę od zgłoszenia o szóstym punkcie do poprawionej instrukcji. Pracując samodzielnie, wróć do tej próby po krótkiej przerwie. Otwórz numer sprawy, odszukaj powiązaną propozycję i sprawdź, która wersja zawiera zmianę.

Jeżeli potrafisz przejść od pytania gracza do konkretnego wiersza, a potem do sprawdzonej paczki, twoje repozytorium opowiada zrozumiałą historię pracy. Właśnie po to uczyłaś się zarówno narzędzi na własnym komputerze, jak i obsługi serwisu GitHub.

## Warsztat krok po kroku

### 1. Przejrzyj repozytorium jak nowy użytkownik

| Plik | Pytanie kontrolne |
|---|---|
| `README.md` | Czy w pierwszym akapicie widzę zastosowanie, docelową platformę i pierwszy przykład? |
| `LICENSE` | Kto udostępnia kod i na jakich warunkach? |
| `CONTRIBUTING.md` | Jak uruchomić testy i zaproponować poprawkę? |
| `SECURITY.md` | Jak poufnie zgłosić problem i które wersje są objęte wsparciem? |
| `CHANGELOG.md` | Co zmieni się dla osoby aktualizującej serwer? |
| `docs/ADMIN.md` | Jak wrócić do poprzedniego stanu? |

W `README.md` dopisz np. „SimpleWarpX pozwala zapisywać publiczne miejsca i podróżować do nich. Na Paper 1.21.11 zacznij od `/swx list`. Instrukcję dla obsługi znajdziesz w docs/ADMIN.md”. W `CONTRIBUTING.md` podaj JDK 21, `./gradlew clean build`, `bash verify.sh` i zasadę jednej logicznej zmiany na PR. W `SECURITY.md` podaj **rzeczywiście dostępny** prywatny kanał. Jeśli projekt jest tylko ćwiczeniem, zaznacz brak obsługi wdrożeń produkcyjnych.

Warsztat zawiera licencję MIT z kursu. Zachowaj oryginalną informację o prawach i warunki licencji w kopiach. Dla własnego projektu sprawdź osobno licencje kodu, grafik i dołączanych bibliotek. W zakładce **Security** przejrzyj dostępne opcje wykrywania ujawnionych sekretów i podatnych zależności. Funkcje zależą od ustawień, planu i widoczności. Nie testuj skanera prawdziwym tokenem.

### 2. Przeczytaj workflow przed uruchomieniem

**CI** regularnie łączy sprawdzenia z pracą nad kodem. **Continuous delivery** przygotowuje zmiany gotowe do wydania. **Continuous deployment** automatycznie wdraża zmiany spełniające warunki. Tutaj używamy CI i ręcznej decyzji wydawniczej.

Otwórz `warsztat/build.yml.txt`. `on` wybiera zdarzenia, `jobs` grupuje pracę, `runs-on` wskazuje maszynę, `steps` ustala kolejność. `uses` wywołuje akcję, `run` uruchamia polecenie. W projekcie `permissions: contents: read` ogranicza dostęp do zawartości. Sprawdź, czy repozytorium pozwala na Actions oraz czy masz dostępne minuty. Przy braku możliwości uruchomienia zachowaj wyniki lokalne i oznacz CI jako niesprawdzone.

```bash
git switch main
git pull --ff-only
git switch -c ci/sprawdz-paczke
# Jeśli brakuje folderu .github/workflows, utwórz go w IntelliJ IDEA.
cp warsztat/build.yml.txt .github/workflows/build.yml
git add .github/workflows/build.yml
git diff --cached
```

Jeśli zaczynasz z osobnego ZIP 43, aktywny plik znajduje się już na miejscu. Pomiń kopiowanie, a jako zmianę wprowadź opis projektu w README. W obu wariantach dodaj do indeksu przygotowane dokumenty po sprawdzeniu ich treści. Nie dopisuj sekretów. Uruchomienie workflow w prywatnym repozytorium może zużywać minuty planu.

```bash
git add README.md CONTRIBUTING.md SECURITY.md
git diff --cached --check
git commit -m "Przygotuj instrukcje i weryfikację paczki SimpleWarpX"
git push -u origin ci/sprawdz-paczke
```

Otwórz PR do `main`. W **Actions → SimpleWarpX build → verify** rozwiń poszczególne kroki. Projekt pobiera kod, ustawia JDK, uruchamia testy i build, sprawdza JAR, po czym zapisuje artefakt. Przy błędzie zatrzymaj się na pierwszym nieudanym kroku. Na Windows użyj skryptu z aktualnej paczki projektu z lekcji 36. Jeśli pracujesz na starszej kopii, skopiuj tylko plik `verify.ps1` z aktualnego ZIP do katalogu swojego projektu.

W terminalu IntelliJ IDEA wybierz **PowerShell** i otwórz katalog, w którym są `gradlew.bat` i `verify.ps1`. Wykonuj polecenia pojedynczo. Jeśli zobaczysz błąd, zatrzymaj się na tym kroku.

```powershell
.\gradlew.bat --no-daemon clean :domain:test test build
.\verify.ps1
.\verify.ps1 -Check
```

Po komunikacie `BUILD SUCCESSFUL` pierwsze wywołanie skryptu sprawdza zawartość JAR i zapisuje jego sumę kontrolną w pliku `SHA256SUMS`. Drugie liczy sumę ponownie i porównuje ją z zapisaną wartością. Oczekiwany wynik to `OK - suma SHA-256 jest zgodna.` Przy sprawdzaniu pobranej paczki użyj wyłącznie `-Check`, aby zachować oryginalną sumę.

Przykład lokalnego odtworzenia w Bash z JDK 21, unzip oraz sha256sum:

```bash
bash gradlew --no-daemon clean :domain:test test build
bash verify.sh
sha256sum -c SHA256SUMS
```

Jeśli musisz pracować bez Actions, wykonaj tę próbę i jawnie odróżnij ją od sprawdzenia w GitHubie. W prawdziwym projekcie sprawdzaj źródła zewnętrznych akcji, rozważ przypięcie ich do zweryfikowanego pełnego SHA i nie uruchamiaj niezaufanych poprawek z sekretami na własnym serwerze.

### 3. Znajdź egzemplarz do próby

Po sprawdzeniu i scaleniu PR otwórz **przebieg push na main**. Zapisz pełny identyfikator commitu i adres przebiegu. W podsumowaniu znajdź **Artifacts → SimpleWarpX**. Pobierz archiwum do nowego katalogu i rozpakuj. Z katalogu zawierającego `SHA256SUMS` uruchom `sha256sum -c SHA256SUMS`. Plik sum odwołuje się do `build/libs/SimpleWarpX-1.10.0-all.jar`. Zachowaj strukturę katalogów. Na Windows skopiuj `verify.ps1` z projektu obok pobranego `SHA256SUMS` i wykonaj `.\verify.ps1 -Check`. Możesz też porównać wynik `Get-FileHash .\build\libs\SimpleWarpX-1.10.0-all.jar -Algorithm SHA256` z wartością w pliku sum.

**Próba na Paper.** Zatrzymaj serwer testowy, wykonaj kopię JAR i danych, zainstaluj tylko sprawdzony JAR all. W logu sprawdź gotowość. Na platformie z kamienia dodaj `/swx set rynek`, odczekaj do potwierdzenia, uruchom ponownie i wykonaj `/swxinfo check rynek`. Sprawdź wejście i anulowanie. Oddzielnie odtwórz kopię starej instalacji i przetestuj aktualizację. Zapisz dowody w `warsztat/WYDANIE.md` poza publikowanym artefaktem.

### 4. Tag i szkic Release

**Tag** nazywa konkretny punkt historii. **Release** dodaje opis i pliki do wydania opartego na tagu. **Artefakt Actions** jest wynikiem przebiegu o ograniczonym czasie przechowywania. Nie traktuj go jako jedynego archiwum.

![Przejście do Releases](https://raw.githubusercontent.com/SyntaxDevTeam/Kurs-programowania-Kotlin/main/obrazy/lekcja-43/github.png)

*Przejście do Releases. [GitHub Docs, GitHub i współtwórcy](https://github.com/github/docs/blob/4810584fb4e8cbac9a162cda0bdcad0b35de0dea/assets/images/help/releases/release-link.png), [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/), bez zmian. Układ Twojego konta może się różnić.*

Na stronie repozytorium wybierz **Releases → Draft a new release**. Wybierz istniejący tag powiązany z właściwym SHA albo zaproponuj nowy `v1.10.0-lab.1` dla zweryfikowanej wersji we własnym repozytorium. Upewnij się, że cel nie przesunął się od testów. W razie wątpliwości zatrzymaj się i porównaj `git fetch origin` oraz `git rev-parse origin/main` z zapisanym SHA. Nie przesuwaj opublikowanego tagu.

Przykład treści do uzupełnienia własnymi wynikami:

```text
SimpleWarpX 1.10.0 — próba wydania
W tej wersji opisujemy wyszukiwanie szóstego punktu.
Plik do instalacji: SimpleWarpX-1.10.0-all.jar
Sprawdzono na: [build Paper, JDK, silnik bazy]
Wynik testu aktualizacji: [obserwacja]
Ograniczenia: wymagany wczytany cel, brak deklaracji obsługi Folii.
Powrót: zatrzymaj serwer, odtwórz poprzedni JAR i spójną kopię danych.
Commit, przebieg i SHA-256: [własne wartości]
```

Po udanej kontroli dołącz właściwy JAR i sumę. Jeśli dołączasz `SHA256SUMS` z CI, poinformuj odbiorcę o ścieżce lub wygeneruj sumę z samego katalogu JAR w PowerShell poleceniem `"$((Get-FileHash .\SimpleWarpX-1.10.0-all.jar -Algorithm SHA256).Hash.ToLowerInvariant())  SimpleWarpX-1.10.0-all.jar" | Set-Content -Encoding Ascii .\SimpleWarpX-1.10.0-all.jar.sha256`. Na Linuksie użyj `sha256sum SimpleWarpX-1.10.0-all.jar > SimpleWarpX-1.10.0-all.jar.sha256`. Zachowaj dokładnie ten sam plik. Zakończ przez **Save draft**. Jeśli testy się nie powiodły, zamiast paczki zapisz powód wstrzymania. Do zaliczenia ćwiczenia nie jest potrzebna publiczna publikacja.

## Osiem zadań do samodzielnego wykonania

1. Popraw pierwszy akapit README.
2. Odszukaj właściciela praw w LICENSE.
3. Zaprojektuj instrukcję zgłoszeń bezpieczeństwa.
4. Rozpoznaj zdarzenie wyzwalające CI.
5. Rozróżnij awarię konfiguracji i testu.
6. Przypisz artefakt do wersji.
7. Sprawdź sposób wycofania.
8. Przygotuj decyzję o wydaniu.

## Mini-test

1. Do czego służy README?
2. Czy widoczność publiczna zastępuje licencję?
3. Co robi CI?
4. Czy workflow wdraża plugin na serwer?
5. Dlaczego sprawdzamy przebieg main?
6. Czy tag jest sumą JAR?
7. Czy źródłowy ZIP GitHuba instalujemy w plugins?
8. Kiedy zatrzymać wydanie?

## Rozwiązania i odpowiedzi

### Zadania

1. Podaj zastosowanie, wymagania i pierwszą komendę.
2. W warsztacie widnieje SyntaxDevTeam. Zachowaj informację wraz z warunkami.
3. Podaj obsługiwane wersje, dostępny prywatny kanał i wyklucz publikowanie sekretów.
4. Sprawdź on oraz oznaczenie push lub pull_request w konkretnym przebiegu.
5. Błąd pobierania wtyczki przed zadaniem test nie potwierdza regresji w kodzie.
6. Zapisz SHA commitu, adres przebiegu, nazwę pliku oraz sumę SHA-256.
7. Na kopii odtwórz stary JAR i zgodny zestaw danych, potem odczytaj wcześniej zapisany punkt.
8. Zapisz szkic po komplecie dowodów albo decyzję wstrzymującą z konkretną brakującą próbą.

### Mini-test

1. Pomaga zrozumieć projekt i rozpocząć pracę.
2. Nie.
3. Automatycznie sprawdza zintegrowane zmiany.
4. Nie, zapisuje artefakt.
5. Weryfikujemy wersję po scaleniu.
6. Nie, oznacza punkt w historii.
7. Nie, instalujemy sprawdzony JAR all.
8. Między innymi przy błędzie migracji, niezgodnej sumie lub braku wymaganych dowodów.

## Co zachować po lekcji?

Zachowaj kartę wydania i powiązane wyniki. Zakończ moduł osobnym testem Git i GitHub, a klucz otwórz po zapisaniu odpowiedzi.

## Dokumentacja

- <https://docs.github.com/en/actions>
- <https://docs.github.com/en/repositories/releasing-projects-on-github/managing-releases-in-a-repository>
- <https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/customizing-your-repository/licensing-a-repository>
