package io.github.mayhemvc.gamesvault.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import io.github.mayhemvc.gamesvault.ui.components.ErrorState
import io.github.mayhemvc.gamesvault.ui.components.LoadingState
import io.github.mayhemvc.gamesvault.ui.detail.DetailScreen
import io.github.mayhemvc.gamesvault.ui.detail.DetailUiState
import io.github.mayhemvc.gamesvault.ui.detail.DetailViewModel
import io.github.mayhemvc.gamesvault.ui.explore.ExploreScreen
import io.github.mayhemvc.gamesvault.ui.explore.ExploreViewModel
import io.github.mayhemvc.gamesvault.ui.vault.VaultScreen
import io.github.mayhemvc.gamesvault.ui.vault.VaultViewModel

@Composable
fun AppNavigation() {
    // rotas. A última da lista é a tela visível.
    // Vault primeiro
    val backStack = rememberNavBackStack(AppRoute.Vault)

    NavDisplay(
        backStack = backStack,
        // Voltar = tirar a ultima tela
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<AppRoute.Vault> {
                val viewModel: VaultViewModel = viewModel()
                val games by viewModel.games.collectAsStateWithLifecycle()
                VaultScreen(
                    games = games,
                    onGameClick = { id -> backStack.add(AppRoute.Detail(id)) },
                    onExploreClick = { backStack.add(AppRoute.Explore) },
                )
            }

            entry<AppRoute.Explore> {
                val viewModel: ExploreViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                ExploreScreen(
                    query = uiState.query,
                    onQueryChange = viewModel::onQueryChange,
                    onSearch = viewModel::onSearch,
                    searchState = uiState.searchState,
                    onGameClick = { id -> backStack.add(AppRoute.Detail(id)) },
                    onBack = { backStack.removeLastOrNull() },
                )
            }

            entry<AppRoute.Detail> { route ->
                val viewModel = viewModel { DetailViewModel(route.gameId) }
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val vaultGame by viewModel.vaultGame.collectAsStateWithLifecycle()
                when (val state = uiState) {
                    DetailUiState.Loading -> LoadingState()
                    is DetailUiState.Error -> ErrorState(
                        message = state.message,
                        onRetry = viewModel::loadGame,
                    )
                    is DetailUiState.Success -> DetailScreen(
                        game = state.game,
                        vaultGame = vaultGame,
                        onAddToVault = viewModel::onAddToVault,
                        onPlusHour = viewModel::onPlusHour,
                        onMinusHour = viewModel::onMinusHour,
                        onBack = { backStack.removeLastOrNull() },
                    )
                }
            }
        },
    )
}
