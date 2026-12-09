package dev.ridill.oar.core.ui.components

import androidx.annotation.RawRes
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalResources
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
fun LottieAnim(
    @RawRes resId: Int,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    dynamicProperties: LottieDynamicProperties? = null
) {
    val composition = rememberRawResComposition(resId)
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
fun ManualLottieAnim(
    @RawRes resId: Int,
    progress: () -> Float,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    dynamicProperties: LottieDynamicProperties? = null
) {
    val composition = rememberRawResComposition(resId)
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
fun InfiniteLottieAnim(
    @RawRes resId: Int,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    dynamicProperties: LottieDynamicProperties? = null
) {
    val composition = rememberRawResComposition(resId)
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

/**
 * Loads an animation JSON from `res/raw`. Android-only until the files move to Compose
 * Resources, which is the only part of these composables tied to Android.
 */
@Composable
private fun rememberRawResComposition(@RawRes resId: Int): LottieComposition? {
    val resources = LocalResources.current
    val composition by rememberLottieComposition(resources, resId) {
        val json = withContext(Dispatchers.IO) {
            resources.openRawResource(resId).bufferedReader().use { it.readText() }
        }
        LottieCompositionSpec.JsonString(json)
    }
    return composition
}
