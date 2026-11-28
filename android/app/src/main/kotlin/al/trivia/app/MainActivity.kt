package al.trivia.app

import al.trivia.feature.auth.impl.SignInRoute
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dagger.hilt.android.AndroidEntryPoint

/** AppCompatActivity: required for per-app language with Compose on Android 12 and lower (research 18). */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LaunchedEffect(Unit) { applyRegionDefaultOnce(applicationContext) }
            MaterialTheme {
                Surface {
                    Column {
                        LanguageSwitch(Modifier.align(Alignment.End).statusBarsPadding().padding(top = 24.dp, end = 24.dp))
                        Box(Modifier.weight(1f)) { SignInRoute() }
                    }
                }
            }
        }
    }
}
