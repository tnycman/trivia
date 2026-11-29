package al.trivia.feature.liveshow.impl

import al.trivia.core.designsystem.generated.TokensBase
import al.trivia.core.designsystem.generated.TokensLight
import al.trivia.core.designsystem.generated.TokensOverlay
import al.trivia.core.ui.formatCount
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight

/** LIVE badge and the viewer count from the latest pulse. */
@Composable
internal fun TopBar(viewers: Long, modifier: Modifier = Modifier) {
    val locale = LocalConfiguration.current.locales[0]
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(TokensBase.spaceSm), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.live_badge),
            color = TokensLight.themeOnPrimary,
            fontWeight = FontWeight(TokensBase.fontWeightBold),
            fontSize = TokensBase.fontSizeCaption,
            modifier = Modifier
                .background(TokensLight.themePrimary, RoundedCornerShape(TokensBase.radiusSm))
                .padding(horizontal = TokensBase.spaceSm, vertical = TokensBase.spaceXs),
        )
        Text(
            stringResource(R.string.live_viewers, formatCount(viewers, locale)),
            color = TokensOverlay.overlayText,
            fontSize = TokensBase.fontSizeCaption,
            modifier = Modifier
                .background(TokensOverlay.overlayScrim, RoundedCornerShape(TokensBase.radiusSm))
                .padding(horizontal = TokensBase.spaceSm, vertical = TokensBase.spaceXs),
        )
    }
}
