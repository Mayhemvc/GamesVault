package io.github.mayhemvc.gamesvault.ui.vault

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mayhemvc.gamesvault.model.SampleData
import io.github.mayhemvc.gamesvault.model.VaultGame
import io.github.mayhemvc.gamesvault.ui.components.EmptyState
import io.github.mayhemvc.gamesvault.ui.components.GameCover
import io.github.mayhemvc.gamesvault.ui.components.GenreBadge
import io.github.mayhemvc.gamesvault.ui.theme.GamesVaultTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaultScreen(
    games: List<VaultGame>,
    onGameClick: (Int) -> Unit,
    onExploreClick: () -> Unit,
) {
    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Meu Cofre") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onExploreClick) { Text("Explorar") }
        },
    ) { padding ->
        if (games.isEmpty()) {
            EmptyState(
                message = "Seu cofre está vazio. Toque em Explorar para adicionar jogos.",
                modifier = Modifier.padding(padding),
            )
        } else {
            LazyColumn(modifier = Modifier.padding(padding)) {
                // key = id ajuda o Compose a identificar cada item da lista
                items(games, key = { it.id }) { game ->
                    VaultGameRow(game = game, onClick = { onGameClick(game.id) })
                }
            }
        }
    }
}

@Composable
private fun VaultGameRow(game: VaultGame, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(8.dp),
    ) {
        GameCover(
            imageUrl = game.imageUrl,
            contentDescription = "Capa de ${game.name}",
            modifier = Modifier.size(width = 80.dp, height = 120.dp),
        )
        Column(
            modifier = Modifier
                .padding(start = 16.dp)
                .align(Alignment.CenterVertically),
        ) {
            Text(text = game.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Só mostra a etiqueta se houver gênero
                game.genre?.let {
                    GenreBadge(text = it, modifier = Modifier.padding(end = 12.dp))
                }
                Text(text = "${game.currentHours} horas", fontSize = 14.sp)
            }
        }
    }
}

@Preview
@Composable
private fun VaultScreenPreview() {
    GamesVaultTheme {
        VaultScreen(games = SampleData.vaultGames, onGameClick = {}, onExploreClick = {})
    }
}

@Preview
@Composable
private fun VaultScreenEmptyPreview() {
    GamesVaultTheme {
        VaultScreen(games = emptyList(), onGameClick = {}, onExploreClick = {})
    }
}
