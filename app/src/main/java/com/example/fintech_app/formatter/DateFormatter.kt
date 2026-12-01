package com.example.fintech_app.formatter

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatShortDate(millis: Long): String {
    val format = SimpleDateFormat("d MMM yyyy, h:mm a", Locale.forLanguageTag("es-CO"))
    return format.format(Date(millis))
}
