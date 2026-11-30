package al.trivia.core.data

import al.trivia.core.datastore.Sessions
import al.trivia.core.datastore.StoredSession
import al.trivia.core.v1.AttestRequest
import al.trivia.core.v1.AttestResponse
import al.trivia.core.v1.AuthServiceClientInterface
import al.trivia.core.v1.GetAttestationChallengeRequest
import al.trivia.core.v1.GetAttestationChallengeResponse
import al.trivia.core.v1.RefreshSessionRequest
import al.trivia.core.v1.RefreshSessionResponse
import al.trivia.core.v1.SignOutRequest
import al.trivia.core.v1.SignOutResponse
import al.trivia.core.v1.StartOtpRequest
import al.trivia.core.v1.StartOtpResponse
import al.trivia.core.v1.VerifyOtpRequest
import al.trivia.core.v1.VerifyOtpResponse
import al.trivia.core.v1.refreshSessionResponse
import al.trivia.core.v1.session
import al.trivia.core.v1.signOutResponse
import com.connectrpc.Code
import com.connectrpc.ConnectException
import com.connectrpc.Headers
import com.connectrpc.ResponseMessage
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionManagerTest {
    private val sessions = FakeSessions()
    private val auth = FakeAuth()
    private var now = 0L
    private val manager = SessionManager(auth, sessions) { now }
    private val echo: suspend (Headers) -> ResponseMessage<String> = { ok(it.getValue("Authorization").single()) }

    @Test
    fun firstCallRefreshesThenReusesTheToken() = runTest {
        assertEquals(Authorized.Ok("DPoP access-1"), manager.authorized(echo))
        assertEquals(Authorized.Ok("DPoP access-1"), manager.authorized(echo))
        assertEquals(listOf("refresh-0"), auth.refreshed)
        assertEquals(StoredSession("u1", "refresh-1"), sessions.stored.value)
    }

    @Test
    fun refreshesWhenUnderSixtySecondsAreLeft() = runTest {
        manager.authorized(echo)
        now = 539_999
        assertEquals(Authorized.Ok("DPoP access-1"), manager.authorized(echo))
        now = 540_000
        assertEquals(Authorized.Ok("DPoP access-2"), manager.authorized(echo))
        assertEquals(listOf("refresh-0", "refresh-1"), auth.refreshed)
    }

    @Test
    fun parallelCallsShareOneRefresh() = runTest {
        val gate = CompletableDeferred<Unit>().also { auth.gate = it }
        val calls = List(3) { async { manager.authorized(echo) } }
        runCurrent()
        gate.complete(Unit)
        assertEquals(List(3) { Authorized.Ok("DPoP access-1") }, calls.awaitAll())
        assertEquals(listOf("refresh-0"), auth.refreshed)
    }

    @Test
    fun refusedCallRefreshesOnceAndRetriesWithTheNewToken() = runTest {
        manager.authorized(echo)
        val sent = mutableListOf<String>()
        val result = manager.authorized<String> { headers ->
            val value = headers.getValue("Authorization").single()
            sent += value
            if (value == "DPoP access-1") fail(Code.UNAUTHENTICATED) else ok(value)
        }
        assertEquals(Authorized.Ok("DPoP access-2"), result)
        assertEquals(listOf("DPoP access-1", "DPoP access-2"), sent)
    }

    @Test
    fun aSecondRefusalIsReportedAndKeepsTheSession() = runTest {
        assertEquals(Authorized.Failed(Code.UNAUTHENTICATED), manager.authorized<String> { fail(Code.UNAUTHENTICATED) })
        assertEquals(2, auth.refreshed.size)
        assertTrue(sessions.stored.value.signedIn)
    }

    @Test
    fun refusedRefreshSignsOut() = runTest {
        auth.refreshError = Code.UNAUTHENTICATED
        assertEquals(Authorized.SignedOut, manager.authorized(echo))
        assertEquals(StoredSession.SIGNED_OUT, sessions.stored.value)
    }

    @Test
    fun unreachableServerKeepsTheSession() = runTest {
        auth.refreshError = Code.UNAVAILABLE
        assertEquals(Authorized.Failed(Code.UNAVAILABLE), manager.authorized(echo))
        assertEquals(StoredSession("u1", "refresh-0"), sessions.stored.value)
    }

    @Test
    fun signedOutPhoneMakesNoRefresh() = runTest {
        sessions.stored.value = StoredSession.SIGNED_OUT
        assertEquals(Authorized.SignedOut, manager.authorized(echo))
        assertTrue(auth.refreshed.isEmpty())
    }

    @Test
    fun signInTokenIsUsedWithoutARefresh() = runTest {
        manager.signedIn(issued(9))
        assertEquals(Authorized.Ok("DPoP access-9"), manager.authorized(echo))
        assertTrue(auth.refreshed.isEmpty())
        assertEquals(StoredSession("u1", "refresh-9"), sessions.stored.value)
    }

    @Test
    fun signOutClearsEvenWhenTheServerFails() = runTest {
        manager.authorized(echo)
        auth.signOutError = Code.UNAVAILABLE
        manager.signOut()
        assertEquals(listOf("refresh-1"), auth.signedOut)
        assertEquals(StoredSession.SIGNED_OUT, sessions.stored.value)
        assertEquals(Authorized.SignedOut, manager.authorized(echo))
    }

    private class FakeSessions : Sessions {
        val stored = MutableStateFlow(StoredSession("u1", "refresh-0"))
        override val session = stored

        override suspend fun save(session: StoredSession) {
            stored.value = session
        }

        override suspend fun clear() = save(StoredSession.SIGNED_OUT)
    }

    private class FakeAuth : AuthServiceClientInterface {
        val refreshed = mutableListOf<String>()
        val signedOut = mutableListOf<String>()
        var gate: CompletableDeferred<Unit>? = null
        var refreshError: Code? = null
        var signOutError: Code? = null

        override suspend fun refreshSession(request: RefreshSessionRequest, headers: Headers): ResponseMessage<RefreshSessionResponse> {
            gate?.await()
            refreshError?.let { return fail(it) }
            refreshed += request.refreshToken
            return ok(refreshSessionResponse { session = issued(refreshed.size) })
        }

        override suspend fun signOut(request: SignOutRequest, headers: Headers): ResponseMessage<SignOutResponse> {
            signedOut += request.refreshToken
            return signOutError?.let { fail<SignOutResponse>(it) } ?: ok(signOutResponse {})
        }

        override suspend fun getAttestationChallenge(request: GetAttestationChallengeRequest, headers: Headers):
            ResponseMessage<GetAttestationChallengeResponse> = error("not used")

        override suspend fun attest(request: AttestRequest, headers: Headers): ResponseMessage<AttestResponse> = error("not used")

        override suspend fun startOtp(request: StartOtpRequest, headers: Headers): ResponseMessage<StartOtpResponse> = error("not used")

        override suspend fun verifyOtp(request: VerifyOtpRequest, headers: Headers): ResponseMessage<VerifyOtpResponse> = error("not used")
    }

    private companion object {
        fun issued(n: Int) = session {
            accessToken = "access-$n"
            accessExpiresInSeconds = 600
            refreshToken = "refresh-$n"
            userId = "u1"
        }

        fun <T> ok(message: T): ResponseMessage<T> = ResponseMessage.Success(message, emptyMap(), emptyMap())

        fun <T> fail(code: Code): ResponseMessage<T> = ResponseMessage.Failure(ConnectException(code), emptyMap(), emptyMap())
    }
}
