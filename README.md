# Kurs programowania Kotlin — pluginy Minecraft

**Od pierwszej linijki kodu do własnych pluginów Spigot i Paper.**

Kurs w języku polskim dla osoby, która **nigdy wcześniej nie programowała**. Nauka odbywa się w Kotlinie, krok po kroku, z ćwiczeniami i projektami związanymi z Minecraft Java Edition. Nie jest wymagana znajomość Javy, Pythona ani Paper API.

## Program kursu

**36 lekcji w 6 poziomach:**

| Poziom | Lekcje | Tematy |
|---|---:|---|
| I | 1–8 | Fundamenty języka Kotlin |
| II | 9–13 | Programowanie obiektowe |
| III | 14–16 | Silniki i API, Minecraft Development, Gradle, **pierwszy plugin Spigot** |
| IV | 17–24 | Komendy, eventy, konfiguracja i projekt **Spigot API** |
| V | 25–31 | **Migracja na Paper**, Adventure, SQL, Folia i integracje |
| VI | 32–36 | Architektura, testy, CI/CD i projekt końcowy |

**Start:** lekcja 1. **Pierwszy plugin:** lekcja 16. **Porównanie silników i API:** lekcja 14. **Przygotowanie IDE i budowanie szablonu:** lekcja 15. **Migracja Spigot → Paper:** lekcja 25.

## Materiały

- [PLAN_KURSU.md](PLAN_KURSU.md) — pełny plan 36 lekcji i zasady zgodności API.
- [Lekcja 01 — środowisko, pierwszy program i pierwsze dane](lekcje/01_PIERWSZY_PROGRAM_KOTLIN.md) — kompletna lekcja z **4 zrzutami ekranu IntelliJ IDEA**, ćwiczeniami, mini-testem i rozwiązaniami.
- [Lekcja 02 — zmienne, typy danych i tekst](lekcje/02_ZMIENNE_TYPY_DANYCH_I_TEKST.md) — `val`, `var`, typy danych, konwersje, szablony tekstu, **8 ćwiczeń**, mini-test i projekt konsolowy.
- [Lekcja 03 — operatory i wejście użytkownika](lekcje/03_OPERATORY_I_WEJSCIE_UZYTKOWNIKA.md) — działania matematyczne, porównania, `readln()`, `toIntOrNull()`, **8 ćwiczeń**, mini-test i kalkulator sklepu serwerowego.
- [Lekcja 04 — warunki i logika](lekcje/04_WARUNKI_I_LOGIKA.md) — `if`, `else if`, `else`, `when`, `&&`, `||`, `!`, **8 ćwiczeń**, mini-test i projekt systemu rezerwacji.
- [Lekcja 05 — pętle i zakresy](lekcje/05_PETLE_I_ZAKRESY.md) — `for`, `while`, `do-while`, `until`, `downTo`, `step`, `break`, `continue`, **8 ćwiczeń**, mini-test i projekt dziennika wydatków.
- [Lekcja 06 — funkcje i podział programu](lekcje/06_FUNKCJE_I_PODZIAL_PROGRAMU.md) — `fun`, parametry, `return`, `Unit`, argumenty domyślne i nazwane, zasięg zmiennych, **8 ćwiczeń**, mini-test oraz projekt kasy biletowej.
- [Lekcja 07 — kolekcje](lekcje/07_KOLEKCJE.md) — listy, tablice, mapy, zbiory, wyszukiwanie, modyfikowanie, **8 ćwiczeń**, mini-test i domowa lista zakupów. [Wersja lektorska (TXT)](lektor/Lekcja_07_Tekst_dla_lektora.txt).
- [Lekcja 08 — null, wyjątki, debugowanie i projekt konsolowy](lekcje/08_NULL_WYJATKI_I_PROJEKT_KONSOLOWY.md) — `?`, `?.`, `?:`, `try/catch`, debugger, **8 ćwiczeń**, mini-test i rejestr graczy. [Wersja lektorska (TXT)](lektor/Lekcja_08_Tekst_dla_lektora.txt).

