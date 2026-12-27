# Poziom V — Lekcja 6 (30) — Integracje i rozszerzalność

**Poziom:** V — Przejście na Paper i bardziej zaawansowane pluginy  
**Lekcja:** 6 z 7 w Poziomie V (30 z 36 w całym kursie)  
**Temat:** Zależności opcjonalne, usługi, własne zdarzenia i anulowanie  
**Czas:** 2 spotkania po 60–90 minut  
**Potrzebujesz:** IntelliJ IDEA, JDK 21, Wrapper Gradle 9.3.0, internet przy pierwszym uruchomieniu, odizolowany Paper 1.21.11 i SimpleWarpX 1.6.0  
**Wymagana wiedza:** Własność regionu i encji, planowanie zadań, korutyny i anulowanie

**Cel lekcji.** Podłączysz słuchacz remontu i rozróżnisz brak dostawcy, odmowę usługi oraz anulowanie zdarzenia.

## 1. Most w remoncie

Na rynku trwa budowa. Administrator chce na godzinę zamknąć wejście przez warp, a po zakończeniu prac otworzyć je bez odtwarzania współrzędnych. Usunięcie punktu odpada. Rynek ma być nadal widoczny na liście, żeby gracze wiedzieli, że wróci.

Za chwilę odzywa się druga osoba. Na jej serwerze dostęp do portu zależy od trwającej rundy turnieju. Początek rundy zna plugin obsługujący zawody. Czy teraz musisz dopisywać do SimpleWarpX całą obsługę turnieju?

Poszukaj najmniejszego pytania, na które wystarczy uzyskać odpowiedź. Mamy identyfikator gracza i nazwę punktu. Pytamy, czy w tej chwili można rozpocząć podróż. Informacje o tabeli wyników, nazwach drużyn i czasie rundy mogą pozostać tam, gdzie powstały.

## 2. Pytanie do jednego dostawcy

Interfejs opisuje obietnicę. W naszej umowie dostawca dostaje identyfikator konta i ujednoliconą nazwę, a zwraca prawdę lub fałsz. Jedna implementacja zawsze przepuszcza. Druga zamyka port. Kod proszący o decyzję nie musi rozpoznawać, którą z nich otrzymał.

Zamiast samodzielnie tworzyć dostawcę, zapytamy rejestr usług serwera. Dostawca rejestruje się podczas uruchomienia. Jeśli jest kilku, odczyt jednej usługi wybiera dostawcę o najwyższym priorytecie. To nie jest głosowanie wszystkich pluginów. Jeśli potrzebujesz kilku obowiązkowych zgód, zaprojektuj jawny sposób ich łączenia.

Podejmij ważną decyzję przed uruchomieniem. Co ma się wydarzyć, jeśli nikt się nie zarejestruje? Dla dodatkowej atrakcji na publicznym serwerze pozostawimy zwykłe zasady wejścia. Gdyby od tej decyzji zależała ochrona prywatnego terenu, utrata dostawcy powinna zatrzymać podróż. Wymagałoby to zmiany naszej umowy.

### Zatrzymaj się przy wyniku

Najpierw zapisz przewidywany wynik. Uruchom program i porównaj go z notatką.

```kotlin-run
fun interface Policy { fun allows(name: String): Boolean }
fun main() {
    fun allowed(policy: Policy?) = policy?.allows("port") ?: true
    println(allowed(null))
    println(allowed(Policy { it != "port" }))
}
```

Wyniki to `true` i `false`. Operator `?:` wybiera prawą stronę tylko przy `null`. Jawna odmowa dostawcy pozostaje odmową.

## 3. Ogłoszenie dla wielu słuchaczy

Rozważ teraz inną potrzebę. Administrator chce zamknąć rynek. Ktoś inny chce policzyć próby podróży. Trzeci plugin pokazuje obsłudze informację o dużym ruchu. Skąd z góry wiedzieć, ile takich dodatków powstanie?

Ogłaszamy zdarzenie. Opisujemy w nim próbę podróży. Słuchacz może ją anulować. Po zakończeniu obsługi odczytujemy ostateczny stan i dopiero wtedy decydujemy, czy uruchomić odliczanie. Samo ustawienie flagi anulowania nie wycofałoby teleportacji wykonanej wcześniej.

Zwróć uwagę na nazwę zdarzenia. Gdy usługa zablokuje port przed ogłoszeniem, słuchacze nie zobaczą tej próby. Jeżeli gracz po rozpoczęciu odliczania odejdzie o kilka bloków, zdarzenie już wystąpiło, choć nigdzie nie dotarł. Licznik takich zdarzeń nie jest więc licznikiem udanych podróży.

Wyobraź sobie jeszcze, że słuchacz czeka na odpowiedź strony internetowej. Wywołanie jest synchroniczne. Dopóki słuchacz nie wróci, stoi również obsługa komendy. Dlatego dostawca powinien korzystać z przygotowanych wcześniej danych. Brak świeżych danych wymaga ustalonej odpowiedzi.

## 4. Kiedy zapytać ponownie?

