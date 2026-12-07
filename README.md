# Open Trivia Quiz

Kvíz pre Android vytvorený na predmete Mobilné výpočty (MOBV) na FEI STU. Otázky sú z [Open Trivia DB](https://opentdb.com/).

## Funkcie

- Klasický kvíz má 10 otázok. Maratón sa končí pri prvej chybe.
Oba režimy sa dajú ukončiť aj skôr.
- V maratóne sa na pozadí sťahuje ďalších 50 otázok.
Ak sťahovanie zlyhá, dá sa zopakovať bez straty skóre.
- Používateľ si vyberie kategóriu, náročnosť a typ otázok.
Kategórie sa načítajú z API. Na každú otázku má 15 sekúnd.
HTML entity v textoch sa prevedú na bežné znaky.
- V profile sa dá zmeniť meno, avatar alebo vybrať fotka z galérie.
Profil sa ukladá cez DataStore.
- V histórii sa dajú kvízy zoradiť a filtrovať podľa kategórie.
Pri každom kvíze sa dajú pozrieť odpovede a zdieľať výsledky.
- 7-dňový streak potrebuje každý deň aspoň jednu hru s úspešnosťou aspoň 80%.
V maratóne treba odpovedať aspoň 4 otázky (bez early-finish potreboval by hráč mať 4/5 aby mal 80%).
Stav sa prepočíta každý deň o polnoci UTC.
- Po prekonaní osobného rekordu v maratóne sa zobrazí oznámenie.
Rekord je označený aj v histórii.
- WorkManager posiela pripomienku, ak používateľ nesplnil denný kvíz alebo aplikáciu nepoužil aspoň 3 dni.

## Architektúra

Aplikácia používa Kotlin, Jetpack Compose (Material 3), co-routiny, StateFlow a Hilt.

Používa architektúru MVVM.
Obrazovky v Compose zobrazujú stav z ViewModelov a posielajú im akcie používateľa.
ViewModely riadia logiku a cez repozitáre čítajú alebo ukladajú údaje.
Repozitáre pracujú s databázou Room, API cez Retrofit + Gson a nastaveniami v DataStore.

## Databáza Room

Výsledok a jeho odpovede sa ukladajú spolu v jednej transakcii.
Každý kvíz má viac odpovedí (vzťah 1:N). Spája ich FK `quizResultId` s indexom.
Pri zmazaní kvízu sa zmažú aj jeho odpovede.
TypeConverter ukladá možnosti odpovedí ako JSON.

```mermaid
erDiagram
    quiz_results ||--|{ question_answers : obsahuje
    quiz_results {
        Long id PK
        Long timestamp
        String category
        String difficulty
        String gameMode
        Long durationSeconds
        Int totalQuestions
        Int correctAnswers
        Int incorrectAnswers
    }
    question_answers {
        Long id PK
        Long quizResultId FK
        String questionText
        List options
        String selectedAnswer
        String correctAnswer
        Int timeSpentSeconds
        Boolean isCorrect
    }
```

## Screenshoty

| Nastavenie kvízu | Hra | Výsledky |
| :---: | :---: | :---: |
| <img src="screenshots/lobby.png" width="220" alt="Nastavenie kvízu" /> | <img src="screenshots/game.png" width="220" alt="Prebiehajúci kvíz" /> | <img src="screenshots/results.png" width="220" alt="Výsledky kvízu" /> |

| História | Rozbor odpovedí | Profil |
| :---: | :---: | :---: |
| <img src="screenshots/history.png" width="220" alt="História kvízov" /> | <img src="screenshots/breakdown.png" width="220" alt="Rozbor odpovedí" /> | <img src="screenshots/profile.png" width="220" alt="Úprava profilu" /> |

| Personal Best |
| :---: |
| <img src="screenshots/personal_best.png" width="220" alt="História kvízov" /> |

## Packaging a testovanie

```bash
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

Výsledný súbor APK: `app/build/outputs/apk/debug/app-debug.apk`.