**Poziom I — Fundamenty Kotlina: ukończony (8/8 lekcji).**

### Poziom II — Programowanie obiektowe

- [Lekcja 1 (9) — klasy, obiekty i modele danych](lekcje/09_KLASY_OBIEKTY_I_MODELE_DANYCH.md) — właściwości, metody, konstruktory, `init`, `this`, `data class`, **8 ćwiczeń**, mini-test i rejestr książek. [Wersja lektorska (TXT)](lektor/Lekcja_09_Tekst_dla_lektora.txt).

- [Lekcja 2 (10) — enkapsulacja, interfejsy i pojedyncze instancje](lekcje/10_ENKAPSULACJA_INTERFEJSY_I_POJEDYNCZE_INSTANCJE.md) — widoczność, gettery/settery, `field`, `private set`, `interface`, `object`, `companion object`, **8 ćwiczeń**, mini-test i wypożyczalnia książek. [Wersja lektorska (TXT)](lektor/Lekcja_10_Tekst_dla_lektora.txt).

- [Lekcja 3 (11) — dziedziczenie, kompozycja i modelowanie stanów](lekcje/11_DZIEDZICZENIE_KOMPOZYCJA_I_MODELOWANIE_STANOW.md) — `open`, `override`, `super`, klasy abstrakcyjne, kompozycja, `enum class`, `sealed class`, **8 ćwiczeń**, mini-test i obsługa przesyłek. [Wersja lektorska (TXT)](lektor/Lekcja_11_Tekst_dla_lektora.txt).

- [Lekcja 4 (12) — przetwarzanie danych w Kotlinie](lekcje/12_PRZETWARZANIE_DANYCH_W_KOTLINIE.md) — lambdy, funkcje wyższego rzędu, `filter`, `map`, `find`, generyki, funkcje rozszerzające, `let`, `run`, `apply`, `also`, `with`, **8 ćwiczeń**, mini-test i raport katalogu produktów. [Wersja lektorska (TXT)](lektor/Lekcja_12_Tekst_dla_lektora.txt).

- [Lekcja 5 (13) — projekt obiektowy: konsolowy system graczy z zapisem danych](lekcje/13_PROJEKT_OBIEKTOWY_REJESTR_GRACZY.md) — projekt budowany etapami: model gracza, prywatna lista, metody rejestru, walidacja, prosty zapis i odczyt pliku, **8 ćwiczeń**, mini-test i zadanie zaliczeniowe. [Wersja lektorska (TXT)](lektor/Lekcja_13_Tekst_dla_lektora.txt) · [Projekt ZIP (Main.kt)](projekty/13_rejestr_graczy.zip).

**Poziom II — Programowanie obiektowe: ukończony (5/5 lekcji).**

### Poziom III — Narzędzia, silniki serwerowe i pierwszy plugin

- [Lekcja 1 (14) — Silniki Minecraft i ich API](lekcje/14_SILNIKI_MINECRAFT_I_ICH_API.md) — Vanilla, Bukkit, Spigot, Paper, Purpur, Folia, Fabric, Forge, NeoForge, Velocity i BungeeCord, pluginy, mody, proxy, kompatybilność, **8 ćwiczeń**, mini-test i karta projektu Powitanie. [Wersja lektorska (TXT)](lektor/Lekcja_14_Tekst_dla_lektora.txt).
- [Lekcja 2 (15) — Przygotowanie IDE do pisania pluginów Minecraft](lekcje/15_PRZYGOTOWANIE_IDE_DO_PISANIA_PLUGINOW.md) — Minecraft Development, projekt Powitanie dla Spigot 1.21.11, struktura projektu, Gradle, Kotlin runtime, pierwszy JAR, Git i GitHub, **7 zrzutów ekranu**, **8 ćwiczeń** i mini-test. [Wersja lektorska (TXT)](lektor/Lekcja_15_Tekst_dla_lektora.txt).
- [Lekcja 3 (16) — Mój pierwszy plugin Minecraft](lekcje/16_MOJ_PIERWSZY_PLUGIN.md) — `JavaPlugin`, cykl życia, logger, BuildTools, lokalny Spigot 1.21.11, instalacja, logi, aktualizacja JAR-a, **8 ćwiczeń** i mini-test. [Wersja lektorska (TXT)](lektor/Lekcja_16_Tekst_dla_lektora.txt) · [Projekt ZIP — Powitanie](projekty/16_powitanie.zip).

