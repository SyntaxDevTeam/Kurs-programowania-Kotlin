# Git i GitHub — lekcja 3 (40) — Gałęzie, konflikty i odzyskiwanie pracy

**Poziom:** warsztat dodatkowy po kursie Kotlin  
**Lekcja:** 3 z 6 w module Git i GitHub, poza numeracją egzaminu podstawowego  
**Temat:** Tworzenie gałęzi, merge, bezpieczna próba konfliktu, restore, revert i reflog  
**Czas:** 60–90 minut na teorię i praktykę, dodatkowo czas na pracę w parze lub CI  
**Potrzebujesz:** Git, terminal Bash lub Git Bash, przeglądarka, konto GitHub do części zdalnej i projekt ćwiczeniowy. Kod pluginu można pozostawić bez zmian.  
**Punkt startowy:** Czysta kopia A po lekcji 39. Ćwiczenie działa też bez internetu po pierwszym lokalnym commicie.

**Cel.** Rozwiążesz konflikt i cofniesz błąd bez utraty wspólnej historii.

## 1. Dwie poprawne uwagi

Ola czyta opis pięciu wyników wyszukiwania. Prosi, żeby dopisać, że najpierw sortujemy nazwy. W tym samym czasie administratorka zauważa, że liczba pięć jest górnym ograniczeniem. Jeśli pasują tylko dwa miejsca, pojawią się dwa.

Obie uwagi są trafne. Dwie osoby otwierają ten sam wiersz i zapisują go na dwa różne sposoby. Kiedy spotkają się ich zmiany, Git potrafi wskazać różnicę. Nie zna jednak wymagań wyszukiwarki. Decyzja o końcowym brzmieniu będzie należała do ciebie.

## 2. Gałąź ma początek

Gałąź to nazwana wskazówka na commit. Gdy tworzysz nową gałąź, przez chwilę dwie nazwy prowadzą do tego samego miejsca. Potem wykonujesz pierwszy zapis i przesuwa się wskazówka gałęzi, na której pracujesz.

W naszym ćwiczeniu zostawimy główną gałąź w spokoju. Utworzymy dwie gałęzie robocze z tego samego miejsca. W pierwszej opiszemy sortowanie. Potem wrócimy do punktu wyjścia i w drugiej zmienimy ten sam wiersz. Jeśli zapomnisz o powrocie, druga zmiana będzie zwykłym następstwem pierwszej. Konflikt może wcale się nie pojawić.

Przed łączeniem zadaj sobie pytanie, gdzie ma trafić wynik. Przełącz się na tę gałąź. Dopiero potem wskaż, skąd mają przyjść zmiany.

## 3. Jak czytać znaczniki konfliktu?

Kiedy połączenie się zatrzyma, otwórz plik. Zobaczysz górny fragment, linię rozdzielającą i dolny fragment. W naszym zwykłym scalaniu górna wersja pochodzi z bieżącej gałęzi. Dolna przedstawia wersję dołączaną.

Nie wybieraj automatycznie całego pliku jednej osoby. Przeczytaj oba zdania. Możesz napisać trzecie, które zachowuje sens obu. W naszym przykładzie będzie to informacja o najwyżej pięciu wynikach po sortowaniu. Usuń znaczniki i przeczytaj cały akapit jeszcze raz.

Zatrzymaj się na chwilę. Czy poprawiony opis zgadza się z zachowaniem programu? Podstaw dwie pasujące nazwy, a potem siedem podanych w odwrotnej kolejności. Dopiero teraz oznacz plik jako rozwiązany i zatwierdź połączenie.

## 4. Co właściwie chcesz cofnąć?

Kiedy coś pójdzie źle, najpierw ustal, gdzie jest pomyłka. Może tylko przygotowałaś za dużo plików do commitu. Wtedy wystarczy wyjąć jeden z indeksu i zachować jego treść na dysku.

