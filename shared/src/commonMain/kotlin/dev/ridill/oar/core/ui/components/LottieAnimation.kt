package dev.ridill.oar.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import dev.ridill.oar.shared.resources.Res
import io.github.alexzhirkevich.compottie.Compottie
import io.github.alexzhirkevich.compottie.LottieComposition
import io.github.alexzhirkevich.compottie.LottieCompositionSpec
import io.github.alexzhirkevich.compottie.dynamic.LottieDynamicProperties
import io.github.alexzhirkevich.compottie.rememberLottieComposition
import io.github.alexzhirkevich.compottie.rememberLottiePainter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Plays the animation once. */
@Composable
internal fun LottieAnim(
    file: LottieFile,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    dynamicProperties: LottieDynamicProperties? = null
) {
    val composition = rememberLottieFileComposition(file)
    Image(
        painter = rememberLottiePainter(
            composition = composition,
            dynamicProperties = dynamicProperties
        ),
        contentDescription = null,
        modifier = modifier,
        contentScale = contentScale
    )
}

/** Shows the frame at [progress], from 0 to 1, so the caller drives the animation. */
@Composable
internal fun ManualLottieAnim(
    file: LottieFile,
    progress: () -> Float,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    dynamicProperties: LottieDynamicProperties? = null
) {
    val composition = rememberLottieFileComposition(file)
    Image(
        painter = rememberLottiePainter(
            composition = composition,
            progress = progress,
            dynamicProperties = dynamicProperties
        ),
        contentDescription = null,
        modifier = modifier,
        contentScale = contentScale
    )
}

/** Loops the animation for as long as it is shown. */
@Composable
internal fun InfiniteLottieAnim(
    file: LottieFile,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    dynamicProperties: LottieDynamicProperties? = null
) {
    val composition = rememberLottieFileComposition(file)
    Image(
        painter = rememberLottiePainter(
            composition = composition,
            iterations = Compottie.IterateForever,
            dynamicProperties = dynamicProperties
        ),
        contentDescription = null,
        modifier = modifier,
        contentScale = contentScale
    )
}

/** Lottie animations bundled in Compose Resources (`composeResources/files`). */
internal enum class LottieFile(val path: String) {
    EMPTY_LIST_GHOST("files/lottie_empty_list_ghost.json"),
    FINGERPRINT_SUCCESS("files/lottie_fingerprint_success.json"),
    WALLET("files/lottie_wallet.json")
}

@Composable
private fun rememberLottieFileComposition(file: LottieFile): LottieComposition? {
    val composition by rememberLottieComposition(file) {
        val json = withContext(Dispatchers.Default) {
            Res.readBytes(file.path).decodeToString()
        }
        LottieCompositionSpec.JsonString(json)
    }
    return composition
}
