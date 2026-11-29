package al.trivia.feature.home.impl

import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CountdownTest {
    private val now = Instant.parse("2026-11-28T12:00:00Z")

    @Test
    fun splitsIntoDaysHoursMinutesSeconds() {
        val startsAt = now.plusSeconds(2 * 86_400L + 3 * 3_600L + 4 * 60L + 5)
        assertEquals(CountdownParts(2, 3, 4, 5), countdownParts(startsAt, now))
    }

    @Test
    fun roundsPartialSecondsUp() {
        assertEquals(CountdownParts(0, 0, 0, 1), countdownParts(now.plusMillis(1), now))
    }

    @Test
    fun nullOnceStarted() {
        assertNull(countdownParts(now, now))
        assertNull(countdownParts(now.minusSeconds(1), now))
    }
}
