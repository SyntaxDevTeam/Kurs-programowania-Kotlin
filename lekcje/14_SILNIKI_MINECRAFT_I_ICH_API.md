# Poziom III — Lekcja 1 (14) — Silniki Minecraft i ich API

**Poziom:** III — Narzędzia, silniki serwerowe i pierwszy plugin  
**Lekcja:** 1 z 3 w Poziomie III (14 z 36 w całym kursie)  
**Temat:** Minecraft Java Edition, silniki serwerowe, API, pluginy, mody, proxy i kompatybilność  
**Czas:** około 45–60 minut  
**Potrzebujesz:** przeglądarka internetowa i notatnik; nie musisz jeszcze instalować serwera  
**Wymagana wiedza:** lekcje 1–13, szczególnie podstawy klas, metod i interfejsów

---

> Dzisiaj nie tworzymy kolejnej aplikacji konsolowej ani projektu Gradle. Poznajemy środowisko, w którym będą działać nasze przyszłe pluginy. W lekcji 15 przygotujemy IntelliJ IDEA z rozszerzeniem Minecraft Development, a w lekcji 16 napiszemy i uruchomimy pierwszy plugin Spigot.
>
> Kurs dotyczy **Minecraft Java Edition**. Minecraft Bedrock Edition ma odmienny ekosystem rozszerzeń, którego nie będziemy omawiać w tym kursie.

## 1. Od programu konsolowego do Minecrafta

W poprzedniej lekcji stworzyłaś rejestr graczy. Sama decydowałaś, kiedy program ma odczytać dane, wyświetlić menu i wykonać określoną operację. Uruchamiałaś własną funkcję `main()`.

Wyobraź sobie teraz, że chcesz przywitać prawdziwego gracza, kiedy dołączy do serwera Minecraft. Twój program musi dowiedzieć się, że ktoś właśnie się połączył, poznać jego nick i wysłać mu wiadomość w grze.

Nie chcesz pisać od podstaw całego Minecrafta tylko po to, aby dodać powitanie. Potrzebujesz sposobu współpracy z istniejącym serwerem.

Tym właśnie zajmiemy się w kolejnych lekcjach. Zanim jednak zaczniemy pisać kod, musimy wiedzieć, jakie oprogramowanie będzie go wykonywać i jakie możliwości nam udostępni.

Po tej lekcji będziesz potrafiła:

- odróżnić klienta gry, serwer, API i rozszerzenie;
- wyjaśnić różnicę między pluginem, modem, datapackiem i proxy;
- rozpoznać najważniejsze platformy serwerowe i ich przeznaczenie;
- dobrać API do konkretnego pomysłu;
- wskazać powody, dla których plugin może nie działać na innym serwerze;
- wyjaśnić, dlaczego kurs zaczyna się od Spigot API, a później przechodzi na Paper API.

## 2. Klient gry i serwer — kto za co odpowiada?

Kiedy uruchamiasz Minecraft na swoim komputerze, korzystasz z **klienta gry**. To on wyświetla świat, obsługuje klawiaturę i mysz, odtwarza dźwięki oraz komunikuje się z serwerem.

Serwer odpowiada między innymi za stan świata, działanie wielu mechanik rozgrywki, pozycje graczy, ich interakcje i komunikację pomiędzy nimi. Klient przekazuje informacje o działaniach gracza, a serwer je przetwarza i informuje klientów o zmianach.

```text
Komputer Oli                     Serwer Minecraft
+----------------+               +---------------------+
| Klient gry     | <-----------> | Świat, gracze,       |
| Obraz i dźwięk |               | reguły i mechaniki   |
+----------------+               +---------------------+
                                           ^
                                           |
                                  +----------------+
                                  | Klient Alexa   |
                                  +----------------+
```

Na serwerze może grać wiele osób. Każda korzysta z własnego klienta.

W trybie jednoosobowym Java Edition gra również korzysta z wewnętrznego serwera. W naszym kursie będziemy jednak pracować z oddzielnym procesem serwera testowego, do którego można połączyć się klientem gry.

**Silnik serwerowy** to potoczna nazwa oprogramowania, które wykonuje zadania serwera. W społeczności Minecrafta często używa się tego określenia wobec takich projektów jak Spigot czy Paper. Nie jest ono nazwą języka programowania ani konkretnego API.

## 3. Czym jest API?

API to skrót od *Application Programming Interface*, czyli interfejs programistyczny aplikacji.

