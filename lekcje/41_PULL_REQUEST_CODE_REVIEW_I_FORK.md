# Git i GitHub — lekcja 4 (41) — Pull Request, Code Review i współpraca Open Source

**Poziom:** warsztat dodatkowy po kursie Kotlin  
**Lekcja:** 4 z 6 w module Git i GitHub, poza numeracją egzaminu podstawowego  
**Temat:** Gałąź w repozytorium, fork, opis propozycji, recenzja, poprawki i scalanie  
**Czas:** 60–90 minut na teorię i praktykę, dodatkowo czas na pracę w parze lub CI  
**Potrzebujesz:** Git, terminal Bash lub Git Bash, przeglądarka, konto GitHub do części zdalnej i projekt ćwiczeniowy. Kod pluginu można pozostawić bez zmian.  
**Punkt startowy:** Gałąź opis/limit z lekcji 40 i prywatne repozytorium. Przegląd możesz przećwiczyć samodzielnie.

**Cel.** Przeprowadzisz zmianę przez przegląd i sprawdzisz wynik na głównej gałęzi.

## 1. Jak pokazać jedną zmianę?

W poprzednim ćwiczeniu zostawiłaś na osobnej gałęzi jedno zdanie o wyszukiwaniu. Wiesz już, dlaczego powinno mówić o pięciu nazwach po sortowaniu. Koleżanka, która właśnie otworzyła projekt, nie widziała jednak waszej dyskusji. Jak ma sprawdzić, czy poprawka jest trafna?

Możesz wysłać jej cały katalog i poprosić, żeby znalazła różnicę. Możesz też wskazać dwie wersje i pozwolić GitHubowi pokazać zmieniony wiersz. Właśnie temu służy pull request. Pokazujesz propozycję połączenia zmian i otwierasz miejsce na rozmowę o konkretnych fragmentach.

Otwarcie propozycji pozostawia główną gałąź bez zmian. Ktoś może teraz poprosić o przykład, wskazać literówkę albo zauważyć pomyłkę w założeniach. Wszystkie te informacje zostaną przy tej samej propozycji.

## 2. W którą stronę popłynie zmiana?

Wyobraź sobie dwa pola na ekranie. Pierwsze pyta, gdzie ma trafić gotowy wynik. Drugie pyta, gdzie znajduje się twoja poprawka. W naszym przypadku celem jest główna gałąź własnego warsztatu, a źródłem gałąź z opisem limitu.

Zanim przejdziesz dalej, przewiń stronę do różnic. Powinien zmienić się jeden plik i jeden wiersz. Jeżeli widzisz cały projekt jako nowy albo dziesiątki niezwiązanych plików, zatrzymaj się. Sprawdź oba repozytoria, kierunek porównania i wspólną historię.

Przy własnym repozytorium wystarcza gałąź. Gdy pracujesz nad cudzym projektem bez prawa zapisu, możesz przygotować własną kopię na GitHubie połączoną z oryginałem. Taka kopia to fork. Z niej możesz zaproponować poprawkę właścicielowi. Zanim to zrobisz, przeczytaj zasady współpracy i ustal, czy projekt przyjmuje takie zmiany.

## 3. Jak poprosić o poprawkę?

Porównaj dwa komentarze. Pierwszy mówi, że opis jest słaby. Drugi pyta, co zobaczy gracz, jeśli tylko dwie nazwy pasują do prefiksu, i proponuje dopisanie przykładu z dwiema nazwami. Po którym z tych komentarzy łatwiej ci zaplanować pracę?

Dobra recenzja wskazuje miejsce, opisuje skutki i podaje próbę do wykonania. Jeśli sama nie jesteś pewna zachowania, zadaj pytanie. Jeśli zauważyłaś błąd prowadzący do utraty danych, wyraźnie zaznacz, że wymaga poprawy przed połączeniem.

Jako autorka możesz odpowiedzieć kolejnym commitem na tej samej gałęzi. Po wysłaniu GitHub pokaże poprawkę w istniejącym zgłoszeniu. Przygotuj krótką odpowiedź, co zmieniłaś i jak to sprawdziłaś. Daj osobie sprawdzającej możliwość ponownego obejrzenia wyniku.

## 4. Co zostaje po połączeniu?

Gdy propozycja zostanie przyjęta, otwórz główną gałąź na stronie i odszukaj gotowe zdanie. Potem zaktualizuj swoją drugą kopię. Zauważ, że zmiana widoczna na stronie nadal musi dotrzeć do twojego komputera.

