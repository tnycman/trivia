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
internal fun QuestionCard(state: LiveShowState, onPick: (String) -> Unit, modifier: Modifier = Modifier) {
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
        Options(state.options.map { it.text }) { i, compact, optionModifier ->
            val option = state.options[i]
            val count = reveal?.let { it.optionCounts[option.id] ?: 0L }
            OptionRow(
                text = option.text,
                look = optionLook(option.id, state.picked, reveal),
                share = reveal?.let { (it.optionCounts[option.id] ?: 0L).toFloat() / it.optionCounts.values.sum().coerceAtLeast(1) },
                count = count,
                enabled = state.open && !state.out && state.picked == null,
                compact = compact,
                onClick = { onPick(option.id) },
                modifier = optionModifier,
            )
        }
    }
}
