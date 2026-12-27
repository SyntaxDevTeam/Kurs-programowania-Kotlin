# Git i GitHub — lekcja 1 (38) — Pierwsze repozytorium i bezpieczne konto

**Poziom:** warsztat dodatkowy po kursie Kotlin  
**Lekcja:** 1 z 6 w module Git i GitHub, poza numeracją egzaminu podstawowego  
**Temat:** Git lokalnie, konto, 2FA, HTTPS, tokeny, SSH, pierwszy commit i push  
**Czas:** 60–90 minut na teorię i praktykę, dodatkowo czas na pracę w parze lub CI  
**Potrzebujesz:** Git, terminal Bash lub Git Bash, przeglądarka, konto GitHub do części zdalnej i projekt ćwiczeniowy. Kod pluginu można pozostawić bez zmian.  
**Punkt startowy:** Nowy katalog SimpleWarpX-lab z załączonego ZIP lub projekt Powitanie po lekcji 15.

**Cel.** Połączysz lokalny projekt z własnym kontem i potwierdzisz pierwszy zapis.

## 1. Który katalog jest właściwy?

Na pulpicie masz trzy katalogi. Powitanie, Powitanie poprawione i Powitanie ostatnie. W pierwszym działa powitanie gracza, w drugim poprawiłaś wiadomości, w trzecim ktoś zmienił konfigurację. Po tygodniu trudno powiedzieć, od którego zacząć.

Wyobraź sobie teraz jeden katalog i historię podpisanych etapów. Otwierasz wpis o poprawieniu wiadomości i widzisz dokładnie, które zdania zmieniłaś. Taki zapis wersji nazywa się commitem. Git pozwala tworzyć go na własnym komputerze nawet wtedy, gdy właśnie przestał działać internet.

GitHub to serwis, w którym możesz przechowywać zdalną kopię repozytorium, wymieniać uwagi i wspólnie sprawdzać zmiany. Zapisanie pliku, utworzenie commitu i wysłanie commitu na GitHub to trzy osobne czynności. Na koniec lekcji sama pokażesz różnicę między nimi.

## 2. Kto podpisał zmianę, a kto może ją wysłać?

Kiedy ustawiasz w Git imię i adres poczty, podajesz dane autora widoczne w historii. Wyobraź sobie podpis pod artykułem. Samo wpisanie nazwiska nie daje jeszcze prawa do opublikowania artykułu na cudzej stronie.

Podobnie działa dostęp do repozytorium. GitHub musi rozpoznać konto i ustalić jego uprawnienia. Możesz zalogować się przez przeglądarkę za pośrednictwem narzędzia obsługującego poświadczenia albo użyć klucza. Przy pierwszej próbie wybierz jedną metodę. Dużo łatwiej wtedy ustalić, na którym etapie coś poszło źle.

Zadbaj o odzyskanie konta jeszcze przed pierwszą awarią. Włącz drugi składnik logowania i przechowaj kody odzyskiwania poza urządzeniem, które mogłabyś zgubić. Nie pokazuj kodów w nagraniu ekranu ani na zrzucie dołączonym do prośby o pomoc.

## 3. Co znajdzie się w historii?

Otwierasz projekt i widzisz kilkadziesiąt plików. Część napisałaś sama, inne powstały podczas budowania. Są też ustawienia twojego komputera. Których elementów potrzebuje koleżanka, żeby odtworzyć projekt?

Potrzebuje źródeł, opisu budowania i plików pozwalających uruchomić właściwą wersję Gradle. Nie powinna dostać prywatnego klucza, bazy graczy ani twojego katalogu serwera. Reguły ignorowania pomagają odsiać nieśledzone pliki. To jednak nadal ty sprawdzasz zawartość przygotowanego zapisu.

Git ma miejsce, w którym układasz następną wersję. Nazywamy je indeksem. Możesz przygotować zmianę jednego pliku i zostawić pozostałe na później. Jeżeli po dodaniu pliku poprawisz jeszcze jedno słowo, w indeksie nadal czeka poprzednia treść. Zobaczysz to dokładnie w następnym ćwiczeniu.

## 4. Pierwsza próba

Utwórz pustą, prywatną przestrzeń na własnym koncie. Jeśli masz już projekt na komputerze, nie twórz drugiej historii przez dodawanie w kreatorze przykładowego dokumentu. Najpierw przygotuj lokalny zapis. Otwórz stronę repozytorium i zauważ, że nadal jest pusta.

Dopiero teraz połącz projekt z właściwym adresem i wyślij pierwszy zapis. Odśwież stronę, otwórz historię i porównaj początek identyfikatora z tym, który widzisz na komputerze. Sprawdź również właściciela repozytorium i oznaczenie prywatności. To będzie twój pierwszy dowód, że wysłałaś dokładnie tę zmianę, którą zamierzałaś wysłać.

