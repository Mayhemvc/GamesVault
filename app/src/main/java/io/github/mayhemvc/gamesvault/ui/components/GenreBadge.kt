package io.github.mayhemvc.gamesvault.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.mayhemvc.gamesvault.ui.theme.BadgeBackground

@Composable
fun GenreBadge(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontSize = 12.sp,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
            .background(BadgeBackground, RoundedCornerShape(13.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
    )
}