**Poziom III — Narzędzia, silniki serwerowe i pierwszy plugin: ukończony (3/3 lekcji).**

### Poziom IV — Praktyczne pluginy Spigot

- [Lekcja 1 (17) — Zdarzenia i gracze](lekcje/17_ZDARZENIA_I_GRACZE.md) — `Listener`, `@EventHandler`, rejestracja, `Player`, UUID, join/quit, anulowanie `BlockBreakEvent`, **8 ćwiczeń**, mini-test i rozbudowa Powitanie. [Wersja lektorska (TXT)](lektor/Lekcja_17_Tekst_dla_lektora.txt) · [Projekt ZIP — Powitanie 1.1.0](projekty/17_powitanie.zip).

- [Lekcja 2 (18) — Komendy, argumenty i uprawnienia](lekcje/18_KOMENDY_ARGUMENTY_I_UPRAWNIENIA.md) — `CommandExecutor`, `CommandSender`, argumenty, `plugin.yml`, aliasy, uprawnienia, `TabCompleter`, **8 ćwiczeń**, mini-test i Powitanie 1.2.0. [Wersja lektorska (TXT)](lektor/Lekcja_18_Tekst_dla_lektora.txt) · [Projekt ZIP — Powitanie 1.2.0](projekty/18_powitanie.zip).

- [Lekcja 3 (19) — Konfiguracja YAML i komunikaty](lekcje/19_KONFIGURACJA_YAML_I_KOMUNIKATY.md) — `config.yml`, `saveDefaultConfig()`, `getConfig()`, `reloadConfig()`, placeholdery, kolory, konfigurowalne eventy i komenda `/powitanie reload`, **8 ćwiczeń**, mini-test i Powitanie 1.3.0. [Wersja lektorska (TXT)](lektor/Lekcja_19_Tekst_dla_lektora.txt) · [Projekt ZIP — Powitanie 1.3.0](projekty/19_powitanie.zip).

- [Lekcja 4 (20) — Przedmioty i ekwipunki](lekcje/20_PRZEDMIOTY_I_EKWIPUNKI.md) — `ItemStack`, `ItemMeta`, `PersistentDataContainer`, `NamespacedKey`, `Inventory`, `InventoryHolder`, `InventoryClickEvent`, `InventoryDragEvent` i menu GUI `/powitanie menu`, **8 ćwiczeń**, mini-test i Powitanie 1.4.0. [Wersja lektorska (TXT)](lektor/Lekcja_20_Tekst_dla_lektora.txt) · [Projekt ZIP — Powitanie 1.4.0](projekty/20_powitanie.zip).

- [Lekcja 5 (21) — Światy, bloki i teleportacja](lekcje/21_SWIATY_BLOKI_I_TELEPORTACJA.md) — `World`, `Location`, `Block`, chunki, kontrola celu, spawn, domy i warpy, **8 ćwiczeń**, mini-test i Powitanie 1.5.0. [Wersja lektorska (TXT)](lektor/Lekcja_21_Tekst_dla_lektora.txt) · [Projekt ZIP — Powitanie 1.5.0](projekty/21_powitanie.zip).

