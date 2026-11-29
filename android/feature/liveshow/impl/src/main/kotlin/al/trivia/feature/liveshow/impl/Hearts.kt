package al.trivia.feature.liveshow.impl

import al.trivia.core.designsystem.generated.TokensBase
import al.trivia.core.designsystem.generated.TokensLight
import al.trivia.core.designsystem.generated.TokensOverlay
import al.trivia.core.ui.formatCount
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role

private const val HEART = "❤️"
private const val RISE_STEPS = 6

/** Like button with the running total; each tap floats a heart up for motion.reactionFloat. */
@Composable
internal fun Hearts(likes: Long, onLike: () -> Unit, modifier: Modifier = Modifier) {
    val floating = remember { mutableStateListOf<Long>() }
    var nextId by remember { mutableLongStateOf(0L) }
    Box(modifier, contentAlignment = Alignment.BottomCenter) {
        floating.forEach { id -> key(id) { FloatingHeart(onDone = { floating.remove(id) }) } }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(TokensBase.spaceXs)) {
            Text(formatCount(likes, LocalConfiguration.current.locales[0]), color = TokensOverlay.overlayText, fontSize = TokensBase.fontSizeCaption)
            val label = stringResource(R.string.live_like)
            Box(
                Modifier
                    .size(TokensBase.touchMin)
                    .background(TokensLight.themePrimary, CircleShape)
                    .clickable(onClickLabel = label, role = Role.Button) {
                        onLike()
                        floating.add(nextId++)
                    },
                contentAlignment = Alignment.Center,
            ) { Text(HEART) }
        }
    }
}

@Composable
private fun FloatingHeart(onDone: () -> Unit) {
    val rise = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        rise.animateTo(1f, tween(TokensBase.motionReactionFloat.toInt(), easing = LinearEasing))
        onDone()
    }
    Text(
        HEART,
        fontSize = TokensBase.fontSizeTitle,
        modifier = Modifier.graphicsLayer {
            translationY = -rise.value * RISE_STEPS * TokensBase.spaceXl.toPx()
            alpha = 1f - rise.value
        },
    )
}
