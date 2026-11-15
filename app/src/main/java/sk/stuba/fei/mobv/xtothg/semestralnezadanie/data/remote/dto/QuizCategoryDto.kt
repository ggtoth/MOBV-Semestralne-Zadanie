package sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.remote.dto

import com.google.gson.annotations.SerializedName

data class QuizCategoryResponseDto(
    @SerializedName("trivia_categories")
    val triviaCategories: List<QuizCategoryDto>
)

data class QuizCategoryDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("name")
    val name: String
)
