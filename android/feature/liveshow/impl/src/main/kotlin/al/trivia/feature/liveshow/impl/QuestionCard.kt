package al.trivia.feature.liveshow.impl

import al.trivia.core.designsystem.generated.TokensBase
import al.trivia.core.designsystem.generated.TokensOverlay
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight

/** Lower-third strip: timer ring with the question number, the question, then the options (side by side when they fit). */
@Composable
internal fun QuestionCard(state: LiveShowState, onPick: (Int) -> Unit, modifier: Modifier = Modifier) {
    val question = state.question ?: return
    val reveal = state.reveal?.takeIf { it.index == question.index }
    Column(
        modifier
            .fillMaxWidth()
            .background(TokensOverlay.overlayScrim, RoundedCornerShape(TokensBase.radiusMd))
            .padding(TokensBase.spaceSm),
        verticalArrangement = Arrangement.spacedBy(TokensBase.spaceSm),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(TokensBase.spaceSm), verticalAlignment = Alignment.CenterVertically) {
            TimerRing(question)
            Text(
                question.text,
                color = TokensOverlay.overlayText,
                fontSize = TokensBase.fontSizeBody,
                fontWeight = FontWeight(TokensBase.fontWeightSemibold),
            )
        }
        Options(question.options) { i, compact, optionModifier ->
            OptionRow(
                text = question.options[i],
                look = optionLook(i, state.picked, reveal),
                share = reveal?.let { it.optionCounts[i].toFloat() / it.optionCounts.sum().coerceAtLeast(1) },
                count = reveal?.optionCounts?.get(i),
                enabled = state.open && !state.out && state.picked == null,
                compact = compact,
                onClick = { onPick(i) },
                modifier = optionModifier,
            )
        }
    }
}
