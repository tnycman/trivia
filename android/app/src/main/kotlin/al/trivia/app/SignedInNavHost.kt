package al.trivia.app

import al.trivia.feature.home.impl.HomeRoute
import al.trivia.feature.home.impl.HowToPlayRoute
import al.trivia.feature.liveshow.impl.LiveShowRoute
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

private const val HOME = "home"
private const val LIVE = "live"
private const val HOW_TO_PLAY = "how-to-play"

/** Home, How to play, and the live show; each visit to the show gets its own ViewModel, cleared when it is popped. */
@Composable
internal fun SignedInNavHost() {
    val nav = rememberNavController()
    NavHost(nav, startDestination = HOME) {
        composable(HOME) {
            WithLanguageSwitch { HomeRoute(onJoin = { nav.navigate(LIVE) }, onHowToPlay = { nav.navigate(HOW_TO_PLAY) }) }
        }
        composable(HOW_TO_PLAY) { WithLanguageSwitch { HowToPlayRoute(onBack = { nav.popBackStack() }) } }
        composable(LIVE) { LiveShowRoute(onLeave = { nav.popBackStack() }) }
    }
}

@Composable
internal fun WithLanguageSwitch(content: @Composable () -> Unit) {
    Column {
        LanguageSwitch(Modifier.align(Alignment.End).statusBarsPadding().padding(top = 24.dp, end = 24.dp))
        Box(Modifier.weight(1f)) { content() }
    }
}
