package al.trivia.feature.liveshow.impl

import al.trivia.core.data.LiveShowEvent
import al.trivia.core.designsystem.generated.TokensBase
import al.trivia.core.designsystem.generated.TokensLight
import al.trivia.core.designsystem.generated.TokensOverlay
import al.trivia.core.ui.formatCount
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

internal enum class OptionLook { Idle, Picked, Correct, WrongPick, Other }

/** Before the reveal only the pick is marked; the correct option is known only from the reveal. */
internal fun optionLook(option: Int, picked: Int?, reveal: LiveShowEvent.Reveal?): OptionLook = when {
    reveal == null -> if (option == picked) OptionLook.Picked else OptionLook.Idle
    option == reveal.correctOption -> OptionLook.Correct
    option == picked -> OptionLook.WrongPick
    else -> OptionLook.Other
}

private fun OptionLook.fill(): Color = when (this) {
    OptionLook.Picked -> TokensLight.themePrimary
    OptionLook.Correct -> TokensLight.themeCorrect
    OptionLook.WrongPick -> TokensLight.themeWrong
    OptionLook.Idle, OptionLook.Other -> TokensOverlay.overlayTextMuted.copy(alpha = 0.3f)
}

/** One option; [share] (after the reveal) draws the answer bar, a pick before it fills the row. */
@Composable
internal fun OptionRow(
    text: String,
    look: OptionLook,
    share: Float?,
    count: Long?,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(TokensBase.radiusPill)
    val fill = look.fill()
    val bar = share ?: if (look == OptionLook.Picked) 1f else 0f
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = TokensBase.touchMin)
            .clip(shape)
            .drawBehind { drawRect(fill, size = Size(size.width * bar, size.height)) }
            .border(1.dp, TokensOverlay.overlayTextMuted, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = TokensBase.spaceMd),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, color = TokensOverlay.overlayText, fontSize = TokensBase.fontSizeBody, modifier = Modifier.weight(1f))
        count?.let {
            Text(formatCount(it, LocalConfiguration.current.locales[0]), color = TokensOverlay.overlayText, fontSize = TokensBase.fontSizeCaption)
        }
    }
}
