package com.example.fintech_app.formatter

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// El modelo guarda Long; dar formato es trabajo del formatter (DT-02)
fun formatShortDate(millis: Long): String {
    val format = SimpleDateFormat("d MMM yyyy, h:mm a", Locale.forLanguageTag("es-CO"))
    return format.format(Date(millis))
}
