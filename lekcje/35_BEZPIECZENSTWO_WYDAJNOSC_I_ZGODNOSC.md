# Poziom VI — Lekcja 4 (35) — Bezpieczeństwo, wydajność i zgodność platform

**Poziom:** VI — Jakość, utrzymanie i publikacja  
**Lekcja:** 4 z 5 w Poziomie VI (35 z 36 w całym kursie)  
**Temat:** Uprawnienia, walidacja, limit prób, pamięć, pomiary, logi i wsparcie platform  
**Czas:** 2 spotkania po 60–90 minut  
**Potrzebujesz:** IntelliJ IDEA, JDK 21, Wrapper Gradle 9.3.0, internet przy pierwszym uruchomieniu, odizolowany Paper 1.21.11 i SimpleWarpX 1.9.0 oraz Git, PowerShell na Windows lub Bash na Linuksie i konto GitHub do próby CI  
**Wymagana wiedza:** Gradle, GitHub Actions, Shadow, kontrola JAR, wersja, changelog i wydanie

**Cel lekcji.** Wprowadzisz limit prób, sprawdzisz jego granice i opiszesz zakres wsparcia na podstawie pomiarów.

## 1. Kiedy jedna komenda wywołuje tysiąc odpowiedzi

Ola pomyliła nazwę portu i dwa razy szybko nacisnęła klawisz wysyłania. W tym samym czasie inny gracz ma źle ustawiony skrót klawiszowy. Jego klient powtarza próbę co chwilę. Każda próba osobno jest poprawnie obsługiwana, ale cały serwer zaczyna zajmować się tą samą czynnością.

Pytanie brzmi, ile pracy wykonujemy, zanim rozpoznamy powtórzenie. Czy zdążyliśmy już odczytać bloki świata? Czy zapytaliśmy inne pluginy? Czy zapisaliśmy długą wiadomość do logu? Ograniczenie wstawione na samym końcu może ochronić gracza przed podróżą, a pozostawić większość kosztu.

Ustalimy prostą zasadę. Pierwszą próbę obsługujemy od razu. Kolejną dopuszczamy najwcześniej po dwóch sekundach od ostatniej przyjętej próby tego samego konta w tej sesji. Nawet literówka zużywa próbę. Odrzucone powtórzenie nie przesuwa terminu.

## 2. Granica, którą da się zmierzyć

Narysuj oś czasu. Ola wydaje komendę w chwili zero. Drugi raz próbuje po tysiącu dziewięciuset dziewięćdziesięciu dziewięciu milisekundach. Brakuje jednej milisekundy, więc otrzymuje odmowę. Dokładnie po dwóch tysiącach próbuje znowu. Tym razem ją przepuszczamy.

Co by było, gdybyśmy przy odmowie zapisali czas ponownej próby? Trzecia próba nastąpiłaby zaledwie milisekundę po ostatnim wpisie. Osoba naciskająca przycisk co sekundę mogłaby w ten sposób bez końca odkładać swój termin. To inna reguła niż ta, którą przed chwilą obiecaliśmy.

Do pomiaru odstępu użyjemy źródła czasu monotonicznego. Interesuje nas różnica między odczytami. Nie potrzebujemy daty w kalendarzu. W teście sami przesuniemy zegar z zera na wybraną wartość. Dzięki temu próba nie musi trwać dwóch prawdziwych sekund i nie zależy od obciążenia komputera.

### Zatrzymaj się przy wyniku

Najpierw zapisz przewidywany wynik. Uruchom program i porównaj go z notatką.

```kotlin-run
fun main() {
    var last: Long? = null
    for (now in listOf(0L, 1999L, 2000L)) {
        val previous = last
        val ok = previous == null || now - previous >= 2000L
        if (ok) last = now
        println(ok)
    }
}
```

Wynik `true, false, true`. Zmień `>=` na `>` i wyjaśnij ostatnią odmowę. W projekcie używamy odwrotnego warunku odrzucenia `< 2000L`.

## 3. Kto może co zrobić?

Ograniczenie częstotliwości nie zastępuje uprawnień. Zwykła osoba może podróżować. Operator może tworzyć, usuwać i diagnozować punkty. Prawo do ponownego odczytu ustawień ma osobną nazwę. Przy sprawdzaniu użyj zwykłego konta, bo konto operatora może zamaskować brak kontroli.

Zacznij od ręcznego wpisania pełnej komendy bez korzystania z podpowiedzi. Ukrycie nazwy w menu poprawia wygodę, ale dopiero sprawdzenie uprawnienia przy wykonaniu chroni operację. Sprawdź też, co się stanie, kiedy gracz straci uprawnienie podczas odliczania.

