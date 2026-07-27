package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.*
import com.example.data.repository.WellRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class WellViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WellRepository

    val clients: StateFlow<List<ClientEntity>>
    val tankers: StateFlow<List<TankerEntity>>
    val deliveries: StateFlow<List<WaterDeliveryEntity>>
    val vouchers: StateFlow<List<VoucherEntity>>
    val transactions: StateFlow<List<CashTransactionEntity>>

    init {
        val database = AppDatabase.getDatabase(application, viewModelScope)
        repository = WellRepository(
            database.clientDao(),
            database.tankerDao(),
            database.waterDeliveryDao(),
            database.voucherDao(),
            database.cashTransactionDao()
        )

        clients = repository.allClients.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        tankers = repository.allTankers.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        deliveries = repository.allDeliveries.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        vouchers = repository.allVouchers.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        transactions = repository.allTransactions.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    // Calculated Dashboard Metrics
    val totalCashBalance: StateFlow<Double> = transactions.map { list ->
        val income = list.filter { it.type == "INCOME" }.sumOf { it.amount }
        val expense = list.filter { it.type == "EXPENSE" }.sumOf { it.amount }
        income - expense
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalClientDebts: StateFlow<Double> = clients.map { list ->
        list.filter { it.balance > 0 }.sumOf { it.balance }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalWaterLiters: StateFlow<Int> = deliveries.map { list ->
        list.sumOf { it.volumeLiters }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalIncome: StateFlow<Double> = transactions.map { list ->
        list.filter { it.type == "INCOME" }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalExpenses: StateFlow<Double> = transactions.map { list ->
        list.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Actions
    fun addClient(name: String, phone: String, address: String, notes: String, initialBalance: Double) {
        viewModelScope.launch {
            repository.insertClient(
                ClientEntity(
                    name = name.trim(),
                    phone = phone.trim(),
                    address = address.trim(),
                    notes = notes.trim(),
                    balance = initialBalance
                )
            )
        }
    }

    fun updateClient(client: ClientEntity) {
        viewModelScope.launch {
            repository.updateClient(client)
        }
    }

    fun deleteClient(client: ClientEntity) {
        viewModelScope.launch {
            repository.deleteClient(client)
        }
    }

    fun addTanker(driverName: String, plateNumber: String, phone: String, capacity: Int) {
        viewModelScope.launch {
            repository.insertTanker(
                TankerEntity(
                    driverName = driverName.trim(),
                    plateNumber = plateNumber.trim(),
                    phone = phone.trim(),
                    capacityLiters = capacity,
                    status = "AVAILABLE"
                )
            )
        }
    }

    fun updateTanker(tanker: TankerEntity) {
        viewModelScope.launch {
            repository.updateTanker(tanker)
        }
    }

    fun deleteTanker(tanker: TankerEntity) {
        viewModelScope.launch {
            repository.deleteTanker(tanker)
        }
    }

    fun addWaterDelivery(
        clientId: Long,
        clientName: String,
        tankerId: Long,
        tankerDriverName: String,
        volumeLiters: Int,
        price: Double,
        isPaid: Boolean,
        notes: String
    ) {
        viewModelScope.launch {
            repository.addWaterDelivery(
                WaterDeliveryEntity(
                    clientId = clientId,
                    clientName = clientName,
                    tankerId = tankerId,
                    tankerDriverName = tankerDriverName,
                    volumeLiters = volumeLiters,
                    price = price,
                    isPaid = isPaid,
                    notes = notes
                )
            )
        }
    }

    fun addVoucher(
        type: VoucherType,
        clientId: Long?,
        clientName: String,
        amount: Double,
        category: String,
        paymentMethod: String,
        notes: String
    ) {
        viewModelScope.launch {
            val prefix = if (type == VoucherType.RECEIPT) "RCV" else "PAY"
            val voucherNo = "$prefix-${(1000..9999).random()}"
            repository.addVoucher(
                VoucherEntity(
                    voucherNumber = voucherNo,
                    type = type.name,
                    clientId = clientId,
                    clientName = clientName,
                    amount = amount,
                    category = category,
                    paymentMethod = paymentMethod,
                    notes = notes,
                    date = System.currentTimeMillis()
                )
            )
        }
    }

    fun addManualCashTransaction(title: String, category: String, amount: Double, isExpense: Boolean) {
        viewModelScope.launch {
            repository.addManualTransaction(title, category, amount, isExpense)
        }
    }

    fun deleteVoucher(voucher: VoucherEntity) {
        viewModelScope.launch {
            repository.deleteVoucher(voucher)
        }
    }
}
