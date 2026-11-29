package al.trivia.feature.liveshow.impl

import al.trivia.core.designsystem.generated.TokensBase
import al.trivia.core.designsystem.generated.TokensLight
import al.trivia.core.designsystem.generated.TokensOverlay
import al.trivia.core.ui.formatCount
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight

/** LIVE badge, viewers, players left after the latest reveal, and the out notice: small pills that keep the host in view. */
@Composable
internal fun TopBar(viewers: Long, playersLeft: Long?, out: Boolean, modifier: Modifier = Modifier) {
    val locale = LocalConfiguration.current.locales[0]
    Column(modifier, verticalArrangement = Arrangement.spacedBy(TokensBase.spaceXs)) {
        Row(horizontalArrangement = Arrangement.spacedBy(TokensBase.spaceSm)) {
            Pill(stringResource(R.string.live_badge), TokensLight.themePrimary, TokensLight.themeOnPrimary, bold = true)
            Pill(stringResource(R.string.live_viewers, formatCount(viewers, locale)))
            playersLeft?.let { Pill(stringResource(R.string.live_players_left, formatCount(it, locale))) }
        }
        if (out) Pill(stringResource(R.string.live_out))
    }
}

@Composable
private fun Pill(
    text: String,
    background: Color = TokensOverlay.overlayScrim,
    color: Color = TokensOverlay.overlayText,
    bold: Boolean = false,
) {
    Text(
        text,
        color = color,
        fontSize = TokensBase.fontSizeCaption,
        fontWeight = if (bold) FontWeight(TokensBase.fontWeightBold) else null,
        modifier = Modifier
            .background(background, RoundedCornerShape(TokensBase.radiusSm))
            .padding(horizontal = TokensBase.spaceSm, vertical = TokensBase.spaceXs),
    )
}
