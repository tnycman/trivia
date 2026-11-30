# 22. Android: Play App Signing, internal testing and CI uploads (2026-11-30)

Trigger: the Google Play Console organization account is approved (OP-8). Sources were read on 2026-11-30 through a summarizing fetch tool. Quotes are as the tool returned them; re-open each URL before a value becomes binding in `stack/07-android`.

## Primary sources

| # | Fact | Source |
|---|---|---|
| 1 | "configuring Play App Signing is required to sign your app for distribution through Google Play (except for apps created before August 2021…)" | developer.android.com/studio/publish/app-signing |
| 2 | Upload key: "The key you use to sign the app bundle or APK before you upload it… You must keep the upload key secret." App signing key: "never changes during the lifetime of your app." | same |
| 3 | "You can have Google generate this key, or you can provide your own." After setup, "you cannot retrieve a copy of your app's signing key." | support.google.com/googleplay/android-developer/answer/9842756; app-signing page |
| 4 | Lost upload key: "you can create a new one and request an upload key reset in the Play console." "Resetting your upload key will not affect the app signing key." Waiting time: UNVERIFIED | app-signing page |
| 5 | "From August 2021, new apps are required to publish with the Android App Bundle on Google Play." | developer.android.com/guide/app-bundle |
| 6 | Internal testing: "up to 100 testers per app"; "a list of internal testers by email address"; shareable link; "available to testers within minutes"; "might not be subject to standard Play policy or security reviews." | answer/9845334 |
| 7 | 12 testers for 14 days: stated for "personal developer accounts created after November 13, 2023". Organization accounts not mentioned (exemption UNVERIFIED) | answer/14151465 |
| 8 | First bundle by hand in Play Console before API uploads: all three tools say so ("The first APK or App Bundle needs to be uploaded via the Google Play Console", Gradle Play Publisher). No Google page found: UNVERIFIED | GPP, r0adkll, fastlane docs |
| 9 | CI access: create a Cloud project, enable the Play Developer API, create a service account, then "Invite new users" in Play Console "Users & Permissions" | developers.google.com/android-publisher/getting_started |
| 10 | "You can't upload an APK… with a `versionCode` you have already used"; max "2100000000" | developer.android.com/studio/publish/versioning |
| 11 | From 2026-08-31, new apps and updates "must target Android 16 (API level 36) or higher". Ours: `targetSdk = 36` | answer/11926878; `libs.versions.toml` |
| 12 | Play Integrity: link a Cloud project under "Protected with Play"; "default daily limit of 10,000 total requests"; test verdicts per tester email (`isTestingResponse`) | developer.android.com/google/play/integrity/setup |
| 13 | Verdict for installs from the internal track, or from internal app sharing (re-signed with "an Internal App Sharing key"): **UNVERIFIED**; no page states it | integrity/verdicts; answer/9844679 |
| 14 | Upload tools, latest: Gradle Play Publisher 4.1.2 (2026-11-12), r0adkll/upload-google-play v1.1.5 (2026-04-21), fastlane 2.242.0 (2026-11-16) | GitHub releases |
| 15 | "Workload Identity Federation is recommended over Service Account Keys" (JSON keys "never expire"). Whether the Play Developer API accepts it: UNVERIFIED | google-github-actions/auth README |
| 16 | Keep signing information out of build files: "keystore.properties" stored separately, e.g. "on your build server" | app-signing page |

## This repo today

- CI builds `assembleDebug` only (`.github/workflows/android-ci.yml`); Play does not take debug builds.
- The backend address, device check, next-show data and live show are bound only in `app/src/debug/.../DebugModule.kt`, so a release build has no bindings and would not compile.
- The backend runs only on the workstation (`127.0.0.1:8081` over `adb reverse`). Deployed dev and staging (`PLAN.md:67`) and real Play Integrity on Android (`PLAN.md:69`) are open Phase 1 tasks.
- The first upload registers `al.trivia.app` on Google Play for good (LG-3 already settles the ID).

## OPEN

- The Play Integrity verdict for internal-track installs (row 13). It decides whether internal testers are prize-eligible (AC-5).
- The 12-tester closed test for organization accounts (row 7).
- Workload Identity Federation for the Play Developer API (row 15).
