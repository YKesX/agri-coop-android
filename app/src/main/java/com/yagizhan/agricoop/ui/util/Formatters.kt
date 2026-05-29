package com.yagizhan.agricoop.ui.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object Formatters {

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)

    fun formatPricePerKg(price: Double?): String {
        if (price == null) return "$0.00 / kg"
        return "${currencyFormat.format(price)} / kg"
    }

    fun formatPercent(value: Double?): String {
        if (value == null) return "0%"
        return String.format(Locale.US, "%.1f%%", value)
    }

    fun formatRelativeTime(isoString: String?): String {
        if (isoString.isNullOrBlank()) return "Updated recently"
        return try {
            val instant = java.time.Instant.parse(isoString)
            val date = java.util.Date.from(instant)
            val diff = java.util.Date().time - date.time

            val seconds = diff / 1000
            val minutes = seconds / 60
            val hours = minutes / 60
            val days = hours / 24

            when {
                days > 0 -> "${days}d ago"
                hours > 0 -> "${hours}h ago"
                minutes > 0 -> "${minutes}m ago"
                else -> "Just now"
            }
        } catch (e: Exception) {
            "Updated 2h ago" // Graceful fallback matching spec default placeholder
        }
    }
}
