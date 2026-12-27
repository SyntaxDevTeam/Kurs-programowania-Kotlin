# Klucz i arkusz oceny — test końcowy Kotlin

Przyznaj 1 punkt za każdą poprawną odpowiedź w części A. Akceptuj równoważne sformułowania i poprawne warianty kodu. Numer pytania odpowiada numerowi lekcji do powtórzenia.

## A. Odpowiedzi

1. main, np. fun main() bez argumentów.
2. Tak. val blokuje zmianę przypisania, a sama lista pozwala na dodawanie.
3. null, bo cały napis nie reprezentuje liczby całkowitej.
4. 2 i 4. Muszą spełnić oba warunki.
5. 7, 4, 1.
6. 12, bo domyślna stawka wynosi 3.
7. Set, przy dodawaniu np. MutableSet.
8. 0, ponieważ bezpieczne wywołanie da null.
9. p.copy(x = 7). Oryginał pozostaje bez zmian.
10. private set przy właściwości.
11. sealed class albo sealed interface z osobnymi wariantami danych.
12. [6, 4]. Filtr zachowuje kolejność.
13. W logice domeny lub serwisie, wywoływanym niezależnie od interfejsu.
14. To rozszerzenie Paper. Spigot nie zapewnia tej klasy.
15. Uruchamia zadeklarowaną wersję Gradle bez osobnej globalnej instalacji tej wersji.
16. Pełną nazwę klasy startowej rozszerzającej JavaPlugin, zgodną z pakietem.
17. Zarejestrować Listener przez pluginManager.registerEvents(listener, plugin), zwykle w onEnable.
18. Można ją wpisać ręcznie. Trzeba sprawdzić uprawnienie przy wykonaniu.
19. Pozostanie na miejscu. Nowe klucze wymagają wartości domyślnych albo migracji.
20. Sprawdzić zwrócone resztki i zachować je do odbioru albo wydać zgodnie z ustaloną bezpieczną regułą.
21. Głowa gracza może znaleźć się w bloku.
22. 4 sekundy.
23. Wraz ze skutecznym zapisem danych, najlepiej w tej samej transakcji.
24. Pełne zatrzymanie i ponowne uruchomienie z odczytem nowego położenia bez ponownego importu.
25. Nie. Potrzebna jest zależność kompilacji od właściwego API.
26. Placeholder.unparsed lub bezpieczny komponent tekstowy.
27. Określa, które źródła mogą użyć węzła. Przy odroczonych skutkach ponownie kontrolujemy zmienne uprawnienia.
28. Użyć PreparedStatement i setString z właściwym indeksem, np. 1 dla jedynego parametru.
29. Scheduler encji gracza, z obsługą jej usunięcia.
30. Po callEvent sprawdzę flagę i wrócę przed zaplanowaniem zadania.
31. Nikt nie czeka na podróż. Liczba punktów jest osobną informacją.
32. Główny moduł zależy od domain. Domena nie wymaga Paper.
33. Wstrzyknąć zegar i ustawić czas ręcznie względem pierwszej próby.
34. Porównam SHA-256 z zaufanym wynikiem tego samego przebiegu CI.
35. Przy wyjściu gracza.
36. Posortowanie wszystkich pasujących nazw według ustalonego porządku.

## B. Po jednym punkcie za każdy z czterech elementów odpowiedzi

1. mapNotNull { it.toIntOrNull() } usuwa błędne napisy • filter { it > 0 } odrzuca niedodatnie • distinct() i sorted() usuwają powtórki i porządkują • wynik [2, 3].
2. Interfejs źródła nazw • wstrzyknięcie przez konstruktor • pobranie bieżącej listy przy pytaniu • test tej samej instancji przed dodaniem punktu i po nim.
3. Odczytaj pełną przyczynę w logu • porównaj main z pakietem i klasą • sprawdź obecność tej klasy w instalowanym JAR • sprawdź zależności wykonawcze i zgodność środowiska z błędem.
4. Anulowanie przy wyjściu • usunięcie wpisu oczekiwania • kontrola tożsamości sesji lub tokenu żądania • ponowne sprawdzenie uprawnienia przed skutkiem.
5. Wynik może być nieznany • nie potwierdzaj sukcesu i nie podmieniaj mapy w ciemno • wstrzymaj kolejne zapisy • po odzyskaniu połączenia odczytaj trwały stan przed decyzją o ponowieniu.
6. Wstrzymaj wydanie • zabezpiecz kopię i logi bez sekretów • sprawdź silnik, ścieżkę i stan migracji • odtwórz poprzedni stan na kopii i powtórz próbę aktualizacji.

## C. Projekt

Każdy wiersz daje 0 za brak, 4 za jeden spełniony warunek albo 8 za oba. Nie licz nieprzeprowadzonych prób jako udanych.

| Obszar | Pierwsze 4 pkt | Drugie 4 pkt |
|---|---|---|
| Kontrakt | Działają gracz i konsola, wymagane uprawnienie | Poprawna obsługa argumentów i błędu nazwy |
| Algorytm | Prefiks bez rozróżniania wielkości liter | Sortowanie przed limitem 5 lub 3 w wariancie dodatkowym |
| Testy | Odwrócony porządek i więcej trafień niż limit | Brak dopasowań i niedozwolone wejście |
| Serwer | Start i aktualizacja z ponownym odczytem po restarcie | Dowód odmowy i poprawnej podróży lub jej anulowania |
| Dokumentacja | Instrukcje gracza i administratora zgodne z wynikiem | Identyfikacja artefaktu, kopia oraz procedura powrotu |

Dla wariantu z limitem trzech na wejściu r7 do r1 oczekuj r1, r2, r3. Po usunięciu r1 oczekuj r2, r3, r4.

**Arkusz:** A …/36 + B …/24 + C …/40 = …/100. Minimum 75 łącznie, A+B co najmniej 36, C co najmniej 24. Utrata danych lub obejście uprawnień wymaga naprawy i powtórnej próby. Przykład 30 + 18 + 28 = 76 spełnia progi punktowe. Samo zaliczenie kursu nie stanowi potwierdzenia zgodności ze wszystkimi platformami.
