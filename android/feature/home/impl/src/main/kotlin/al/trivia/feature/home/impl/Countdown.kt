package al.trivia.feature.home.impl

import java.time.Duration
import java.time.Instant

internal data class CountdownParts(val days: Long, val hours: Int, val minutes: Int, val seconds: Int)

/** Time left until [startsAt], rounded up to whole seconds; null once the show has started. */
internal fun countdownParts(startsAt: Instant, now: Instant): CountdownParts? {
    val left = Duration.between(now, startsAt)
    if (left.isNegative || left.isZero) return null
    val total = (left.toMillis() + 999) / 1000
    return CountdownParts(
        days = total / 86_400,
        hours = ((total % 86_400) / 3_600).toInt(),
        minutes = ((total % 3_600) / 60).toInt(),
        seconds = (total % 60).toInt(),
    )
}
