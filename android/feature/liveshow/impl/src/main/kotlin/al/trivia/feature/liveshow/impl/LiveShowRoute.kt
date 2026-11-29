package al.trivia.feature.liveshow.impl

import al.trivia.core.designsystem.generated.TokensBase
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** The live show: stream behind, overlay in front (SPEC §1 Launch: viewers, players left, answer bars, reactions). */
@Composable
fun LiveShowRoute(onLeave: () -> Unit, viewModel: LiveShowViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize()) {
        FakeStream(Modifier.fillMaxSize())
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(TokensBase.spaceMd),
            verticalArrangement = Arrangement.spacedBy(TokensBase.spaceMd),
        ) {
            TopBar(state.viewers)
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                when {
                    state.final != null -> FinalCard(state, onLeave)
                    state.question != null -> QuestionCard(state, viewModel::pick)
                    else -> Banner(stringResource(R.string.live_lobby))
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                Box(Modifier.weight(1f)) {
                    if (state.out && state.final == null) Banner(stringResource(R.string.live_out))
                }
                Hearts(state.likes, viewModel::like)
            }
        }
    }
}
