package al.trivia.feature.liveshow.impl

import al.trivia.core.designsystem.generated.TokensBase
import al.trivia.core.designsystem.generated.TokensDark
import al.trivia.core.designsystem.generated.TokensLight
import al.trivia.core.designsystem.generated.TokensOverlay
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource

private const val DRIFT_MS = 6_000

/** Stand-in for the IVS video until the player lands (Phase 2): brand colours drifting behind the overlay. */
@Composable
internal fun FakeStream(modifier: Modifier = Modifier) {
    val drift by rememberInfiniteTransition(label = "stream").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(DRIFT_MS), RepeatMode.Reverse),
        label = "drift",
    )
    val colors = listOf(TokensLight.themePrimary, TokensDark.themeBg, TokensDark.themeSurface, TokensLight.themePrimary)
    Box(
        modifier.drawBehind {
            drawRect(
                Brush.linearGradient(
                    colors,
                    start = Offset(0f, size.height * drift),
                    end = Offset(size.width, size.height * (1f - drift)),
                ),
            )
        },
        contentAlignment = Alignment.Center,
    ) {
        Text(stringResource(R.string.live_demo_video), color = TokensOverlay.overlayTextMuted, fontSize = TokensBase.fontSizeCaption)
    }
}
