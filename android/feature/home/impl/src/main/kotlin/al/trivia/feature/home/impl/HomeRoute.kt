package al.trivia.feature.home.impl

import al.trivia.core.data.NextShow
import al.trivia.core.designsystem.generated.TokensBase
import al.trivia.core.ui.formatMoney
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** Home: the next show's countdown and prize (PLAN Phase 1). */
@Composable
fun HomeRoute(onJoin: () -> Unit, onHowToPlay: () -> Unit, viewModel: HomeViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Column(
        Modifier.fillMaxSize().padding(TokensBase.spaceLg),
        verticalArrangement = Arrangement.spacedBy(TokensBase.spaceLg, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when (val current = state) {
            HomeState.Loading -> Unit
            is HomeState.Ready -> current.show?.let { NextShowDetails(it, onJoin) } ?: NoShow()
        }
        TextButton(onClick = onHowToPlay) { Text(stringResource(R.string.home_how_to_play)) }
        TextButton(onClick = viewModel::signOut) { Text(stringResource(R.string.home_sign_out)) }
    }
}

@Composable
private fun NextShowDetails(show: NextShow, onJoin: () -> Unit) {
    Text(stringResource(R.string.home_next_show), color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(show.title, fontSize = TokensBase.fontSizeTitle, fontWeight = FontWeight(TokensBase.fontWeightBold))
    CountdownView(show.startsAt, onJoin)
    Text(stringResource(R.string.home_prize), color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(
        formatMoney(show.prizeMinor, show.currency, LocalConfiguration.current.locales[0]),
        color = MaterialTheme.colorScheme.primary,
        fontSize = TokensBase.fontSizeTimer,
        fontWeight = FontWeight(TokensBase.fontWeightBold),
    )
}

@Composable
private fun NoShow() {
    Text(stringResource(R.string.home_no_show), fontSize = TokensBase.fontSizeTitle)
}
