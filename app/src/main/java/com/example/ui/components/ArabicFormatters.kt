package com.example.ui.components

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

object ArabicFormatters {

    fun formatCurrency(amount: Double): String {
        val formatter = NumberFormat.getNumberInstance(Locale("ar"))
        formatter.maximumFractionDigits = 2
        formatter.minimumFractionDigits = 0
        return "${formatter.format(amount)} ر.س"
    }

    fun formatVolume(liters: Int): String {
        val formatter = NumberFormat.getNumberInstance(Locale("ar"))
        return "${formatter.format(liters)} لتر"
    }

    fun formatNumber(num: Int): String {
        val formatter = NumberFormat.getNumberInstance(Locale("ar"))
        return formatter.format(num)
    }

    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMMM yyyy - hh:mm a", Locale("ar"))
        return sdf.format(Date(timestamp))
    }

    fun formatShortDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale("ar"))
        return sdf.format(Date(timestamp))
    }
}
