# Git i GitHub — klucz i ocena warsztatu

## A. Po 1 punkcie za odpowiedź równoważną znaczeniowo

1. Zapis zmienia plik roboczy. Commit utrwala przygotowany stan indeksu.
2. Publiczną, zwykle z rozszerzeniem .pub.
3. Unieważnię ujawniony token. Usunięcie go z ostatniego pliku nie wystarcza.
4. Klon ma historię repozytorium i skonfigurowany adres zdalny.
5. Są zmiany przygotowane i dalsze zmiany robocze.
6. Zawartość zmian przygotowanych do następnego commitu względem ostatniego zapisu.
7. Pobrano dane i referencje zdalne bez włączenia ich do bieżącej gałęzi.
8. Gdy obie strony mają własne zmiany historii i nie wystarczy przesunięcie wskazania do przodu.
9. git merge --abort, następnie kontrola statusu.
10. git restore --staged oraz nazwa pliku.
11. git revert z jego identyfikatorem i sprawdzenie wyniku.
12. Pomaga odnaleźć wcześniejsze lokalne położenia referencji, dopóki wpisy są dostępne.
13. Gałąź docelowa i gałąź ze zmianą.
14. Zatwierdzić i wysłać ją na tę samą gałąź źródłową.
15. Własna kopia służy do publikacji zmian, oryginał do pobierania pracy zespołu.
16. Jeden nowy commit obejmujący propozycję na gałęzi docelowej.
17. Etykieta klasyfikuje sprawę, kamień grupuje prace dla określonego celu.
18. W opisie PR użyję np. Closes #12 z rzeczywistym numerem.
19. Nie. Sprawdzę automatyzację i stan samego zgłoszenia.
20. Triage.
21. W SECURITY.md, z rzeczywiście obsługiwanym kanałem.
22. Tylko gdy tak skonfigurowano workflow. W warsztacie powstaje artefakt.
23. Pierwszy identyfikuje zapis historii, druga pozwala zweryfikować bajty pliku względem zaufanego wzorca.
24. Na przykład przy nieudanej próbie aktualizacji danych, niezgodnej sumie lub braku wymaganych prób na serwerze.

## B. Rubryka sprawdzająca

Każdy wiersz ma trzy niezależne kryteria. Za każde przyznaj 2 punkty za komplet z dowodem, 1 za część, 0 za brak. Akceptuj równoważną pracę w terminalu i IntelliJ.

| Zadanie | 2 pkt | 2 pkt | 2 pkt |
|---|---|---|---|
| 1 | Właściwy właściciel, prywatność i adres | Przegląd indeksu, brak sekretów i reguły ignorowania | Początkowy identyfikator wersji |
| 2 | Druga kopia i osobna gałąź | Diff zawiera rozpoczęcie przez /swx go rynek i przerwanie przez /swx cancel w trakcie odliczania | Po fetch widać gałąź, main bez zmian |
| 3 | Wspólny punkt początkowy oraz potwierdzony konflikt | Wynik bez znaczników, zachowane znaczenie obu zmian | Zwykła próbna pomyłka i odwracający commit poza PR |
| 4 | Prawidłowy cel, źródło i próba | Konkretna uwaga oraz drugi commit w tym samym PR | Uzasadniona metoda scalenia, bez eksperymentów w propozycji |
| 5 | Issue, etykieta, milestone | Karta projektu i powiązanie numeru z PR | Sprawdzone stany po scaleniu albo udokumentowana blokada |
| 6 | SHA oraz wynik CI lub dokładny zapis ograniczenia | Sprawdzona suma artefaktu lub lokalna próba, opis braku wyniku i warunku powtórki | Kopia i odtworzenie oraz uzasadniona decyzja o wydaniu lub wstrzymaniu |

Przy ujawnieniu sekretu najpierw przerwij próbę i unieważnij go. Popraw materiał przed ponowną oceną. Nie przyznawaj punktów za deklarację niewykonanych testów.

**Arkusz:** A …/24, B …/36, razem …/60. Zaliczenie od 45/60 oraz minimum 24/36 za B. Przykład 23 + 22 daje 45, ale część praktyczna wymaga poprawy. Wróć do odpowiedniej lekcji i powtórz brakujący etap.
