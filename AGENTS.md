# Instrukcje dotyczące kursu Kotlin

- Trzymaj się aktualnego planu w PLAN_KURSU.md i formatu poprzednich lekcji. Twórz kolejne lekcje pojedynczo, z metryką, teorią od podstaw, przykładami, 8 zadaniami, mini-testem i rozwiązaniami na końcu. Nie porównuj języka do Javy ani Pythona.
- Samodzielne przykłady i gotowe samodzielne rozwiązania oznaczaj jako `kotlin-run`; fragmenty Spigot/Paper API oraz zadania bez rozwiązania jako `kotlin`.
- Dla każdej nowej lekcji przygotuj zgodny scenariusz lektorski TXT w `lektor/` i zaktualizuj README.md oraz PLAN_KURSU.md.
- Projekty referencyjne publikuj w `projekty/NN_nazwa-projektu.zip`, gdzie NN to dwucyfrowy numer lekcji w całym kursie. Jeden ZIP na lekcję, bez równoległego rozpakowanego katalogu.
- Wewnątrz ZIP zachowaj układ projektu (np. `src/main/kotlin` i `src/main/resources`), bez katalogów build, .gradle, .idea, serwerów, światów, danych użytkowników, haseł i wygenerowanych JAR-ów. Określ, czy ZIP jest samodzielnym projektem, czy zestawem źródeł do istniejącego szablonu Gradle.
- W treści lekcji nie umieszczaj odnośników nawigacyjnych do poprzedniej/następnej lekcji, plików projektowych ZIP, tekstów lektorskich ani nagrań MP3. Strona kursu udostępnia te materiały niezależnie jako załączniki. W README zachowaj odnośniki bezpośrednio do konkretnych plików. W lekcji można wskazać załączony projekt w tekście i linkować dokumentację merytoryczną.
- Od lekcji 25 samodzielne projekty Gradle wyposażaj w kompletny Wrapper (`gradlew`, `gradlew.bat`, `gradle/wrapper/`), zgodny z wersją projektu; dołącz sumę SHA-256 dystrybucji. Zweryfikuj integralność i zawartość ZIP przed publikacją.
- Aktualizując treść lekcji, dostosuj też odpowiadający jej tekst lektorski, aby workflow audio wykrył zmianę i bezpiecznie zastąpił plik MP3 po wygenerowaniu oraz walidacji nagrania.
- Poziom IV używa Spigot API, a przejście na Paper następuje w lekcji 25. Nie używaj wcześniej Paper-only API.
