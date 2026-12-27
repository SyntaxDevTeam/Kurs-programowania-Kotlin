# Git i GitHub — lekcja 5 (42) — Issues, Projects, kamienie milowe i uprawnienia

**Poziom:** warsztat dodatkowy po kursie Kotlin  
**Lekcja:** 5 z 6 w module Git i GitHub, poza numeracją egzaminu podstawowego  
**Temat:** Przyjmowanie zgłoszeń, etykiety, kamienie milowe, tablica, organizacja i ochrona main  
**Czas:** 60–90 minut na teorię i praktykę, dodatkowo czas na pracę w parze lub CI  
**Potrzebujesz:** Git, terminal Bash lub Git Bash, przeglądarka, konto GitHub do części zdalnej i projekt ćwiczeniowy. Kod pluginu można pozostawić bez zmian.  
**Punkt startowy:** Własne repozytorium po przeglądzie. Wariant jednoosobowy nie wymaga zapraszania innych osób.

**Cel.** Przeprowadzisz zgłoszenie od opisu objawu do sprawdzonej poprawki i dobierzesz zakres dostępu.

## 1. Zaginął szósty punkt

Dostajesz trzy wiadomości. Pierwsza mówi, że zaginął szósty punkt. Druga zawiera prośbę o kolejną stronę wyników. Trzecia pyta, dlaczego wyszukiwanie pokazuje najwyżej pięć nazw. Czy przed tobą są trzy błędy do naprawienia?

Zacznij od zebrania przykładu. Gracz ma sześć miejsc. Ich nazwy zaczynają się tak samo i kończą cyframi od jednego do sześciu. Po wyszukaniu wspólnego początku widzi pięć miejsc. Gdy wpisuje pełną nazwę szóstego punktu, pojawia się on na liście. Możesz więc odróżnić ograniczenie widoku od utraty danych.

Zgłoszenie na GitHubie nazywa się issue. Dobrze przygotowane zgłoszenie pozwala drugiej osobie powtórzyć sytuację bez odgadywania, co robił gracz. Zapisz fakty, oczekiwanie i wynik. Jeśli masz dopiero relację użytkownika, wyraźnie oddziel ją od własnego pomiaru.

## 2. Które zadanie jest właściwie skończone?

Możesz rozwiązać problem niejasnej instrukcji przez dopisanie przykładu z sześcioma nazwami. Wprowadzenie kolejnych stron to odrębna funkcja. Co by się stało, gdyby między otwarciem pierwszej i drugiej strony administratorka usunęła jeden punkt? Musisz uzgodnić regułę, zanim obiecasz termin.

Dlatego przygotujesz dwa zgłoszenia. Pierwsze dotyczy dokumentacji. Drugie zbiera pytania do projektu stronicowania. Do najbliższego kamienia milowego włączysz tylko pierwsze. Kamień milowy grupuje zadania związane z celem w danym repozytorium. Etykieta pomoże znaleźć podobne zgłoszenia, nawet jeśli trafią do różnych wydań.

Status na tablicy odpowiada na jeszcze inne pytanie. Czy zadanie czeka, trwa, jest sprawdzane, czy zostało zakończone? Jeśli przeciągniesz kartę do ostatniej kolumny, sprawdź też stan samego zgłoszenia. Automatyzacja projektu może łączyć te operacje, ale nie warto zakładać tego bez sprawdzenia.

## 3. Kto powinien dostać dostęp?

Załóżmy, że koleżanka chce pomagać ci w porządkowaniu zgłoszeń. Potrzebuje możliwości oznaczania problemów i rozpoznawania duplikatów. Nie potrzebuje do tego prawa zmiany ustawień bezpieczeństwa całego repozytorium.

W organizacji możesz grupować współpracowników w zespoły i przydzielać im role. Osoba porządkująca zgłoszenia, osoba zapisująca kod i właścicielka organizacji wykonują różne zadania. Zanim przyznasz dostęp, nazwij czynność, którą dana osoba ma móc wykonać. Następnie wybierz najmniejsze uprawnienie, które rzeczywiście wystarczy.

Pamiętaj o tablicy. Dostęp do projektu i dostęp do źródłowego repozytorium to powiązane, ale oddzielne sprawy. Uważaj, żeby przy przepisywaniu tytułów do publicznych notatek nie ujawnić informacji z prywatnego projektu.

## 4. Połącz zgłoszenie z rozwiązaniem

Kiedy poprawka opisu jest gotowa, połącz propozycję zmiany z numerem zgłoszenia. Osoba przeglądająca kod przeczyta wtedy pierwotną prośbę. Po scaleniu sprawdź, czy zamknęła się właściwa sprawa. Nie zamykaj zgłoszenia o stronicowaniu tylko dlatego, że oba dotyczą tej samej listy.

