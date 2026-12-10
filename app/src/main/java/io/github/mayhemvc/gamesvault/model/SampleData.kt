package io.github.mayhemvc.gamesvault.model

// Dados de exemplo: usados só em @Preview e na demo temporária da MainActivity
object SampleData {
    val eldenRing = GameDetail(
        id = 1,
        name = "Elden Ring",
        description = "Levante-se, Maculado, e seja guiado pela graça para se tornar um Lorde Prístino nas Terras Intermédias.",
        imageUrl = null,
        released = "2022-02-25",
        developer = "FromSoftware",
        publisher = "Bandai Namco",
        genres = listOf("RPG", "Ação", "Souls-like"),
        rating = 4.4,
        totalHours = 150,
    )

    val hollowKnight = GameDetail(
        id = 2,
        name = "Hollow Knight",
        description = "Desça às profundezas de um reino subterrâneo esquecido de insetos e heróis arruinados.",
        imageUrl = null,
        released = "2017-02-24",
        developer = "Team Cherry",
        publisher = "Team Cherry",
        genres = listOf("Metroidvania", "Indie"),
        rating = 4.5,
        totalHours = 70,
    )

    // Vários campos nulos, para testar os casos "sem dado"
    val redDead = GameDetail(
        id = 3,
        name = "Red Dead Redemption 2",
        description = null,
        imageUrl = null,
        released = null,
        developer = null,
        publisher = null,
        genres = emptyList(),
        rating = null,
        totalHours = null,
    )

    val details = listOf(eldenRing, hollowKnight, redDead)

    val summaries = details.map {
        GameSummary(it.id, it.name, it.imageUrl, it.released, it.rating)
    }

    val vaultGames = listOf(
        VaultGame(1, "Elden Ring", null, "RPG", currentHours = 120, totalHours = 150),
        VaultGame(2, "Hollow Knight", null, "Metroidvania", currentHours = 45, totalHours = 70),
        VaultGame(3, "Red Dead Redemption 2", null, null, currentHours = 10, totalHours = null),
    )
}
