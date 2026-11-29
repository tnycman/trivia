package al.trivia.core.data

import java.time.Instant

/** The app's view of `GameService.GetNextShow`'s `Show`; the prize is integer minor units (SPEC §6.6). */
data class NextShow(
    val title: String,
    val startsAt: Instant,
    val prizeMinor: Long,
    val currency: String,
)
