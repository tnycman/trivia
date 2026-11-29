package al.trivia.feature.liveshow.impl

import al.trivia.core.designsystem.generated.TokensBase
import al.trivia.core.designsystem.generated.TokensOverlay
import al.trivia.core.ui.formatCount
import al.trivia.core.ui.formatMoney
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight

@Composable
internal fun Banner(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        color = TokensOverlay.overlayText,
        fontSize = TokensBase.fontSizeBody,
        fontWeight = FontWeight(TokensBase.fontWeightSemibold),
        modifier = modifier
            .background(TokensOverlay.overlayScrim, RoundedCornerShape(TokensBase.radiusMd))
            .padding(TokensBase.spaceMd),
    )
}

/** End of show: the player's share if they won, the winners and the pot either way. */
@Composable
internal fun FinalCard(state: LiveShowState, onLeave: () -> Unit, modifier: Modifier = Modifier) {
    val final = state.final ?: return
    val locale = LocalConfiguration.current.locales[0]
    Column(
        modifier
            .fillMaxWidth()
            .background(TokensOverlay.overlayScrim, RoundedCornerShape(TokensBase.radiusMd))
            .padding(TokensBase.spaceLg),
        verticalArrangement = Arrangement.spacedBy(TokensBase.spaceMd),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            stringResource(if (state.won) R.string.live_won else R.string.live_lost),
            color = TokensOverlay.overlayText,
            fontSize = TokensBase.fontSizeTitle,
            fontWeight = FontWeight(TokensBase.fontWeightBold),
        )
        if (state.won && final.winners > 0) {
            Text(
                stringResource(R.string.live_your_share, formatMoney(final.prizeMinor / final.winners, final.currency, locale)),
                color = TokensOverlay.overlayCorrect,
                fontSize = TokensBase.fontSizeTitle,
            )
        }
        Text(
            stringResource(R.string.live_winners, formatCount(final.winners, locale), formatMoney(final.prizeMinor, final.currency, locale)),
            color = TokensOverlay.overlayTextMuted,
            fontSize = TokensBase.fontSizeBody,
        )
        Button(onClick = onLeave, modifier = Modifier.fillMaxWidth().heightIn(min = TokensBase.touchMin)) {
            Text(stringResource(R.string.live_back))
        }
    }
}