Jeśli trwa nieudane scalanie rozpoczęte w czystym katalogu, możesz przerwać tę próbę i zacząć jeszcze raz. Jeżeli błąd jest już w historii, z której korzystają inni, wygodniejszy będzie nowy commit odwracający zmianę. Dzięki temu koleżanka zobaczy, co się stało, i nie straci podstawy swojej pracy.

Gdy zniknęła nazwa lokalnej gałęzi, czasem pomaga dziennik ostatnich położeń. Najpierw obejrzyj odnaleziony zapis. Potem utwórz nową gałąź wskazującą na ten commit. Taki dziennik ma ograniczoną trwałość. Nie odzyska tekstu, którego nigdy nie zapisałaś w żaden sposób.

## Warsztat krok po kroku

Pracuj w kopii A. Zakładamy czysty `main` i istniejący wiersz `Limit wynikow: 5`. W B zostaw wersję do porównania. Jeżeli nazwy gałęzi już istnieją, użyj nowych z innym przyrostkiem.

### 1. Dwie gałęzie z jednego punktu

```bash
git status --short
git switch main
git switch -c lab/sortowanie
```

W `warsztat/STATUS.md` zmień **tylko** linię limitu na `Limit wynikow: 5 (po sortowaniu)`. Zapisz plik.

```bash
git add warsztat/STATUS.md
git commit -m "Wyjaśnij kolejność wyboru wyników"
git switch main
git switch -c lab/limit
```

Tym razem zastąp oryginalną linię tekstem `Limit wynikow: maksymalnie 5`.

```bash
git add warsztat/STATUS.md
git commit -m "Doprecyzuj górną granicę"
git log --oneline --graph --all -6
git merge lab/sortowanie
```

Oczekiwany komunikat zawiera `CONFLICT`. To zaplanowana część ćwiczenia. Polecenie zakończy się kodem błędu. `git status` wskaże plik zmieniony po obu stronach.

### 2. Najpierw przećwicz wyjście, potem rozwiąż konflikt

Jeśli zaczynałaś z czystym katalogiem i jeszcze nie opracowałaś rozwiązania, wykonaj `git merge --abort`. Sprawdź `git status` i ponownie uruchom `git merge lab/sortowanie`. Nie przerywaj scalenia po własnych poprawkach, które chcesz zachować.

```text
<<<<<<< HEAD
Limit wynikow: maksymalnie 5
=======
Limit wynikow: 5 (po sortowaniu)
>>>>>>> lab/sortowanie
```

Zastąp cały powyższy fragment wierszem `Limit wynikow: maksymalnie 5 (po sortowaniu)`. Zachowaj resztę notatki.

```bash
git add warsztat/STATUS.md
git diff --cached --check
git diff --cached
git commit -m "Połącz limit z kolejnością sortowania"
git log --graph --oneline -5
```

W IntelliJ możesz otworzyć **Git → Resolve Conflicts** i sprawdzić wynik w środkowym panelu edytora. Na GitHubie dla części prostych konfliktów w PR dostępny jest przycisk widoczny poniżej. W ćwiczeniu pracujesz lokalnie, więc baner nie pojawi się na stronie.