- [Lekcja 6 (22) — Scheduler, wydajność i wątki](lekcje/22_SCHEDULER_WYDAJNOSC_I_WATKI.md) — ticki, TPS, MSPT, `BukkitScheduler`, zadania opóźnione i cykliczne, I/O i przekazywanie wyników na główny wątek, **8 ćwiczeń**, mini-test i Powitanie 1.6.0. [Wersja lektorska (TXT)](lektor/Lekcja_22_Tekst_dla_lektora.txt) · [Projekt ZIP — Powitanie 1.6.0](projekty/22_powitanie.zip).

- [Lekcja 7 (23) — Trwałe dane pluginu](lekcje/23_TRWALE_DANE_PLUGINU.md) — ścieżki, YAML i JSON, walidacja, zapis atomowy, asynchroniczne I/O, odczyt po restarcie i kopie zapasowe, **8 ćwiczeń**, mini-test i Powitanie 1.7.0. [Wersja lektorska (TXT)](lektor/Lekcja_23_Tekst_dla_lektora.txt) · [Projekt ZIP — Powitanie 1.7.0](projekty/23_powitanie.zip).

- [Lekcja 8 (24) — Projekt etapowy: kompletny plugin Spigot](lekcje/24_PROJEKT_ETAPOWY_KOMPLETNY_PLUGIN_SPIGOT.md) — samodzielny SimpleWarpX 1.0.0, komendy, uprawnienia, opóźniona teleportacja, anulowanie, zapis atomowy, testy i dokumentacja, **8 ćwiczeń**, mini-test i zaliczenie poziomu. [Wersja lektorska (TXT)](lektor/Lekcja_24_Tekst_dla_lektora.txt) · [Projekt ZIP — SimpleWarpX 1.0.0](projekty/24_simplewarpx.zip).

**Poziom IV — Praktyczne pluginy Spigot: ukończony (8/8 lekcji).**

### Poziom V — Przejście na Paper i bardziej zaawansowane pluginy

- [Lekcja 1 (25) — Migracja Spigot na Paper](lekcje/25_MIGRACJA_SPIGOT_NA_PAPER.md) — SimpleWarpX 1.1.0, Paper API, obsługa ruchu, testy regresji, zgodność i powrót do kopii, **8 ćwiczeń** i mini-test. [Wersja lektorska (TXT)](lektor/Lekcja_25_Tekst_dla_lektora.txt) · [Projekt ZIP — SimpleWarpX 1.1.0](projekty/25_simplewarpx.zip).

- [Lekcja 2 (26) — Komunikaty nowej generacji](lekcje/26_KOMUNIKATY_NOWEJ_GENERACJI.md) — SimpleWarpX 1.2.0, Adventure, MiniMessage, bezpieczne wstawianie danych gracza, migracja konfiguracji, **8 ćwiczeń** i mini-test. [Wersja lektorska (TXT)](lektor/Lekcja_26_Tekst_dla_lektora.txt) · [Projekt ZIP — SimpleWarpX 1.2.0](projekty/26_simplewarpx.zip).

- [Lekcja 3 (27) — Możliwości specyficzne dla Paper](lekcje/27_MOZLIWOSCI_SPECYFICZNE_DLA_PAPER.md) — SimpleWarpX 1.3.0, Brigadier, dynamiczne podpowiedzi, zdarzenia Paper, inicjalizacja i zależności, **8 ćwiczeń** i mini-test. [Wersja lektorska (TXT)](lektor/Lekcja_27_Tekst_dla_lektora.txt) · [Projekt ZIP — SimpleWarpX 1.3.0](projekty/27_simplewarpx.zip).

- [Lekcja 4 (28) — Bazy danych SQL](lekcje/28_BAZY_DANYCH_SQL.md) — SimpleWarpX 1.4.0, JDBC, HikariCP, SQLite, MySQL i MariaDB, migracje oraz asynchroniczny zapis, **8 ćwiczeń** i mini-test. [Wersja lektorska (TXT)](lektor/Lekcja_28_Tekst_dla_lektora.txt) · [Projekt ZIP — SimpleWarpX 1.4.0](projekty/28_simplewarpx.zip).

