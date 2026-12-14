package dev.ridill.oar.onboarding.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.ridill.oar.core.ui.components.LottieFile
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.unit.dp
import dev.ridill.oar.shared.resources.Res
import dev.ridill.oar.shared.resources.app_name
import dev.ridill.oar.shared.resources.onboarding_page_welcome_title
import dev.ridill.oar.core.ui.components.DisplayMediumText
import dev.ridill.oar.core.ui.components.LottieAnim
import dev.ridill.oar.core.ui.theme.spacing
import io.github.alexzhirkevich.compottie.dynamic.rememberLottieDynamicProperties

@Composable
fun WelcomeMessagePage(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(MaterialTheme.spacing.large),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        DisplayMediumText(
            text = stringResource(
                Res.string.onboarding_page_welcome_title,
                stringResource(Res.string.app_name)
            ),
            modifier = Modifier
                .padding(vertical = MaterialTheme.spacing.medium)
        )

        val contentColor = MaterialTheme.colorScheme.onPrimary
        val accentColor = MaterialTheme.colorScheme.inversePrimary
        val dynamicProperties = rememberLottieDynamicProperties(contentColor, accentColor) {
            // light blue "trait" layers
            (1..5).forEach { i ->
                shapeLayer("trait | $i") {
                    stroke("**", "Contour 1") { color { accentColor } }
                }
            }
            // everything else
            listOf(
                "rond",
                "rectangle",
                "rectangle 2",
                "ligne 1",
                "ligne 2",
                "billet 1",
                "billet 2"
            ).forEach { layer ->
                shapeLayer(layer) {
                    stroke("**", "Contour 1") { color { contentColor } }
                }
            }
        }
        LottieAnim(
            file = LottieFile.WALLET,
            modifier = Modifier
                .fillMaxWidth()
                .height(WelcomeAnimHeight),
            dynamicProperties = dynamicProperties
        )
    }
}

private val WelcomeAnimHeight = 200.dp