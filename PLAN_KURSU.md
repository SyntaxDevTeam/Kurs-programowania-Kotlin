# Kotlin od zera — od pierwszego programu do pluginów Minecraft

> **Wersja planu:** 3.1 · 11 grudnia 2026  
> **Łącznie:** **36 lekcji** · 6 poziomów  
> **Ścieżka:** Kotlin → wspólne podstawy Bukkit/Spigot → **Spigot API** → przejście na **Paper API** → samodzielny projekt  
> **Adresat:** początkująca osoba bez znajomości programowania; nie trzeba znać Javy ani Pythona  
> **Tempo:** orientacyjnie jedna lekcja dziennie (zwykle 60–120 minut), ale ćwiczenia i projekty wymagają praktyki również pomiędzy lekcjami

## Cel kursu

Nauczyć samodzielnego projektowania, tworzenia, debugowania i publikowania pluginów do Minecraft Java Edition w języku Kotlin. Kurs **nie zaczyna się od specyficznego API Paper**. Uczeń najpierw poznaje podstawowy, powszechnie używany model pluginów oparty na **Bukkit/Spigot API**, a dopiero później uczy się świadomie korzystać z funkcji **Paper API**.

**Dlaczego ta kolejność?** Zrozumienie wspólnych mechanizmów (klasa `JavaPlugin`, `plugin.yml`, listenery, komendy, scheduler i konfiguracja) pomaga czytać dokumentację wielu platform. Kiedy pojawi się Paper, uczeń będzie wiedzieć, **które funkcje są przenośne**, a które są specyficzne dla określonego silnika. Pisanie pluginu na bazie `spigot-api` nie oznacza jednak automatycznej zgodności ze wszystkimi serwerami i wersjami Minecrafta.

Celem **nie** jest obiecywanie poziomu profesjonalnego programisty po 36 dniach. To uporządkowany kurs obejmujący fundamenty i ścieżkę do coraz trudniejszych projektów.

## Zasady prowadzenia lekcji

1. **Jeden numer = jeden osobny dokument Markdown** w `lekcje/`. Dostępne są lekcje 1–36.
2. Każdy dokument zawiera metrykę: **Poziom / Lekcja / Temat / Czas / Potrzebujesz**, cele i wymagania wstępne.
3. Każde nowe pojęcie wyjaśniamy od zera, bez porównywania do Javy lub Pythona i bez zakładania znajomości Minecraft API.
4. Kompletne, samodzielnie uruchamialne przykłady i gotowe rozwiązania oznaczamy jako `kotlin-run`; fragmenty kodu, pytania analityczne, zadania do samodzielnego wykonania i celowo uszkodzone programy oznaczamy jako `kotlin`. Wyniki programów pokazujemy osobno.
5. Wyjaśniamy kod krok po kroku, typowe błędy i sposoby ich samodzielnego diagnozowania.
6. Ćwiczenia o rosnącej trudności, mini-test i projekt praktyczny poprzedzają **rozwiązania zebrane na końcu** pliku.
7. Powiązane tematy łączymy w jedną lekcję, zamiast sztucznie mnożyć spotkania.
8. W lekcjach pluginowych podajemy **docelowe API** (Spigot lub Paper) oraz sprawdzamy aktualne wymagania JDK, zależności Gradle i wersji Minecrafta w momencie tworzenia materiału.
9. Nie korzystamy na starcie z zaawansowanych zewnętrznych bibliotek jako zamiennika nauki standardowego API.
10. Od lekcji 16 każda praktyka pluginowa obejmuje także uruchomienie na testowym serwerze i analizę logów, nie tylko kompilację. W lekcji 15 celem jest przygotowanie IDE, wygenerowanie szablonu i jego pierwsze zbudowanie.
11. Od lekcji 7 równolegle przygotowujemy scenariusz lektorski w katalogu `lektor/` jako plik TXT. Narracja zachowuje zakres, kolejność zagadnień, dane i wyniki przykładów oraz mini-projekt z tej samej wersji lekcji. Pomija bloki kodu, tabele i rozwiązania ćwiczeń; nie zastępuje praktyki przy komputerze.
12. Projekt referencyjny, jeśli występuje jako osobne pliki źródłowe, publikujemy wyłącznie w jednym archiwum ZIP w `projekty/NN_nazwa-projektu.zip` (NN to numer całego kursu). Nie publikujemy równolegle rozpakowanego katalogu. Zachowujemy strukturę źródeł i zasobów, bez katalogów build, .gradle, .idea, serwera i danych roboczych. W treści lekcji określamy, czy jest to samodzielny projekt, czy źródła do istniejącego projektu Gradle. Odnośniki do ZIP, plików lektorskich i nawigacji między lekcjami pozostawiamy w README lub interfejsie strony kursu; nie umieszczamy ich wewnątrz artykułu. Od lekcji 25 samodzielne projekty Gradle zawierają kompletny Wrapper z sumą SHA-256 dystrybucji. Sprawdzamy integralność ZIP przed publikacją.

