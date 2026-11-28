package sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.repository

import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.remote.api.OpenTriviaApiService
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.QuizCategory
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.domain.model.QuizQuestion
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.util.HtmlTextDecoder
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuizNetworkRepository @Inject constructor(
    private val apiService: OpenTriviaApiService
) {

    suspend fun getCategories(): Result<List<QuizCategory>> {
        return runCatching {
            val response = apiService.getCategories()
            response.triviaCategories.map { dto ->
                QuizCategory(
                    id = dto.id,
                    name = HtmlTextDecoder.decode(dto.name)
                )
            }
        }
    }

    suspend fun getQuestions(
        amount: Int = 10,
        categoryId: Int? = null,
        difficulty: String? = null,
        type: String? = null
    ): Result<List<QuizQuestion>> {
        return runCatching {
            val response = apiService.getQuestions(
                amount = amount,
                categoryId = if (categoryId != null && categoryId > 0) categoryId else null,
                difficulty = if (difficulty.equals("any", ignoreCase = true)) null else difficulty?.lowercase(),
                type = if (type.equals("any", ignoreCase = true)) null else type?.lowercase()
            )

            if (response.responseCode != 0) {
                throw IllegalStateException("API returned response code: ${response.responseCode}")
            }

            response.results.map { dto ->
                val decodedQuestion = HtmlTextDecoder.decode(dto.question)
                val decodedCorrectAnswer = HtmlTextDecoder.decode(dto.correctAnswer)
                val decodedIncorrectAnswers = dto.incorrectAnswers.map { HtmlTextDecoder.decode(it) }

                // Don't shuffle True or False questions
                val allOptions = if (dto.type.equals("boolean", ignoreCase = true)) {
                    listOf("True", "False")
                } else {
                    (decodedIncorrectAnswers + decodedCorrectAnswer).shuffled()
                }

                QuizQuestion(
                    category = HtmlTextDecoder.decode(dto.category),
                    type = dto.type,
                    difficulty = dto.difficulty,
                    question = decodedQuestion,
                    correctAnswer = decodedCorrectAnswer,
                    incorrectAnswers = decodedIncorrectAnswers,
                    allShuffledOptions = allOptions
                )
            }
        }
    }
}
