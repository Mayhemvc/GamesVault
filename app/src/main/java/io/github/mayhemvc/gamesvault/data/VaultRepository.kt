package io.github.mayhemvc.gamesvault.data

import io.github.mayhemvc.gamesvault.model.VaultGame
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Cofre guardado só em memória (some quando o app fecha).
object VaultRepository {

    private val _games = MutableStateFlow<List<VaultGame>>(emptyList())
    val games: StateFlow<List<VaultGame>> = _games.asStateFlow()

    fun add(game: VaultGame) {
        // Nao deixa o mesmo jogo entrar
        _games.update { list ->
            if (list.any { it.id == game.id }) list else list + game
        }
    }

    fun plusHour(id: Int) = changeGame(id) { it.plusHour() }

    fun minusHour(id: Int) = changeGame(id) { it.minusHour() }

    private fun changeGame(id: Int, change: (VaultGame) -> VaultGame?) {
        _games.update { list ->
            list.map { game -> if (game.id == id) change(game) ?: game else game }
        }
    }
}