Pomyśl o danych, które po sobie zostawiasz. Do odmierzania czasu wystarczy identyfikator i liczba. Trzymanie obiektu gracza utrudnia zwolnienie pamięci. Przy wyjściu usuń wpis, a przy wyłączeniu wyczyść cały rejestr. W zamian świadomie dopuszczasz nową próbę od razu po ponownym wejściu. Ochrona obejmująca wiele sesji wymagałaby innej reguły wygasania.

## 4. Jak odpowiedzieć na pytanie o wydajność?

Przygotuj dwie kopie tego samego środowiska i ten sam zestaw nazw. Najpierw zmierz czas obsługi tików przy spokojnej grze. Następnie powtórz krótki, ustalony zestaw prób ręcznych. Zapisz liczbę wywołań kosztownej części i czas trwania tików. Oddziel rozgrzewanie serwera od właściwego pomiaru.

Jeśli w drugiej próbie świat dopiero się generował, nie przypisuj całej różnicy nowemu ograniczeniu. Jeśli spadła liczba sprawdzeń podłoża, a czas tików pozostał podobny, zapisz dokładnie taki wynik. Przy niewielkim obciążeniu możesz nie dostrzec różnicy w czasie. Nadal masz informację o liczbie wykonanych operacji.

Przy zgłoszeniu od administratora poproś o wersję pluginu, dokładny build silnika, kroki odtworzenia i krótki fragment logu po usunięciu prywatnych danych. Nie potrzebujesz jego hasła do bazy. Jeżeli problem występuje wyłącznie na innym silniku, zanotuj to oddzielnie. Pomyślny start jednej wersji nie jest jeszcze obietnicą wsparcia całej rodziny serwerów.

## Warsztat w SimpleWarpX 1.9.0

W `WarpService` utwórz jedną instancję na usługę. Utworzenie jej wewnątrz `go` wyzerowałoby historię przy każdej komendzie. `WarpCommand` sprawdza uprawnienie, typ nadawcy i liczbę argumentów. Dopiero następnie trafiamy tutaj.

```kotlin
private val gate = Gate { System.nanoTime() / 1_000_000L }

fun go(player: Player, raw: String) {
    if (!gate.admit(player.uniqueId.toString())) {
        player.sendMessage("Zaczekaj dwie sekundy między próbami.")
        return
    }
    // Dalej walidacja nazwy i sprawdzenie celu.
}
```

`WarpListener.onQuit` wywołuje `service.forget`, a `stop` czyści rejestr. Limit dotyczy tylko `go`. Gracz nadal może przerwać odliczanie. Dopuszczenie przez Gate nie usuwa drugiej ochrony przed dwiema podróżami naraz. Komunikaty odmowy wciąż generują ruch. W razie potrzeby ogranicz je oddzielnie.

| Platforma | Decyzja dla tej wersji | Dowód wymagany przed obietnicą |
|---|---|---|
| Spigot | Poza zakresem | Osobny adapter dla zdarzeń i komend Paper |
| Paper 1.21.11 | Cel projektu | Rozruch, SQL, restart, odmowy i ruch na podanym buildzie |
| Purpur | Do osobnych prób | Powtórzenie karty z odnotowaniem ustawień |
| Folia | Brak deklaracji | Przebudowa własności stanu i testy między regionami |

**Pomiary.** Na kopii testowej porównaj wersje 1.8.2 oraz 1.9.0. Zapisz liczbę graczy, czas obserwacji, liczbę prób, wejść do `safeTarget` i czas tików w milisekundach. Użyj profilera serwera, a do dokładnej liczby wywołań tymczasowego licznika. Raportuj jeden zbiorczy wynik. Nie loguj każdego ruchu ani adresu JDBC. Sprawdź, czy stary `config.yml` nie zawiera danych, których nie wolno dołączać do zgłoszenia.

### Gate.kt

Zegar to zależność. Mapa jest używana na głównym wątku Paper. Dwa jednoczesne wywołania na Folii nie miałyby tu gwarancji atomowości.

Plik `domain/src/main/kotlin/pl/nauka/simplewarpx/Gate.kt`

```kotlin
package pl.nauka.simplewarpx

class Gate(private val clockMs: () -> Long) {
    private val last = mutableMapOf<String, Long>()
    fun admit(id: String): Boolean {
        val now = clockMs()
        val previous = last[id]
        if (previous != null && now - previous < 2000L) return false
        last[id] = now
        return true
    }
    fun forget(id: String) { last.remove(id) }
    fun clear() = last.clear()
}
```

### GateTest.kt

Odczytaj osobno próby a i b. Sprawdź, co test wykrywa po usunięciu forget.

Plik `dotest/src/test/kotlin/pl/nauka/simplewarpx/GateTest.kt`

