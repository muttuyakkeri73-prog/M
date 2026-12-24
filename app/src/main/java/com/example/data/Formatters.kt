package com.example.data

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object Formatters {
    private val indiaLocale = Locale.forLanguageTag("en-IN")

    fun money(amount: Double): String {
        val nf = NumberFormat.getNumberInstance(indiaLocale).apply {
            maximumFractionDigits = 2
            minimumFractionDigits = 0
        }
        return "₹${nf.format(amount)}"
    }

    fun count(value: Int): String = NumberFormat.getNumberInstance(indiaLocale).format(value)

    fun count(value: Long): String = NumberFormat.getNumberInstance(indiaLocale).format(value)

    fun todayIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun plusYearsIso(startIso: String, years: Int): String {
        val parsed = parseIsoDate(startIso) ?: Calendar.getInstance()
        parsed.add(Calendar.YEAR, years.coerceAtLeast(1))
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(parsed.time)
    }

    fun formatDate(iso: String): String {
        val match = Regex("""^(\d{4})-(\d{2})-(\d{2})$""").matchEntire(iso.trim())
        return if (match != null) {
            val (y, m, d) = match.destructured
            "$d/$m/$y"
        } else {
            iso.ifBlank { "-" }
        }
    }

    fun daysUntil(expiryIso: String): Int? {
        val match = Regex("""^(\d{4})-(\d{2})-(\d{2})$""").matchEntire(expiryIso.trim()) ?: return null
        val (y, m, d) = match.destructured
        val target = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(y.toInt(), m.toInt() - 1, d.toInt())
        }
        val localNow = Calendar.getInstance()
        val today = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                localNow.get(Calendar.YEAR),
                localNow.get(Calendar.MONTH),
                localNow.get(Calendar.DAY_OF_MONTH),
            )
        }
        val diffMs = target.timeInMillis - today.timeInMillis
        return Math.round(diffMs / 86_400_000.0).toInt()
    }

    fun timestampDisplay(millis: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.US)
        return sdf.format(Date(millis))
    }

    fun parseIsoDate(iso: String): Calendar? {
        val match = Regex("""^(\d{4})-(\d{2})-(\d{2})$""").matchEntire(iso.trim()) ?: return null
        val (y, m, d) = match.destructured
        return Calendar.getInstance().apply {
            clear()
            set(y.toInt(), m.toInt() - 1, d.toInt())
        }
    }

    fun dateToIso(year: Int, monthZeroIndexed: Int, day: Int): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, monthZeroIndexed + 1, day)
}
