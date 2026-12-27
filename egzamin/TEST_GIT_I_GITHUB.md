# Git i GitHub — sprawdzian po lekcjach 38–43

**Czas:** 45 minut na pytania oraz 60–90 minut na warsztat.  
**Punktacja:** 60 punktów, proponowany próg 45, w tym przynajmniej 24 za praktykę. Test jest niezależny od egzaminu Kotlin.  
**Zasady:** użyj własnego prywatnego projektu ćwiczeniowego. Nie wysyłaj nic do oryginalnego repozytorium kursu. Nie przedstawiaj tokenów, kodów odzyskiwania ani prywatnych danych. W części praktycznej wolno używać dokumentacji.

## A. Pytania po 1 punkcie

1. Dlaczego zapisanie pliku nie tworzy commitu?
2. Którą część pary SSH dodasz do konta GitHub?
3. Token trafił do publicznego commitu. Co zrobisz najpierw?
4. Czym różni się klon od pobrania źródeł jako ZIP?
5. Co oznacza MM przy jednym pliku?
6. Co sprawdzisz przez git diff --cached?
7. Dlaczego po fetch plik nadal jest stary?
8. Kiedy pull --ff-only zatrzyma się przy rozgałęzieniu?
9. Jak przerwiesz nieukończoną próbę merge rozpoczętą na czystym katalogu?
10. Jak wyjmiesz zmianę z indeksu, zachowując tekst w katalogu roboczym po pierwszym commicie?
11. Jak odwrócisz wspólnie używany zwykły commit bez przepisywania historii?
12. Do czego służy reflog?
13. Co oznaczają base oraz compare w PR?
14. Jak dołączyć poprawkę do już otwartego PR?
15. Dlaczego fork ma często dwa adresy zdalne?
16. Co daje squash and merge?
17. Czym różni się label od milestone?
18. Jak powiążesz PR ze zgłoszeniem, które powinno się zamknąć po scaleniu do domyślnej gałęzi?
19. Czy przeciągnięcie karty do Gotowe zawsze zamyka issue?
20. Jaka rola organizacyjnego repozytorium wystarcza zwykle do porządkowania zgłoszeń bez pisania kodu?
21. Gdzie umieścisz instrukcję poufnego zgłoszenia błędu bezpieczeństwa?
22. Czy udany przebieg Actions tworzy automatycznie Release?
23. Czym różni się SHA commitu od sumy SHA-256 paczki?
24. Kiedy zatrzymasz wydanie mimo zielonego CI?

## B. Praktyka — 6 zadań po 6 punktów

**Scenariusz.** Gracz nie wie, że może przerwać podróż. Przygotuj krótką kartę pomocy w nowym pliku warsztat/ANULOWANIE.md. Nie zmieniaj działania pluginu. Jeśli instrukcja gracza już opisuje anulowanie, potraktuj kartę jako osobną ściągę.

1. Pokaż właściciela, widoczność i adres repozytorium oraz wykaż, że prywatne ustawienia nie trafią do zapisu. Zanotuj początkowy SHA.
2. Przygotuj drugą kopię. W pierwszej utwórz osobną gałąź i zapisz instrukcję rozpoczęcia oraz przerwania podróży. Pokaż różnice przed commitem i wyślij gałąź. W drugiej kopii sprawdź jej obecność bez zmiany main.
3. Na dwóch dodatkowych lokalnych gałęziach wychodzących z tego samego commitu zmień ten sam wiersz karty, odtwórz konflikt i rozwiąż go. Udokumentuj też cofnięcie osobnej próbnej pomyłki przez nowy commit. Zostaw eksperymenty poza właściwą propozycją.
4. Przygotuj PR z kartą pomocy. Dodaj konkretną uwagę w przeglądzie i odpowiedz drugim commitem na tej samej gałęzi. Wybierz metodę scalenia i uzasadnij ją. Możesz pracować samodzielnie.
5. Utwórz issue, przypisz etykietę oraz kamień milowy i dodaj sprawę do projektu. Powiąż ją z propozycją. Po sprawdzeniu instrukcji i scaleniu własnego PR odczytaj status zgłoszenia oraz tablicy. Jeśli sprawdzenie się nie udało, pozostaw PR otwarty i uzasadnij decyzję.
6. Przygotuj kartę wydania z identyfikatorem sprawdzanej wersji. Odszukaj wyniki CI, zweryfikuj paczkę i opisz sposób powrotu. Jeśli nie masz CI albo testów serwera, udokumentuj konkretną przeszkodę, lokalne próby oraz warunek wznowienia. Zakończ szkicem lub decyzją o wstrzymaniu. Nie publikuj wydania.

Oddaj krótką notatkę z identyfikatorami, numerami spraw i wynikami. Przy pracy na prywatnym repozytorium wystarczą zanonimizowane fragmenty historii i obserwacje. Nie otwieraj dostępu publicznego dla oceny.