Na końcu spójrz na projekt oczami osoby, która jutro przejmie twoje obowiązki. Czy potrafi w kilka minut znaleźć otwarte pytanie, ukończoną poprawkę i dowód jej sprawdzenia? Jeśli tak, tablica spełnia swoją rolę.

## Warsztat krok po kroku

### 1. Zamień rozmowę w dwa zadania

W swoim repozytorium przejdź do **Issues → New issue**. Jeśli zakładka jest wyłączona, właściciel może włączyć ją w **Settings → General → Features**. Skorzystaj z pliku `warsztat/ISSUE.md`. Poniższe dane są scenariuszem szkoleniowym.

```text
Tytuł: Wyjaśnij, jak znaleźć szósty punkt
Dane: r1, r2, r3, r4, r5, r6 w SimpleWarpX 1.10.0.
Kroki: /swx find r, następnie /swx find r6.
Zgłoszenie gracza: pierwsze zapytanie pokazuje r1 do r5.
Oczekiwanie gracza: wszystkie pasujące nazwy.
Zasada projektu: do pięciu wyników po sortowaniu.
Do sprawdzenia: czy /swxinfo check r6 potwierdza obecność.
Gotowe, gdy instrukcja pokazuje obie komendy i ich wyniki.
```

Zapisz numer nadany przez GitHub. Drugie zgłoszenie nazwij „Uzgodnić zachowanie drugiej strony po zmianie listy”. W treści odwołaj się do pierwszego numerem `#N`. Nie dołączaj plików baz, tokenów ani prywatnych danych graczy. Przy rzeczywistym problemie bezpieczeństwa sprawdź `SECURITY.md` i skorzystaj z ustalonego poufnego kanału.

### 2. Przydziel zakres

W **Issues → Labels** wykorzystaj `documentation` oraz `enhancement` lub utwórz je, jeśli masz uprawnienia. W **Issues → Milestones → New milestone** załóż kamień „Czytelna pomoc 1.10.x”. Przypisz do niego zgłoszenie dokumentacyjne i przypisz je sobie w **Assignees**. Zostaw drugie poza kamieniem.

### 3. Zbuduj tablicę

Otwórz **Projects → New project** na swoim profilu lub w organizacji. Wybierz tablicę, nadaj nazwę „SimpleWarpX — utrzymanie” i sprawdź widoczność. Wybierz prywatną. Przez **Add item** wklej adresy obu istniejących zgłoszeń. Nie twórz ich duplikatów jako luźnych szkiców. W razie potrzeby powiąż projekt z repozytorium przez jego zakładkę Projects.

