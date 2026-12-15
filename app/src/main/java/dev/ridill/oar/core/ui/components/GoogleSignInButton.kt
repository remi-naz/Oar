package dev.ridill.oar.core.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.common.SignInButton

/** The Play Services sign-in button, so it stays Android-only. */
@Composable
internal fun GoogleSignInButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = {
            SignInButton(it).apply {
                this.setStyle(SignInButton.SIZE_WIDE, SignInButton.COLOR_AUTO)
                this.setOnClickListener { onClick() }
            }
        },
        modifier = modifier
    )
}
