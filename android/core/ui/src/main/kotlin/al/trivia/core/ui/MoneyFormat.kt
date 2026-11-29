package al.trivia.core.ui

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/** Minor units to a local currency string; whole amounts drop the decimals ("€1,000", "€1.50"). */
fun formatMoney(amountMinor: Long, currencyCode: String, locale: Locale): String {
    val currency = Currency.getInstance(currencyCode)
    val amount = BigDecimal.valueOf(amountMinor, currency.defaultFractionDigits)
    val format = NumberFormat.getCurrencyInstance(locale)
    format.currency = currency
    if (amount.stripTrailingZeros().scale() <= 0) format.maximumFractionDigits = 0
    return format.format(amount)
}

/** Whole counts with the locale's grouping ("12,431"). */
fun formatCount(count: Long, locale: Locale): String = NumberFormat.getIntegerInstance(locale).format(count)
