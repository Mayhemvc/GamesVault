package io.github.mayhemvc.gamesvault.ui.explore

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mayhemvc.gamesvault.R
import io.github.mayhemvc.gamesvault.model.GameSummary
import io.github.mayhemvc.gamesvault.model.SampleData
import io.github.mayhemvc.gamesvault.ui.components.EmptyState
import io.github.mayhemvc.gamesvault.ui.components.ErrorState
import io.github.mayhemvc.gamesvault.ui.components.GameCover
import io.github.mayhemvc.gamesvault.ui.components.LoadingState
import io.github.mayhemvc.gamesvault.ui.theme.GamesVaultTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    searchState: SearchState,
    onGameClick: (Int) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Explorar") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Voltar")
                    }
                },
            )
        },
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    label = { Text("Nome do jogo") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                    modifier = Modifier.weight(1f),
                )
                Button(onClick = onSearch, modifier = Modifier.padding(start = 8.dp)) {
                    Text("Buscar")
                }
            }
            // Uma tela diferente para cada estado da busca
            when (searchState) {
                SearchState.Idle -> EmptyState("Digite o nome de um jogo e toque em Buscar.")
                SearchState.Loading -> LoadingState()
                SearchState.Empty -> EmptyState("Nenhum jogo encontrado.")
                is SearchState.Error -> ErrorState(message = searchState.message, onRetry = onSearch)
                is SearchState.Success -> LazyColumn {
                    items(searchState.results, key = { it.id }) { game ->
                        ResultRow(game = game, onClick = { onGameClick(game.id) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultRow(game: GameSummary, onClick: () -> Unit) {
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
            // Campos opcionais: só aparecem se não forem nulos
            game.released?.let {
                Text(text = "Lançamento: $it", fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
            }
            game.rating?.let {
                Text(text = "★ $it", fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Preview
@Composable
private fun ExploreScreenPreview() {
    GamesVaultTheme {
        ExploreScreen(
            query = "souls",
            onQueryChange = {},
            onSearch = {},
            searchState = SearchState.Success(SampleData.summaries),
            onGameClick = {},
            onBack = {},
        )
    }
}
