package al.trivia.feature.liveshow.impl

import al.trivia.core.data.LiveShowEvent
import al.trivia.core.designsystem.generated.TokensBase
import al.trivia.core.designsystem.generated.TokensOverlay
import al.trivia.core.ui.formatCount
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight

/** Question over the scrim: number, text, timer bar, then options; after the reveal, answer bars and players left. */
@Composable
internal fun QuestionCard(state: LiveShowState, onPick: (Int) -> Unit, modifier: Modifier = Modifier) {
    val question = state.question ?: return
    val reveal = state.reveal?.takeIf { it.index == question.index }
    Column(
        modifier
            .fillMaxWidth()
            .background(TokensOverlay.overlayScrim, RoundedCornerShape(TokensBase.radiusMd))
            .padding(TokensBase.spaceMd),
        verticalArrangement = Arrangement.spacedBy(TokensBase.spaceSm),
    ) {
        Text(
            stringResource(R.string.live_question_of, question.index, question.total),
            color = TokensOverlay.overlayTextMuted,
            fontSize = TokensBase.fontSizeCaption,
        )
        Text(
            question.text,
            color = TokensOverlay.overlayText,
            fontSize = TokensBase.fontSizeQuestion,
            fontWeight = FontWeight(TokensBase.fontWeightSemibold),
        )
        if (reveal == null) TimerBar(question)
        question.options.forEachIndexed { i, option ->
            OptionRow(
                text = option,
                look = optionLook(i, state.picked, reveal),
                share = reveal?.let { it.optionCounts[i].toFloat() / it.optionCounts.sum().coerceAtLeast(1) },
                count = reveal?.optionCounts?.get(i),
                enabled = state.open && !state.out && state.picked == null,
                onClick = { onPick(i) },
            )
        }
        if (reveal != null) {
            Text(
                stringResource(R.string.live_players_left, formatCount(reveal.playersRemaining, LocalConfiguration.current.locales[0])),
                color = TokensOverlay.overlayText,
                fontSize = TokensBase.fontSizeCaption,
            )
        }
    }
}

@Composable
private fun TimerBar(question: LiveShowEvent.QuestionOpen) {
    val left = remember(question.index) { Animatable(1f) }
    LaunchedEffect(question.index) { left.animateTo(0f, tween(question.timerMs.toInt(), easing = LinearEasing)) }
    Box(
        Modifier
            .fillMaxWidth()
            .height(TokensBase.spaceSm)
            .clip(RoundedCornerShape(TokensBase.radiusPill))
            .background(TokensOverlay.overlayTextMuted.copy(alpha = 0.3f)),
    ) {
        Box(Modifier.fillMaxWidth(left.value).fillMaxHeight().background(TokensOverlay.overlayText))
    }
}
