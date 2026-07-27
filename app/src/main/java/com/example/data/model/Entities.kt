package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "clients")
data class ClientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val address: String,
    val notes: String = "",
    val balance: Double = 0.0, // Positive = Client owes us (مدين), Negative = Prepaid (دائن)
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tankers")
data class TankerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val driverName: String,
    val plateNumber: String,
    val phone: String,
    val capacityLiters: Int = 10000,
    val status: String = "AVAILABLE", // AVAILABLE, BUSY, MAINTENANCE
    val totalTrips: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "water_deliveries")
data class WaterDeliveryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clientId: Long,
    val clientName: String,
    val tankerId: Long,
    val tankerDriverName: String,
    val volumeLiters: Int,
    val price: Double,
    val isPaid: Boolean = true,
    val date: Long = System.currentTimeMillis(),
    val notes: String = ""
)

enum class VoucherType {
    RECEIPT, // سند قبض
    PAYMENT  // سند صرف
}

@Entity(tableName = "vouchers")
data class VoucherEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val voucherNumber: String,
    val type: String, // RECEIPT or PAYMENT
    val clientId: Long? = null,
    val clientName: String = "",
    val amount: Double,
    val category: String, // e.g., "توريد مياه", "صيانة بئر", "وقود وديزل", "رواتب", "كهرباء", "أخرى"
    val paymentMethod: String = "CASH", // CASH (نقداً), BANK (تحويل بانكي), CHECK (شيك)
    val notes: String = "",
    val date: Long = System.currentTimeMillis()
)

@Entity(tableName = "cash_transactions")
data class CashTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val voucherId: Long? = null,
    val type: String, // INCOME (إيداع/مقبوضات) or EXPENSE (سحب/مصروفات)
    val amount: Double,
    val title: String,
    val category: String,
    val date: Long = System.currentTimeMillis()
)
