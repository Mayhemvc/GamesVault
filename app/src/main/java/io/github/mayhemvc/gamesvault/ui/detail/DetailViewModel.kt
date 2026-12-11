package io.github.mayhemvc.gamesvault.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.mayhemvc.gamesvault.data.GamesRepository
import io.github.mayhemvc.gamesvault.data.VaultRepository
import io.github.mayhemvc.gamesvault.data.errorMessage
import io.github.mayhemvc.gamesvault.model.GameDetail
import io.github.mayhemvc.gamesvault.model.VaultGame
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(val game: GameDetail) : DetailUiState
    data class Error(val message: String) : DetailUiState
}

// Recebe o id do jogo pela rota AppRoute.Detail(gameId)
class DetailViewModel(private val gameId: Int) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    val vaultGame: StateFlow<VaultGame?> = VaultRepository.games
        .map { list -> list.find { it.id == gameId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        loadGame()
    }

    // botão "Tentar de novo"
    fun loadGame() {
        viewModelScope.launch {
            _uiState.value = DetailUiState.Loading
            try {
                _uiState.value = DetailUiState.Success(GamesRepository.getDetail(gameId))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = DetailUiState.Error(errorMessage(e))
            }
        }
    }

    fun onAddToVault() {
        // Só a adicionar depois que o jogo carregou
        val game = (_uiState.value as? DetailUiState.Success)?.game ?: return
        VaultRepository.add(
            VaultGame(
                id = game.id,
                name = game.name,
                imageUrl = game.imageUrl,
                genre = game.genres.firstOrNull(),
                totalHours = game.totalHours,
            )
        )
    }

    fun onPlusHour() = VaultRepository.plusHour(gameId)

    fun onMinusHour() = VaultRepository.minusHour(gameId)
}
