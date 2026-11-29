package al.trivia.core.ui

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class MoneyFormatTest {
    @Test
    fun wholeAmountsDropDecimals() {
        assertEquals("€1,000", formatMoney(100_000, "EUR", Locale.US))
    }

    @Test
    fun centsAreKept() {
        assertEquals("€1.50", formatMoney(150, "EUR", Locale.US))
    }

    @Test
    fun countsAreGrouped() {
        assertEquals("12,431", formatCount(12_431, Locale.US))
    }
}
