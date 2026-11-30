package al.trivia.core.data

import al.trivia.core.datastore.Sessions
import al.trivia.core.datastore.StoredSession
import al.trivia.core.network.DpopAuthorization
import al.trivia.core.v1.AuthServiceClientInterface
import al.trivia.core.v1.Session
import al.trivia.core.v1.refreshSessionRequest
import al.trivia.core.v1.signOutRequest
import com.connectrpc.Code
import com.connectrpc.Headers
import com.connectrpc.ResponseMessage
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Keeps the session alive (ID-11, research 19): one refresh at a time, the access token in memory only (ID-4).
 * [nowMillis] is a monotonic clock that counts deep sleep (SystemClock.elapsedRealtime).
 */
class SessionManager(
    private val auth: AuthServiceClientInterface,
    private val sessions: Sessions,
    private val nowMillis: () -> Long,
) {
    private val lock = Mutex()
    private var access: Access? = null

    suspend fun signedIn(session: Session) {
        lock.withLock { keep(session) }
    }

    /** Runs [call] with a fresh access token; after `UNAUTHENTICATED` it refreshes once and retries once with a new proof. */
    suspend fun <T> authorized(call: suspend (Headers) -> ResponseMessage<T>): Authorized<T> {
        var refused: String? = null
        repeat(ATTEMPTS) {
            val token = when (val fresh = token(refused)) {
                is Fresh.Token -> fresh.value
                Fresh.SignedOut -> return Authorized.SignedOut
                is Fresh.Failed -> return Authorized.Failed(fresh.code)
            }
            when (val response = call(DpopAuthorization.headers(token))) {
                is ResponseMessage.Success -> return Authorized.Ok(response.message)
                is ResponseMessage.Failure -> if (response.cause.code != Code.UNAUTHENTICATED) return Authorized.Failed(response.cause.code)
            }
            refused = token
        }
        return Authorized.Failed(Code.UNAUTHENTICATED)
    }

    /** Ends the session on the server, then on the phone whatever the server answered (research 19 Finding 6). */
    suspend fun signOut() {
        lock.withLock {
            withContext(NonCancellable) {
                val stored = sessions.session.first()
                // The phone forgets the token either way; the server family ends after 30 days idle at the latest (ID-4).
                if (stored.signedIn) runCatching { auth.signOut(signOutRequest { refreshToken = stored.refreshToken }) }
                access = null
                sessions.clear()
            }
        }
    }

    // A caller that waited for the lock finds the token another caller just refreshed.
    private suspend fun token(refused: String?): Fresh {
        lock.withLock {
            val held = access
            if (held != null && held.value != refused && nowMillis() < held.refreshAtMillis) return Fresh.Token(held.value)
            return withContext(NonCancellable) { refresh() }
        }
    }

    private suspend fun refresh(): Fresh {
        val stored = sessions.session.first()
        if (!stored.signedIn) return Fresh.SignedOut
        return when (val response = auth.refreshSession(refreshSessionRequest { refreshToken = stored.refreshToken })) {
            is ResponseMessage.Success -> Fresh.Token(keep(response.message.session))
            is ResponseMessage.Failure -> if (response.cause.code == Code.UNAUTHENTICATED) {
                access = null
                sessions.clear()
                Fresh.SignedOut
            } else {
                Fresh.Failed(response.cause.code)
            }
        }
    }

    private suspend fun keep(session: Session): String {
        val receivedAt = nowMillis()
        sessions.save(StoredSession(session.userId, session.refreshToken))
        access = Access(session.accessToken, receivedAt + session.accessExpiresInSeconds * MILLIS - EXPIRY_TOLERANCE_MS)
        return session.accessToken
    }

    private class Access(val value: String, val refreshAtMillis: Long)

    private sealed interface Fresh {
        data class Token(val value: String) : Fresh
        data object SignedOut : Fresh
        data class Failed(val code: Code) : Fresh
    }

    private companion object {
        const val ATTEMPTS = 2
        const val MILLIS = 1_000L

        /** AppAuth-Android `AuthState.EXPIRY_TIME_TOLERANCE_MS` (research 19). */
        const val EXPIRY_TOLERANCE_MS = 60_000L
    }
}
