package io.github.mayhemvc.gamesvault.model

// Item busca (resultado da API)
data class GameSummary(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val released: String?,
    val rating: Double?,
)

// Dados de um jogo (detalhe)
data class GameDetail(
    val id: Int,
    val name: String,
    val description: String?,
    val imageUrl: String?,
    val released: String?,
    val developer: String?,
    val publisher: String?,
    val genres: List<String>,
    val rating: Double?,
    val totalHours: Int?,
)

// Jogo guardado no cofre, com o progresso em horas
data class VaultGame(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val genre: String?,
    val currentHours: Int = 0,
    val totalHours: Int?,
) {
    init {
        require(currentHours >= 0) { "As horas jogadas não podem ser negativas" }
        totalHours?.let {
            require(currentHours <= it) { "As horas jogadas não podem passar do total" }
        }
    }

    // Porcentagem de 0 a 100; null quando não há total
    val progressPercentage: Int?
        get() = if (totalHours == null || totalHours == 0) null
        else currentHours * 100 / totalHours

    fun plusHour(): VaultGame? {
        return try {
            copy(currentHours = currentHours + 1)
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    fun minusHour(): VaultGame? {
        return try {
            copy(currentHours = currentHours - 1)
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}
