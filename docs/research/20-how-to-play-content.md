# 20. How to play: what the page may say (2026-11-29)

The in-app "How to play" page states only settled rules. Each line below names its source. Values that producers set per show, or that are still DEFAULT, are not written as numbers.

## Rules the page states

| # | Rule | Source |
|---|---|---|
| 1 | Entry is free | SPEC §1, locked decisions ("Entry is always free") |
| 2 | One live show a week; Home shows the next one | UF-1 |
| 3 | 12 questions, 3 options each | UF-2; `cue.proto` ("Exactly three options") |
| 4 | Answer before the on-screen timer ends | UF-3 |
| 5 | A wrong or missed answer ends your run for the prize | SPEC §6.3 ("alive for question q iff last_ok == q - 1") |
| 6 | One extra life per show, tapped during the reveal, never on question 12, only for a question you were in the game for | UF-4, SPEC §6.3 |
| 7 | Everyone with all 12 right splits the prize equally; no draws | PR-2, SPEC §1.1 ("Winner selection") |
| 8 | Joining late: play along from the next question for fun, but you can't win | AC-8, SPEC §6.3 ("PLAY_ALONG") |
| 9 | 18+; winners show ID before they're paid | ID-5, SPEC §3.2 |
| 10 | One prize account per phone | AC-6 |
| 11 | Prizes are paid and collected in Albania | LG-1 |

## Not stated, and why

| Value | Why not | Source |
|---|---|---|
| Seconds per question | Set per show by producers (6–10 s) | UF-3 |
| Prize amount | Per show; Home already shows it | `HomeRoute.kt` |
| Show day and time | Per show | UF-1 |
| Cash-out minimum (€20) | DEFAULT, not settled | SPEC §3.1, item 6 |
| Verification tiers | DEFAULT thresholds | SPEC §3.2 |
| Points-only play (failed device check, second account) | Edge case; message belongs where it happens | AC-5, AC-6 |

## OPEN

- **Legal status of the text.** Prize-game rules are legal terms. Counsel has open items (LG-1). The page is a short guide and says so; the official rules come from counsel later.
- **UNVERIFIED: after elimination.** SPEC §6.3 says late joiners and points-only players keep answering, but says nothing on players eliminated by a wrong answer. Rule 5 says only that the prize run ends.
- **Albanian wording** needs owner review, as with all Albanian strings.