![Widok tablicy projektu](https://raw.githubusercontent.com/SyntaxDevTeam/Kurs-programowania-Kotlin/main/obrazy/lekcja-42/github.png)

*Widok tablicy projektu. [GitHub Docs, GitHub i współtwórcy](https://github.com/github/docs/blob/4810584fb4e8cbac9a162cda0bdcad0b35de0dea/assets/images/help/issues/quickstart-projects-board-view.png), [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/), bez zmian. Układ Twojego konta może się różnić.*

Ustaw grupowanie według **Status**. Dodaj lub dopasuj wartości *Do zrobienia*, *W toku*, *Do sprawdzenia*, *Gotowe*. Przenieś dokumentację do pracy, a po otwarciu propozycji do przeglądu. Dla kontroli przełącz widok na tabelę, pokaż osobę odpowiedzialną i kamień milowy. Otwórz kartę i potwierdź, że prowadzi do właściwego numeru.

### 4. Połącz pracę z PR

```bash
git switch main
git pull --ff-only
git switch -c docs/szosty-punkt
```

W `docs/GRACZ.md` dopisz przykład „Jeżeli `/swx find r` pokazuje r1 do r5, sprawdź `/swx find r6`. Przy istniejącym r6 otrzymasz jego nazwę”. Zweryfikuj go na danych z zadania. Zapisz i wyślij zmianę.

```bash
git add docs/GRACZ.md
git diff --cached
git commit -m "Podaj przykład wyszukiwania szóstego punktu"
git push -u origin docs/szosty-punkt
```

W opisie nowego PR użyj np. `Closes #7` **tylko jeśli** 7 to numer właściwego zgłoszenia dokumentacyjnego. PR musi trafić do gałęzi domyślnej, aby automatyczne zamknięcie zadziałało po scaleniu. Drugi numer przywołaj zwykłym `#N` bez słowa zamykającego. Sprawdź po scaleniu status obu spraw i tablicy. Jeśli nie przeprowadziłaś próby, zostaw zadanie do weryfikacji.

### 5. Organizacja i ochrona głównej gałęzi

Konto prywatne wystarczy do ćwiczeń. Wariant zespołowy zaplanuj na papierze, jeśli nie dysponujesz organizacją testową. W organizacji administrator może utworzyć zespół przez **Teams → New team**, a następnie nadać mu dostęp do wybranych repozytoriów. Sprawdź również role odziedziczone. Nie dodawaj prawdziwych osób ani nie zmieniaj ustawień produkcyjnego zespołu w ramach szkolenia.

| Rola repozytorium organizacji | Typowa odpowiedzialność |
|---|---|
| Read | Czytanie i udział w dyskusjach |
| Triage | Porządkowanie zgłoszeń i PR bez zapisu kodu |
| Write | Praca nad kodem, z uwzględnieniem zasad gałęzi |
| Maintain | Utrzymanie repozytorium bez pełnego zestawu operacji administracyjnych |
| Admin | Zarządzanie dostępem i ustawieniami wrażliwymi |

W **Settings → Rules → Rulesets** sprawdź możliwość stworzenia reguły gałęzi dla `main`. Zaprojektuj wymaganie PR, zablokowanie wymuszonej wysyłki i usuwania gałęzi oraz kontrolę CI. Wymaganą kontrolę wybierz dopiero po jej rzeczywistym uruchomieniu. W pojedynkę nie wymagaj zatwierdzenia przez drugą osobę, której nie ma w projekcie. Dostępność reguł zależy od planu i widoczności repozytorium. Przy braku opcji zachowaj projekt zasad w notatce. Nie upubliczniaj prywatnego kodu dla odblokowania funkcji.

## Osiem zadań do samodzielnego wykonania

1. Rozróżnij błąd i propozycję funkcji.
2. Napisz minimalny przypadek.
3. Wybierz etykiety.
4. Określ zakres kamienia.
5. Połącz tablicę z istniejącymi zgłoszeniami.
6. Przydziel rolę osobie opisującej duplikaty.
7. Powiąż poprawkę z numerem.
8. Zaprojektuj ochronę dla jednej osoby.

## Mini-test

1. Co daje issue?
2. Czy label ustala termin?
3. Co grupuje milestone?
4. Czy karta zawsze oznacza issue?
5. Kiedy Closes może zamknąć zgłoszenie?
6. Czy każdemu programiście potrzebny jest Admin?
7. Co sprawdzić po przeciągnięciu karty?
8. Czy do ćwiczenia trzeba zakładać płatną organizację?

## Rozwiązania i odpowiedzi

### Zadania

1. Ograniczenie do pięciu jest zgodne z opisem. Kolejna strona to rozszerzenie.
2. Sześć nazw r1 do r6, zapytanie r, następnie r6 i kontrola check.
3. documentation dla instrukcji, enhancement dla pomysłu stronicowania.
4. Tylko sprawdzona poprawka instrukcji, bez obietnicy drugiej strony.
5. Dodaj ich adresy i porównaj numery po otwarciu kart.
6. W organizacji zacznij od Triage, jeśli potrzebuje zarządzać zgłoszeniami bez zapisu kodu.
7. W opisie PR na gałąź domyślną wpisz Closes i prawdziwy numer zgłoszenia poprzedzony znakiem #.
8. Wymagaj PR i dostępnych testów, zablokuj wymuszony push, nie wymagaj niemożliwej zewnętrznej akceptacji.

### Mini-test

1. Trwały opis pracy, rozmowę i numer.
2. Nie, klasyfikuje sprawę.
3. Zgłoszenia i PR związane z celem w repozytorium.
4. Nie, może być szkicem lub PR.
5. Po scaleniu powiązanego PR do gałęzi domyślnej.
6. Nie.
7. Stan źródłowego zgłoszenia i automatyzacje.
8. Nie.

## Co zachować po lekcji?

Zachowaj numer zamkniętej sprawy, numer propozycji zmiany oraz otwarte pytanie dotyczące stronicowania.

## Dokumentacja

- <https://docs.github.com/en/issues/tracking-your-work-with-issues/using-issues/creating-an-issue>
- <https://docs.github.com/en/issues/planning-and-tracking-with-projects/learning-about-projects/quickstart-for-projects>
- <https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-rulesets/creating-rulesets-for-a-repository>
- <https://docs.github.com/en/organizations/managing-user-access-to-your-organizations-repositories/managing-repository-roles/repository-roles-for-an-organization>
