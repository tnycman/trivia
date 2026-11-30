# 23. Android phones without Google Play (2026-11-30)

Question (owner): are we planning for Android phones outside Google Play? Today, no. Sign-up needs a Play Integrity token; the server refuses a missing or unreadable one (`attest/playintegrity/verifier.go:31`). Only weak verdicts get points-only play (AC-5, `policy.go:34`). Sources were read on 2026-11-30 through a summarizing fetch tool; re-open each URL before a value becomes binding.

## How many phones

StatCounter, "Mobile Vendor Market Share", Nov 2025 – Oct 2026, monthly CSV (gs.statcounter.com). Kosovo is its own region (XK).

| Vendor | Albania | Kosovo | North Macedonia |
|---|---|---|---|
| Apple | 48.6–62.0% | 55.8–69.5% | 31.8–47.8% |
| Samsung | 26.0–37.2% | 22.3–37.2% | 29.6–41.5% |
| Xiaomi | 3.8–7.9% | 1.7–3.6% | 8.6–15.1% |
| **Huawei** | **0.33–0.51%** | **0.25–0.38%** | **1.94–3.27%** |
| Honor | 0.12–0.42% | 0.06–0.37% | 1.58–2.28% |

- StatCounter counts **page views**, not installed phones: "we have to base our stats on page views (and not unique visitors)". Small regions "may not be statistically robust" (gs.statcounter.com/faq).
- Huawei went on the US Entity List effective 2019-05-16 (84 FR 22961). Google: Huawei models released after that date are "uncertified" and "will not be able to utilize Google's apps and services" (Google support post, quoted by SECONDARY 9to5Google, 2020-02-21). Huawei is not on Google's certified-partner list; **Honor is** (android.com/certified/partners).
- So **Huawei's share is an upper bound** on phones without Google services: about **0.5% or less in Albania and Kosovo, about 2–3% in North Macedonia**. Older Huawei phones in that share still have Google services. No source gives the split or any installed-base figure: UNVERIFIED.

## What happens on such a phone

- **The first barrier is installing.** The app ships only on Google Play and the App Store, which these phones can't use. Reaching them needs Huawei AppGallery or a direct APK.
- Play Integrity returns errors such as `PLAY_STORE_NOT_FOUND` (-2), `PLAY_SERVICES_NOT_FOUND` (-6) and `API_NOT_AVAILABLE` (-1), all in Google's "not to retry" group (developer.android.com/google/play/integrity/error-codes). Which one a given phone returns is not documented.

## Alternatives for a device check

| Option | What it proves | Limits |
|---|---|---|
| Huawei HMS Safety Detect **SysIntegrity** | A TEE secure-boot check (`basicIntegrity`, root and unlock flags). The server verifies a JWS chain to "Huawei CBG Root CA" with leaf `sysintegrity.platform.hicloud.com` | Needs HMS Core. No deprecation notice found, but the version history page was unreachable. A second vendor to trust |
| Android **Key Attestation** | Boot state, bootloader lock, security level | Google vouches only for chains ending in Google roots, which are tied to Play-certified devices: "If the attestation chain has any other root public key, then Google does not make any claims about the security of the hardware." Roots on post-2019 Huawei phones: UNVERIFIED |
| No check | Nothing | Points-only would open a path around attestation, which also guards the OTP pipeline against SMS abuse |

AppGallery: it offers app signing by AppGallery Connect or with our own key. Its only related review rule: "Your app must not include illegal money transactions, gambling, or other content prohibited by applicable laws and regulations."

## Owner decision (2026-11-30)

**Not at launch (option A).** The app ships on Google Play and the App Store only. Sign-up keeps refusing a missing device check. Revisit after launch with real data, North Macedonia first. Rejected for now:
- **B:** an AppGallery listing plus Huawei SysIntegrity as a prize-eligible second check (a new store, SDK and verifier).
- **C:** the same, points-only.
