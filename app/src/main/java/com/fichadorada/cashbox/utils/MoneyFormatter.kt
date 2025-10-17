package com.fichadorada.cashbox.utils

import java.text.DecimalFormat
import java.util.Locale
import java.text.NumberFormat
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormatSymbols
import java.util.Currency

object MoneyFormatter {
    fun format(
        amount: Double,
        precision: Int = 2,
        locale: Locale = Locale.US
    ): String {
        val nf = NumberFormat.getCurrencyInstance(locale) as DecimalFormat
        val symbols = nf.decimalFormatSymbols
        nf.decimalFormatSymbols = symbols

        nf.maximumFractionDigits = precision
        nf.minimumFractionDigits = precision

        return nf.format(amount)
    }

    data class MoneyParts(val major: String, val minor: String?)

    fun formatMoneyParts(
        amountRaw: Double,
        currencyCode: String = "USD",
        locale: Locale = Locale.getDefault(),
        rounding: RoundingMode = RoundingMode.HALF_UP
    ): MoneyParts {
        val currency = Currency.getInstance(currencyCode)
        val fraction = currency.defaultFractionDigits.coerceAtLeast(0)

        val bd = BigDecimal.valueOf(amountRaw).setScale(fraction, rounding)

        val dfs = DecimalFormatSymbols.getInstance(locale)
        val pattern = buildString {
            append("#,##0")
            if (fraction > 0) {
                append(".").append("0".repeat(fraction))
            }
        }
        val df = DecimalFormat(pattern, dfs)
        val formatted = df.format(bd)

        val dec = dfs.decimalSeparator
        val idx = formatted.indexOf(dec)
        val major = if (idx >= 0) formatted.substring(0, idx) else formatted
        val minor = if (idx >= 0) formatted.substring(idx + 1) else null

        return MoneyParts(major, minor)
    }

    fun formatCurrencyFull(
        amountRaw: Double,
        currencyCode: String = "USD",
        locale: Locale = Locale.US,
        rounding: RoundingMode = RoundingMode.HALF_UP
    ): String {
        val currency = Currency.getInstance(currencyCode)
        val fraction = currency.defaultFractionDigits.coerceAtLeast(0)
        val bd = BigDecimal.valueOf(amountRaw).setScale(fraction, rounding)

        val nf = NumberFormat.getCurrencyInstance(locale).apply {
            this.currency = currency
            minimumFractionDigits = fraction
            maximumFractionDigits = fraction
        }
        return nf.format(bd)
    }
}