package com.example.data.repository

import com.example.data.dao.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

class WellRepository(
    private val clientDao: ClientDao,
    private val tankerDao: TankerDao,
    private val deliveryDao: WaterDeliveryDao,
    private val voucherDao: VoucherDao,
    private val transactionDao: CashTransactionDao
) {
    val allClients: Flow<List<ClientEntity>> = clientDao.getAllClients()
    val allTankers: Flow<List<TankerEntity>> = tankerDao.getAllTankers()
    val allDeliveries: Flow<List<WaterDeliveryEntity>> = deliveryDao.getAllDeliveries()
    val allVouchers: Flow<List<VoucherEntity>> = voucherDao.getAllVouchers()
    val allTransactions: Flow<List<CashTransactionEntity>> = transactionDao.getAllTransactions()

    suspend fun insertClient(client: ClientEntity): Long {
        return clientDao.insertClient(client)
    }

    suspend fun updateClient(client: ClientEntity) {
        clientDao.updateClient(client)
    }

    suspend fun deleteClient(client: ClientEntity) {
        clientDao.deleteClient(client)
    }

    suspend fun insertTanker(tanker: TankerEntity): Long {
        return tankerDao.insertTanker(tanker)
    }

    suspend fun updateTanker(tanker: TankerEntity) {
        tankerDao.updateTanker(tanker)
    }

    suspend fun deleteTanker(tanker: TankerEntity) {
        tankerDao.deleteTanker(tanker)
    }

    suspend fun addWaterDelivery(delivery: WaterDeliveryEntity) {
        val deliveryId = deliveryDao.insertDelivery(delivery)
        // Increment tanker trips
        tankerDao.incrementTrips(delivery.tankerId)

        // If delivery was unpaid, add to client debt
        if (!delivery.isPaid) {
            clientDao.updateBalance(delivery.clientId, delivery.price)
        } else {
            // Paid immediately -> record income in cash vault & create voucher
            val voucherNo = "RCV-${(1000..9999).random()}"
            val voucher = VoucherEntity(
                voucherNumber = voucherNo,
                type = "RECEIPT",
                clientId = delivery.clientId,
                clientName = delivery.clientName,
                amount = delivery.price,
                category = "توريد مياه",
                paymentMethod = "CASH",
                notes = "توريد وايت مياه (${delivery.volumeLiters} لتر) - ${delivery.notes}",
                date = delivery.date
            )
            val voucherId = voucherDao.insertVoucher(voucher)
            transactionDao.insertTransaction(
                CashTransactionEntity(
                    voucherId = voucherId,
                    type = "INCOME",
                    amount = delivery.price,
                    title = "توريد مياه - ${delivery.clientName}",
                    category = "توريد مياه",
                    date = delivery.date
                )
            )
        }
    }

    suspend fun addVoucher(voucher: VoucherEntity) {
        val voucherId = voucherDao.insertVoucher(voucher)

        if (voucher.type == "RECEIPT") {
            // Receipt voucher (سند قبض): Cash received
            transactionDao.insertTransaction(
                CashTransactionEntity(
                    voucherId = voucherId,
                    type = "INCOME",
                    amount = voucher.amount,
                    title = "سند قبض #${voucher.voucherNumber} - ${voucher.clientName.ifBlank { voucher.category }}",
                    category = voucher.category,
                    date = voucher.date
                )
            )
            // Reduce client debt if linked to a client
            voucher.clientId?.let { clientId ->
                clientDao.updateBalance(clientId, -voucher.amount)
            }
        } else {
            // Payment voucher (سند صرف): Expense paid
            transactionDao.insertTransaction(
                CashTransactionEntity(
                    voucherId = voucherId,
                    type = "EXPENSE",
                    amount = voucher.amount,
                    title = "سند صرف #${voucher.voucherNumber} - ${voucher.category}",
                    category = voucher.category,
                    date = voucher.date
                )
            )
        }
    }

    suspend fun addManualTransaction(
        title: String,
        category: String,
        amount: Double,
        isExpense: Boolean
    ) {
        transactionDao.insertTransaction(
            CashTransactionEntity(
                type = if (isExpense) "EXPENSE" else "INCOME",
                amount = amount,
                title = title,
                category = category,
                date = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteVoucher(voucher: VoucherEntity) {
        voucherDao.deleteVoucher(voucher)
    }

    suspend fun deleteDelivery(delivery: WaterDeliveryEntity) {
        deliveryDao.deleteDelivery(delivery)
    }
}
