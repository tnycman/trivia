# android: native Android app

Built with Kotlin 2.4, Jetpack Compose (Material 3) and Hilt. SDK levels: **minSdk 26**, **targetSdk 36**, **compileSdk 37.1**. Stack and best practices are in [`stack/07-android`](../stack/07-android/README.md).

```
android/
├── settings.gradle.kts           # module graph
├── gradle/libs.versions.toml     # version catalog (every version sourced: research or Maven metadata)
├── build-logic/convention/       # convention plugins: application, library, feature, compose, hilt
├── app/                          # shell: navigation, DI graph, per-app locales (sq, en)
├── core/
│   ├── model  common  data  datastore  ui  testing
│   ├── protocol                  # generated connect-kotlin + OptionShuffle + cue verification
│   ├── network                   # OkHttp, DPoP, retries, pinning (own API hosts only)
│   ├── attestation               # Play Integrity standard requests (warm-up ≤ 5/min, requestHash)
│   ├── security                  # Keystore/StrongBox keys; screenshot (34+), recording (35+), overlays (31+)
│   ├── video                     # IVS Player 1.58.1 wrapper; cue callbacks on the main thread
│   ├── analytics                 # Sentry 8.65.1
│   └── designsystem
├── feature/<name>/{api,impl}     # auth home liveshow reactions chat wallet leaderboards referrals profile
└── benchmarks/{baselineprofile,macrobenchmark}   # reaction layer must hold ≥ 55 fps on the reference phone
```

## Rules

- **Feature dependencies:** a feature's `impl` module may depend only on other features' `api` modules. `app` owns navigation.
- **Generated code:** all of it lives in `core:protocol/src/gen`, produced by `protocol/buf.gen.kotlin.yaml` and never edited by hand.
- **Chat:** the panel shows or hides based on `chat_enabled`. The value comes from `JoinShowResponse` at join and from `Pulse` while the show is live ([ADR-0009](../docs/adr/0009-chat-backend-switch.md)).
- **Integrity signals:** they are logged. Users of accessibility services are never penalised.

## Status

There is no JDK or Android SDK in this workspace. `.github/workflows/android-ci.yml` compiles the build logic and every module, runs the unit tests (including the shared shuffle vectors), builds the debug APK and runs lint, using the committed Gradle 9.9.2 wrapper (`./gradlew`).

- **Sign-in (Phase 1):** phone and code screens against the backend's `AuthService`. Debug builds talk to `http://127.0.0.1:8081` with a dev integrity stand-in. Run `adb reverse tcp:8081 tcp:8081` (phone over USB or emulator), then the backend with `AUTH_DEV_MODE=1 PUBLIC_BASE_URL=http://127.0.0.1:8081 ADDR=127.0.0.1:8081`. CI keeps each debug APK as the `app-debug` artifact. `SessionManager` refreshes the session and adds `Authorization: DPoP` to authorized calls. Home has a Sign out button and a How to play page (settled rules only, research 20).
- **Language (UF-11):** a Shqip / English switch at the top of the screen. First launch picks Albanian when the SIM country (or, with no SIM, the phone's region) is AL, XK or MK; otherwise the phone's language decides (research 18).
- **Home (preview):** once signed in, the next show's countdown and prize, in the token-based `TriviaTheme`. Debug builds use a sample show 1 minute after launch (`src/debug/.../SampleNextShows.kt`) until `GetNextShow` is implemented.
- **Live show (preview):** Join at zero opens the overlay: pills on top (LIVE, viewers, players left), likes, and a compact lower-third question strip (timer ring, options side by side when they fit, answer bars at the reveal), then the final result. Options show in the player's own order (`OptionShuffle`, SPEC §6.3 step 7), and answers and the reveal use option ids, never positions. It runs on the `LiveShow` event contract; debug builds feed it a scripted demo (`DemoLiveShow`, `DemoQuestions`, `DemoValues`) until the IVS player and cues land (Phase 2).
- **Release builds are blocked on purpose:** they fail at compile time until the production API address and Play Integrity exist (research 17).
- **Not yet:** the benchmark modules (Phase 3).
