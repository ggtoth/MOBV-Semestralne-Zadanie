package sk.stuba.fei.mobv.xtothg.semestralnezadanie.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.local.db.entity.QuizResultWithAnswers
import sk.stuba.fei.mobv.xtothg.semestralnezadanie.data.repository.QuizLocalRepository
import javax.inject.Inject

enum class SortOrder(val label: String) {
    NEWEST("Newest First"),
    BEST_SCORE("Best Score"),
    FASTEST_TIME("Fastest Time")
}

data class HistoryUiState(
    val results: List<QuizResultWithAnswers> = emptyList(),
    val availableCategories: List<String> = emptyList(),
    val selectedCategory: String? = null,
    val selectedSortOrder: SortOrder = SortOrder.NEWEST,
    val marathonPersonalBestId: Long? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val quizLocalRepository: QuizLocalRepository
) : ViewModel() {

    private val _sortOrder = MutableStateFlow(SortOrder.NEWEST)
    val sortOrder: StateFlow<SortOrder> = _sortOrder

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory

    @OptIn(ExperimentalCoroutinesApi::class)
    private val rawResults = _sortOrder.flatMapLatest { sort ->
        when (sort) {
            SortOrder.NEWEST -> quizLocalRepository.getAllQuizResultsWithAnswers()
            SortOrder.BEST_SCORE -> quizLocalRepository.getQuizResultsSortedByScore()
            SortOrder.FASTEST_TIME -> quizLocalRepository.getQuizResultsSortedByDuration()
        }
    }

    val uiState: StateFlow<HistoryUiState> = combine(
        rawResults,
        _sortOrder,
        _selectedCategory,
        quizLocalRepository.getMarathonPersonalBestResult()
    ) { results, sort, categoryFilter, marathonBestEntity ->
        val categories = results.map { it.quizResult.category }.distinct().sorted()
        val filteredResults = if (categoryFilter.isNullOrEmpty() || categoryFilter == "All Categories") {
            results
        } else {
            results.filter { it.quizResult.category.equals(categoryFilter, ignoreCase = true) }
        }

        HistoryUiState(
            results = filteredResults,
            availableCategories = listOf("All Categories") + categories,
            selectedCategory = categoryFilter,
            selectedSortOrder = sort,
            marathonPersonalBestId = marathonBestEntity?.id,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HistoryUiState(isLoading = true)
    )

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
    }

    fun setSelectedCategory(category: String?) {
        _selectedCategory.value = if (category == "All Categories") null else category
    }

    fun deleteQuizResult(id: Long) {
        viewModelScope.launch {
            quizLocalRepository.deleteQuizResultById(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            quizLocalRepository.clearAllHistory()
        }
    }
}
