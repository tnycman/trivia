package al.trivia.app

import al.trivia.core.designsystem.TriviaTheme
import al.trivia.core.designsystem.generated.TokensBase
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.launch

/** Debug only, own launcher icon: pick the host video from the gallery with the photo picker (no storage permission). */
class DemoVideoActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TriviaTheme { Surface(Modifier.fillMaxSize()) { DemoVideoScreen() } } }
    }
}

@Composable
private fun DemoVideoScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember {
        mutableIntStateOf(if (DemoVideo.file(context).exists()) R.string.demo_video_ready else R.string.demo_video_none)
    }
    val pick = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) {
            status = R.string.demo_video_copying
            scope.launch { status = if (DemoVideo.copy(context, uri)) R.string.demo_video_ready else R.string.demo_video_failed }
        }
    }
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().padding(TokensBase.spaceLg),
        verticalArrangement = Arrangement.spacedBy(TokensBase.spaceMd, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(status))
        Button(onClick = { pick.launch(PickVisualMediaRequest(PickVisualMedia.VideoOnly)) }, enabled = status != R.string.demo_video_copying) {
            Text(stringResource(R.string.demo_video_choose))
        }
        if (status == R.string.demo_video_ready) {
            OutlinedButton(onClick = { if (DemoVideo.remove(context)) status = R.string.demo_video_none }) {
                Text(stringResource(R.string.demo_video_remove))
            }
        }
    }
}
