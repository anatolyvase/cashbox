package com.fichadorada.cashbox.utils

import android.util.Log
import java.text.DecimalFormat
import java.util.Locale
import java.text.NumberFormat
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormatSymbols
import java.util.Currency

object MoneyFormatter {
    private var code = "USD"
    private var symbol = "$"
    private var precision = 0

    fun configure(code: String, symbol: String? = null, precision: Int = 0) {
        this.code = code
        this.symbol = symbol ?: Currency.getInstance(code).symbol
        this.precision = precision
    }

    fun getSymbol(): String = symbol

    data class MoneyParts(val major: String, val minor: String?)

    fun formatMoneyParts(
        amountRaw: Double,
        locale: Locale = Locale.US,
        rounding: RoundingMode = RoundingMode.HALF_DOWN
    ): MoneyParts {
        val bd = BigDecimal.valueOf(amountRaw).setScale(precision, rounding)

        val dfs = DecimalFormatSymbols.getInstance(locale)
        val pattern = buildString {
            append("#,##0")
            append(".").append("0".repeat(precision))
        }
        val df = DecimalFormat(pattern, dfs)
        val formatted = df.format(bd)

        val dec = dfs.decimalSeparator
        val idx = formatted.indexOf(dec)
        val major = if (idx >= 0) formatted.substring(0, idx) else formatted
        val minor = if (idx >= 0 && precision != 0) formatted.substring(idx + 1) else null

        return MoneyParts(major, minor)
    }

    fun formatCurrencyFull(
        amountRaw: Double,
        locale: Locale = Locale.US,
        rounding: RoundingMode = RoundingMode.HALF_DOWN
    ): String {
        val bd = BigDecimal.valueOf(amountRaw).setScale(precision, rounding)

        val nf = NumberFormat.getCurrencyInstance(locale) as DecimalFormat
        val dfs = nf.decimalFormatSymbols

        dfs.currencySymbol = symbol
        nf.decimalFormatSymbols = dfs

        nf.minimumFractionDigits = precision
        nf.maximumFractionDigits = precision

        return nf.format(bd)
    }
}