![Ostrzeżenie o konflikcie w pull requeście](https://raw.githubusercontent.com/SyntaxDevTeam/Kurs-programowania-Kotlin/main/obrazy/lekcja-40/github.png)

*Ostrzeżenie o konflikcie w pull requeście. [GitHub Docs, GitHub i współtwórcy](https://github.com/github/docs/blob/4810584fb4e8cbac9a162cda0bdcad0b35de0dea/assets/images/help/pull_requests/resolve-merge-conflicts-button.png), [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/), bez zmian. Układ Twojego konta może się różnić.*

### 3. Próba ratunkowa na roboczej gałęzi

```bash
printf '\nOmylkowa notatka.\n' >> warsztat/STATUS.md
git add warsztat/STATUS.md
git restore --staged warsztat/STATUS.md
git diff
```

Tekst nadal istnieje. Teraz zapisz **wyłącznie ćwiczeniową pomyłkę** i odwróć ten zwykły commit.

```bash
git add warsztat/STATUS.md
git commit -m "Próba cofania notatki"
git revert --no-edit HEAD
git log -2 --oneline
git diff HEAD^^ HEAD -- warsztat/STATUS.md
```

Ostatnie porównanie ma być puste. Historia zachowała dwa wpisy. `git restore --staged` różni się od `git restore plik`, które może nadpisać niezapisane zmiany w pliku roboczym. Nie używaj `reset --hard` do tego ćwiczenia.

### 4. Odzyskaj wskazanie i przygotuj gałąź do przeglądu

Uruchom `git reflog --oneline -8`. Wybierz identyfikator commitu scalającego i obejrzyj go przez `git show --stat ID`. Podstaw ten sam identyfikator w `git branch ratunek/limit ID`. Nowa nazwa wskazuje zapis bez przełączania plików. Reflog jest lokalny i nie jest trwałym archiwum.

```bash
git switch main
git switch -c opis/limit
git restore --source=lab/limit -- warsztat/STATUS.md
git diff
git add warsztat/STATUS.md
git commit -m "Opisz maksymalnie pięć wyników po sortowaniu"
```

Ostatni krok świadomie przenosi do czystej gałęzi tylko uzgodniony plik. Wykonaj go wyłącznie na czystym katalogu. Zostaw `opis/limit` do przeglądu. Nie publikuj gałęzi z eksperymentami.

## Osiem zadań do samodzielnego wykonania

1. Sprawdź, na czym pracujesz.
2. Znajdź wspólnego przodka przed scaleniem.
3. Wywołaj konflikt dwóch edycji.
4. Przerwij pierwszą próbę.
5. Zachowaj oba znaczenia.
6. Wyjmij notatkę z indeksu.
7. Sprawdź, co zostało po revert.
8. Przygotuj kontrolę przed PR.

## Mini-test

1. Co wskazuje gałąź?
2. Co tworzy switch -c?
3. Do której gałęzi trafia merge?
4. Co znaczy UU w statusie?
5. Jak oznaczyć rozwiązany plik?
6. Co zapisuje revert?
7. Czy reflog jest wysyłany przez push?
8. Czy udany merge dowodzi poprawności treści?

## Rozwiązania i odpowiedzi

### Zadania

1. git branch --show-current pokazuje bieżącą gałąź.
2. git merge-base lab/limit lab/sortowanie daje identyfikator punktu wyjścia.
3. Zmień ten sam wiersz w dwóch gałęziach wychodzących z main, następnie wykonaj merge.
4. git merge --abort użyte w trakcie ćwiczeniowego scalenia przywraca stan sprzed próby.
5. Wynik ma opisać maksimum pięciu nazw po sortowaniu.
6. git restore --staged warsztat/STATUS.md i git diff potwierdzą zachowanie tekstu.
7. Dwa commity i brak różnicy treści względem stanu sprzed omyłki.
8. git diff main...opis/limit powinno pokazać tylko uzgodnioną zmianę.

### Mini-test

1. Commit.
2. Nową gałąź i przełączenie na nią.
3. Do bieżącej.
4. Obie strony zmieniły plik, konflikt czeka na rozwiązanie.
5. Po edycji wykonać git add dla tego pliku.
6. Nowy commit odwracający wskazaną zmianę.
7. Nie.
8. Nie, potrzebna jest weryfikacja zachowania i opisu.

## Co zachować po lekcji?

Zachowaj osobną gałąź z jednym czytelnym commitem do przeglądu. Główna gałąź pozostaje bez zmian.

## Dokumentacja

- <https://git-scm.com/docs/git-merge>
- <https://git-scm.com/docs/git-restore>
- <https://git-scm.com/docs/git-revert>
- <https://git-scm.com/docs/git-reflog>
- <https://docs.github.com/en/pull-requests/collaborating-with-pull-requests/addressing-merge-conflicts/resolving-a-merge-conflict-on-github>
