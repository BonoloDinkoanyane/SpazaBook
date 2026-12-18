package com.example.spazabook.ui.utils

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Matches the Rand formatting already used on Home: space as the
 * thousands separator, no decimals
 */
fun Double.asRands(): String {
    val rounded = BigDecimal(this.toString()).setScale(0, RoundingMode.HALF_UP).toLong()
    val s = kotlin.math.abs(rounded).toString()
    val grouped = s.reversed().chunked(3).joinToString(" ").reversed()
    return if (rounded < 0) "-$grouped" else grouped
}
