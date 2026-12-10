package io.github.mayhemvc.gamesvault.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import io.github.mayhemvc.gamesvault.model.SampleData
import io.github.mayhemvc.gamesvault.model.VaultGame
import io.github.mayhemvc.gamesvault.ui.components.EmptyState
import io.github.mayhemvc.gamesvault.ui.detail.DetailScreen
import io.github.mayhemvc.gamesvault.ui.explore.ExploreScreen
import io.github.mayhemvc.gamesvault.ui.vault.VaultScreen

@Composable
fun AppNavigation() {
    // rotas. A última da lista é a tela visível.
    // Vault primeiro
    val backStack = rememberNavBackStack(AppRoute.Vault)

    var query by remember { mutableStateOf("") }
    var vault by remember { mutableStateOf(emptyList<VaultGame>()) }

    NavDisplay(
        backStack = backStack,
        // Voltar = tirar a ultima tela
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<AppRoute.Vault> {
                VaultScreen(
                    games = vault,
                    onGameClick = { id -> backStack.add(AppRoute.Detail(id)) },
                    onExploreClick = { backStack.add(AppRoute.Explore) },
                )
            }

            entry<AppRoute.Explore> {
                ExploreScreen(
                    query = query,
                    onQueryChange = { query = it },
                    onSearch = {},
                    results = SampleData.summaries.filter { it.name.contains(query, ignoreCase = true) },
                    onGameClick = { id -> backStack.add(AppRoute.Detail(id)) },
                    onBack = { backStack.removeLastOrNull() },
                )
            }

            entry<AppRoute.Detail> { route ->
                val game = SampleData.details.find { it.id == route.gameId }
                if (game == null) {
                    EmptyState("Jogo não encontrado.")
                    return@entry
                }
                DetailScreen(
                    game = game,
                    vaultGame = vault.find { it.id == game.id },
                    onAddToVault = {
                        vault = vault + VaultGame(
                            id = game.id,
                            name = game.name,
                            imageUrl = game.imageUrl,
                            genre = game.genres.firstOrNull(),
                            totalHours = game.totalHours,
                        )
                    },
                    onPlusHour = {
                        vault = vault.map { if (it.id == game.id) it.plusHour() ?: it else it }
                    },
                    onMinusHour = {
                        vault = vault.map { if (it.id == game.id) it.minusHour() ?: it else it }
                    },
                    onBack = { backStack.removeLastOrNull() },
                )
            }
        },
    )
}
