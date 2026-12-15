package dev.ridill.oar.core.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import coil3.compose.AsyncImage
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.ic_outlined_image_not_found
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
internal fun OarImage(
    url: String,
    contentDescription: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    shape: CornerBasedShape = CircleShape,
    errorRes: DrawableResource? = Res.drawable.ic_outlined_image_not_found,
    placeholderRes: DrawableResource? = null
) {
    AsyncImage(
        model = url,
        contentDescription = contentDescription,
        modifier = modifier
            .clip(shape)
            .size(size),
        contentScale = contentScale,
        error = errorRes?.let { painterResource(it) },
        placeholder = placeholderRes?.let { painterResource(it) }
    )
}