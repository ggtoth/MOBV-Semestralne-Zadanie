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

## Stavový diagram kvízu
```mermaid
stateDiagram-v2
    [*] --> Lobby
    Lobby --> LoadingQuestions: Start quiz with selected settings
    LoadingQuestions --> Question: Questions loaded
    LoadingQuestions --> Error: Loading failed
    Error --> LoadingQuestions: Retry loading

    Question --> AnswerReview: Answer selected or timer expires
    AnswerReview --> Question: Classic mode, next question
    AnswerReview --> FinishQuiz: Classic mode, last question
    AnswerReview --> Question: Marathon, correct answer
    AnswerReview --> LoadingMore: Marathon, correct answer and batch exhausted
    AnswerReview --> FinishQuiz: Marathon, wrong answer or timeout

    Question --> FinishQuiz: Finish early after at least one answer
    LoadingMore --> Question: More questions loaded
    LoadingMore --> Error: Loading more questions failed
    Error --> LoadingMore: Retry loading next batch
    LoadingMore --> FinishQuiz: Finish quiz
    Error --> FinishQuiz: Finish quiz if answers are available

    state "finishQuiz()" as FinishQuiz
    FinishQuiz --> Completed: Save result and answers
    Completed --> Results: Navigate to results
    Results --> Lobby: Return to lobby
```

## Tok dát v aplikácii
```mermaid
flowchart LR
    Player -->|actions| ComposeUI[Compose screens]
    ComposeUI -->|events| ViewModels
    ViewModels -->|requests and subscriptions| Repositories
    Repositories -->|queries and transactions| Room
    Room -->|results and Flow updates| Repositories
    Repositories -->|HTTP requests| Retrofit
    Retrofit -->|API requests| OpenTriviaDB[Open Trivia DB]
    OpenTriviaDB -->|JSON responses| Retrofit
    Repositories -->|read and write preferences| DataStore
    DataStore -->|saved preferences| Repositories
    Repositories -->|data and Flow| ViewModels
    ViewModels -->|StateFlow UI state| ComposeUI
```

## Postup pri vytvorení osobného rekordu
```mermaid
sequenceDiagram
    actor Player
    participant GameViewModel
    participant QuizLocalRepository as Repository
    participant Room
    participant QuizGameScreen
    participant AppNavigation
    participant ResultsScreen

    alt Player finishes early after an answer
        Player->>GameViewModel: finishQuizEarly()
    else Classic quiz reaches its last question
        GameViewModel->>GameViewModel: finishQuiz()
    else Marathon answer is wrong or times out
        GameViewModel->>GameViewModel: finishQuiz()
    end
    GameViewModel->>GameViewModel: Calculate score and prepare result
    alt Marathon mode
        GameViewModel->>Repository: getMarathonPersonalBestScoreOnce()
        Repository->>Room: Query previous marathon best
        Room-->>Repository: Previous score or null
        Repository-->>GameViewModel: Previous score
        GameViewModel->>GameViewModel: Compare final score with previous best
    else Classic mode
        GameViewModel->>GameViewModel: Set isNewPersonalBest to false
    end
    GameViewModel->>Repository: saveQuizResult(result, answers)
    Repository->>Room: insertFullQuizResult()
    Room-->>Repository: Saved
    Repository-->>GameViewModel: Save complete
    GameViewModel-->>QuizGameScreen: GameUiState.Completed
    QuizGameScreen->>AppNavigation: onQuizCompleted(completedState)
    AppNavigation->>ResultsScreen: Navigate to results
    alt New marathon record
        ResultsScreen-->>Player: Show personal-best dialog
    else No new record
        ResultsScreen-->>Player: Show results without dialog
    end
```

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