## Poziom I — Fundamenty Kotlina (lekcje 1–8)

**Cel:** samodzielne krótkie programy konsolowe.

01. **Środowisko, pierwszy program i pierwsze dane.** IntelliJ IDEA, JDK, JVM, `fun main()`, `print`, `println`, komentarze, `val`, szablony tekstu. *Dokument dostępny.*
02. **Zmienne, typy danych i tekst.** `val`, `var`, `Int`, `Long`, `Double`, `Boolean`, `Char`, `String`, wnioskowanie typów, konwersje, interpolacja. *Dokument dostępny.*
03. **Operatory i wejście użytkownika.** Arytmetyka, operatory porównania, `readln()`, parsowanie i sprawdzanie danych. *Dokument dostępny.*
04. **Warunki i logika.** `if`, `else`, `when`, `&&`, `||`, `!`; rozwiązywanie problemów decyzyjnych. *Dokument dostępny.*
05. **Pętle i zakresy.** `for`, `while`, `do-while`, `until`, `downTo`, `break`, `continue`. *Dokument dostępny.*
06. **Funkcje i podział programu.** Parametry, typ zwracany, argumenty domyślne, zasięg, wielokrotne użycie funkcji. *Dokument dostępny.*
07. **Kolekcje.** Listy, tablice, mapy, zbiory, iterowanie, modyfikowanie i wyszukiwanie. *Dokument dostępny.*
08. **Null, wyjątki i projekt konsolowy.** `?`, `?.`, `?:`, `try/catch`, debugowanie i konsolowy rejestr graczy. *Dokument dostępny. Zakończenie Poziomu I.*

## Poziom II — Programowanie obiektowe (lekcje 9–13)

**Cel:** projektowanie małych programów w kilku współpracujących klasach.

09. **Klasy, obiekty i modele danych.** Właściwości, metody, konstruktory, `data class`. *Dokument dostępny. Poziom II — lekcja 1 (9).*
10. **Enkapsulacja, interfejsy i pojedyncze instancje.** Widoczność, gettery/settery, `interface`, `object`, `companion object`. *Dokument dostępny. Poziom II — lekcja 2 (10).*
11. **Dziedziczenie, kompozycja i modelowanie stanów.** `open`, `override`, `super`, `enum class`, wprowadzenie do `sealed`. *Dokument dostępny. Poziom II — lekcja 3 (11).*
12. **Przetwarzanie danych w Kotlinie.** Lambdy, `map`, `filter`, `find`, proste generyki, funkcje rozszerzające, wybrane scope functions. *Dokument dostępny. Poziom II — lekcja 4 (12).*
13. **Projekt obiektowy.** Konsolowy system graczy z zapisem/odczytem danych, rozdzielonymi klasami i prostą walidacją. *Dokument dostępny. Poziom II — lekcja 5 (13). Zakończenie Poziomu II.*

## Poziom III — Narzędzia, silniki serwerowe i pierwszy plugin (lekcje 14–16)

**Cel:** rozumienie, dla jakiej platformy powstaje plugin, oraz uruchomienie pierwszego JAR-a.

