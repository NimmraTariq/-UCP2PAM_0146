package com.example.ucp2_ternakku.util

import java.text.NumberFormat
import java.util.Locale

object FormatUtils {
    private val indonesiaLocale = Locale.forLanguageTag("id-ID")

    fun formatRupiah(amount: Long): String {
        val formatter = NumberFormat.getNumberInstance(indonesiaLocale)
        return "Rp ${formatter.format(amount)}"
    }

    fun formatBirthDate(rawDate: String?): String {
        if (rawDate.isNullOrBlank()) return "Belum diisi"
        val clean = rawDate.take(10)
        val parts = clean.split("-")
        if (parts.size != 3) return rawDate
        val year = parts[0]
        val monthIndex = parts[1].toIntOrNull() ?: return rawDate
        val day = parts[2].toIntOrNull() ?: return rawDate
        val monthNames = listOf(
            "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
            "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
        )
        val monthLabel = monthNames.getOrNull(monthIndex - 1) ?: return rawDate
        return "$day $monthLabel $year"
    }
}
