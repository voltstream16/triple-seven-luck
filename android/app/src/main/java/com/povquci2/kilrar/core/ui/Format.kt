package com.povquci2.kilrar.core.ui

fun formatCredits(value: Int): String {
    val negative = value < 0
    val digits = kotlin.math.abs(value).toString()
    val grouped = StringBuilder()
    for (index in digits.indices) {
        if (index > 0 && (digits.length - index) % 3 == 0) grouped.append(',')
        grouped.append(digits[index])
    }
    return if (negative) "-$grouped" else grouped.toString()
}
