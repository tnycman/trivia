# 19. Android session keep-alive: refresh, refusal, sign-out

PLAN Phase 1, after slice 1c. Builds on research 11 (sign-out key binding), 16 and 17. Sources read 2026-11-29; quotes verbatim unless marked.

## What the backend does (our code, `main` 0322e97)

| Fact | Source |
|---|---|
| `RefreshSession` and `SignOut` need a DPoP proof for the same key as the session | `backend/internal/auth/api/session.go`, `sessions/manager.go` `check` |
| Every rotation failure (unknown, revoked, wrong key, reused, inactive) returns `UNAUTHENTICATED` | `api/session.go:21-23` (`errUnauth`) |
| A refresh token used a second time revokes the whole family. There is **no grace window**: a retry with the old token after a lost response counts as reuse | `sessions/manager.go:34-40`, `:72-73` |
| Inactivity expiry 30 days (ID-4) | `sessions/session.go:11` |
| Proofs are refused when their `jti` was already seen (replay cache, TTL 2 × the 60 s proof window), so every retry needs a new proof | `auth/dpop/verifier.go:59-64`, `cmd/core/policy.go:33` |
| `SignOut`: wrong key → `UNAUTHENTICATED`; store error → `UNAVAILABLE` "try again"; unknown token → success (ID-7) | `api/session.go:33-45` |
| The game service answers every auth failure, expired access token included, with `UNAUTHENTICATED` | `backend/internal/game/api/caller.go` |
| Access tokens live 10 minutes; the game service accepts them up to 30 s past `exp` (clock leeway) | `auth/tokens/claims.go:14`, `cmd/game/policy.go:8` |
| The server never sends a `DPoP-Nonce` header, so the client needs no `use_dpop_nonce` handling (RFC 9449 §8) | no match for `DPoP-Nonce` in `backend/` |

## Android today

- Only the refresh token is saved (`core/datastore/StoredSession.kt`). The access token from `VerifyOtp` is dropped (`feature/auth/impl/SignInViewModel.kt:59`); ID-4 says it lives in memory only.
- `DpopProofs.create(method, url, accessToken, nonce)` already adds `ath` (`core/network/DpopProofs.kt:23`). `DpopInterceptor` sends no `Authorization` header yet.
- Nothing calls `RefreshSession` or `SignOut`.

## Standards

