package com.example.fintech_app.viewmodel

fun parseAmountInPesos(amountText: String): Double? {
    val trimmedAmountText = amountText.trim()
    val hasOnlyDigitsAndOnePoint = trimmedAmountText.all { it.isDigit() || it == '.' } &&
        trimmedAmountText.count { it == '.' } <= 1
    val amount = trimmedAmountText.toDoubleOrNull()
    val decimalPart = trimmedAmountText.substringAfter('.', "")

    if (!hasOnlyDigitsAndOnePoint || amount == null || amount <= 0.0 || decimalPart.length > 2) {
        return null
    }
    return amount
}