- [Lekcja 5 (29) — Współbieżność, Folia i poprawne schedulery](lekcje/29_WSPOLBIEZNOSC_FOLIA_I_SCHEDULERY.md) — Własność regionu i encji, planowanie zadań, korutyny i anulowanie. **8 ćwiczeń** i mini-test. [Wersja lektorska (TXT)](lektor/Lekcja_29_Tekst_dla_lektora.txt) · [Projekt ZIP — SimpleWarpX 1.5.0](projekty/29_simplewarpx.zip).

- [Lekcja 6 (30) — Integracje i rozszerzalność](lekcje/30_INTEGRACJE_I_ROZSZERZALNOSC.md) — Zależności opcjonalne, usługi, własne zdarzenia i anulowanie. **8 ćwiczeń** i mini-test. [Wersja lektorska (TXT)](lektor/Lekcja_30_Tekst_dla_lektora.txt) · [Projekt ZIP — SimpleWarpX 1.6.0](projekty/30_simplewarpx.zip).

- [Lekcja 7 (31) — Projekt etapowy — rozbudowany plugin Paper](lekcje/31_PROJEKT_ETAPOWY_PAPER.md) — Paper, Brigadier, trwałość SQL, diagnostyka i próby odbiorowe. **8 ćwiczeń** i mini-test. [Wersja lektorska (TXT)](lektor/Lekcja_31_Tekst_dla_lektora.txt) · [Projekt ZIP — SimpleWarpX 1.7.0](projekty/31_simplewarpx.zip).

### Poziom VI — Jakość, utrzymanie i publikacja

- [Lekcja 1 (32) — Architektura większych pluginów](lekcje/32_ARCHITEKTURA_WIEKSZYCH_PLUGINOW.md) — Podział odpowiedzialności, wstrzykiwanie zależności, moduły Gradle i wersjonowanie. **8 ćwiczeń** i mini-test. [Wersja lektorska (TXT)](lektor/Lekcja_32_Tekst_dla_lektora.txt) · [Projekt ZIP — SimpleWarpX 1.8.0](projekty/32_simplewarpx.zip).

- [Lekcja 2 (33) — Testowanie, debugowanie i kontrola regresji](lekcje/33_TESTOWANIE_DEBUGOWANIE_I_REGRESJA.md) — Testy jednostkowe i integracyjne, atrapy, diagnostyka wyjątków i przegląd zmian. **8 ćwiczeń** i mini-test. [Wersja lektorska (TXT)](lektor/Lekcja_33_Tekst_dla_lektora.txt) · [Projekt ZIP — SimpleWarpX 1.8.1](projekty/33_simplewarpx.zip).

- [Lekcja 3 (34) — Budowanie i wydania](lekcje/34_BUDOWANIE_I_WYDANIA.md) — Gradle, GitHub Actions, Shadow, kontrola JAR, wersja, changelog i wydanie. **8 ćwiczeń** i mini-test. [Wersja lektorska (TXT)](lektor/Lekcja_34_Tekst_dla_lektora.txt) · [Projekt ZIP — SimpleWarpX 1.8.2](projekty/34_simplewarpx.zip).

- [Lekcja 4 (35) — Bezpieczeństwo, wydajność i zgodność platform](lekcje/35_BEZPIECZENSTWO_WYDAJNOSC_I_ZGODNOSC.md) — Uprawnienia, walidacja, limit prób, pamięć, pomiary, logi i wsparcie platform. **8 ćwiczeń** i mini-test. [Wersja lektorska (TXT)](lektor/Lekcja_35_Tekst_dla_lektora.txt) · [Projekt ZIP — SimpleWarpX 1.9.0](projekty/35_simplewarpx.zip).

- [Lekcja 5 (36) — Projekt końcowy — od pomysłu do wydania](lekcje/36_PROJEKT_KONCOWY.md) — Specyfikacja, implementacja wyszukiwarki, testy, dokumentacja, wydanie i plan rozwoju. **8 ćwiczeń** i mini-test. [Wersja lektorska (TXT)](lektor/Lekcja_36_Tekst_dla_lektora.txt) · [Projekt ZIP — SimpleWarpX 1.10.0](projekty/36_simplewarpx.zip).

