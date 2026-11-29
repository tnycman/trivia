package al.trivia.core.data

import com.connectrpc.Code

/** Result of a call made through [SessionManager.authorized]. */
sealed interface Authorized<out T> {
    data class Ok<T>(val value: T) : Authorized<T>

    /** The server refused the refresh token; the session is cleared, so sign-in shows. */
    data object SignedOut : Authorized<Nothing>

    /** Unreachable or refused for another reason; the session is kept. */
    data class Failed(val code: Code) : Authorized<Nothing>
}
