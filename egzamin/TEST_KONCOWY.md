# Test końcowy — Kotlin od zera do pluginów Minecraft

**Zakres:** poziomy I–VI, lekcje 1–36  
**Czas:** 75 minut na części A i B. Projekt z lekcji 36 oceniaj oddzielnie.  
**Maksimum:** 100 punktów. Pracuj bez klucza. Odpowiedzi zapisuj pod numerami. W części B dopuszczalny jest pseudokod.

## A. Krótkie odpowiedzi — 36 punktów

1. Jaką funkcję uruchamiasz jako punkt wejścia prostego programu konsolowego w Kotlinie?
2. Czy do listy utworzonej przez val a = mutableListOf(1) można dodać 2? Uzasadnij.
3. Co zwróci "12x".toIntOrNull()?
4. Dla jakich dodatnich liczb całkowitych x prawdziwe jest x < 5 && x % 2 == 0?
5. Wypisz wartości z 7 downTo 1 step 3.
6. Co zwróci fun cena(n: Int, stawka: Int = 3) = n * stawka przy wywołaniu cena(4)?
7. Której kolekcji użyjesz do unikalnych nazw, jeżeli nie potrzebujesz wartości przypisanych do klucza?
8. Co zwróci null jako wartość zmiennej s typu String? w wyrażeniu s?.length ?: 0?
9. Jak utworzyć kopię data class Punkt(val x: Int) ze zmienionym x na 7, mając obiekt p?
10. Jak udostępnić odczyt właściwości var, ale ograniczyć jej zmianę do wnętrza klasy?
11. Jak zamodelować zamknięty zbiór stanów z różnymi danymi dla sukcesu i błędu?
12. Podaj wynik listOf(3, 1, 2).filter { it > 1 }.map { it * 2 }.
13. W której części projektu obiektowego umieścisz regułę maksymalnej liczby punktów, aby działała również bez konsoli?
14. Dlaczego kod z importem Paper PlayerJumpEvent wymaga osobnego sprawdzenia przed użyciem na Spigot?
15. Co daje Gradle Wrapper drugiej osobie otwierającej projekt?
16. Co musi wskazywać main w plugin.yml pluginu Bukkit?
17. Jak podłączyć słuchacz zdarzeń do serwera po utworzeniu jego instancji?
18. Dlaczego ukrycie podpowiedzi komendy administracyjnej nie chroni operacji?
19. Co stanie się z istniejącym config.yml po typowym wywołaniu saveDefaultConfig()?
20. Jak uniknąć utraty przedmiotów, jeśli addItem nie zmieści całej nagrody?
21. Dlaczego sprawdzamy przestrzeń nad stopami oprócz podłoża?
22. Ile sekund potrwa 40 tików przy stałych 10 TPS?
23. Kiedy zaznaczyć zakończenie jednorazowego importu danych?
24. Jaka próba odróżnia zapis do pamięci od trwałego zapisu warpa?
25. Czy sama zmiana api-version dodaje dostęp do klas Paper w IDE?
26. Jak wstawić tekst gracza do MiniMessage, aby jego znaczniki pozostały tekstem?
27. Do czego służy requires na węźle Brigadiera?
28. Jak przekazać nazwę do warunku WHERE name = ? w JDBC?
29. Na Folii gracz przechodzi do innego regionu. Który scheduler wybierzesz dla opóźnionej czynności dotyczącej gracza?
30. Gdzie zatrzymasz odliczanie, jeśli słuchacz anulował żądanie przed startem?
31. Co oznacza waiting=0 przy istniejącym rynku?
32. W którą stronę biegnie zależność Gradle w projekcie z modułem domain?
33. Jak wymusić dokładnie 1999 ms w teście bez usypiania wątku?
34. Jak sprawdzisz, czy na serwer przeniesiono ten sam plik, który przeszedł CI?
35. Kiedy usuniesz wpis ogranicznika sesyjnego poza zamykaniem całego pluginu?
36. Który krok wyszukiwarki musi poprzedzić wybór pierwszych pięciu dopasowań, aby wynik nie zależał od kolejności dodawania?

## B. Sześć przypadków po 4 punkty

1. Dla wejścia 3, x, -1, 3, 2 zaproponuj potok Kotlina zwracający unikalne dodatnie liczby rosnąco. Wejście to lista napisów. Podaj wynik.
2. Katalog zatrzymał pustą listę z chwili uruchomienia. Zaproponuj zmianę architektury oraz test bez serwera.
3. Pierwszy start pluginu kończy się błędem ładowania klasy głównej. Podaj cztery kontrole wykonane przed losową zmianą wersji.
4. Gracz rozpoczyna podróż, traci uprawnienie i wylogowuje się. Po ponownym wejściu ma ten sam UUID. Jak zabezpieczysz odłożone wykonanie?
5. Zapis do bazy zakończył się utratą połączenia podczas zatwierdzania. Jak unikniesz fałszywego sukcesu oraz powtórzenia zmiany?
6. Po aktualizacji lista jest pusta, chociaż CI jest zielone. Jaką podejmiesz decyzję i jakie zbierzesz dowody?

## C. Projekt — 40 punktów

Przedstaw własną wersję wyszukiwarki z lekcji 36. Pokaż kod, wynik testów, zapis prób na serwerze i dokumentację. Jeśli pracowałaś na rozwiązaniu referencyjnym, zmień limit na trzy wyniki, dopasuj testy i instrukcje. Uzasadnij na konkretnych danych kolejność operacji.

Ocenie podlegają kontrakt komendy, algorytm, automatyczne testy, dowody z serwera i dokumentacja z planem powrotu. Każdy obszar daje do 8 punktów.

## Zaliczenie

Proponowany próg to 75/100, w tym przynajmniej 36/60 z części A i B łącznie oraz 24/40 z projektu. Przed zaliczeniem popraw ewentualną utratę danych i obejście uprawnień. Zapisz wynik każdej części osobno i wróć do zagadnień, w których zabrakło punktów.
