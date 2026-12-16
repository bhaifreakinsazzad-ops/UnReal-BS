package com.example.util

import com.example.data.model.AppLocale
import java.security.MessageDigest
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

object Formatting {
    fun bdt(amount: Double, decimals: Int = 0): String {
        val nf = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = decimals
            maximumFractionDigits = decimals
        }
        return "৳${nf.format(if (decimals == 0) amount.roundToLong() else amount)}"
    }

    fun formatDateTime(epochMs: Long, locale: AppLocale): String {
        val loc = if (locale == AppLocale.BN) Locale("bn", "BD") else Locale.US
        return SimpleDateFormat("dd MMM yyyy, hh:mm a", loc).format(Date(epochMs))
    }

    fun formatShortTime(epochMs: Long, locale: AppLocale): String {
        val diff = System.currentTimeMillis() - epochMs
        if (diff < 60_000L) return if (locale == AppLocale.BN) "এখনই" else "now"
        if (diff < 3_600_000L) return "${diff / 60_000L}m"
        if (diff < 86_400_000L) return "${diff / 3_600_000L}h"
        val loc = if (locale == AppLocale.BN) Locale("bn", "BD") else Locale.US
        return SimpleDateFormat("dd/MM", loc).format(Date(epochMs))
    }

    fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
