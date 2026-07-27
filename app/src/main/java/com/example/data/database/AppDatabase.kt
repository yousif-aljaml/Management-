package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.*
import com.example.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        ClientEntity::class,
        TankerEntity::class,
        WaterDeliveryEntity::class,
        VoucherEntity::class,
        CashTransactionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun clientDao(): ClientDao
    abstract fun tankerDao(): TankerDao
    abstract fun waterDeliveryDao(): WaterDeliveryDao
    abstract fun voucherDao(): VoucherDao
    abstract fun cashTransactionDao(): CashTransactionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "well_management_db"
                )
                    .addCallback(AppDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialData(database)
                }
            }
        }

        private suspend fun populateInitialData(database: AppDatabase) {
            val clientDao = database.clientDao()
            val tankerDao = database.tankerDao()
            val deliveryDao = database.waterDeliveryDao()
            val voucherDao = database.voucherDao()
            val transactionDao = database.cashTransactionDao()

            val c1Id = clientDao.insertClient(
                ClientEntity(
                    name = "مزرعة الشيخ خالد",
                    phone = "0501234567",
                    address = "المنطقة الزراعية - القطاع الشمالي",
                    notes = "تعبئة أسبوعية متفق عليها",
                    balance = 1500.0
                )
            )

            val c2Id = clientDao.insertClient(
                ClientEntity(
                    name = "شركة الأمل للمقاولات",
                    phone = "0559876543",
                    address = "موقع المشروع الخرساني - طريق المطار",
                    notes = "توريد يومي للمشروع",
                    balance = 3200.0
                )
            )

            val c3Id = clientDao.insertClient(
                ClientEntity(
                    name = "مجمع الربيع السكني",
                    phone = "0541122334",
                    address = "حي الزهور - خزان المجمع الرئيسي",
                    notes = "تعبئة عند الطلب",
                    balance = 0.0
                )
            )

            val c4Id = clientDao.insertClient(
                ClientEntity(
                    name = "فندق الواحة السياحي",
                    phone = "0567788990",
                    address = "الشارع العام - المجمع التجاري",
                    notes = "مياه نقية مخصصة",
                    balance = 750.0
                )
            )

            val t1Id = tankerDao.insertTanker(
                TankerEntity(
                    driverName = "أبو فهد - محمد العتيبي",
                    plateNumber = "أ ب ج 1234",
                    phone = "0511112233",
                    capacityLiters = 12000,
                    status = "AVAILABLE",
                    totalTrips = 42
                )
            )

            val t2Id = tankerDao.insertTanker(
                TankerEntity(
                    driverName = "السائق فاروق الشامي",
                    plateNumber = "د هـ و 5678",
                    phone = "0522223344",
                    capacityLiters = 10000,
                    status = "BUSY",
                    totalTrips = 38
                )
            )

            val t3Id = tankerDao.insertTanker(
                TankerEntity(
                    driverName = "أحمد عبد السلام",
                    plateNumber = "ر ز س 9012",
                    phone = "0533334455",
                    capacityLiters = 15000,
                    status = "MAINTENANCE",
                    totalTrips = 25
                )
            )

            // Seed Water Deliveries
            val now = System.currentTimeMillis()
            val dayMs = 86400000L

            deliveryDao.insertDelivery(
                WaterDeliveryEntity(
                    clientId = c1Id,
                    clientName = "مزرعة الشيخ خالد",
                    tankerId = t1Id,
                    tankerDriverName = "أبو فهد - محمد العتيبي",
                    volumeLiters = 12000,
                    price = 450.0,
                    isPaid = true,
                    date = now - dayMs * 1,
                    notes = "تعبئة خزان المزرعة رقم 1"
                )
            )

            deliveryDao.insertDelivery(
                WaterDeliveryEntity(
                    clientId = c2Id,
                    clientName = "شركة الأمل للمقاولات",
                    tankerId = t2Id,
                    tankerDriverName = "السائق فاروق الشامي",
                    volumeLiters = 10000,
                    price = 400.0,
                    isPaid = false,
                    date = now - dayMs * 2,
                    notes = "خلطة خرسانية"
                )
            )

            deliveryDao.insertDelivery(
                WaterDeliveryEntity(
                    clientId = c3Id,
                    clientName = "مجمع الربيع السكني",
                    tankerId = t1Id,
                    tankerDriverName = "أبو فهد - محمد العتيبي",
                    volumeLiters = 12000,
                    price = 500.0,
                    isPaid = true,
                    date = now - dayMs * 3,
                    notes = "تعبئة الخزان السكني"
                )
            )

            // Seed Vouchers
            voucherDao.insertVoucher(
                VoucherEntity(
                    voucherNumber = "RCV-1001",
                    type = "RECEIPT",
                    clientId = c3Id,
                    clientName = "مجمع الربيع السكني",
                    amount = 500.0,
                    category = "توريد مياه",
                    paymentMethod = "CASH",
                    notes = "دفعة نقداً مقابل رد الوايت",
                    date = now - dayMs * 3
                )
            )

            transactionDao.insertTransaction(
                CashTransactionEntity(
                    voucherId = 1L,
                    type = "INCOME",
                    amount = 500.0,
                    title = "سند قبض #RCV-1001 - مجمع الربيع السكني",
                    category = "توريد مياه",
                    date = now - dayMs * 3
                )
            )

            voucherDao.insertVoucher(
                VoucherEntity(
                    voucherNumber = "PAY-2001",
                    type = "PAYMENT",
                    amount = 350.0,
                    category = "وقود وديزل",
                    paymentMethod = "CASH",
                    notes = "تعبئة ديزل لمولد البئر الرئيسي",
                    date = now - dayMs * 2
                )
            )

            transactionDao.insertTransaction(
                CashTransactionEntity(
                    voucherId = 2L,
                    type = "EXPENSE",
                    amount = 350.0,
                    title = "سند صرف #PAY-2001 - ديزل وقود البئر",
                    category = "وقود وديزل",
                    date = now - dayMs * 2
                )
            )

            voucherDao.insertVoucher(
                VoucherEntity(
                    voucherNumber = "RCV-1002",
                    type = "RECEIPT",
                    clientId = c1Id,
                    clientName = "مزرعة الشيخ خالد",
                    amount = 450.0,
                    category = "توريد مياه",
                    paymentMethod = "BANK",
                    notes = "تحويل بانكي حساب البئر",
                    date = now - dayMs * 1
                )
            )

            transactionDao.insertTransaction(
                CashTransactionEntity(
                    voucherId = 3L,
                    type = "INCOME",
                    amount = 450.0,
                    title = "سند قبض #RCV-1002 - مزرعة الشيخ خالد",
                    category = "توريد مياه",
                    date = now - dayMs * 1
                )
            )

            voucherDao.insertVoucher(
                VoucherEntity(
                    voucherNumber = "PAY-2002",
                    type = "PAYMENT",
                    amount = 200.0,
                    category = "صيانة بئر",
                    paymentMethod = "CASH",
                    notes = "تغيير زيوت وفلاتر مضخة البئر",
                    date = now - dayMs * 1
                )
            )

            transactionDao.insertTransaction(
                CashTransactionEntity(
                    voucherId = 4L,
                    type = "EXPENSE",
                    amount = 200.0,
                    title = "سند صرف #PAY-2002 - صيانة مضخة البئر",
                    category = "صيانة بئر",
                    date = now - dayMs * 1
                )
            )
        }
    }
}