W lekcji 10 poznałaś interfejsy Kotlina. Ustalaliśmy w nich, jakie operacje musi udostępnić klasa. API jest pojęciem szerszym niż pojedynczy `interface`: może obejmować klasy, interfejsy, metody, zdarzenia i zasady ich używania.

Wyobraź sobie, że serwer udostępnia programistom trzy możliwości:

- pobranie informacji o graczu;
- wysłanie wiadomości do gracza;
- sprawdzenie, w którym świecie znajduje się gracz.

Nie musimy wiedzieć, jak od środka działa przesyłanie pakietów sieciowych ani jak serwer przechowuje wszystkie dane świata. Możemy skorzystać z udokumentowanych metod API.

```text
Twój plugin
    |
    | wywołuje metodę API
    v
API serwera
    |
    | przekazuje żądanie do implementacji
    v
Serwer wykonuje operację
    |
    v
Gracz otrzymuje wiadomość
```

To uproszczony schemat odpowiedzialności. API nie jest osobnym procesem, który musisz uruchomić obok serwera. Jest kontraktem, z którego korzysta kod.

API pozwala także reagować na **zdarzenia** (events). Jeśli gracz wejdzie na serwer, serwer może powiadomić odpowiednio zarejestrowany kod pluginu. Nie musimy bez przerwy sprawdzać listy graczy w pętli.

Dokumentacja API mówi, jakie operacje są dostępne, jakie przyjmują argumenty, co zwracają oraz jakie ograniczenia mają ich wywołania. W późniejszych lekcjach nauczymy się ją czytać.

## 4. Plugin, mod, datapack i resource pack

Nie każdy dodatek do Minecrafta działa w taki sam sposób. Samo rozszerzenie pliku niewiele nam mówi.

### Plugin

Plugin to rozszerzenie uruchamiane przez platformę obsługującą odpowiedni system pluginów, np. Spigot, Paper lub proxy Velocity. W przypadku pluginów serwera świata gry możemy między innymi dodawać komendy, systemy kar, działki, własne zasady rozgrywki i reakcje na zdarzenia.

Typowy plugin Bukkit/Spigot jest dostarczany jako plik JAR i instalowany w katalogu `plugins/` serwera. Gracz często może korzystać z jego funkcji bez instalowania dodatkowego kodu po stronie klienta.

Nie oznacza to, że plugin może dowolnie zmieniać możliwości zwykłego klienta. Nowy wygląd przedmiotu można czasem uzyskać dzięki resource packowi, ale całkowicie nowe mechanizmy klienta, niestandardowy rendering czy własny ekran interfejsu mogą wymagać moda.

### Mod

Mod jest rozszerzeniem korzystającym z mechanizmów modyfikowania gry, np. Fabric, Forge lub NeoForge. Może działać po stronie klienta, serwera albo po obu stronach.

Mod może np. dodać nową maszynę z własnym blokiem, przedmiotami i ekranem. W zależności od jego działania gracze mogą potrzebować kompatybilnego moda i loadera również na swoich komputerach. Istnieją też mody wyłącznie klienckie lub wyłącznie serwerowe.

### Datapack

Datapack wykorzystuje wbudowane w Minecraft mechanizmy oparte na danych. Może zmieniać np. receptury, tabele łupów i wykonywać funkcje z komendami. Nie jest klasycznym pluginem Kotlin i nie wymaga Spigot API.

### Resource pack

Resource pack zmienia zasoby wykorzystywane przez klienta, np. tekstury, modele, dźwięki i tłumaczenia. Sam w sobie nie wykonuje logiki pluginu.

| Rozszerzenie | Typowe zastosowanie | Gdzie działa? |
|---|---|---|
| Plugin Bukkit/Spigot | Komendy, moderacja, ochrona działek | Serwer obsługujący jego API |
| Mod | Nowe mechaniki, bloki lub funkcje klienta | Klient i/lub serwer, zależnie od moda |
| Datapack | Receptury, łupy, funkcje z komendami | Świat gry |
| Resource pack | Tekstury, modele, dźwięki | Klient gry |

W naszym kursie będziemy tworzyć **pluginy**, ale warto znać pozostałe możliwości, aby nie wybierać niewłaściwego narzędzia.

## 5. Vanilla — oficjalny Minecraft

Vanilla oznacza podstawową, niemodyfikowaną wersję gry. Oficjalny serwer Java Edition udostępnia Mojang na stronie Minecraft.

