package io.github.mayhemvc.gamesvault.ui.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.mayhemvc.gamesvault.data.GamesRepository
import io.github.mayhemvc.gamesvault.data.errorMessage
import io.github.mayhemvc.gamesvault.model.GameSummary
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// estados possíveis na busca. "sealed" = só existem estes, e o "when" da tela
sealed interface SearchState {
    data object Idle : SearchState                                  // ainda não buscou
    data object Loading : SearchState                               // esperando a API
    data object Empty : SearchState                                 // buscou e não achou nada
    data class Success(val results: List<GameSummary>) : SearchState
    data class Error(val message: String) : SearchState
}

data class ExploreUiState(
    val query: String = "",
    val searchState: SearchState = SearchState.Idle,
)

class ExploreViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
    }

    fun onSearch() {
        val query = _uiState.value.query.trim()
        if (query.isEmpty()) return

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            setSearchState(SearchState.Loading)
            try {
                val results = GamesRepository.search(query)
                setSearchState(
                    if (results.isEmpty()) SearchState.Empty else SearchState.Success(results)
                )
            } catch (e: CancellationException) {
                throw e 
            } catch (e: Exception) {
                setSearchState(SearchState.Error(errorMessage(e)))
            }
        }
    }

    private fun setSearchState(state: SearchState) {
        _uiState.update { it.copy(searchState = state) }
    }
}