### Egzamin końcowy

[Test końcowy](egzamin/TEST_KONCOWY.md) · [Klucz odpowiedzi i punktacja](egzamin/KLUCZ_ODPOWIEDZI.md)

36 pytań, 6 przypadków i projekt praktyczny. Łącznie 100 punktów.

### Po kursie — warsztat dodatkowy

- [Lekcja dodatkowa (37) — Jak rozwijać pluginy po zakończeniu kursu?](lekcje/37_JAVADOCS_I_DOKUMENTACJA_PLUGINOW.md) — Javadocs, Paper, Folia i Spigot, dokumentacja dla trzech odbiorców, KDoc, Dokka i karta aktualizacji. [Wersja lektorska (TXT)](lektor/Lekcja_37_Tekst_dla_lektora.txt) · [Projekt ZIP — SimpleWarpX z dokumentacją](projekty/37_simplewarpx.zip).

### Git i GitHub — warsztat dodatkowy

Każda lekcja zawiera zrzut ekranu, osiem ćwiczeń i mini-test. Zacznij od jednego repozytorium i zachowaj jego historię. Archiwa kolejnych lekcji służą także do rozpoczęcia pracy od wybranego etapu.

- [Lekcja 1 (38) — Pierwsze repozytorium i bezpieczne konto](lekcje/38_GIT_GITHUB_PIERWSZE_REPOZYTORIUM.md) — [Tekst dla lektora](lektor/Lekcja_38_Tekst_dla_lektora.txt) · [Projekt ZIP](projekty/38_simplewarpx.zip).
- [Lekcja 2 (39) — Codzienna praca z Git i IntelliJ IDEA](lekcje/39_GIT_CLONE_FETCH_PULL_I_INTELLIJ.md) — [Tekst dla lektora](lektor/Lekcja_39_Tekst_dla_lektora.txt) · [Projekt ZIP](projekty/39_simplewarpx.zip).
- [Lekcja 3 (40) — Gałęzie, konflikty i odzyskiwanie pracy](lekcje/40_GALEZIE_KONFLIKTY_I_ODZYSKIWANIE.md) — [Tekst dla lektora](lektor/Lekcja_40_Tekst_dla_lektora.txt) · [Projekt ZIP](projekty/40_simplewarpx.zip).
- [Lekcja 4 (41) — Pull Request, Code Review i współpraca Open Source](lekcje/41_PULL_REQUEST_CODE_REVIEW_I_FORK.md) — [Tekst dla lektora](lektor/Lekcja_41_Tekst_dla_lektora.txt) · [Projekt ZIP](projekty/41_simplewarpx.zip).
- [Lekcja 5 (42) — Issues, Projects, kamienie milowe i uprawnienia](lekcje/42_ISSUES_PROJECTS_I_ORGANIZACJE.md) — [Tekst dla lektora](lektor/Lekcja_42_Tekst_dla_lektora.txt) · [Projekt ZIP](projekty/42_simplewarpx.zip).
- [Lekcja 6 (43) — Od README do sprawdzonego wydania](lekcje/43_GITHUB_README_BEZPIECZENSTWO_CI_I_RELEASE.md) — [Tekst dla lektora](lektor/Lekcja_43_Tekst_dla_lektora.txt) · [Projekt ZIP](projekty/43_simplewarpx.zip).

[Sprawdzian Git i GitHub](egzamin/TEST_GIT_I_GITHUB.md) · [Klucz i zasady oceniania](egzamin/KLUCZ_GIT_I_GITHUB.md) — 24 pytania i 6 zadań praktycznych, 60 punktów.

