package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class MadrasaRepository(private val db: MadrasaDatabase) {

    private val categoryDao = db.categoryDao()
    private val transactionDao = db.transactionDao()
    private val donorDao = db.donorDao()
    private val donorPaymentDao = db.donorPaymentDao()
    private val salaryPaymentDao = db.salaryPaymentDao()
    private val groceryPurchaseDao = db.groceryPurchaseDao()
    private val auditLogDao = db.auditLogDao()
    private val appSettingDao = db.appSettingDao()

    // ----------------------------------------
    // SETUP & DEFAULT INITIALIZATION
    // ----------------------------------------
    suspend fun checkAndPrepopulateCategories() {
        val existing = categoryDao.getAllCategories()
        if (existing.isEmpty()) {
            val defaultIncome = listOf(
                "Boarding Fee",
                "Donation",
                "Monthly Donor",
                "Special Donation",
                "Student Admission",
                "Other Income"
            )
            val defaultExpense = listOf(
                "Grocery",
                "Rice",
                "Fish",
                "Meat",
                "Vegetables",
                "Gas",
                "Electricity",
                "Water",
                "Cook Salary",
                "Teacher Expense",
                "Maintenance",
                "Construction",
                "Misc Expense"
            )

            var index = 0
            defaultIncome.forEach { name ->
                categoryDao.insertCategory(Category(name = name, type = "INCOME", orderIndex = index++))
            }
            defaultExpense.forEach { name ->
                categoryDao.insertCategory(Category(name = name, type = "EXPENSE", orderIndex = index++))
            }
            logAudit("System Initialization", "Pre-populated ${defaultIncome.size + defaultExpense.size} default financial categories.")
        }
    }

    // ----------------------------------------
    // CATEGORIES
    // ----------------------------------------
    val allCategories: Flow<List<Category>> = categoryDao.getAllCategoriesFlow()

    suspend fun addCategory(name: String, type: String) {
        val existing = categoryDao.getAllCategories()
        val index = existing.size
        val id = categoryDao.insertCategory(Category(name = name, type = type, orderIndex = index))
        logAudit("Category Added", "Created category '$name' ($type) with ID $id.")
    }

    suspend fun updateCategory(category: Category) {
        categoryDao.updateCategory(category)
        logAudit("Category Updated", "Renamed or modified category ID ${category.id} -> '${category.name}' (${category.type}).")
    }

    suspend fun deleteCategory(category: Category) {
        categoryDao.deleteCategory(category)
        logAudit("Category Deleted", "Deleted category '$category.name' (${category.type}) with ID ${category.id}.")
    }

    suspend fun reorderCategories(orderedList: List<Category>) {
        orderedList.forEachIndexed { i, cat ->
            categoryDao.updateCategory(cat.copy(orderIndex = i))
        }
        logAudit("Category Reordered", "Rearranged Category order sequences.")
    }

    // ----------------------------------------
    // TRANSACTIONS
    // ----------------------------------------
    val allTransactions: Flow<List<Transaction>> = transactionDao.getAllTransactionsFlow()

    suspend fun addTransaction(transaction: Transaction): Long {
        val id = transactionDao.insertTransaction(transaction)
        logAudit("Transaction Created", "Created ${transaction.type} transaction of amount ${transaction.amount} under category '${transaction.categoryName}'.")
        return id
    }

    suspend fun updateTransaction(transaction: Transaction) {
        transactionDao.updateTransaction(transaction)
        logAudit("Transaction Updated", "Edited details of transaction ID ${transaction.id}.")
    }

    suspend fun getTransactionById(id: Long): Transaction? {
        return transactionDao.getTransactionById(id)
    }

    suspend fun deleteTransaction(id: Long) {
        val trans = transactionDao.getTransactionById(id)
        if (trans != null) {
            transactionDao.deleteTransaction(id)
            logAudit("Transaction Permanent Delete", "Deleted transaction ID $id of amount ${trans.amount} permanently.")
        }
    }

    suspend fun toggleWithdrawal(id: Long) {
        val trans = transactionDao.getTransactionById(id)
        if (trans != null) {
            val updated = trans.copy(isWithdrawn = !trans.isWithdrawn)
            transactionDao.updateTransaction(updated)
            val action = if (updated.isWithdrawn) "Moved to Trash" else "Restored from Trash"
            logAudit("Transaction Trash Toggle", "$action: transaction ID $id.")
        }
    }

    // ----------------------------------------
    // DONORS
    // ----------------------------------------
    val allDonors: Flow<List<Donor>> = donorDao.getAllDonorsFlow()

    suspend fun addDonor(donor: Donor): Long {
        val id = donorDao.insertDonor(donor)
        logAudit("Donor Added", "Registered new donor '${donor.name}' with monthly pledge of ${donor.monthlyCommitment}.")
        return id
    }

    suspend fun updateDonor(donor: Donor) {
        donorDao.updateDonor(donor)
        logAudit("Donor Updated", "Modified donor profile details for '${donor.name}'.")
    }

    // ----------------------------------------
    // DONOR PAYMENTS
    // ----------------------------------------
    val allDonorPayments: Flow<List<DonorPayment>> = donorPaymentDao.getAllDonorPaymentsFlow()

    fun getPaymentsForDonor(donorId: Long): Flow<List<DonorPayment>> {
        return donorPaymentDao.getPaymentsByDonorFlow(donorId)
    }

    suspend fun addDonorPayment(payment: DonorPayment, donorName: String): Long {
        val id = donorPaymentDao.insertDonorPayment(payment)
        // Also record as Transaction
        val transId = addTransaction(
            Transaction(
                type = "INCOME",
                dateMillis = payment.dateMillis,
                categoryId = -1, // Special flag for donor collection
                categoryName = "Monthly Donor Collection",
                amount = payment.amount,
                description = "Donor Collection for ${payment.monthString} from ${payment.donorName}",
                personName = payment.donorName,
                paymentMethod = payment.paymentMethod
            )
        )
        // Update donor status to "Paid"
        val donor = db.donorDao().getDonorById(payment.donorId)
        if (donor != null) {
            db.donorDao().updateDonor(donor.copy(paidStatus = "Paid"))
        }

        logAudit("Donor Payment Received", "Collected ${payment.amount} from donor '$donorName' for ${payment.monthString}.")
        return id
    }

    // ----------------------------------------
    // SALARY PAYMENTS
    // ----------------------------------------
    val allSalaryPayments: Flow<List<SalaryPayment>> = salaryPaymentDao.getAllSalaryPaymentsFlow()

    suspend fun recordSalaryPayment(salary: SalaryPayment): Long {
        val id = salaryPaymentDao.insertSalaryPayment(salary)
        // Also add to global transactions as Expense
        if (salary.paidAmount > 0) {
            addTransaction(
                Transaction(
                    type = "EXPENSE",
                    dateMillis = salary.dateMillis,
                    categoryId = -2, // Special flag for Salary
                    categoryName = "${salary.role} Salary",
                    amount = salary.paidAmount,
                    description = "Salary payout to ${salary.staffName} for '${salary.monthString}'",
                    personName = salary.staffName,
                    paymentMethod = "Cash"
                )
            )
        }
        logAudit("Salary Issued", "Recorded salary payout of ${salary.paidAmount} to '${salary.staffName}' for month '${salary.monthString}'.")
        return id
    }

    // ----------------------------------------
    // GROCERY PURCHASES
    // ----------------------------------------
    val allGroceryPurchases: Flow<List<GroceryPurchase>> = groceryPurchaseDao.getAllGroceryPurchasesFlow()

    suspend fun recordGroceryPurchase(purchase: GroceryPurchase): Long {
        val id = groceryPurchaseDao.insertGroceryPurchase(purchase)
        // Also record corresponding Expense transaction if there is paid amount
        if (purchase.paidAmount > 0) {
            addTransaction(
                Transaction(
                    type = "EXPENSE",
                    dateMillis = purchase.purchaseDateMillis,
                    categoryId = -3, // Special flag for grocery
                    categoryName = "Grocery",
                    amount = purchase.paidAmount,
                    description = "Grocery purchase from ${purchase.shopName} - items: ${purchase.itemList}",
                    personName = purchase.shopName,
                    paymentMethod = "Cash"
                )
            )
        }
        logAudit("Grocery Purchased", "Logged purchase from shop '${purchase.shopName}' with total expense ${purchase.totalAmount} (Paid: ${purchase.paidAmount}).")
        return id
    }

    // ----------------------------------------
    // AUDIT LOGS
    // ----------------------------------------
    val allAuditLogs: Flow<List<AuditLog>> = auditLogDao.getAllAuditLogsFlow()

    suspend fun logAudit(action: String, details: String) {
        auditLogDao.insertLog(
            AuditLog(
                action = action,
                timestamp = System.currentTimeMillis(),
                details = details
            )
        )
    }

    // ----------------------------------------
    // SETTINGS / PREFERENCES
    // ----------------------------------------
    val allSettings: Flow<List<AppSetting>> = appSettingDao.getAllSettingsFlow()

    suspend fun getSetting(key: String, defaultValue: String): String {
        return appSettingDao.getSettingValue(key) ?: defaultValue
    }

    suspend fun saveSetting(key: String, value: String) {
        appSettingDao.insertSetting(AppSetting(key, value))
        logAudit("Setting Updated", "Changed setting '$key' to '$value'.")
    }
}
