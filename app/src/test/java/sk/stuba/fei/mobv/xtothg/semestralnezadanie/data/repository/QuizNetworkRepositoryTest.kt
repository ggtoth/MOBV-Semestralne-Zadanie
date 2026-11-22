package sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.repository

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.remote.api.OpenTriviaApiService
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.remote.dto.QuestionDto
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.remote.dto.QuizCategoryDto
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.remote.dto.QuizCategoryResponseDto
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.remote.dto.QuizQuestionsResponseDto

class QuizNetworkRepositoryTest {

    private lateinit var fakeApiService: FakeOpenTriviaApiService
    private lateinit var repository: QuizNetworkRepository

    @Before
    fun setUp() {
        fakeApiService = FakeOpenTriviaApiService()
        repository = QuizNetworkRepository(fakeApiService)
    }

    @Test
    fun getCategories_success_returnsDecodedCategories() = runTest {
        val result = repository.getCategories()

        assertTrue(result.isSuccess)
        val categories = result.getOrNull()!!
        assertEquals(2, categories.size)
        assertEquals("General & Knowledge", categories[0].name)
    }

    @Test
    fun getQuestions_success_decodesHtmlAndCombinesOptions() = runTest {
        val result = repository.getQuestions(amount = 1, categoryId = 9)

        assertTrue(result.isSuccess)
        val questions = result.getOrNull()!!
        assertEquals(1, questions.size)

        val q = questions[0]
        assertEquals("What is the capital of France?", q.question)
        assertEquals("Paris", q.correctAnswer)
        assertEquals(4, q.allShuffledOptions.size)
        assertTrue(q.allShuffledOptions.contains("Paris"))
    }

    @Test
    fun getQuestions_apiErrorCode_returnsFailure() = runTest {
        fakeApiService.shouldReturnApiError = true

        val result = repository.getQuestions(amount = 10)

        assertTrue(result.isFailure)
    }
}

class FakeOpenTriviaApiService : OpenTriviaApiService {
    var shouldReturnApiError: Boolean = false

    override suspend fun getCategories(): QuizCategoryResponseDto {
        return QuizCategoryResponseDto(
            triviaCategories = listOf(
                QuizCategoryDto(id = 9, name = "General &amp; Knowledge"),
                QuizCategoryDto(id = 10, name = "Books &quot;Classics&quot;")
            )
        )
    }

    override suspend fun getQuestions(
        amount: Int,
        categoryId: Int?,
        difficulty: String?,
        type: String?
    ): QuizQuestionsResponseDto {
        if (shouldReturnApiError) {
            return QuizQuestionsResponseDto(responseCode = 1, results = emptyList())
        }

        return QuizQuestionsResponseDto(
            responseCode = 0,
            results = listOf(
                QuestionDto(
                    category = "General Knowledge",
                    type = "multiple",
                    difficulty = "easy",
                    question = "What is the capital of France?",
                    correctAnswer = "Paris",
                    incorrectAnswers = listOf("London", "Berlin", "Madrid")
                )
            )
        )
    }
}
