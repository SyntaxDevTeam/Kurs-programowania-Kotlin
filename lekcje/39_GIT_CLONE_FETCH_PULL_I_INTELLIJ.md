# Git i GitHub — lekcja 2 (39) — Codzienna praca z Git i IntelliJ IDEA

**Poziom:** warsztat dodatkowy po kursie Kotlin  
**Lekcja:** 2 z 6 w module Git i GitHub, poza numeracją egzaminu podstawowego  
**Temat:** Klonowanie, indeks, diff, historia, fetch, pull i push w dwóch kopiach  
**Czas:** 60–90 minut na teorię i praktykę, dodatkowo czas na pracę w parze lub CI  
**Potrzebujesz:** Git, terminal Bash lub Git Bash, przeglądarka, konto GitHub do części zdalnej i projekt ćwiczeniowy. Do części graficznej przyda się IntelliJ IDEA.  
**Punkt startowy:** Własne repozytorium z lekcji 38. Jeśli je masz, nie rozpakowuj kolejnej paczki na istniejący katalog.

**Cel.** Przeniesiesz dwa commity między katalogami i wyjaśnisz, dlaczego samo fetch nie zmieniło notatki.

## 1. Laptop został w domu

Wczoraj poprawiłaś opis wyszukiwarki na laptopie. Dzisiaj pracujesz na innym komputerze. Otwierasz stronę projektu i widzisz starą instrukcję. Czy Git zgubił twoją pracę?

Spróbuj odtworzyć wczorajsze czynności. Zapisałaś plik. Utworzyłaś commit. A czy wysłałaś go na serwer? To właśnie tę różnicę przećwiczysz na jednym komputerze. Przygotujesz dwa katalogi, które będą udawać laptop i komputer w pracowni.

W obu zobaczysz te same nazwy plików. Zmiana w jednym katalogu nie zmieni automatycznie drugiego. Przed każdym poleceniem spójrz na ścieżkę. W tym ćwiczeniu najłatwiej pomylić miejsce pracy.

## 2. Trzy obrazy jednego pliku

Wyobraź sobie, że otwierasz notatkę o wyszukiwaniu. W ostatniej zapisanej wersji jest informacja o pięciu wynikach. Dopisujesz zdanie o początku nazwy i przygotowujesz plik do commitu. Potem przychodzi ci do głowy jeszcze jedna informacja. Dopisujesz zdanie o pracy na drugim komputerze.

Co zostanie zapisane, jeśli teraz utworzysz commit? Tylko pierwsza poprawka. Git zapamiętał treść z chwili dodania do indeksu. Ostatnie zdanie nadal leży w pliku roboczym. Możesz więc mieć jednocześnie przygotowaną i nieprzygotowaną zmianę tego samego pliku.

Zwykłe porównanie pokaże, co pozostało w katalogu roboczym względem indeksu. Porównanie przygotowanych zmian pokaże, co za chwilę trafi do historii. Otwórz oba widoki i przeczytaj dodane wiersze. Dzięki temu łatwiej nadać commitowi opis, który naprawdę odpowiada jego zawartości.

## 3. Co wie drugi komputer?

Z pierwszego katalogu wysyłasz poprawkę. Drugi katalog nadal pamięta położenie zdalnej gałęzi z chwili klonowania. Sam komunikat, że wszystko jest aktualne, może więc opisywać stan sprzed kilku minut.

Pobierz teraz informację o zmianach. To czynność nazywana fetch. Na dysku pojawią się nowe obiekty i zmieni się lokalny zapis położenia zdalnej gałęzi. Otwórz notatkę w edytorze. Nadal widzisz starą treść. Możesz obejrzeć różnice, zanim włączysz cudzą pracę do swojej gałęzi.

Kiedy wykonasz pull z warunkiem prostego przesunięcia, Git pobierze informacje i spróbuje przesunąć twoją gałąź do przodu. Jeśli obie strony mają własne nowe commity, zatrzyma się. To dobry moment, żeby obejrzeć historię i świadomie wybrać sposób połączenia.

## 4. Ten sam projekt w edytorze