Materiał uzupełniający (nieobowiązkowy): [Warsztat Kotlin/JVM](materialy-dodatkowe/WARSZTAT_KOTLIN_JVM.md) · [wersja lektorska](materialy-dodatkowe/Warsztat_Kotlin_JVM_Tekst_dla_lektora.txt).

Każda lekcja jest osobnym dokumentem Markdown. Od lekcji 7 repozytorium zawiera również scenariusze dla lektora w katalogu `lektor/`, przygotowane na podstawie odpowiadającej im wersji pisemnej.

## Projekty do pobrania

Każdy projekt referencyjny z osobnymi plikami źródłowymi udostępniamy jako **jedno archiwum ZIP** w katalogu `projekty/`, nazwane `NN_nazwa-projektu.zip` (np. `21_powitanie.zip`). Numer NN odpowiada numerowi lekcji w całym kursie, co pozwala przypiąć archiwum jako osobny załącznik do danej lekcji na stronie kursu.

Archiwa konsolowe zawierają kod programu; dotychczasowe archiwa Powitanie zawierają komplet źródeł i zasobów do projektu Gradle przygotowanego w lekcji 15. Rozpakuj ZIP i przenieś zawartość katalogu `src/` do własnego projektu, zachowując jego ustawienia Gradle. ZIP nie jest plikiem JAR do instalacji na serwerze. Od lekcji 24 samodzielny SimpleWarpX zawiera własne skrypty Gradle i README. W archiwum lekcji 24 uczeń przygotowuje Wrapper zgodnie z instrukcją. Od lekcji 25 samodzielne projekty zawierają kompletny Gradle Wrapper z sumą SHA-256 dystrybucji; wystarczy rozpakować ZIP i otworzyć cały projekt. Odnośniki do materiałów pozostają w README, a strona kursu udostępnia je niezależnie od treści artykułów.

## Jak pracować z lekcją?

Przeczytaj teorię, **uruchom każdy przykład**, spróbuj rozwiązać zadania bez patrzenia do odpowiedzi i porównaj swoje rozwiązanie z końcową sekcją pliku. Nie przechodź do następnej lekcji, jeśli kluczowe ćwiczenia nadal wymagają przepisywania gotowego kodu.

Orientacyjny czas: 60–120 minut na lekcję. Ukończenie 36 spotkań nie oznacza automatycznie osiągnięcia poziomu eksperta — projektów nie da się zastąpić samą teorią.

## Dlaczego najpierw Spigot?

Spigot API daje dostęp do wspólnych, podstawowych mechanizmów Bukkit: eventów, komend, uprawnień, konfiguracji i świata gry. Paper rozszerza ten ekosystem, więc kurs **najpierw uczy wspólnego fundamentu, a później świadomego korzystania z dodatków Paper**. Kod korzystający z Paper-only API może nie działać na Spigot; samo `plugin.yml` nie gwarantuje zgodności. Osobna lekcja wyjaśnia też różnice między Spigot, Paper, Purpur, Folia, Fabric/Forge oraz proxy Velocity.

## Informacje dla prowadzącego

Kompletne programy do uruchomienia oznaczamy jako `kotlin-run`. Fragmenty niepełne, błędny kod i zadania do samodzielnego wykonania pozostają oznaczone jako `kotlin`. Lekcje zawierają metrykę (poziom, numer, temat, czas, wymagania), teorię od podstaw, kompletne przykłady, analizę, typowe błędy, ćwiczenia, mini-test oraz rozwiązania na końcu. Dokładne wersje narzędzi i bibliotek w lekcjach pluginowych sprawdzamy na bieżąco.

## Dokumentacja

[Kotlin](https://kotlinlang.org/docs/home.html) · [Spigot API](https://hub.spigotmc.org/javadocs/spigot/) · [SpigotMC Wiki](https://www.spigotmc.org/wiki/) · [Paper API](https://docs.papermc.io/paper/dev/)

---

Projekt edukacyjny **SyntaxDevTeam**. Warunki wykorzystania zawiera plik [LICENSE](LICENSE).
