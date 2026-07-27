package com.example.data.dao

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ClientDao {
    @Query("SELECT * FROM clients ORDER BY name ASC")
    fun getAllClients(): Flow<List<ClientEntity>>

    @Query("SELECT * FROM clients WHERE id = :id")
    suspend fun getClientById(id: Long): ClientEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClient(client: ClientEntity): Long

    @Update
    suspend fun updateClient(client: ClientEntity)

    @Delete
    suspend fun deleteClient(client: ClientEntity)

    @Query("UPDATE clients SET balance = balance + :amountChange WHERE id = :clientId")
    suspend fun updateBalance(clientId: Long, amountChange: Double)
}

@Dao
interface TankerDao {
    @Query("SELECT * FROM tankers ORDER BY driverName ASC")
    fun getAllTankers(): Flow<List<TankerEntity>>

    @Query("SELECT * FROM tankers WHERE id = :id")
    suspend fun getTankerById(id: Long): TankerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTanker(tanker: TankerEntity): Long

    @Update
    suspend fun updateTanker(tanker: TankerEntity)

    @Delete
    suspend fun deleteTanker(tanker: TankerEntity)

    @Query("UPDATE tankers SET totalTrips = totalTrips + 1 WHERE id = :tankerId")
    suspend fun incrementTrips(tankerId: Long)
}

@Dao
interface WaterDeliveryDao {
    @Query("SELECT * FROM water_deliveries ORDER BY date DESC")
    fun getAllDeliveries(): Flow<List<WaterDeliveryEntity>>

    @Query("SELECT * FROM water_deliveries WHERE clientId = :clientId ORDER BY date DESC")
    fun getDeliveriesByClient(clientId: Long): Flow<List<WaterDeliveryEntity>>

    @Query("SELECT * FROM water_deliveries WHERE tankerId = :tankerId ORDER BY date DESC")
    fun getDeliveriesByTanker(tankerId: Long): Flow<List<WaterDeliveryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDelivery(delivery: WaterDeliveryEntity): Long

    @Delete
    suspend fun deleteDelivery(delivery: WaterDeliveryEntity)
}

@Dao
interface VoucherDao {
    @Query("SELECT * FROM vouchers ORDER BY date DESC")
    fun getAllVouchers(): Flow<List<VoucherEntity>>

    @Query("SELECT * FROM vouchers WHERE type = :type ORDER BY date DESC")
    fun getVouchersByType(type: String): Flow<List<VoucherEntity>>

    @Query("SELECT * FROM vouchers WHERE clientId = :clientId ORDER BY date DESC")
    fun getVouchersByClient(clientId: Long): Flow<List<VoucherEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVoucher(voucher: VoucherEntity): Long

    @Delete
    suspend fun deleteVoucher(voucher: VoucherEntity)
}

@Dao
interface CashTransactionDao {
    @Query("SELECT * FROM cash_transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<CashTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: CashTransactionEntity): Long

    @Delete
    suspend fun deleteTransaction(transaction: CashTransactionEntity)
}
