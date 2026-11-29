package al.trivia.app

import al.trivia.core.datastore.Sessions
import al.trivia.core.datastore.StoredSession
import al.trivia.core.designsystem.TriviaTheme
import al.trivia.feature.auth.impl.SignInRoute
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/** AppCompatActivity: required for per-app language with Compose on Android 12 and lower (research 18). */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    @Inject
    lateinit var sessions: Sessions

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LaunchedEffect(Unit) { applyRegionDefaultOnce(applicationContext) }
            val session by sessions.session.collectAsStateWithLifecycle<StoredSession?>(initialValue = null)
            TriviaTheme {
                Surface(Modifier.fillMaxSize()) {
                    when (session?.signedIn) {
                        true -> SignedInNavHost()
                        false -> WithLanguageSwitch { SignInRoute() }
                        null -> Unit
                    }
                }
            }
        }
    }
}