Ola dostaje zgodę na port. Sekundę później rozpoczyna się turniej. Dwie sekundy później kończy się odliczanie. W naszym projekcie ponownie pytamy dostawcę o zgodę. Dzięki temu zmiana stanu rundy może zatrzymać podróż w ostatniej chwili.

Zamknięcie rynku w konfiguracji jest odrębną regułą. Słuchacz sprawdza ją tylko na początku. Jeżeli włączysz remont podczas trwającego odliczania, rozpoczęta próba może się zakończyć. Właśnie odkryłaś różnicę między zakazem rozpoczynania nowych podróży a całkowitym zakazem wejścia. Przed wdrożeniem zapytaj administratora, którą z tych zasad ma na myśli.

W praktyce zacznij bez partnera. Odwiedź port i rynek. Zamknij rynek, przeładuj ustawienia i spróbuj ponownie. Dopiero gdy rozumiesz ten wynik, dołącz partnera blokującego port. Jeśli teraz oba miejsca są zamknięte, potrafisz już wskazać dwa różne miejsca w kodzie odpowiedzialne za odmowę.

## Warsztat w SimpleWarpX 1.6.0

Zacznij od `WarpRequestEvent.kt`. Wspólna lista HandlerList ma być ta sama dla statycznego `getHandlerList()` i wywołania na obiekcie. Bez `@JvmStatic` serwer może nie znaleźć wymaganej metody. Zarejestruj `Maintenance(this)` przez `server.pluginManager.registerEvents` w `onEnable`.

W pliku `plugins/SimpleWarpX/config.yml` na głównym poziomie dodaj `closed-warp: rynek`. Użyj małych liter. Wpisz `/swx reload` jako operator. Odczyt konfiguracji w słuchaczu następuje przy każdej obsługiwanej próbie.

**Dwa kierunki zależności.** W osobnym projekcie partnera dodaj JAR SimpleWarpX jako `compileOnly(files("libs/swx.jar"))`, a w jego `plugin.yml` ustaw `depend: [SimpleWarpX]`. Partner wymaga naszego API. SimpleWarpX działa bez partnera. Gdy opcjonalny adapter potrzebuje klas obcego pluginu, dodaj `softdepend` po stronie konsumenta, sprawdź `isPluginEnabled` i twórz adapter dopiero w tej gałęzi. Nie trzymaj typu obcego pluginu w polu klasy ładowanej zawsze. Dwie spakowane kopie interfejsu mogą mieć różnych właścicieli klas.

**Typowa pułapka.** Słuchacz wywołujący ponownie `go` dla tej samej próby może zapętlić zdarzenia. Tutaj umowa zabrania ponownego wejścia. Dla niezaufanych integracji dodaj strażnika identyfikatora wokół wywołania i usuń wpis w `finally`.

### WarpRequestEvent.kt

Dane są tylko do odczytu. Zmieniać można flagę anulowania.

Plik `src/main/kotlin/pl/nauka/simplewarpx/WarpRequestEvent.kt`

```kotlin
package pl.nauka.simplewarpx

import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.event.HandlerList
import java.util.UUID

class WarpRequestEvent(val userId: UUID, val warp: String) : Event(), Cancellable {
    private var veto = false
    override fun isCancelled() = veto
    override fun setCancelled(cancel: Boolean) { veto = cancel }
    override fun getHandlers(): HandlerList = handlers
    companion object {
        private val handlers = HandlerList()
        @JvmStatic fun getHandlerList(): HandlerList = handlers
    }
}

fun interface WarpPolicy {
    fun allows(userId: UUID, warp: String): Boolean
}
```

### WarpService.kt

Sprawdź kolejność. Odmowa kończy funkcję przed utworzeniem zadania.

Plik `src/main/kotlin/pl/nauka/simplewarpx/WarpService.kt`

```kotlin
val policy = Bukkit.getServicesManager().load(WarpPolicy::class.java)
        if (policy != null && !policy.allows(uuid, name)) {
            player.sendMessage("Zasady serwera blokują ten punkt.")
            return
        }
        val request = WarpRequestEvent(uuid, name)
        Bukkit.getPluginManager().callEvent(request)
        if (request.isCancelled()) {
            player.sendMessage("Inny plugin zatrzymał podróż.")
            return
        }
        if (!player.isOnline || uuid in pending) return
```

### Maintenance.kt

`ignoreCancelled` pomija już anulowane zdarzenia. Słuchacz nie przywraca zgody.

Plik `src/main/kotlin/pl/nauka/simplewarpx/Maintenance.kt`

```kotlin
package pl.nauka.simplewarpx

import org.bukkit.event.EventHandler
import org.bukkit.event.Listener

internal class Maintenance(private val plugin: SimpleWarpX) : Listener {
    @EventHandler(ignoreCancelled = true)
    fun onRequest(event: WarpRequestEvent) {
        if (plugin.config.getString("closed-warp") == event.warp) {
            event.setCancelled(true)
        }
    }
}
```

### Partner.kt.txt

To osobny przykład do projektu partnera. Zmień nazwę na Partner.kt i zadeklaruj main zgodnie ze swoim pakietem.