Zależnie od sposobu scalania identyfikator końcowego zapisu może różnić się od identyfikatora poprawki na gałęzi. Dlatego sprawdź końcową treść i historię głównej gałęzi. Podczas ćwiczenia wystarczy zostawić gałęzie na miejscu. Porządkowanie zacznij dopiero wtedy, kiedy masz pewność, że wynik jest bezpiecznie zapisany.

## Warsztat krok po kroku

### 1. Wyślij tylko gałąź roboczą

Jeśli zaczynasz z ZIP tej lekcji, zainicjuj własne repozytorium zgodnie z lekcją 38. Utwórz `git switch -c opis/limit`, zmień w `warsztat/STATUS.md` tekst `5 (po sortowaniu)` na `maksymalnie 5 (po sortowaniu)` i zapisz zmianę w commicie. Po lekcji 40 masz już taki commit.

```bash
git switch opis/limit
git remote -v
git fetch origin
git diff --stat origin/main...HEAD
git diff origin/main...HEAD
git push -u origin opis/limit
```

Trzy kropki w `git diff` pozwalają obejrzeć zmiany od wspólnego przodka do wersji po prawej. Oczekuj jednej zmienionej linii w `warsztat/STATUS.md`.

### 2. Utwórz propozycję w swoim repozytorium

Na stronie **własnego SimpleWarpX-lab** otwórz **Pull requests → New pull request**. Wybierz `base: main` oraz `compare: opis/limit`. Sprawdź różnice i wybierz **Create pull request**. Jeśli pracujesz jeszcze nad treścią i konto udostępnia tę opcję, wybierz szkic **Create draft pull request**. Poniżej przykład opisu do dostosowania po próbach.

```text
Tytuł: Wyjaśnij limit pięciu wyników wyszukiwarki

Problem: gracz oczekuje zawsze pięciu nazw.
Zmiana: opis uwzględnia górny limit oraz sortowanie.
Próba: dla ryba i rynek oczekuję dwóch nazw.
Dla r6, r5, r4, r3, r2, r1 oczekuję r1 do r5.
Wynik faktyczny: wpisz obserwację lub oznacz próbę jako niewykonaną.
Zakres: zmienia się wyłącznie notatka w warsztacie.
```

W **Conversation** znajdziesz dyskusję, w **Commits** zapisy gałęzi, w **Files changed** różnice. **Checks** pokazuje wyniki podłączonych kontroli. W tym laboratorium workflow jeszcze nie działa. Brak kontroli nie jest potwierdzeniem zaliczenia testów.

### 3. Zrób przegląd i odpowiedz na uwagę

W parze osoba recenzująca otwiera **Files changed**, wybiera plus przy wierszu, dodaje uwagę i kończy przez **Review changes**. `Comment` to uwagi, `Approve` to akceptacja, `Request changes` to prośba o poprawki. To, czy blokują scalenie, zależy od reguł i uprawnień. Samodzielnie przeprowadź kontrolę i dodaj zwykły komentarz we własnym PR. Autor nie zatwierdzi formalnie własnej propozycji.

Przykład uwagi — „Czy można dopisać wynik dla dwóch nazw? Pozwoli odróżnić górny limit od stałej liczby wyników”.

```bash
git branch --show-current
printf '\nDla ryba i rynek prefiks ry zwraca dwie nazwy.\n' >> warsztat/STATUS.md
git diff --check
git add warsztat/STATUS.md
git commit -m "Dodaj przykład dwóch trafień"
git push
```

Sprawdź, czy w tym samym PR widzisz drugi commit. Odpowiedz na uwagę. W razie szkicu przejdź do **Ready for review** po zakończeniu pracy. Po przejrzeniu i spełnieniu wymaganych kontroli scal własną, ćwiczeniową propozycję, jeśli pozwalają na to ustawienia.

| Metoda | Co zobaczysz na gałęzi docelowej |
|---|---|
| Merge commit | Historię gałęzi oraz commit scalający |
| Squash and merge | Jeden nowy commit obejmujący poprawki |
| Rebase and merge | Kolejne zmiany z nowymi identyfikatorami, bez osobnego commitu scalającego |

```bash
git switch main
git pull --ff-only
git log -3 --oneline
cat warsztat/STATUS.md
```

### 4. Fork i praca z cudzym projektem

Przećwicz ten wariant na **przeznaczonym do tego repozytorium partnera** albo obejrzyj formularz bez wysyłania. Nie wysyłaj szkoleniowych propozycji do przypadkowych projektów. Prywatne repozytoria mogą mieć wyłączone forki. Nie zmieniaj ich widoczności na potrzeby zadania.

