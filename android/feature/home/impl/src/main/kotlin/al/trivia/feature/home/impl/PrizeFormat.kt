package al.trivia.feature.home.impl

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/** Minor units to a local currency string; whole amounts drop the decimals ("€1,000", "€1.50"). */
internal fun formatPrize(amountMinor: Long, currencyCode: String, locale: Locale): String {
    val currency = Currency.getInstance(currencyCode)
    val amount = BigDecimal.valueOf(amountMinor, currency.defaultFractionDigits)
    val format = NumberFormat.getCurrencyInstance(locale)
    format.currency = currency
    if (amount.stripTrailingZeros().scale() <= 0) format.maximumFractionDigits = 0
    return format.format(amount)
}
