package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ==========================================
// DB ENTITIES
// ==========================================

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String, // "INCOME" or "EXPENSE"
    val orderIndex: Int = 0
)

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "INCOME", "EXPENSE", "TRANSFER", "ADJUSTMENT"
    val dateMillis: Long,
    val categoryId: Long,
    val categoryName: String,
    val amount: Double,
    val description: String,
    val personName: String,
    val paymentMethod: String, // "Cash", "Bank", "bKash", "Nagad"
    val photoUri: String? = null,
    val isWithdrawn: Boolean = false // Support undo / trash bin
)

@Entity(tableName = "donors")
data class Donor(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val mobile: String,
    val address: String,
    val monthlyCommitment: Double,
    val paidStatus: String, // "Paid", "Unpaid", "Partially Paid"
    val reminderNote: String,
    val collectionDate: String, // e.g. "10th of Month" or "2026-06"
    val isDeleted: Boolean = false
)

@Entity(tableName = "donor_payments")
data class DonorPayment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val donorId: Long,
    val donorName: String,
    val amount: Double,
    val dateMillis: Long,
    val monthString: String, // "June 2026"
    val paymentMethod: String
)

@Entity(tableName = "salary_payments")
data class SalaryPayment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val staffName: String,
    val role: String, // "Cook", "Staff", "Teacher", "Worker"
    val monthlySalary: Double,
    val paidAmount: Double,
    val dueAmount: Double,
    val monthString: String, // "June 2026"
    val dateMillis: Long,
    val paymentStatus: String // "Paid", "Unpaid", "Partially Paid"
)

@Entity(tableName = "grocery_purchases")
data class GroceryPurchase(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val shopName: String,
    val purchaseDateMillis: Long,
    val itemList: String, // "Rice, Fish, Potato" etc.
    val totalAmount: Double,
    val paidAmount: Double,
    val isPaid: Boolean
)

@Entity(tableName = "audit_logs")
data class AuditLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val action: String,
    val timestamp: Long,
    val details: String
)

@Entity(tableName = "app_settings")
data class AppSetting(
    @PrimaryKey val key: String,
    val value: String
)

// ==========================================
// DB DAOs
// ==========================================

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY orderIndex ASC")
    fun getAllCategoriesFlow(): Flow<List<Category>>

    @Query("SELECT * FROM categories ORDER BY orderIndex ASC")
    suspend fun getAllCategories(): List<Category>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: Category): Long

    @Update
    suspend fun updateCategory(category: Category)

    @Delete
    suspend fun deleteCategory(category: Category)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE isWithdrawn = 0 ORDER BY dateMillis DESC")
    fun getAllTransactionsFlow(): Flow<List<Transaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction): Long

    @Update
    suspend fun updateTransaction(transaction: Transaction)

    @Query("SELECT * FROM transactions WHERE id = :id")
    suspend fun getTransactionById(id: Long): Transaction?

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransaction(id: Long)
}

@Dao
interface DonorDao {
    @Query("SELECT * FROM donors WHERE isDeleted = 0 ORDER BY name ASC")
    fun getAllDonorsFlow(): Flow<List<Donor>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDonor(donor: Donor): Long

    @Update
    suspend fun updateDonor(donor: Donor)

    @Query("SELECT * FROM donors WHERE id = :id")
    suspend fun getDonorById(id: Long): Donor?
}

@Dao
interface DonorPaymentDao {
    @Query("SELECT * FROM donor_payments ORDER BY dateMillis DESC")
    fun getAllDonorPaymentsFlow(): Flow<List<DonorPayment>>

    @Query("SELECT * FROM donor_payments WHERE donorId = :donorId ORDER BY dateMillis DESC")
    fun getPaymentsByDonorFlow(donorId: Long): Flow<List<DonorPayment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDonorPayment(payment: DonorPayment): Long
}

@Dao
interface SalaryPaymentDao {
    @Query("SELECT * FROM salary_payments ORDER BY dateMillis DESC")
    fun getAllSalaryPaymentsFlow(): Flow<List<SalaryPayment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalaryPayment(salaryPayment: SalaryPayment): Long

    @Update
    suspend fun updateSalaryPayment(salaryPayment: SalaryPayment)
}

@Dao
interface GroceryPurchaseDao {
    @Query("SELECT * FROM grocery_purchases ORDER BY purchaseDateMillis DESC")
    fun getAllGroceryPurchasesFlow(): Flow<List<GroceryPurchase>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroceryPurchase(purchase: GroceryPurchase): Long

    @Update
    suspend fun updateGroceryPurchase(purchase: GroceryPurchase)
}

@Dao
interface AuditLogDao {
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun getAllAuditLogsFlow(): Flow<List<AuditLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AuditLog)
}

@Dao
interface AppSettingDao {
    @Query("SELECT * FROM app_settings")
    fun getAllSettingsFlow(): Flow<List<AppSetting>>

    @Query("SELECT value FROM app_settings WHERE `key` = :key")
    suspend fun getSettingValue(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetting(setting: AppSetting)
}

// ==========================================
// DATABASE CONTAINER
// ==========================================

@Database(
    entities = [
        Category::class,
        Transaction::class,
        Donor::class,
        DonorPayment::class,
        SalaryPayment::class,
        GroceryPurchase::class,
        AuditLog::class,
        AppSetting::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MadrasaDatabase : RoomDatabase() {
    abstract fun categoryDao(): CategoryDao
    abstract fun transactionDao(): TransactionDao
    abstract fun donorDao(): DonorDao
    abstract fun donorPaymentDao(): DonorPaymentDao
    abstract fun salaryPaymentDao(): SalaryPaymentDao
    abstract fun groceryPurchaseDao(): GroceryPurchaseDao
    abstract fun auditLogDao(): AuditLogDao
    abstract fun appSettingDao(): AppSettingDao

    companion object {
        @Volatile
        private var INSTANCE: MadrasaDatabase? = null

        fun getDatabase(context: Context): MadrasaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MadrasaDatabase::class.java,
                    "madrasa_finance_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
