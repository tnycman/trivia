package al.trivia.feature.home.impl

import al.trivia.core.designsystem.generated.TokensBase
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight

/** How to play: settled rules only (research 20); a short guide, not the official rules. */
@Composable
fun HowToPlayRoute(onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(TokensBase.spaceLg),
        verticalArrangement = Arrangement.spacedBy(TokensBase.spaceMd),
    ) {
        Text(
            stringResource(R.string.how_to_play_title),
            fontSize = TokensBase.fontSizeTitle,
            fontWeight = FontWeight(TokensBase.fontWeightBold),
        )
        stringArrayResource(R.array.how_to_play_rules).forEachIndexed { i, rule ->
            Text("${i + 1}. $rule", fontSize = TokensBase.fontSizeBody)
        }
        Text(
            stringResource(R.string.how_to_play_not_official),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = TokensBase.fontSizeCaption,
            fontStyle = FontStyle.Italic,
        )
        TextButton(onClick = onBack) { Text(stringResource(R.string.how_to_play_back)) }
    }
}