```kotlin
package pl.nauka.simplewarpx

import kotlin.test.*

class GateTest {
    @Test fun boundaryAndCleanup() {
        var t = 0L
        val gate = Gate { t }
        assertTrue(gate.admit("a"))
        t = 1999
        assertFalse(gate.admit("a"))
        assertTrue(gate.admit("b"))
        t = 2000
        assertTrue(gate.admit("a"))
        gate.forget("a")
        assertTrue(gate.admit("a"))
        gate.clear()
        assertTrue(gate.admit("b"))
    }
}
```

## Uruchomienie i próba odbiorowa

1. Rozpakuj projekt do nowego katalogu. Otwórz w nim PowerShell i wykonaj `.\gradlew.bat clean build`. Na Linuksie użyj `./gradlew clean build`. Przy błędzie zatrzymaj się na pierwszym nieudanym zadaniu i odczytaj jego przyczynę.
2. Zatrzymaj serwer testowy, skopiuj katalog danych i poprzedni JAR poza `plugins`. Zostaw w `plugins` tylko jedną wersję SimpleWarpX, plik `build/libs/SimpleWarpX-1.9.0-all.jar`. Uruchom serwer i poczekaj na log gotowości.
3. Jeżeli potrzebujesz punktu, stań na kamieniu z dwoma blokami powietrza nad nim i jako operator użyj `/swx set rynek`. Zaczekaj na potwierdzenie zapisu. Podczas prób trzymaj docelowy chunk załadowany.
4. Wyślij /swx go brak dwa razy w ciągu sekundy. Druga próba ma zostać ograniczona. Sprawdź niezależność drugiego gracza, ponowne wejście i GateTest. Przy zgłoszeniu podaj build, czas, kroki, oczekiwanie i zanonimizowany log.

Zapisz konkretny build serwera, użyte konto, wynik i jeden dowód. Jeśli czegoś nie uruchomiłaś, wpisz „nie sprawdzono”.

## Zadania do samodzielnego wykonania

1. Porównaj 1999 i 2000 milisekund.
2. Zaprojektuj niezależną próbę drugiego gracza.
3. Wyjaśnij wpływ odmowy na czas.
4. Wskaż dwa miejsca sprzątania.
5. Sprawdź ochronę diag bez podpowiedzi.
6. Zanonimizuj zgłoszenie problemu SQL.
7. Oceń twierdzenie o wsparciu Folii po zmianie mapy.
8. Napisz limit dla dwóch kont i sprawdź odmowę bez wydłużenia okna.

## Mini-test

1. Co mierzymy zegarem monotonicznym?
2. Czy literówka zużywa próbę?
3. Czy limit obejmuje cancel?
4. Dlaczego UUID zamiast Player?
5. Czy połączenie ponowne zeruje limit?
6. Czy sam brak podpowiedzi zabezpiecza komendę?
7. Co oznacza MSPT?
8. Czy log powinien zawierać hasło?

## Odpowiedzi i przykładowe rozwiązania

### Ćwiczenia

1. Pierwsza różnica jest za mała, druga spełnia próg.
2. Po próbie Oli w chwili 0 dopuść port dla innego UUID w chwili 1.
3. Odmowa wraca przed wpisem do mapy, więc próg pozostaje bez zmian.
4. Wyjście gracza usuwa jego wpis, wyłączenie czyści mapę.
5. Ręcznie wpisz pełną komendę jako konto z use bez manage. Oczekuj odmowy.
6. Zostaw typ błędu, sterownik, wersję i kroki. Usuń dane logowania, adres i identyfikatory użytkowników.
7. Równoległa mapa nie rozwiązuje sekwencji odczyt i zapis ani własności bloków.
8. Przechowuj ostatnią przyjętą chwilę oddzielnie dla każdego klucza.

### Uruchamialne rozwiązanie zadania 8


```kotlin-run
fun main() {
    val last = mutableMapOf<String, Long>()
    fun admit(id: String, t: Long): Boolean {
        val before = last[id]
        if (before != null && t - before < 2000) return false
        last[id] = t
        return true
    }
    check(admit("a", 0))
    check(admit("b", 1))
    check(!admit("a", 1999))
    println(admit("a", 2000))
}
```

### Mini-test

1. Upływ czasu.
2. Tak, jeżeli trafia do go.
3. Nie.
4. Wystarczy identyfikator i nie przechowujemy obiektu sesji.
5. Tak.
6. Nie.
7. Czas przetwarzania tiku w milisekundach.
8. Nie. Jeśli już je ujawnił, ogranicz dostęp i zmień sekret.

## Podsumowanie

Umiesz już określić granice ochrony, pamięci i wsparcia. W projekcie końcowym sama ustalisz warunki przyjęcia nowej funkcji.

## Dokumentacja

- <https://docs.papermc.io/paper/profiling/>
- <https://docs.papermc.io/paper/dev/folia-support/>
