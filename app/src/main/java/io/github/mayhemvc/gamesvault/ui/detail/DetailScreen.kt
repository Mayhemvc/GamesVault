package io.github.mayhemvc.gamesvault.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mayhemvc.gamesvault.R
import io.github.mayhemvc.gamesvault.model.GameDetail
import io.github.mayhemvc.gamesvault.model.SampleData
import io.github.mayhemvc.gamesvault.model.VaultGame
import io.github.mayhemvc.gamesvault.ui.components.GameCover
import io.github.mayhemvc.gamesvault.ui.components.GenreBadge
import io.github.mayhemvc.gamesvault.ui.theme.GamesVaultTheme
import io.github.mayhemvc.gamesvault.ui.theme.ProgressButtonGreen

@OptIn(ExperimentalLayoutApi::class) // FlowRow ainda é experimental
@Composable
fun DetailScreen(
    game: GameDetail,
    vaultGame: VaultGame?,
    onAddToVault: () -> Unit,
    onPlusHour: () -> Unit,
    onMinusHour: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(bottom = 24.dp),
    ) {
        // Cabeçalho: capa + degradê + botão voltar + título e etiquetas
        Box(modifier = Modifier.fillMaxWidth().height(350.dp)) {
            GameCover(
                imageUrl = game.imageUrl,
                contentDescription = "Capa de ${game.name}",
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(listOf(Color(0xE6141417), Color(0x00141317))),
                    ),
            )
            IconButton(onClick = onBack, modifier = Modifier.statusBarsPadding()) {
                Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Voltar")
            }
            Column(modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                Text(
                    text = game.name,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    GenreBadge(game.genres.firstOrNull() ?: "Geral")
                    game.totalHours?.let { GenreBadge("${it}h campanha") }
                    game.rating?.let { GenreBadge("★ $it") }
                }
            }
        }

        InfoCard(title = "Sinopse") {
            Text(
                text = game.description ?: "Sem descrição disponível.",
                fontSize = 14.sp,
                lineHeight = 22.sp,
            )
        }

        InfoCard(title = "Progresso do Jogo") {
            ProgressContent(
                vaultGame = vaultGame,
                onAddToVault = onAddToVault,
                onPlusHour = onPlusHour,
                onMinusHour = onMinusHour,
            )
        }

        InfoCard(title = "Detalhes") {
            HorizontalDivider(modifier = Modifier.padding(bottom = 8.dp))
            DetailLine("Desenvolvedor", game.developer ?: "Desconhecido")
            DetailLine("Distribuidora", game.publisher ?: "Desconhecido")
            DetailLine("Lançamento", game.released ?: "Desconhecido")
            DetailLine("Gêneros", game.genres.joinToString(", ").ifEmpty { "Desconhecido" })
        }
    }
}

@Composable
private fun InfoCard(title: String, content: @Composable () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            content()
        }
    }
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
        Text(text = label)
        Text(
            text = value,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ProgressContent(
    vaultGame: VaultGame?,
    onAddToVault: () -> Unit,
    onPlusHour: () -> Unit,
    onMinusHour: () -> Unit,
) {
    if (vaultGame == null) {
        Button(onClick = onAddToVault, modifier = Modifier.fillMaxWidth()) {
            Text("Adicionar ao cofre")
        }
        return
    }

    val total = vaultGame.totalHours
    val percentage = vaultGame.progressPercentage

    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
        Text(
            text = if (total != null) "${vaultGame.currentHours} / $total horas"
            else "${vaultGame.currentHours} horas · duração desconhecida",
            fontSize = 12.sp,
            modifier = Modifier.weight(1f),
        )
        if (percentage != null) {
            Text(text = "$percentage%", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
    if (percentage != null) {
        LinearProgressIndicator(
            progress = { percentage / 100f },
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.Center,
    ) {
        // − desativado em 0; + desativado no total (se o total for conhecido)
        RoundButton(
            text = "−",
            description = "Diminuir horas",
            enabled = vaultGame.currentHours > 0,
            onClick = onMinusHour,
        )
        Spacer(modifier = Modifier.size(16.dp))
        RoundButton(
            text = "+",
            description = "Aumentar horas",
            enabled = total == null || vaultGame.currentHours < total,
            onClick = onPlusHour,
        )
    }
}

@Composable
private fun RoundButton(text: String, description: String, enabled: Boolean, onClick: () -> Unit) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .size(40.dp)
            .background(if (enabled) ProgressButtonGreen else Color.Gray, CircleShape)
            .semantics { contentDescription = description }, // leitores de tela
    ) {
        Text(text = text, color = Color.White, fontSize = 20.sp)
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailScreenPreview() {
    GamesVaultTheme {
        DetailScreen(
            game = SampleData.eldenRing,
            vaultGame = SampleData.vaultGames[0],
            onAddToVault = {},
            onPlusHour = {},
            onMinusHour = {},
            onBack = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DetailScreenNotInVaultPreview() {
    GamesVaultTheme {
        DetailScreen(
            game = SampleData.redDead,
            vaultGame = null,
            onAddToVault = {},
            onPlusHour = {},
            onMinusHour = {},
            onBack = {},
        )
    }
}
