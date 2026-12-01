package com.example.fintech_app.formatter

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

fun formatPesos(amountInPesos: Double): String {
    val format = DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.forLanguageTag("es-CO")))
    return "$ " + format.format(amountInPesos)
}
