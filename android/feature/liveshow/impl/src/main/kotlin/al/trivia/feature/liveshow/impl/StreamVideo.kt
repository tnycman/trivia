package al.trivia.feature.liveshow.impl

import android.os.SystemClock
import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.ContentFrame

/** Plays the show's video full screen from the moment the screen opens; after a stop it seeks to the elapsed time so it stays in step with the show. */
@OptIn(UnstableApi::class)
@Composable
internal fun StreamVideo(uri: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val openedAt = rememberSaveable { SystemClock.elapsedRealtime() }
    val player = remember(uri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            prepare()
        }
    }
    DisposableEffect(player) { onDispose { player.release() } }
    LifecycleStartEffect(player) {
        player.seekTo(SystemClock.elapsedRealtime() - openedAt)
        player.play()
        onStopOrDispose { player.pause() }
    }
    ContentFrame(player = player, modifier = modifier, contentScale = ContentScale.Crop)
}
