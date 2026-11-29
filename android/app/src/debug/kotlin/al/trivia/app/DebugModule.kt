package al.trivia.app

import al.trivia.core.attestation.IntegrityTokens
import al.trivia.core.data.LiveShow
import al.trivia.core.data.NextShows
import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

/**
 * Debug builds only: `adb reverse tcp:8081 tcp:8081` carries the device's 127.0.0.1:8081 to the
 * workstation (phone over USB or emulator), where the backend runs with AUTH_DEV_MODE=1. Release has no such bindings.
 */
@Module
@InstallIn(SingletonComponent::class)
object DebugModule {
    @Provides
    fun apiConfig(): ApiConfig = ApiConfig("http://127.0.0.1:8081")

    @Provides
    fun integrityTokens(): IntegrityTokens = DevIntegrityTokens

    @Provides
    fun nextShows(): NextShows = SampleNextShows

    @Provides
    fun liveShow(@ApplicationContext context: Context): LiveShow = DemoLiveShow(DemoVideo.uri(context))
}

/** AUTH_DEV_MODE accepts any non-empty token (backend/internal/auth/attest/dev.go). */
private object DevIntegrityTokens : IntegrityTokens {
    override suspend fun token(challenge: ByteArray) = "dev-mode"
}
