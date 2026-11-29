package al.trivia.feature.home.impl

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class PrizeFormatTest {
    @Test
    fun wholeAmountsDropDecimals() {
        assertEquals("€1,000", formatPrize(100_000, "EUR", Locale.US))
    }

    @Test
    fun centsAreKept() {
        assertEquals("€1.50", formatPrize(150, "EUR", Locale.US))
    }
}
