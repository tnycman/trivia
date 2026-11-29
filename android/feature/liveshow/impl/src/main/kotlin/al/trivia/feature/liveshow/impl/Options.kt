package al.trivia.feature.liveshow.impl

import al.trivia.core.designsystem.generated.TokensBase
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer

/** Options side by side when each fits on one line in a third of the width (short answers), else stacked (options run to 64 bytes, SPEC). */
@Composable
internal fun Options(options: List<String>, option: @Composable (index: Int, compact: Boolean, modifier: Modifier) -> Unit) {
    val measurer = rememberTextMeasurer()
    val style = TextStyle(fontSize = TokensBase.fontSizeBody)
    val gap = TokensBase.spaceSm
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val slotPx = with(LocalDensity.current) { ((maxWidth - gap * (options.size - 1)) / options.size - TokensBase.spaceMd * 2).roundToPx() }
        val sideBySide = remember(options, slotPx) {
            options.all { measurer.measure(it, style, softWrap = false, maxLines = 1).size.width <= slotPx }
        }
        if (sideBySide) {
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                options.indices.forEach { option(it, true, Modifier.weight(1f)) }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(TokensBase.spaceXs)) {
                options.indices.forEach { option(it, false, Modifier.fillMaxWidth()) }
            }
        }
    }
}
