package al.trivia.core.network

import com.connectrpc.Headers

/** `Authorization: DPoP <access token>` (RFC 9449 §7.1); [DpopInterceptor] hashes the token into the proof's `ath`. */
object DpopAuthorization {
    private const val HEADER = "Authorization"
    private const val SCHEME = "DPoP "

    fun headers(accessToken: String): Headers = mapOf(HEADER to listOf(SCHEME + accessToken))

    fun accessToken(headers: Headers): String? = headers.entries
        .firstOrNull { it.key.equals(HEADER, ignoreCase = true) }
        ?.value?.firstOrNull()
        ?.takeIf { it.startsWith(SCHEME) }
        ?.removePrefix(SCHEME)
}
