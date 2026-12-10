package io.github.mayhemvc.gamesvault.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage

private val PlaceholderColor = Color(0xFF2A2A33)

// Cover: baixa a imagem pela (Coil); se não tiver URL mostra em cinza
@Composable
fun GameCover(
    imageUrl: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    if (imageUrl == null) {
        Box(modifier = modifier.background(PlaceholderColor))
    } else {
        AsyncImage(
            model = imageUrl,
            contentDescription = contentDescription,
            modifier = modifier,
            placeholder = ColorPainter(PlaceholderColor),
            error = ColorPainter(PlaceholderColor),
            contentScale = ContentScale.Crop,
        )
    }
}