Plik `extras/Partner.kt.txt`

```kotlin
// Do osobnego projektu Paper Kotlin. Dodaj compileOnly(files("libs/swx.jar"))
// oraz depend: [SimpleWarpX] w plugin.yml partnera. Nie pakuj kopii API.
import org.bukkit.plugin.java.JavaPlugin
import org.bukkit.plugin.ServicePriority
import pl.nauka.simplewarpx.WarpPolicy

class Partner : JavaPlugin() {
    override fun onEnable() {
        server.servicesManager.register(WarpPolicy::class.java,
            WarpPolicy { _, name -> name != "port" }, this, ServicePriority.Normal)
    }
    override fun onDisable() { server.servicesManager.unregisterAll(this) }
}
```

## Uruchomienie i próba odbiorowa

1. Rozpakuj projekt do nowego katalogu. Z katalogu z plikiem `gradlew` wykonaj `./gradlew clean build` (Windows PowerShell `.\gradlew.bat clean build`). Przy błędzie zatrzymaj się na pierwszym nieudanym zadaniu i odczytaj jego przyczynę.
2. Zatrzymaj serwer testowy, skopiuj katalog danych i poprzedni JAR poza `plugins`. Zostaw w `plugins` tylko jedną wersję SimpleWarpX, plik `build/libs/SimpleWarpX-1.6.0-all.jar`. Uruchom serwer i poczekaj na log gotowości.
3. Jeżeli potrzebujesz punktu, stań na kamieniu z dwoma blokami powietrza nad nim i jako operator użyj `/swx set rynek`. Zaczekaj na potwierdzenie zapisu. Podczas prób trzymaj docelowy chunk załadowany.
4. Dodaj na najwyższym poziomie config.yml wpis closed-warp: rynek i wykonaj /swx reload. Nowe próby wejścia na rynek są blokowane, port pozostaje otwarty. Usuń wpis i przeładuj. Z partnerem sprawdź osobno odmowę dla portu.

Zapisz konkretny build serwera, użyte konto, wynik i jeden dowód. Jeśli czegoś nie uruchomiłaś, wpisz „nie sprawdzono”.

## Zadania do samodzielnego wykonania

1. Narysuj kierunek zależności przy starcie.
2. Zamknij rynek bez usuwania punktu.
3. Sprawdź działanie bez partnera.
4. Zablokuj port u dostawcy i policz zdarzenia dla niego.
5. Zmień stan remontu w trakcie odliczania.
6. Zaprojektuj kontrolę prywatnej strefy bez dostawcy.
7. Zaproponuj miejsce do zliczania udanych podróży.
8. Napisz funkcję łączącą opcjonalną politykę i anulowanie.

## Mini-test

1. Ilu dostawców zwraca load?
2. Co robi depend?
3. Czy softdepend dostarcza klasy do kompilacji?
4. Kto reaguje na anulowanie?
5. Po co UUID?
6. Czy allow oznacza udany teleport?
7. Kiedy odpiąć usługę?
8. Gdzie sprawdzić aktualną rundę?

## Odpowiedzi i przykładowe rozwiązania

### Ćwiczenia

1. Partner wymaga SimpleWarpX. SimpleWarpX nie wymaga Partnera.
2. Dodaj closed-warp: rynek, przeładuj i potwierdź obecność nazwy na liście.
3. Otwórz rynek i wykonaj go port na bezpiecznym punkcie. Brak usługi dopuszcza próbę.
4. Przy odmowie przed callEvent oczekuj zera zdarzeń WarpRequestEvent.
5. Bieżąca próba przeszła już przez słuchacza. Kolejna zostanie zatrzymana.
6. Wymagaj jawnej zgody przy starcie i wykonaniu. Przy braku usługi odmów.
7. Zwiększ licznik dopiero po dodatnim wyniku teleportacji.
8. Wymagaj braku anulowania i braku jawnej odmowy. Sprawdź trzy różne stany polityki.

### Uruchamialne rozwiązanie zadania 8


```kotlin-run
fun main() {
    fun accept(policy: Boolean?, cancelled: Boolean) = !cancelled && policy != false
    check(accept(null, false))
    check(!accept(true, true))
    check(!accept(false, false))
    println(accept(true, false))
}
```

### Mini-test

1. Jednego wybranego lub żadnego.
2. Wymaga obecności zależności przy ładowaniu.
3. Nie. Zależność kompilacji konfiguruje Gradle.
4. Kod wywołujący sprawdza flagę po callEvent.
5. Identyfikuje konto bez przekazywania obiektu gracza.
6. Nie. Pozostają kolejne warunki.
7. Przy wyłączeniu dostawcy.
8. W szybkiej regule dostawcy także tuż przed podróżą.

## Podsumowanie

Umiesz wskazać, kto podjął decyzję o odmowie i na jakim etapie. Teraz sprawdzimy działanie całej podróży od komendy do potwierdzenia.

## Dokumentacja

- <https://docs.papermc.io/paper/dev/custom-events/>
- <https://docs.papermc.io/paper/dev/plugin-yml/>