1. Przeczytaj `LICENSE`, `CONTRIBUTING.md`, zasady zgłoszeń i już istniejące PR-y. Wybierz **Fork → Create fork**, jeśli masz odpowiednie uprawnienia.
2. Sklonuj własny fork do osobnego katalogu. Zastąp nazwy w przykładzie. Nazwę głównej gałęzi sprawdź u właściciela.
3. Po przygotowaniu uzgodnionej poprawki otwórz **Compare across forks**. Sprawdź właściciela i gałąź po obu stronach.

```bash
git clone https://github.com/TWOJ_LOGIN/PROJEKT.git fork-lab
cd fork-lab
git remote add upstream https://github.com/WLASCICIEL/PROJEKT.git
git remote -v
git fetch upstream
git switch -c docs/przyklad --no-track upstream/main
```

Po własnym commicie wyślij gałąź do **swojego** forka przez `git push -u origin docs/przyklad`. Gdy chcesz zaktualizować swój czysty `main`, wykonaj kolejno `git switch main`, `git fetch upstream`, `git merge --ff-only upstream/main` i `git push origin main`. W razie rozbieżności obejrzyj historię zamiast wymuszać zapis.

![Wybór forka i gałęzi źródłowej](https://raw.githubusercontent.com/SyntaxDevTeam/Kurs-programowania-Kotlin/main/obrazy/lekcja-41/github.png)

*Wybór forka i gałęzi źródłowej. [GitHub Docs, GitHub i współtwórcy](https://github.com/github/docs/blob/4810584fb4e8cbac9a162cda0bdcad0b35de0dea/assets/images/help/pull_requests/choose-head-fork-compare-branch.png), [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/), bez zmian. Układ Twojego konta może się różnić.*

Na ilustracji widzisz wybór źródła w wariancie między repozytoriami. W zwykłym PR we własnym warsztacie wystarczą dwie gałęzie.

## Osiem zadań do samodzielnego wykonania

1. Wskaż cel i źródło PR.
2. Sprawdź zakres propozycji.
3. Napisz opis zawierający próbę graniczną.
4. Napisz komentarz do zbyt ogólnego opisu.
5. Dodaj poprawkę do istniejącego PR.
6. Odszukaj końcową wersję po scaleniu.
7. Rozróżnij origin i upstream w forku.
8. Wybierz metodę dla dwóch drobnych poprawek jednego zdania.

## Mini-test

1. Czy otwarcie PR zmienia main?
2. Czy trzeba zakładać fork we własnym repozytorium?
3. Gdzie widać różnice?
4. Czy można formalnie zatwierdzić własny PR?
5. Co oznacza szkic?
6. Czy komentarz sam poprawia kod?
7. Dlaczego SHA po squash jest inne?
8. Co zrobić przed wysłaniem do Open Source?

## Rozwiązania i odpowiedzi

### Zadania

1. Base to main, compare to opis/limit.
2. Przed drugą poprawką git diff --stat origin/main...HEAD wskazuje jeden plik.
3. Dla sześciu nazw w odwrotnej kolejności oczekuj pięciu najmniejszych po sortowaniu.
4. Poproś o przykład dwóch trafień i wyjaśnij, jaką niejasność usuwa.
5. Utwórz commit na opis/limit i wyślij tę samą gałąź.
6. Otwórz main na stronie i sprawdź notatkę po pull w B.
7. W przykładzie origin to własna kopia, upstream to repozytorium właściciela.
8. Squash pozwala zachować jedną logiczną zmianę, jeśli dopuszczają go zasady projektu.

### Mini-test

1. Nie.
2. Nie, wystarcza osobna gałąź.
3. Files changed.
4. Nie.
5. Praca nie jest jeszcze gotowa do scalenia.
6. Nie. Potrzebna jest zastosowana zmiana.
7. Powstaje nowy commit.
8. Sprawdzić zasady projektu i zasadność propozycji.

## Co zachować po lekcji?

Zachowaj numer własnej propozycji i jedną uwagę, która pomogła poprawić opis. W kolejnej lekcji uporządkujesz zgłoszenia.

## Dokumentacja

- <https://docs.github.com/en/pull-requests/collaborating-with-pull-requests/working-with-forks/fork-a-repo>
- <https://docs.github.com/en/pull-requests/collaborating-with-pull-requests/proposing-changes-to-your-work-with-pull-requests/creating-a-pull-request>
- <https://docs.github.com/en/pull-requests/collaborating-with-pull-requests/reviewing-changes-in-pull-requests/approving-a-pull-request-with-required-reviews>
