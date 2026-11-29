package al.trivia.feature.liveshow.impl

import al.trivia.core.designsystem.generated.TokensBase
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** The live show: stream behind; pills on top, likes and a lower-third question strip at the bottom, the middle left to the host. */
@Composable
fun LiveShowRoute(onLeave: () -> Unit, viewModel: LiveShowViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize()) {
        val video = viewModel.videoUri
        if (video != null) StreamVideo(video, Modifier.fillMaxSize()) else FakeStream(Modifier.fillMaxSize())
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(TokensBase.spaceMd),
            verticalArrangement = Arrangement.spacedBy(TokensBase.spaceSm),
        ) {
            TopBar(state.viewers, state.playersLeft, out = state.out && state.final == null)
            Spacer(Modifier.weight(1f))
            Hearts(state.likes, viewModel::like, Modifier.align(Alignment.End))
            when {
                state.final != null -> FinalCard(state, onLeave)
                state.question != null -> QuestionCard(state, viewModel::pick)
                else -> Banner(stringResource(R.string.live_lobby), Modifier.align(Alignment.CenterHorizontally))
            }
        }
    }
}
