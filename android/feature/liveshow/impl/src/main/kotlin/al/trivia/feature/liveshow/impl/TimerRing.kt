package al.trivia.feature.liveshow.impl

import al.trivia.core.data.LiveShowEvent
import al.trivia.core.designsystem.generated.TokensBase
import al.trivia.core.designsystem.generated.TokensOverlay
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight

/** Question number inside a ring that empties over the question's timer; replaces the caption and the timer bar. */
@Composable
internal fun TimerRing(question: LiveShowEvent.QuestionOpen, modifier: Modifier = Modifier) {
    val left = remember(question.index) { Animatable(1f) }
    LaunchedEffect(question.index) { left.animateTo(0f, tween(question.timerMs.toInt(), easing = LinearEasing)) }
    val label = stringResource(R.string.live_question_of, question.index, question.total)
    Box(
        modifier
            .size(TokensBase.touchMin)
            .clearAndSetSemantics { contentDescription = label }
            .drawBehind {
                val stroke = TokensBase.spaceXs.toPx()
                val inset = Offset(stroke / 2, stroke / 2)
                val ring = Size(size.width - stroke, size.height - stroke)
                drawArc(TokensOverlay.overlayTextMuted.copy(alpha = 0.3f), 0f, 360f, false, inset, ring, style = Stroke(stroke))
                drawArc(TokensOverlay.overlayText, -90f, 360f * left.value, false, inset, ring, style = Stroke(stroke))
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            question.index.toString(),
            color = TokensOverlay.overlayText,
            fontSize = TokensBase.fontSizeBody,
            fontWeight = FontWeight(TokensBase.fontWeightBold),
        )
    }
}