## Warsztat krok po kroku

### 1. Przygotuj konto

Na [github.com](https://github.com/) wybierz **Sign up**, utwórz konto i potwierdź adres e-mail. Jeśli już masz konto, skorzystaj z niego. W menu awatara otwórz **Settings → Password and authentication**. Włącz 2FA, np. aplikacją uwierzytelniającą. Zapisz kody odzyskiwania w bezpiecznym miejscu. Nie umieszczaj ich w projekcie. W **Settings → Emails** możesz włączyć prywatność adresu i skopiować podany przez GitHub adres `noreply` do konfiguracji Git.

### 2. Przygotuj katalog

Pobierz Git z [git-scm.com](https://git-scm.com/downloads) lub menedżera pakietów systemu. Rozpakuj projekt do nowego folderu `SimpleWarpX-lab`. Otwórz terminal w katalogu zawierającym `gradlew`. Po lekcji 15 możesz zamiast tego użyć Powitania. Wtedy zachowaj jego nazwę i dotychczasowe commity.

```bash
git --version
pwd
git rev-parse --show-toplevel
```

Komunikat `not a git repository` jest spodziewany w świeżo rozpakowanym projekcie. **Tylko w takim katalogu** wykonaj `git init -b main`. Jeśli widzisz ścieżkę nadrzędnego repozytorium, przenieś rozpakowany projekt poza nie. Jeśli to już właściwe repozytorium, pomiń inicjalizację. Sprawdź nazwę gałęzi poleceniem `git branch --show-current`.

```bash
git config user.name "Ola"
git config user.email "TWOJ_ADRES_NOREPLY"
git status --short
```

Podstaw własne dane. Bez `--global` dotyczą tego repozytorium. Przyjrzyj się `.gitignore`. Nie dodawaj ogólnego zakazu wszystkich plików JAR bez wyjątku dla `gradle/wrapper/gradle-wrapper.jar`. Ten plik jest częścią narzędzia uruchamiającego projekt.

### 3. Zapisz pierwszą wersję

W świeżej paczce po przejrzeniu plików wykonaj poniższe polecenia. W istniejącym Powitaniu z gotowym commitem wystarczy sprawdzić historię.

```bash
git add .
git diff --cached --stat
git diff --cached
```

W podglądzie przewijaj spacją i wyjdź klawiszem `q`. Gdy zobaczysz sekret, przerwij. Przed pierwszym commitem wyjmij omyłkowo dodany plik poleceniem `git rm --cached -- .env`, dopisz regułę ignorowania i sprawdź indeks ponownie. Nie usuwaj prawdziwych danych w ramach ćwiczeń.

```bash
git commit -m "Dodaj projekt SimpleWarpX do warsztatu"
git log -1 --oneline
git status
```

### 4. Załóż repozytorium na github.com

Wybierz **+ → New repository**. W polu **Owner** wybierz własne konto. Wpisz `SimpleWarpX-lab`, wybierz **Private**. Zostaw wyłączone dodawanie README, licencji i .gitignore. Kliknij **Create repository**. Nazwa na ilustracji to przykład z dokumentacji.

![Pole nazwy nowego repozytorium](https://raw.githubusercontent.com/SyntaxDevTeam/Kurs-programowania-Kotlin/main/obrazy/lekcja-38/github.png)

*Pole nazwy nowego repozytorium. [GitHub Docs, GitHub i współtwórcy](https://github.com/github/docs/blob/4810584fb4e8cbac9a162cda0bdcad0b35de0dea/assets/images/help/repository/create-repository-name.png), [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/), bez zmian. Układ Twojego konta może się różnić.*

### 5. Wybierz jeden sposób uwierzytelnienia

**HTTPS.** Najprościej skorzystać z Git Credential Manager lub po zainstalowaniu GitHub CLI uruchomić `gh auth login`, wybrać GitHub.com, HTTPS, zgodę na uwierzytelnienie Git i logowanie w przeglądarce. Nie podawaj hasła konta zamiast tokenu w terminalu.

**Token, jeśli wymaga go narzędzie.** W **Settings → Developer settings → Personal access tokens → Fine-grained tokens** ogranicz właściciela, wybierz wyłącznie repozytorium ćwiczeniowe, krótki okres ważności i minimalne uprawnienia. Do zwykłego zapisu kodu potrzebujesz `Contents: Read and write`. Zmiana pliku workflow może wymagać również `Workflows: Read and write`. Nie twórz tokenu na zapas. Nie wstawiaj go w adres URL, polecenie ani plik. Ujawniony token unieważnij od razu.

**SSH.** Jeśli masz skonfigurowany klucz, możesz go użyć. W Bash sprawdź `ls -la "$HOME/.ssh"`. Jeśli katalog nie istnieje, utwórz go przez `mkdir -p "$HOME/.ssh"`. Przy braku odpowiedniego klucza wykonaj poniższe polecenia, pod warunkiem że nazwa pliku jest wolna. Ustaw hasło klucza. Nie nadpisuj istniejącego pliku.

```bash
ssh-keygen -t ed25519 -C "github-lab" -f "$HOME/.ssh/id_ed25519_github_lab"
eval "$(ssh-agent -s)"
ssh-add "$HOME/.ssh/id_ed25519_github_lab"
cat "$HOME/.ssh/id_ed25519_github_lab.pub"
```

W **Settings → SSH and GPG keys → New SSH key** dodaj tylko wyświetloną część publiczną `.pub` jako klucz uwierzytelniający. Plik bez `.pub` zostaje na komputerze. Użyj `ssh -T git@github.com`. Przy pierwszym połączeniu porównaj odcisk hosta z [oficjalnym wykazem](https://docs.github.com/en/authentication/keeping-your-account-and-data-secure/githubs-ssh-key-fingerprints). Po poprawnym rozpoznaniu konta GitHub informuje także o braku powłoki. To normalne.

### 6. Wyślij zapis i sprawdź wynik

Najpierw `git remote -v`. Jeśli `origin` już istnieje, sprawdź jego właściciela i pomiń dodawanie. Dla HTTPS podstaw swój login. Przy SSH zamiast adresu HTTPS użyj `git@github.com:TWOJ_LOGIN/SimpleWarpX-lab.git`.

```bash
git remote add origin https://github.com/TWOJ_LOGIN/SimpleWarpX-lab.git
git remote -v
git push -u origin main
git status -sb
```

`origin` to lokalna nazwa adresu, `main` to gałąź. `-u` ustawia powiązanie do przyszłych operacji. Po odświeżeniu strony w zakładce **Code** sprawdź pliki i ostatni commit. Jeśli repozytorium zdalne zawiera już własny commit, nie wymuszaj wysyłki. Najprościej sklonować je do nowego katalogu, skopiować do niego tylko potrzebne pliki bez `.git` i sprawdzić różnice.

## Osiem zadań do samodzielnego wykonania

1. Sprawdź katalog główny.
2. Odszukaj autora commitu.
3. Znajdź regułę ignorowania .env.
4. Sprawdź obecność Wrappera w indeksie.
5. Zapisz nazwę gałęzi.
6. Zweryfikuj właściciela zdalnego adresu.
7. Porównaj identyfikatory po push.
8. Zaproponuj reakcję na ujawniony token.

## Mini-test

1. Czy commit wymaga internetu?
2. Co zapisuje commit?
3. Co robi push?
4. Czy user.email loguje do GitHub?
5. Który klucz wolno przekazać GitHubowi?
6. Czy .gitignore usuwa historię?
7. Co oznacza Private?
8. Po co kody odzyskiwania?

## Rozwiązania i odpowiedzi

### Zadania

1. git rev-parse --show-toplevel powinno pokazać katalog projektu po inicjalizacji.
2. git log -1 --format="%an <%ae>" pokazuje zapisany podpis.
3. git check-ignore -v .env wskazuje plik i regułę w paczce.
4. git ls-files gradle/wrapper powinno zawierać JAR i properties.
5. git branch --show-current, w przykładzie main.
6. Porównaj git remote -v z polem Owner na GitHubie.
7. Porównaj git rev-parse HEAD z SHA ostatniego commitu na stronie main.
8. Unieważnij go, sprawdź użycie, zastąp w potrzebnych usługach i usuń wyciek z pomocą właściciela historii.

### Mini-test

1. Nie.
2. Przygotowany stan z indeksu.
3. Przesyła lokalne commity i aktualizuje zdalną gałąź.
4. Nie, opisuje autora.
5. Publiczny, kończący się na .pub.
6. Nie.
7. Dostęp jest ograniczony do uprawnionych osób.
8. Pozwalają odzyskać dostęp w razie utraty drugiego składnika.

## Co zachować po lekcji?

Zachowaj adres własnego repozytorium i identyfikator pierwszej wersji. W następnym ćwiczeniu otworzysz ją w drugim katalogu.

## Dokumentacja

- <https://docs.github.com/en/get-started/start-your-journey/creating-an-account-on-github>
- <https://docs.github.com/en/authentication/connecting-to-github-with-ssh>
- <https://docs.github.com/en/authentication/keeping-your-account-and-data-secure/managing-your-personal-access-tokens>
- <https://docs.github.com/en/repositories/creating-and-managing-repositories/creating-a-new-repository>