14. **Silniki Minecraft i ich API — świadomy wybór platformy.** Vanilla; Bukkit (historyczny projekt i API); Spigot; Paper; Purpur; Folia; Fabric, Forge/NeoForge (mody); Velocity i BungeeCord (proxy). Różnice między silnikiem, API, pluginem, modem i proxy, zakres kompatybilności, wersje Minecrafta i wymagania JDK, `plugin.yml` i `paper-plugin.yml` na poziomie pojęć. Zadanie: dobrać platformę i API do kilku rzeczywistych zastosowań. Bez tworzenia projektu. *Dokument dostępny. Poziom III — lekcja 1 (14).*
15. **Przygotowanie IDE do pisania pluginów Minecraft.** Instalacja rozszerzenia [Minecraft Development](https://plugins.jetbrains.com/plugin/8327-minecraft-development/) dla IntelliJ IDEA. Utworzenie projektu Spigot/Bukkit w Kotlinie z Gradle za pomocą kreatora (dobór wersji API, JDK, nazwy, group ID, artefaktu i pakietu). Omówienie wygenerowanej struktury: `src/main/kotlin`, `src/main/resources`, klasa główna, `plugin.yml`, `build.gradle.kts`, `settings.gradle.kts`, Gradle Wrapper, repozytoria, `compileOnly`, `implementation` i Kotlin runtime. Synchronizacja Gradle, pierwsze budowanie szablonu i odnalezienie JAR w `build/libs`; podstawy Git i GitHub na tym samym projekcie. Instrukcja krok po kroku z rzeczywistymi zrzutami ekranu instalacji rozszerzenia, kreatora, struktury projektu, budowania i gotowego JAR-a; podpisy, źródła i informacja o wersji IDE. Sprawdzić dostępność odpowiedniego szablonu w używanej wersji rozszerzenia; jeśli trzeba, dostosować wygenerowany projekt do Spigot API. Bez tworzenia kolejnej aplikacji konsolowej, bez `installDist` i zbędnych zależności. Nie wymagamy jeszcze samodzielnego implementowania funkcjonalności pluginu. *Dokument dostępny. Poziom III — lekcja 2 (15).*
16. **Mój pierwszy plugin — Spigot API.** Kontynuacja projektu z lekcji 15: samodzielne napisanie i wyjaśnienie klasy `JavaPlugin`, metod `onEnable()` i `onDisable()`, logowania oraz metadanych w `plugin.yml`. Sprawdzenie zależności `org.spigotmc:spigot-api` w zakresie `compileOnly` i zapewnienia Kotlin runtime. Budowanie właściwego JAR-a, przygotowanie lokalnego testowego serwera Spigot, instalacja w `plugins/`, start, odczyt logów, poprawne wyłączenie i diagnoza błędów. Pierwszy świadomie napisany i uruchomiony plugin; eventy i komendy pozostają na Poziom IV. *Dokument dostępny. Poziom III — lekcja 3 (16). Zakończenie Poziomu III.*

> **Ważne:** Spigot API jest punktem wyjścia ze względu na wspólne podstawy, a nie dlatego, że jest zawsze wydajniejszym lub nowocześniejszym serwerem od Paper.

## Poziom IV — Praktyczne pluginy Spigot (lekcje 17–24)

**Cel:** samodzielny plugin użytkowy oparty na przenośnym rdzeniu Bukkit/Spigot.

17. **Zdarzenia i gracze.** `Listener`, `@EventHandler`, rejestracja listenerów, join/quit, `Player`, UUID i anulowanie eventów. *Dokument dostępny. Poziom IV — lekcja 1 (17).*
18. **Komendy, argumenty i uprawnienia.** `CommandExecutor`, `TabCompleter`, `CommandSender`, `plugin.yml`, obsługa błędnych danych i permissions. *Dokument dostępny. Poziom IV — lekcja 2 (18).*
19. **Konfiguracja YAML i komunikaty.** `config.yml`, `saveDefaultConfig()`, odczyt wartości, odświeżanie danych i komunikaty graczom. *Dokument dostępny. Poziom IV — lekcja 3 (19).*
20. **Przedmioty i ekwipunki.** `ItemStack`, `ItemMeta`, `Inventory`, `PersistentDataContainer` i zdarzenia kliknięcia. *Dokument dostępny. Poziom IV — lekcja 4 (20).*
21. **Światy, bloki i teleportacja.** `World`, `Location`, bezpieczne teleporty, spawn, domy i warpy. *Dokument dostępny. Poziom IV — lekcja 5 (21).*
22. **Scheduler, wydajność i wątki.** Zadania opóźnione/cykliczne w modelu Spigot, co musi działać na głównym wątku, czego nie robić przy I/O. *Dokument dostępny. Poziom IV — lekcja 6 (22).*
23. **Trwałe dane pluginu.** YAML/JSON, ścieżki plików, zapis i odczyt, obsługa błędów i ochrona przed utratą danych. *Dokument dostępny. Poziom IV — lekcja 7 (23).*
24. **Projekt etapowy: kompletny plugin Spigot.** Np. SimpleWarpX: komendy, uprawnienia, eventy, konfiguracja, zapis danych, test po restarcie i podstawowy README. *Dokument dostępny. Poziom IV — lekcja 8 (24). Zakończenie Poziomu IV.*

## Poziom V — Przejście na Paper i bardziej zaawansowane pluginy (lekcje 25–31)

**Cel:** rozumieć, kiedy i po co wykorzystywać API Paper, oraz rozbudować projekt bez utraty świadomej kontroli nad zgodnością.

25. **Migracja Spigot → Paper.** Podmiana zależności z `spigot-api` na `paper-api`, uruchomienie tego samego pluginu na Paper, sprawdzenie regresji, rozróżnienie wspólnego API od elementów Paper-only, dokumentowanie kompatybilności. *Dokument dostępny. Poziom V — lekcja 1 (25). SimpleWarpX 1.1.0.*
26. **Komunikaty nowej generacji.** Adventure `Component`, MiniMessage, migracja starszych wiadomości i bezpieczne formatowanie danych użytkownika. *Dokument dostępny. Poziom V — lekcja 2 (26). SimpleWarpX 1.2.0.*
27. **Możliwości specyficzne dla Paper.** Wybrane zdarzenia i API Paper, nowoczesne API komend, różnica `plugin.yml` / `paper-plugin.yml`, inicjalizacja i zależności. Nie zakładamy, że każdy plugin Paper wymaga `paper-plugin.yml`. *Dokument dostępny. Poziom V — lekcja 3 (27). SimpleWarpX 1.3.0.*
28. **Bazy danych SQL.** JDBC, SQL parametryzowany, HikariCP, SQLite oraz MySQL/MariaDB, operacje asynchroniczne, migracje schematu. *Dokument dostępny. Poziom V — lekcja 4 (28). SimpleWarpX 1.4.0.*
29. **Współbieżność, Folia i poprawne schedulery.** Model regionów, region/entity/global scheduler, granice kompatybilności, podstawy coroutines i bezpieczne zarządzanie cyklem życia zadań. *Dokument dostępny. Poziom V — lekcja 5 (29). SimpleWarpX 1.5.0.*
30. **Integracje i rozszerzalność.** Zależności opcjonalne, integracje z cudzymi pluginami, własne zdarzenia, podział na serwisy i interfejsy. *Dokument dostępny. Poziom V — lekcja 6 (30). SimpleWarpX 1.6.0.*
31. **Projekt etapowy: rozbudowany plugin Paper.** Rozszerzenie pluginu Spigot o świadomie wybrane Paper API, SQL, diagnostykę i testy zgodności. *Dokument dostępny. Poziom V — lekcja 7 (31). SimpleWarpX 1.7.0.*

## Poziom VI — Jakość, utrzymanie i publikacja (lekcje 32–36)

**Cel:** przygotować projekt do bezpiecznego rozwijania i publikowania.

32. **Architektura większych pluginów.** Odpowiedzialności klas, warstwy, wstrzykiwanie zależności, separacja domeny od API serwera, moduły Gradle i semantyka wersji. *Dokument dostępny. Poziom VI — lekcja 1 (32). SimpleWarpX 1.8.0.*
33. **Testowanie, debugowanie i kontrola regresji.** Testy jednostkowe i integracyjne, mocki, przypadki brzegowe, czytanie stack trace i przegląd kodu. *Dokument dostępny. Poziom VI — lekcja 2 (33). SimpleWarpX 1.8.1.*
34. **Budowanie i wydania.** Gradle, testy w GitHub Actions, shading bez przypadkowego dublowania bibliotek, JAR, wersjonowanie, release i changelog. *Dokument dostępny. Poziom VI — lekcja 3 (34). SimpleWarpX 1.8.2.*
35. **Bezpieczeństwo, wydajność i zgodność platform.** Uprawnienia, walidacja, ograniczenia API, pamięć, logi, polityka kompatybilności Spigot/Paper/Purpur/Folia, dokumentacja i wsparcie użytkownika. *Dokument dostępny. Poziom VI — lekcja 4 (35). SimpleWarpX 1.9.0.*
36. **Projekt końcowy.** Od specyfikacji przez implementację i testy na wybranych serwerach do dokumentacji, wydania i planu rozwoju. *Dokument dostępny. Poziom VI — lekcja 5 (36). SimpleWarpX 1.10.0.*

---

## Punkty kontrolne

| Lekcja | Umiejętność po zakończeniu |
|---|---|
| 8 | Samodzielny program konsolowy |
| 13 | Prosta aplikacja obiektowa z zapisem danych |
| 14 | Świadomy wybór typu serwera i docelowego API |
| 15 | Gotowy projekt pluginu w IDE, pierwszy zbudowany szablon JAR |
| 16 | Pierwszy uruchomiony plugin **Spigot** |
| 19 | Plugin Spigot z eventem, komendą, uprawnieniem i konfiguracją |
| 20 | Plugin Spigot z własnymi przedmiotami, oznaczaniem PDC i zabezpieczonym GUI |
| 21 | Plugin Spigot z kontrolą celu teleportacji, spawnem, domami i warpami w pamięci |
| 22 | Plugin Spigot z zadaniami opóźnionymi i cyklicznymi, bezpiecznym odbiorem wyników I/O i kontrolą cyklu życia zadań |
| 23 | Plugin Spigot z walidowanymi danymi YAML, asynchronicznym zapisem atomowym i odczytem po restarcie |
| 24 | Samodzielny plugin użytkowy dla **Spigot API** |
| 25 | Zrozumienie procesu przenoszenia pluginu na **Paper** |
| 31 | Większy plugin Paper z bazą danych i testami |
| 36 | Projekt końcowy z dokumentacją, CI i publikacją |

## Kluczowe zasady kompatybilności

- **Silnik serwera ≠ API**. Silnik wykonuje grę i ładuje rozszerzenia; API określa, z których klas i metod korzysta kod.
- **Spigot API** rozszerza podstawy Bukkit; **Paper API** udostępnia dodatkowe możliwości. Kod skompilowany wyłącznie pod `spigot-api` często działa na Paper, ale nadal wymaga testów.
- **Plugin używający API Paper nie musi działać na Spigot**. Sam `plugin.yml` nie gwarantuje zgodności wstecznej.
- `paper-plugin.yml` to osobny format ładowania pluginów Paper. Nie należy go używać tylko dlatego, że program jest testowany na Paper; zależy to od potrzeb projektu.
- **Folia** ma osobny model wielowątkowego wykonywania regionów. Zwykły plugin Paper nie staje się bezpieczny dla Folia bez odpowiedniego dostosowania i testów.
- **Velocity/BungeeCord to proxy, nie serwery świata gry**. Ich własne pluginy korzystają z innych API niż pluginy Spigot/Paper.
- **Fabric/Forge/NeoForge dotyczą przede wszystkim modów**, z inną ścieżką tworzenia rozszerzeń i innymi API. Nie instalujemy na nich standardowego JAR-a Spigot tak, jak na Paper.
- Sprawdzaj **konkretną wersję Minecrafta, Java/JDK, API i serwera** przed skompilowaniem lub wydaniem. Nie utożsamiaj `api-version` w `plugin.yml` z wersją Java ani z deklaracją „plugin Paper”.
- **API w Gradle to zależność do kompilacji** (zwykle `compileOnly`), natomiast uruchomieniowe biblioteki Kotlina trzeba zapewnić na serwerze lub dołączyć do JAR zgodnie z architekturą projektu.

## Po egzaminie — warsztat dodatkowy

[Lekcja dodatkowa (37) — Jak rozwijać pluginy po zakończeniu kursu?](lekcje/37_JAVADOCS_I_DOKUMENTACJA_PLUGINOW.md) obejmuje czytanie Javadocs, śledzenie zmian w API Paper, Folii i Spigota oraz tworzenie dokumentacji pluginu za pomocą KDoc i Dokki. Numer 37 porządkuje materiały i nagrania. Program podstawowy obejmuje 36 lekcji, a punktacja egzaminu pozostaje bez zmian.

## Git i GitHub — warsztat dodatkowy

Po lekcji 15 można zacząć od pracy z projektem Powitanie. Pełny warsztat wykorzystuje SimpleWarpX. Moduł ma własną punktację i pozostaje poza 36 lekcjami podstawowymi.

- [Lekcja 1 (38) — Pierwsze repozytorium i bezpieczne konto](lekcje/38_GIT_GITHUB_PIERWSZE_REPOZYTORIUM.md) — Git lokalnie, konto, 2FA, HTTPS, tokeny, SSH, pierwszy commit i push.
- [Lekcja 2 (39) — Codzienna praca z Git i IntelliJ IDEA](lekcje/39_GIT_CLONE_FETCH_PULL_I_INTELLIJ.md) — Klonowanie, indeks, diff, historia, fetch, pull i push w dwóch kopiach.
- [Lekcja 3 (40) — Gałęzie, konflikty i odzyskiwanie pracy](lekcje/40_GALEZIE_KONFLIKTY_I_ODZYSKIWANIE.md) — Tworzenie gałęzi, merge, bezpieczna próba konfliktu, restore, revert i reflog.
- [Lekcja 4 (41) — Pull Request, Code Review i współpraca Open Source](lekcje/41_PULL_REQUEST_CODE_REVIEW_I_FORK.md) — Gałąź w repozytorium, fork, opis propozycji, recenzja, poprawki i scalanie.
- [Lekcja 5 (42) — Issues, Projects, kamienie milowe i uprawnienia](lekcje/42_ISSUES_PROJECTS_I_ORGANIZACJE.md) — Przyjmowanie zgłoszeń, etykiety, kamienie milowe, tablica, organizacja i ochrona main.
- [Lekcja 6 (43) — Od README do sprawdzonego wydania](lekcje/43_GITHUB_README_BEZPIECZENSTWO_CI_I_RELEASE.md) — Dokumentacja repozytorium, licencje, bezpieczeństwo, GitHub Actions, artefakty, tagi i Releases.

[Sprawdzian Git i GitHub](egzamin/TEST_GIT_I_GITHUB.md) · [Klucz i zasady oceniania](egzamin/KLUCZ_GIT_I_GITHUB.md) — 24 pytania i 6 zadań praktycznych, 60 punktów.

## Materiały referencyjne

- [Kotlin — Basic syntax](https://kotlinlang.org/docs/basic-syntax.html)
- [Kotlin — Get started with JVM](https://kotlinlang.org/docs/jvm-get-started.html)
- [SpigotMC — Start coding with Spigot](https://www.spigotmc.org/wiki/start-coding-with-spigot/)
- [SpigotMC — plugin.yml](https://www.spigotmc.org/wiki/plugin-yml/)
- [Spigot API — JavaPlugin](https://hub.spigotmc.org/javadocs/spigot/org/bukkit/plugin/java/JavaPlugin.html)
- [Paper — Developer documentation](https://docs.papermc.io/paper/dev/)
- [Paper — Bukkit plugin.yml](https://docs.papermc.io/paper/dev/plugin-yml/)
- [Paper — Paper plugins](https://docs.papermc.io/paper/dev/getting-started/paper-plugins/)
- [Folia — dokumentacja projektu](https://github.com/PaperMC/Folia)

**Stan realizacji** — 36/36 lekcji. Wszystkie sześć poziomów jest gotowych. [Test końcowy](egzamin/TEST_KONCOWY.md) · [Klucz odpowiedzi i punktacja](egzamin/KLUCZ_ODPOWIEDZI.md). Dotychczasowy warsztat Kotlin/JVM zachowano jako [materiał dodatkowy](materialy-dodatkowe/WARSZTAT_KOTLIN_JVM.md), nie jako obowiązkową lekcję.
