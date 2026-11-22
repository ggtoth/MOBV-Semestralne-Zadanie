package sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.remote.api

import retrofit2.http.GET
import retrofit2.http.Query
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.remote.dto.QuizCategoryResponseDto
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.remote.dto.QuizQuestionsResponseDto

interface OpenTriviaApiService {

    @GET("api_category.php")
    suspend fun getCategories(): QuizCategoryResponseDto

    @GET("api.php")
    suspend fun getQuestions(
        @Query("amount") amount: Int,
        @Query("category") categoryId: Int? = null,
        @Query("difficulty") difficulty: String? = null,
        @Query("type") type: String? = null
    ): QuizQuestionsResponseDto
}