Vanilla pozwala grać w trybie wieloosobowym, zarządzać światem, korzystać z komend, datapacków i innych wbudowanych mechanizmów. Nie posiada jednak systemu pluginów Bukkit/Spigot.

Jeżeli wrzucisz zwykły plugin Spigot do utworzonego samodzielnie katalogu plugins na serwerze Vanilla, nie zostanie on załadowany. Serwer nie zna tego formatu rozszerzeń ani potrzebnego API.

**Kiedy wybrać Vanilla?** Gdy chcesz uruchomić rozgrywkę zbliżoną do oficjalnej gry i wystarczają Ci jej wbudowane mechanizmy.

Źródło: [oficjalny serwer Minecraft Java Edition](https://www.minecraft.net/en-us/download/server).

## 6. Bukkit i CraftBukkit — skąd wzięły się pluginy?

Bukkit to historyczny projekt, który stworzył ważny fundament ekosystemu pluginów Minecraft. Nazwa Bukkit oznacza między innymi API, którego klasy nadal spotkamy w kodzie współczesnych pluginów.

CraftBukkit to implementacja serwera, która łączyła to API z kodem Minecrafta. Nie utożsamiaj Bukkit API z gotowym silnikiem serwera.

W kodzie zobaczymy w przyszłości nazwy pakietów rozpoczynające się od `org.bukkit`. Przykładowo:

- `org.bukkit.entity.Player` — interfejs reprezentujący gracza;
- `org.bukkit.World` — interfejs reprezentujący świat;
- `org.bukkit.plugin.java.JavaPlugin` — klasa bazowa typowego pluginu Bukkit.

Dzisiaj nie musisz zapamiętywać tych nazw. Warto tylko wiedzieć, dlaczego w pluginie Spigot lub Paper będziemy widzieć słowo Bukkit.

## 7. Spigot — nasza pierwsza platforma

Spigot wyrósł z ekosystemu Bukkit/CraftBukkit. Udostępnia wspólne mechanizmy pluginów, dodatkowe możliwości API oraz zmiany dotyczące działania i konfiguracji serwera.

Typowy plugin Spigot może reagować na wejście gracza, dodawać komendy, teleportować graczy, obsługiwać ekwipunki i zapisywać konfigurację.

Spigot API to zależność programistyczna, z której będziemy korzystać w pierwszej części kursu. W Gradle spotkamy artefakt:

```text
org.spigotmc:spigot-api
```

W kolejnej lekcji dodamy konkretną wersję tej zależności do projektu. Nie potrzebujemy jej dzisiaj pobierać ani tworzyć konfiguracji.

Do przygotowania serwera Spigot służy oficjalne narzędzie BuildTools. Jego obsługę i wybór wersji omówimy, kiedy będziemy przygotowywać serwer testowy.

**Kiedy wybrać Spigot API?** Gdy potrzebujesz wspólnego fundamentu pluginów Bukkit/Spigot i chcesz mieć możliwość testowania tej samej funkcjonalności na zgodnych platformach.

Źródła: [SpigotMC](https://www.spigotmc.org/), [BuildTools](https://www.spigotmc.org/wiki/buildtools/), [Spigot API — dokumentacja klas](https://hub.spigotmc.org/javadocs/spigot/).

## 8. Paper — dodatkowe możliwości

Paper jest projektem wywodzącym się ze Spigot. Rozwija własne rozwiązania dotyczące wydajności, konfiguracji i API.

Paper obsługuje wiele pluginów korzystających ze wspólnego API Bukkit/Spigot. Oferuje również dodatkowe zdarzenia, funkcje oraz integrację z nowoczesnym systemem komunikatów Adventure.

Przykład: jeśli potrzebujesz prostej komendy teleportującej gracza do wcześniej zapisanej pozycji, często wystarczy Spigot API. Jeśli potrzebujesz funkcji dostępnej wyłącznie w Paper, wybierasz Paper API i świadomie ograniczasz zakres kompatybilności.

Zależność Paper API ma inny identyfikator:

```text
io.papermc.paper:paper-api
```

Nie zmieniamy jej tylko dlatego, że Paper jest nowszym lub bardziej rozbudowanym projektem. Wybieramy zależność odpowiednią do możliwości, których potrzebujemy.

**Kiedy wybrać Paper?** Gdy zależy Ci na jego funkcjach serwerowych i API, a docelowym środowiskiem jest Paper lub zgodna platforma.

Źródła: [PaperMC — Paper](https://papermc.io/software/paper/), [konfiguracja projektu Paper](https://docs.papermc.io/paper/dev/project-setup/).

## 9. Purpur — większa kontrola nad rozgrywką

Purpur jest projektem bazującym na Paper. Rozszerza możliwości konfiguracji zachowania gry i udostępnia własne dodatki do API.

Administrator może wybrać Purpur ze względu na dostępne ustawienia mechanik, których nie chce realizować osobnym pluginem.

Jeżeli Twój plugin korzysta tylko ze wspólnego API Spigot lub Paper, może działać również na odpowiedniej wersji Purpur. Nadal trzeba to sprawdzić. Jeżeli użyjesz funkcji dostępnej tylko w Purpur API, nie zakładaj, że zwykły Paper ją posiada.

**Kiedy wybrać Purpur?** Gdy potrzebujesz większej kontroli nad zachowaniem rozgrywki i ustawieniami oferowanymi przez ten projekt.

Źródło: [dokumentacja Purpur](https://purpurmc.org/docs/purpur/).

## 10. Folia — inny model wykonywania zadań

Folia to projekt rozwijany na bazie Paper. Najważniejsza różnica dotyczy sposobu przetwarzania świata.

W tradycyjnym modelu Spigot/Paper wiele operacji dotyczących świata wykonuje się na głównym wątku serwera. Wątek można na razie rozumieć jako strumień wykonywania instrukcji. Te serwery korzystają również z innych wątków do wybranych zadań — nie oznacza to, że wszystko działa na jednym wątku.

Folia może przetwarzać niezależne regiony świata równolegle. Regiony są tworzone i zmieniane dynamicznie. Nie należy traktować ich jako stałej siatki równych obszarów.

```text
Tradycyjny model (uproszczenie):

Główny wątek:   [obszar A] [obszar B] [obszar C]

Model regionalny Folia (uproszczenie):

Wykonanie 1:    [region A]
Wykonanie 2:    [region B]
Wykonanie 3:    [region C]
```

Równoległe wykonywanie pracy może przynieść korzyści w odpowiednich warunkach, ale wymaga od pluginów przestrzegania dodatkowych reguł dostępu do świata i obiektów.

Przykład: plugin ma teleportować gracza. Musi wykonać operację we właściwym kontekście, zamiast zakładać, że dowolny wątek może bezpiecznie zmieniać wszystkie elementy świata.

Nie wystarczy zadeklarować w metadanych `folia-supported: true`. Taka deklaracja informuje o deklarowanym wsparciu, lecz nie naprawia kodu.

Do Folia wrócimy dopiero w lekcji 29, gdy poznamy schedulery i współbieżność.

**Kiedy wybrać Folia?** Gdy jej model regionalny odpowiada potrzebom serwera i wszystkie wymagane pluginy są odpowiednio dostosowane i przetestowane. Nie jest to automatyczny sposób przyspieszenia każdego serwera.

Źródła: [Folia](https://docs.papermc.io/folia/), [wsparcie Paper i Folia](https://docs.papermc.io/paper/dev/folia-support/).

## 11. Jak rozumieć związki pomiędzy tymi platformami?

Poniższy schemat przedstawia historyczne powiązania i kierunki rozwoju. Nie jest gwarancją zgodności każdego wydania.

```text
Minecraft Java Edition (oficjalny serwer)
            |
       CraftBukkit  <--- Bukkit API
            |
          Spigot    <--- Spigot API
            |
          Paper     <--- Paper API
           / \
      Purpur  Folia
```

W praktyce nowoczesne projekty mogą zmieniać sposób implementacji, budowania i przechowywania świata. Schemat nie oznacza, że każdy projekt zawiera aktualną wersję kodu projektu poprzedzającego go, ani że można bez przygotowania przenieść dane między dowolnymi serwerami.

Dla programisty najważniejszy jest zakres API, sposób ładowania pluginu i rzeczywiste zachowanie wybranej wersji serwera.

## 12. Fabric, Forge i NeoForge — inna droga rozszerzania gry

Fabric udostępnia loader modów. Fabric API to osobny zestaw pomocniczych API wykorzystywany przez wiele modów. Loader i Fabric API nie są tym samym; nie każdy mod wymaga tej dodatkowej biblioteki.

Forge to ekosystem narzędzi i API do tworzenia oraz uruchamiania modów. NeoForge wywodzi się z Forge i rozwija się jako odrębny projekt. Mod przygotowany dla jednej platformy nie musi być zgodny z drugą.

Wyobraź sobie, że chcesz dodać do gry całkowicie nowy blok maszyny, jej własny ekran oraz specjalne zachowanie po stronie klienta. Mod może być odpowiedniejszy niż klasyczny plugin.

Jeśli natomiast chcesz dodać komendę do ustawiania domu na serwerze, zazwyczaj wystarczy zwykły plugin.

Nie wrzucamy standardowego pluginu Bukkit do katalogu `mods/` i nie oczekujemy, że Fabric, Forge lub NeoForge go załadują. Istnieją projekty hybrydowe łączące różne mechanizmy, ale mają własne ograniczenia i nie stanowią podstawy naszego kursu.

Źródła: [Fabric](https://docs.fabricmc.net/), [Forge](https://docs.minecraftforge.net/en/latest/gettingstarted/), [NeoForge](https://docs.neoforged.net/docs/gettingstarted/).

## 13. Velocity i BungeeCord — czym jest proxy?

Wyobraź sobie sieć Minecraft składającą się z lobby, serwera Survival i serwera Creative.

Zamiast podawać graczom trzy adresy, można wykorzystać **proxy**. Gracz łączy się z proxy, a ono pośredniczy w połączeniu z wybranym serwerem gry.

```text
                     +-----------------+
Klient Minecraft -->| Velocity        |
                     | albo BungeeCord |
                     +--------+--------+
                              |
               +--------------+--------------+
               |              |              |
            Lobby          Survival       Creative
            (Paper)        (Paper)        (Spigot)
```

To przykład organizacji sieci, nie instrukcja jej konfiguracji.

BungeeCord i Velocity są samodzielnymi programami proxy. Posiadają własne mechanizmy rozszerzeń i API. Nie są serwerami, które wykonują rozgrywkę w świecie Survival.

Plugin proxy może np. zarządzać przechodzeniem pomiędzy serwerami, obsługiwać zdarzenia związane z połączeniem albo realizować funkcję ogólnosieciową.

Jeśli chcesz zmienić blok w świecie, potrzebujesz kodu na odpowiednim serwerze gry. Sam plugin proxy nie uzyska przez swoje API takiego samego dostępu do świata jak plugin Bukkit.

Istnieją sposoby komunikacji pomiędzy proxy i serwerami gry, ale nie będziemy ich teraz implementować. W rzeczywistej sieci należy również zadbać o właściwe zabezpieczenie połączeń z serwerami zaplecza.

**Kiedy wybrać proxy?** Gdy chcesz połączyć kilka serwerów w sieć. Nie jest ono potrzebne do stworzenia pierwszego pluginu na pojedynczym Spigot.

Źródła: [Velocity](https://docs.papermc.io/velocity/), [BungeeCord — FAQ](https://www.spigotmc.org/wiki/bungeecord-faq/).

## 14. Porównanie platform

| Platforma | Główna rola | Rozszerzenia |
|---|---|---|
| Vanilla | Oficjalny serwer gry | Wbudowane mechanizmy, datapacki |
| Bukkit / CraftBukkit | Historyczny fundament API / implementacja serwera | Pluginy Bukkit |
| Spigot | Serwer świata gry | Pluginy Bukkit/Spigot |
| Paper | Serwer świata gry z rozszerzonym API | Pluginy Bukkit/Spigot oraz Paper |
| Purpur | Serwer oparty na Paper, rozbudowana konfiguracja | Zgodne pluginy Paper/Spigot i Purpur |
| Folia | Serwer z regionalnym modelem współbieżności | Pluginy dostosowane do Folia |
| Fabric | Ekosystem loadera modów | Mody Fabric |
| Forge | Ekosystem modów | Mody Forge |
| NeoForge | Odrębny ekosystem modów wywodzący się z Forge | Mody NeoForge |
| BungeeCord | Proxy | Pluginy BungeeCord |
| Velocity | Proxy | Pluginy Velocity |

To zestawienie dotyczy typowego zastosowania, a nie każdej możliwej integracji.

## 15. Kompatybilność — dlaczego ten sam JAR nie działa wszędzie?

Załóżmy, że stworzyłaś plugin Powitanie, który wysyła wiadomość do gracza. Wykorzystujesz wyłącznie metody dostępne w Spigot API.

Taki plugin może działać również na Paper i Purpur, jeśli wersje, zależności i zachowanie API są zgodne. Sam fakt, że działa na Spigot, nie daje jednak gwarancji zgodności ze wszystkimi wydaniami Paper.

Z kolei plugin napisany z użyciem metody dostępnej wyłącznie w Paper API może nie działać na Spigot. Zmiana nazwy pliku nie doda brakującej metody do serwera.

| Plugin korzysta z... | Spigot | Paper | Purpur | Folia |
|---|---|---|---|---|
| Wspólnego API Bukkit/Spigot | Docelowo tak | Możliwe | Możliwe | Wymaga dostosowania i testów |
| Dodatków wyłącznie z Paper API | Nie, jeśli ich wymaga | Docelowo tak | Możliwe | Wymaga dostosowania i testów |
| Dodatków wyłącznie z Purpur API | Nie | Nie, jeśli ich wymaga | Docelowo tak | Nie zakładamy zgodności |

„Docelowo tak” oznacza właściwą platformę, nie gwarancję działania dowolnego pliku. Zawsze obowiązują dodatkowe wymagania.

Przed rozpoczęciem projektu ustalamy:

1. **Platformę i API** — jakie klasy i metody są dostępne?
2. **Wersję Minecrafta i serwera** — czy środowisko obsługuje potrzebne funkcje?
3. **Wersję JVM i docelową wersję kodu bajtowego** — czy serwer potrafi uruchomić nasze klasy?
4. **Biblioteki uruchomieniowe** — czy serwer lub plugin zapewnia wszystkie potrzebne klasy, w tym Kotlin runtime?
5. **Format metadanych i model wykonania** — czy serwer potrafi załadować plugin i czy kod przestrzega jego zasad?

Przykładowo kod skompilowany z docelową wersją JVM 25 nie uruchomi się na JVM 21. Samo posiadanie JDK 25 na komputerze programisty nie wymusza jednak budowania kodu dla JVM 25. Docelową wersję można odpowiednio skonfigurować.

Według aktualnej dokumentacji Paper (sprawdzonej 11 grudnia 2026) wydania 26.1 i nowsze w obecnie opisanym zakresie wymagają Java 25; dla starszych wydań wymagania są inne. W lekcji 15 i 16 zweryfikujemy oddzielnie wymagania wybranej wersji Spigot, Kotlin i Gradle. Nie zakładamy, że wymagania Paper obowiązują wszystkie platformy.

Źródło: [Paper — wymagania środowiska](https://docs.papermc.io/paper/getting-started/#requirements).

## 16. Dwa pliki, których nazwy warto rozpoznawać

Typowy plugin Bukkit/Spigot zawiera plik `plugin.yml`. Jest to opis pluginu, dzięki któremu serwer może m.in. poznać jego nazwę, wersję i klasę główną.

Paper potrafi obsługiwać klasyczne pluginy z plugin.yml. Udostępnia także osobny mechanizm ładowania pluginów z `paper-plugin.yml`.

**Nie każdy plugin korzystający z Paper API potrzebuje paper-plugin.yml.** Można używać Paper API z klasycznym formatem plugin.yml. Wybór formatu metadanych i wybór API to dwie powiązane, ale różne decyzje.

Pole `api-version` informuje serwer o docelowej wersji API. Nie jest numerem JVM, wersją Kotlina ani deklaracją zgodności ze wszystkimi serwerami. Serwer może odmówić załadowania pluginu deklarującego wersję wyższą niż obsługiwana.

W naszej ścieżce Spigot będziemy używać plugin.yml. Dokładne znaczenie pól omówimy po utworzeniu projektu.

Źródła: [plugin.yml](https://docs.papermc.io/paper/dev/plugin-yml/), [Paper plugins](https://docs.papermc.io/paper/reference/paper-plugins/).

## 17. Dlaczego w kursie zaczynamy od Spigot API?

Nie dlatego, że Spigot jest najlepszą platformą do każdego zastosowania. Chodzi o kolejność nauki.

Najpierw poznamy wspólne fundamenty:

- cykl życia pluginu;
- zdarzenia i graczy;
- komendy i uprawnienia;
- konfigurację i zapis danych;
- światy, przedmioty i teleportację.

Następnie w lekcji 25 przejdziemy na Paper API i świadomie wykorzystamy jego dodatkowe możliwości. Dzięki temu łatwiej będzie Ci rozpoznać, które fragmenty kodu są wspólne dla kilku platform, a które wiążą projekt z konkretnym serwerem.

Nie będziemy pisać tego samego pluginu od zera tylko po to, aby zmienić platformę. Będziemy uczyć się dostosowywania i rozwijania istniejącego kodu.

## 18. Ćwiczenia — dobierz właściwe narzędzie

Dzisiaj nie piszemy kodu. Wykonaj zadania w notatniku, uzasadniając wybór. W niektórych sytuacjach istnieje kilka poprawnych rozwiązań. Ważne, żeby pasowały do wymagań.

### Zadanie 1 — Podstawy (łatwe)

Wyjaśnij różnicę między klientem Minecraft, silnikiem serwera i API. Czy Paper API samo w sobie jest działającym serwerem?

### Zadanie 2 — Powitanie (łatwe)

Chcesz wysyłać wiadomość powitalną po dołączeniu gracza do serwera. Gracze mają korzystać ze zwykłego klienta Minecraft. Wybierz platformę i API.

### Zadanie 3 — Nowa maszyna (łatwe)

Chcesz dodać całkowicie nowy blok maszyny z własnym ekranem i logiką po stronie klienta. Czy zwykły plugin Spigot będzie wystarczający?

### Zadanie 4 — Zmiana platformy (średnie)

Twój plugin używa metody dostępnej wyłącznie w Paper API. Administrator chce uruchomić go na Spigot. Czy zmiana rozszerzenia lub nazwy JAR-a rozwiąże problem? Co możesz zrobić?

### Zadanie 5 — Sieć serwerów (średnie)

Masz lobby, Survival i Creative. Gracz powinien łączyć się z jednym adresem i móc przechodzić między serwerami. Co zastosujesz? Gdzie powinien działać plugin zmieniający bloki świata Survival?

### Zadanie 6 — Folia (średnie)

Plugin działa na Paper. Autor dodał deklarację folia-supported: true, ale nie sprawdził dostępu do świata ani wykonywania zadań. Czy możesz uznać go za bezpiecznie kompatybilny z Folia?

### Zadanie 7 — Wersje (średnie)

Serwer działa na JVM 21, a plugin został skompilowany z docelową wersją JVM 25. Czy samo zmniejszenie api-version w plugin.yml umożliwi jego uruchomienie? Wyjaśnij.

### Zadanie 8 — Karta przyszłego pluginu (zaliczeniowe)

Planujesz plugin **Powitanie**, który:

- działa na pojedynczym serwerze;
- wysyła wiadomość po wejściu gracza;
- nie wymaga instalowania moda przez gracza;
- w przyszłości ma być testowany także na Paper.

Przygotuj krótką kartę projektu. Uzupełnij:

| Pole | Twoja decyzja |
|---|---|
| Nazwa pluginu | |
| Typ rozszerzenia | |
| Pierwsza platforma testowa | |
| Docelowe API na początku | |
| Format metadanych | |
| Czy potrzebujemy proxy? | |
| Czy potrzebujemy moda klienta? | |
| Co sprawdzimy przed budowaniem? | |
| Na jakich platformach sprawdzimy zgodność? | |

Nie ustalaj dziś konkretnej wersji zależności ani JDK na podstawie zgadywania. Ustalimy je w kolejnej lekcji. Na razie zapisz, które informacje trzeba zweryfikować.

## 19. Mini-test

1. Co oznacza skrót API?
2. Czy oficjalny Vanilla obsługuje standardowe pluginy Spigot?
3. Czym różnią się Bukkit API i CraftBukkit?
4. Czy plugin korzystający z Paper API zawsze wymaga paper-plugin.yml?
5. Który projekt rozszerza Paper przede wszystkim o dodatkową konfigurację rozgrywki?
6. Co wyróżnia model wykonywania zadań Folia?
7. Czy każdy mod musi być zainstalowany na kliencie i serwerze?
8. Do czego służą Velocity i BungeeCord?
9. Czy identyczne rozszerzenie .jar gwarantuje zgodność dwóch pluginów?
10. Dlaczego zaczynamy naukę od Spigot API?

## 20. Podsumowanie

Od teraz, zanim napiszesz pierwszą linię kodu pluginu, zastanów się, gdzie ma działać i z jakich możliwości musi korzystać.

Nie musisz znać na pamięć historii wszystkich projektów ani wszystkich ich funkcji. Powinnaś jednak odróżniać serwer świata gry od proxy, plugin od moda, a API od samego serwera.

Na kolejnym spotkaniu wybierzemy środowisko do praktyki i przygotujemy nasz pierwszy projekt pluginu. Wszystkie narzędzia poznamy na jego przykładzie, zamiast tworzyć kolejną niezwiązaną z Minecraftem aplikację.

---

## 21. Odpowiedzi i przykładowe rozwiązania

### Zadanie 1 — podstawy

Klient wyświetla grę i komunikuje się z serwerem. Silnik serwerowy wykonuje logikę świata i obsługuje graczy. API udostępnia programiście sposób współpracy z serwerem. Paper API nie jest gotowym serwerem.

### Zadanie 2 — powitanie

Wystarczy typowy plugin wykorzystujący wspólne API Bukkit/Spigot. Możemy zacząć od Spigot API i później sprawdzić zgodność z Paper. Nie potrzebujemy moda po stronie klienta. Bez wymagania pluginu możliwe byłyby też inne podejścia z użyciem mechanizmów gry.

### Zadanie 3 — nowa maszyna

Wybieramy ekosystem modów, np. Fabric, Forge albo NeoForge, zgodnie z wymaganiami projektu. Własny ekran i logika klienta mogą wymagać modyfikacji po stronie klienta. Plugin sam nie zapewnia dowolnych nowych możliwości zwykłego klienta.

### Zadanie 4 — zmiana platformy

Nazwa JAR-a nie zmienia jego kodu. Możemy zastąpić daną funkcję odpowiednikiem ze wspólnego API, przygotować osobną implementację dla Spigot albo określić Paper jako wymaganą platformę. Każdy wariant trzeba przetestować.

### Zadanie 5 — sieć serwerów

Velocity lub BungeeCord mogą pełnić rolę proxy. Kod zmieniający bloki powinien działać na odpowiednim serwerze Survival. Ewentualna komunikacja między pluginami wymaga osobnego mechanizmu.

### Zadanie 6 — Folia

Nie. Deklaracja wsparcia nie zmienia zasad wykonywania kodu. Plugin wymaga sprawdzenia i ewentualnego dostosowania schedulerów, dostępu do świata oraz współbieżności.

### Zadanie 7 — wersje

Nie. JVM 21 nie wykona kodu bajtowego przeznaczonego dla JVM 25. Trzeba użyć odpowiedniego środowiska uruchomieniowego lub przebudować plugin dla niższego celu JVM, o ile API i zależności na to pozwalają. Pole api-version dotyczy osobnej kwestii.

### Zadanie 8 — karta projektu

| Pole | Przykładowa decyzja |
|---|---|
| Nazwa pluginu | Powitanie |
| Typ rozszerzenia | Plugin serwera gry |
| Pierwsza platforma testowa | Spigot |
| Docelowe API na początku | Spigot API |
| Format metadanych | plugin.yml |
| Czy potrzebujemy proxy? | Nie |
| Czy potrzebujemy moda klienta? | Nie |
| Co sprawdzimy przed budowaniem? | Wersję Minecrafta, Spigot API, JDK, docelową JVM, Kotlin runtime, Gradle i kompatybilność kreatora |
| Na jakich platformach sprawdzimy zgodność? | Najpierw Spigot, później Paper na dobranych wersjach |

### Mini-test — odpowiedzi

1. Application Programming Interface — interfejs programistyczny aplikacji.
2. Nie.
3. Bukkit API określa dostępne operacje; CraftBukkit jest implementacją serwera.
4. Nie. Klasyczny plugin.yml jest również obsługiwany przez Paper.
5. Purpur.
6. Równoległe wykonywanie pracy niezależnych regionów i związane z tym reguły dostępu do danych.
7. Nie. Zależy to od funkcji moda.
8. Do pośredniczenia w połączeniach z serwerami i obsługi sieci serwerów.
9. Nie. JAR jest formatem archiwum, a nie deklaracją zgodności platform.
10. Żeby poznać wspólny fundament pluginów, zanim zaczniemy korzystać z dodatkowego API Paper.

---

**Następna: Poziom III — Lekcja 2 (15) — Przygotowanie IDE do pisania pluginów Minecraft.**

Zainstalujemy rozszerzenie Minecraft Development, utworzymy projekt Spigot w Kotlinie, omówimy wygenerowane pliki i Gradle, zbudujemy szablon JAR oraz przygotujemy repozytorium Git. Dopiero w lekcji 16 samodzielnie napiszemy i uruchomimy pierwszy plugin na serwerze testowym.