Otwórz obie kopie w osobnych oknach IntelliJ. W pierwszej znajdź historię pliku. W drugiej sprawdź nazwę bieżącej gałęzi. Zauważ, że poprawka z terminala jest widoczna także w edytorze. Oba narzędzia korzystają z tego samego repozytorium w danym katalogu.

Kiedy przechodzisz od terminala do okna zatwierdzania, przyjrzyj się zaznaczonym zmianom. W zależności od ustawień IntelliJ możesz pracować z listami zmian albo z indeksem Git. Przy pierwszym podejściu dokończ ćwiczenie jedną metodą, a w drugim narzędziu sprawdź efekt. Nie twórz drugi raz tej samej poprawki.

## Warsztat krok po kroku

### 1. Przygotuj dwie kopie

Katalog A to `SimpleWarpX-lab`. W zakładce **Code** repozytorium wybierz zielony przycisk **Code** i skopiuj adres HTTPS albo SSH zgodny z lekcją 38. Pobranie **Download ZIP** nie przenosi historii i konfiguracji zdalnego adresu.

![Przycisk Code nad listą plików](https://raw.githubusercontent.com/SyntaxDevTeam/Kurs-programowania-Kotlin/main/obrazy/lekcja-39/github.png)

*Przycisk Code nad listą plików. [GitHub Docs, GitHub i współtwórcy](https://github.com/github/docs/blob/4810584fb4e8cbac9a162cda0bdcad0b35de0dea/assets/images/help/repository/code-button.png), [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/), bez zmian. Układ Twojego konta może się różnić.*

W katalogu **obok** A, a nie w jego wnętrzu, wykonaj poniższe polecenia. Wstaw swój adres. Katalog B będzie nosić nazwę `pracownia`.

```bash
git clone https://github.com/TWOJ_LOGIN/SimpleWarpX-lab.git pracownia
cd pracownia
git remote -v
git status -sb
git log -1 --oneline
```

Klonowanie nie przenosi ustawionych lokalnie danych autora. W kopii B ustaw `git config user.name "Ola"` i `git config user.email "TWOJ_ADRES_NOREPLY"` po podstawieniu własnych danych. Jeśli pracujesz na Powitaniu, utwórz wcześniej w A plik `warsztat/STATUS.md` z wierszem `Limit wynikow: 5`, zapisz i wyślij go przed klonowaniem.

### 2. Katalog A — dwa zdania i dwa porównania

Otwórz terminal w A. Przed próbą `git status --short` powinien niczego nie wypisać. Jeśli masz własne zmiany, najpierw je zabezpiecz. Poniższe polecenia dopisują tekst na końcu pliku.

```bash
printf '\nSprawdzono prefiks ry.\n' >> warsztat/STATUS.md
git add warsztat/STATUS.md
printf '\nDruga kopia gotowa.\n' >> warsztat/STATUS.md
git status --short
git diff
git diff --cached
```

Oczekuj `MM warsztat/STATUS.md`. Pierwsze M dotyczy indeksu względem ostatniego commitu, drugie pliku roboczego względem indeksu. Zwykły `diff` pokazuje zdanie o drugiej kopii. `diff --cached` pokazuje prefiks.

```bash
git commit -m "Zapisz próbę prefiksu ry"
git status --short
git add warsztat/STATUS.md
git commit -m "Odnotuj przygotowanie drugiej kopii"
git push
```

Po pierwszym commicie drugie zdanie nadal czeka jako zmiana robocza. Nie używaj tutaj `git commit -a`, bo zmienisz przebieg eksperymentu.

### 3. Katalog B — zajrzyj do zmian przed pobraniem ich do pliku

```bash
git fetch origin
git status -sb
git log --oneline HEAD..origin/main
git diff HEAD origin/main -- warsztat/STATUS.md
cat warsztat/STATUS.md
git pull --ff-only
cat warsztat/STATUS.md
git log -3 --oneline
```

`HEAD` wskazuje bieżącą wersję. `origin/main` to lokalnie zapamiętana pozycja gałęzi ze zdalnego repozytorium. Przed pull w historii różnic powinny być dwa commity, a w pliku żadnego z nowych zdań. Po pull w obu kopiach wykonaj `git rev-parse HEAD` i porównaj wyniki.

### 4. Powtórz odczyt w IntelliJ IDEA

| Co chcesz osiągnąć | Gdzie szukać w IDE | Kontrola w terminalu |
|---|---|---|
| Otworzyć repozytorium | Otwórz istniejący katalog lub **Get from VCS** dla nowej kopii | `git remote -v` |
| Obejrzeć zmianę | Okno **Commit**, wybierz plik i podgląd różnic | `git diff HEAD` dla śledzonych plików |
| Pobrać informacje | **Git → Fetch** | `git branch -vv` |
| Sprawdzić historię | Okno **Git → Log**, wybierz commit | `git show --stat HEAD` |
| Wysłać commity | **Git → Push**, przeczytaj cel i listę zmian | `git status -sb` po wysyłce |

W **Settings → Version Control → Git** sprawdź program Git przyciskiem **Test**. Opcja **Enable staging area** pozwala pracować z indeksem. **Update Project** może korzystać z merge lub rebase zależnie od konfiguracji. Do ćwiczenia wymagającego `--ff-only` użyj terminala.

**Awaria do rozpoznania.** Jeśli push zwraca `non-fast-forward`, wykonaj `git fetch origin` i `git log --left-right --oneline HEAD...origin/main`. Znaki `<` i `>` pokazują strony rozgałęzienia. Nie usuwaj katalogu z lokalnymi commitami i nie wymuszaj wysyłki.

## Osiem zadań do samodzielnego wykonania

1. Porównaj klon z pobranym ZIP-em.
2. Sprawdź adres B.
3. Uzyskaj stan MM.
4. Sprawdź zawartość pierwszego commitu.
5. Policz brakujące commity przed pull.
6. Sprawdź, czy fetch zmienił plik.
7. Odszukaj autora ostatniej zmiany w IDE.
8. Zakończ próbę na obu komputerach.

## Mini-test

1. Co tworzy clone?
2. Co odświeża fetch?
3. Co pokazuje git diff bez parametrów?
4. Co pokazuje --cached?
5. Czy add obejmie jutro dopisane wiersze?
6. Kiedy --ff-only odmawia połączenia?
7. Czy commit w IDE automatycznie wykonuje push?
8. Co porównujesz między kopiami?

## Rozwiązania i odpowiedzi

### Zadania

1. W klonie git log pokazuje historię. Sam rozpakowany ZIP poza repozytorium jej nie ma.
2. git remote get-url origin wskazuje własny projekt.
3. Dopisz wiersz, wykonaj add, dopisz kolejny w tym samym pliku.
4. git show HEAD^ -- warsztat/STATUS.md po obu commitach pokazuje dopisanie prefiksu.
5. git rev-list --count HEAD..origin/main po fetch w B daje 2 w opisanej próbie.
6. Porównaj cat przed i po fetch. Obie treści są identyczne.
7. W Git → Log wybierz ostatni commit i odczytaj autora oraz identyfikator.
8. Porównaj git rev-parse HEAD oraz git status --short. Oczekuj tego samego SHA i braku zmian.

### Mini-test

1. Nową kopię repozytorium z historią i adresem zdalnym.
2. Lokalną wiedzę o zdalnych gałęziach i potrzebne obiekty.
3. Różnice śledzonych plików roboczych względem indeksu.
4. Przygotowane zmiany względem ostatniego zapisu.
5. Nie, trzeba ponowić add.
6. Gdy potrzebne jest połączenie rozbieżnych historii.
7. Zwykły Commit zapisuje lokalnie. Commit and Push uruchamia też wysyłkę.
8. Identyfikatory commitów i stan zmian roboczych.

## Co zachować po lekcji?

Zostaw oba katalogi na tej samej wersji i bez zmian roboczych. W kolejnym ćwiczeniu celowo doprowadzisz do konfliktu.

## Dokumentacja

- <https://git-scm.com/docs/git-fetch>
- <https://git-scm.com/docs/git-pull>
- <https://www.jetbrains.com/help/idea/sync-with-a-remote-repository.html>
- <https://docs.github.com/en/repositories/creating-and-managing-repositories/cloning-a-repository>