| Source | Text |
|---|---|
| [RFC 9700 §2.2.2](https://www.rfc-editor.org/rfc/rfc9700.html#section-2.2.2) | "Refresh tokens for public clients MUST be sender-constrained or use refresh token rotation as described in Section 4.14." |
| [RFC 9700 §4.14.2](https://www.rfc-editor.org/rfc/rfc9700.html#section-4.14.2) | "the authorization server issues a new refresh token with every access token refresh response." … "one of them will present an invalidated refresh token, which will inform the authorization server of the breach." … "it will revoke the active refresh token." … "This stops the attack at the cost of forcing the legitimate client to obtain a fresh authorization grant." |
| RFC 9700 §4.14 | Lost responses, network failures, parallel refreshes and grace periods are **not mentioned** (§4.14, §4.14.1, §4.14.2 read in full) |
| [RFC 6749 §6](https://www.rfc-editor.org/rfc/rfc6749.html#section-6) | "the client MUST discard the old refresh token and replace it with the new refresh token." "The authorization server MAY revoke the old refresh token after issuing a new refresh token to the client." |
| [RFC 9449 §5](https://www.rfc-editor.org/rfc/rfc9449.html#section-5) | "the refresh token MUST be bound to the respective public key" … "The binding MUST be validated when the refresh token is later presented to get new access tokens." |
| [RFC 9449 §7.1](https://www.rfc-editor.org/rfc/rfc9449.html#section-7.1) | "A DPoP-bound access token is sent using the `Authorization` request header field" with "an authentication scheme of `DPoP`." §7: "The DPoP proof MUST include the `ath` claim with a valid hash of the associated access token." |
| RFC 9449 §4, §7.3 | "Each HTTP request requires a unique DPoP proof." "It is RECOMMENDED that clients generate a unique DPoP proof, even when retrying idempotent requests" |

## Libraries (pinned versions)

| Source | Text |
|---|---|
| [connect-kotlin 0.10.0 Interceptor.kt](https://github.com/connectrpc/connect-kotlin/blob/v0.10.0/library/src/main/kotlin/com/connectrpc/Interceptor.kt) | `class UnaryFunction(val requestFunction: (UnaryHTTPRequest) -> UnaryHTTPRequest = { it }, val responseFunction: (HTTPResponse) -> HTTPResponse = { it })`: two plain (not `suspend`) transforms; no retry API |
| [ProtocolClientConfig.kt](https://github.com/connectrpc/connect-kotlin/blob/v0.10.0/library/src/main/kotlin/com/connectrpc/ProtocolClientConfig.kt) | No retry or auth-refresh parameter; the only hook is `interceptors` |
| [Code.kt](https://github.com/connectrpc/connect-kotlin/blob/v0.10.0/library/src/main/kotlin/com/connectrpc/Code.kt) | `UNAUTHENTICATED("unauthenticated", 16)`; `401 -> UNAUTHENTICATED` |
| [Connect protocol](https://connectrpc.com/docs/protocol/) | `unauthenticated` → "401 Unauthorized" |
| [OkHttp 5.5.1 Authenticator.kt](https://github.com/square/okhttp/blob/parent-5.5.1/okhttp/src/commonJvmAndroid/kotlin/okhttp3/Authenticator.kt) | `fun authenticate(route: Route?, response: Response): Request?`: not `suspend`; called for 401/407; "Returns null if the challenge cannot be satisfied." Thread and whether application interceptors see the follow-up: UNVERIFIED (the GitHub tree page rendered a fork name; raw file read from the square/okhttp path) |
| [DataStore.updateData](https://developer.android.com/reference/kotlin/androidx/datastore/core/DataStore) | "Updates the data transactionally in an atomic read-modify-write operation." "The coroutine completes when the data has been persisted durably to disk". Process death mid-write: UNVERIFIED |
| [kotlinx.coroutines Mutex](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines.sync/-mutex/) | "It is **non-reentrant**" … `lock` suspends "until the lock is acquired" |

## Vendor practice (added 2026-11-29 after the owner asked whether this was fully researched)

| Source | Text |
|---|---|
| [AppAuth-Android `AuthState.java`](https://github.com/openid/AppAuth-Android/blob/master/library/java/net/openid/appauth/AuthState.java) (OpenID Foundation's reference library) | `public static final int EXPIRY_TIME_TOLERANCE_MS = 60000;` "Tokens which have less time than this value left before expiry will be considered to be expired". While a refresh runs: "if a token request is currently executing, queue the actions instead"; when it ends, every queued action runs with the one result |
| [Okta refresh tokens](https://developer.okta.com/docs/guides/refresh-tokens/main) | "new tokens issued by Okta might not reach the client app." "the previous token remains valid for the configured amount of time to allow clients to get the new token." Default 30 s, "any number from 0 through 60 seconds" |
| [Auth0 rotation](https://auth0.com/docs/secure/tokens/refresh-tokens/configure-refresh-token-rotation) | Rotation Overlap Period "to account for leeway time between request and response before triggering automatic reuse detection." "By default leeway is disabled." "Only the previous token can be reused" |
| [IETF OAuth WG, 2021-11-02](https://mailarchive.ietf.org/arch/msg/oauth/S7EcjSChU0x7qklzRWLEtnuW7D4/) | Risk (N. Madden): an attacker "can easily sneak in their own request afterwards within the grace period." Strawman: "MUST NOT exceed 60 seconds." "Clients should prefer sender-constrained refresh tokens if recovery from network issues is a priority." A. Parecki: "a grace period is not a good idea from the security aspect" but customers ask for it "due to things like flaky mobile networks." |

## Findings

1. **Parallel refreshes would sign the player out.** Two calls refreshing with the same token: the second is reuse, and the family is revoked (`manager.go:38-40`). The client must allow one refresh at a time and let waiting calls use its result (a suspend `Mutex`, which suspends rather than blocks). AppAuth-Android does the same: calls arriving during a refresh are queued and get its result.
2. **Retry belongs at the call site.** connect-kotlin interceptors cannot re-send a request, and the replay cache refuses a repeated proof. An OkHttp `Authenticator` could re-send, but it is blocking, would have to rebuild the `DPoP` and `Authorization` headers itself, and would route its own `RefreshSession` call through the client it is serving (UNVERIFIED thread and interceptor behaviour).
3. **Refresh 60 s early (corrected).** The first version said no early-refresh value was published; that was wrong. AppAuth-Android treats a token as expired 60 s before its end (`EXPIRY_TIME_TOLERANCE_MS = 60000`). The client counts `access_expires_in_seconds` (600 today) from receipt, refreshes when less than 60 s is left, and refreshes once more after an `UNAUTHENTICATED` from a call. The constant cites AppAuth.
4. **Refused vs. unreachable.** `UNAUTHENTICATED` from `RefreshSession` means the session is over: clear it and show sign-in. Network errors (`UNAVAILABLE`, `DEADLINE_EXCEEDED`) keep the session.
5. **A lost refresh response ends the session.** If the server rotates but the reply never arrives, or the app dies before the save completes, the next refresh sends the old token and the family is revoked. RFC 9700 does not address this. The client cannot avoid it. Only the server can (for example by letting the same key repeat its last refresh), and that would be a change to `RefreshSession`, which today breaks the CLAUDE.md rule "Every mutating RPC is idempotent". Okta (default 30 s, 0–60 s) and Auth0 (off by default) both offer a reuse grace window for exactly this case, so published values do exist (corrected; the first version said none did). The IETF thread names the risk, a thief refreshing inside the window, and its answer is sender-constrained tokens. Ours are DPoP-bound, so a thief would also need the device key. OPEN (ID-10): separate backend decision with its own research (whether to add a window, its length as config, and what is returned inside it). It is scheduled in PLAN Phase 1, before the exit test.
6. **Sign-out.** Call `SignOut`, then clear locally whatever the result: the stored token is gone from the phone either way, and the server family ends at the latest after 30 days of inactivity (ID-4).
