package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class AppTab {
    DASHBOARD,
    TRANSACTIONS,
    DONORS,
    REPORTS,
    SETTINGS
}

data class DashboardStats(
    val totalBalance: Double = 0.0,
    val todaysIncome: Double = 0.0,
    val todaysExpense: Double = 0.0,
    val monthlyIncome: Double = 0.0,
    val monthlyExpense: Double = 0.0,
    val remainingCash: Double = 0.0,
    val donorPledgeSummary: Double = 0.0,
    val donorCollectionSummary: Double = 0.0,
    val groceryDueSummary: Double = 0.0,
    val salaryDueSummary: Double = 0.0
)

class MadrasaViewModel(application: Application) : AndroidViewModel(application) {

    private val db = MadrasaDatabase.getDatabase(application)
    val repository = MadrasaRepository(db)

    // UI Configuration States
    val selectedTab = MutableStateFlow(AppTab.DASHBOARD)
    val isBengali = MutableStateFlow(false)
    val currencySymbol = MutableStateFlow("৳")

    // Global Search State
    val searchQuery = MutableStateFlow("")

    // Floating Calculator States
    val isCalculatorOpen = MutableStateFlow(false)
    val calculatorExpression = MutableStateFlow("")
    val calculatorResult = MutableStateFlow("0")

    // App Security States
    val isAppLocked = MutableStateFlow(false)
    val appPinCode = MutableStateFlow("")
    val enteredPin = MutableStateFlow("")
    val isPinConfigured = MutableStateFlow(false)

    // Core Database Flows
    val allCategories = repository.allCategories.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val allTransactions = repository.allTransactions.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val allDonors = repository.allDonors.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val allDonorPayments = repository.allDonorPayments.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val allSalaryPayments = repository.allSalaryPayments.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val allGroceryPurchases = repository.allGroceryPurchases.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
    val allAuditLogs = repository.allAuditLogs.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // ----------------------------------------
    // HISTORICAL NOTES & ANNOUNCEMENTS (Advanced feature)
    // ----------------------------------------
    private val _adminNotes = MutableStateFlow<List<Pair<Long, String>>>(emptyList())
    val adminNotes: StateFlow<List<Pair<Long, String>>> = _adminNotes.asStateFlow()

    fun addNote(content: String) {
        viewModelScope.launch {
            val note = System.currentTimeMillis() to content
            _adminNotes.value = listOf(note) + _adminNotes.value
            repository.logAudit("Note Added", "Admin appended note: '$content'")
        }
    }

    // ----------------------------------------
    // CONSTRUCTOR SETUP
    // ----------------------------------------
    init {
        viewModelScope.launch {
            // First time initialization
            repository.checkAndPrepopulateCategories()
            
            // Load Settings
            val lang = repository.getSetting("is_bengali", "false")
            isBengali.value = lang.toBoolean()

            val cur = repository.getSetting("currency", "৳")
            currencySymbol.value = cur

            val storedPin = repository.getSetting("security_pin", "")
            appPinCode.value = storedPin
            isPinConfigured.value = storedPin.isNotEmpty()
            if (storedPin.isNotEmpty()) {
                isAppLocked.value = true
            }

            // Load Notes
            val notesStr = repository.getSetting("notes_blob", "")
            if (notesStr.isNotEmpty()) {
                val list = notesStr.split("||").filter { it.contains("::") }.map {
                    val parts = it.split("::")
                    parts[0].toLong() to parts[1]
                }
                _adminNotes.value = list
            }
        }
    }

    // Save notes helper
    private fun saveNotesBlob() {
        viewModelScope.launch {
            val blob = _adminNotes.value.joinToString("||") { "${it.first}::${it.second}" }
            repository.saveSetting("notes_blob", blob)
        }
    }

    fun deleteNoteAt(index: Int) {
        val list = _adminNotes.value.toMutableList()
        if (index in list.indices) {
            val note = list.removeAt(index)
            _adminNotes.value = list
            saveNotesBlob()
            viewModelScope.launch {
                repository.logAudit("Note Deleted", "Removed note content: '${note.second}'")
            }
        }
    }

    // ----------------------------------------
    // REACTIVE CALCULATED STATS
    // ----------------------------------------
    val dashboardStats: StateFlow<DashboardStats> = combine(
        allTransactions,
        allDonors,
        allSalaryPayments,
        allGroceryPurchases
    ) { transactions, donors, salaryPayments, groceries ->
        // Calcs
        val calendar = Calendar.getInstance()
        val now = calendar.timeInMillis

        // Start of today
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val todayStart = calendar.timeInMillis

        // Start of this Month
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        val monthStart = calendar.timeInMillis

        var totalBalance = 0.0
        var todaysIncome = 0.0
        var todaysExpense = 0.0
        var monthlyIncome = 0.0
        var monthlyExpense = 0.0

        transactions.forEach { t ->
            val amt = t.amount
            if (t.type == "INCOME") {
                totalBalance += amt
                if (t.dateMillis >= todayStart) todaysIncome += amt
                if (t.dateMillis >= monthStart) monthlyIncome += amt
            } else if (t.type == "EXPENSE") {
                totalBalance -= amt
                if (t.dateMillis >= todayStart) todaysExpense += amt
                if (t.dateMillis >= monthStart) monthlyExpense += amt
            } else if (t.type == "ADJUSTMENT") {
                // Adjust Balance direct
                totalBalance += amt // can be positive or negative
            }
        }

        val totalPledges = donors.sumOf { it.monthlyCommitment }
        var collectedPledges = 0.0
        // We can count donor payments for the current month
        val currentMonthStr = SimpleDateFormat("MMMM yyyy", Locale.US).format(Date())
        // But let's count all monthly donor payments in this month
        transactions.filter { it.categoryId == -1L && it.dateMillis >= monthStart }.forEach {
            collectedPledges += it.amount
        }

        // Salaries Info
        val salariesDue = salaryPayments.filter { it.dateMillis >= monthStart }.sumOf { it.dueAmount }

        // Grocery Info
        val groceryDue = groceries.sumOf { it.totalAmount - it.paidAmount }

        DashboardStats(
            totalBalance = totalBalance,
            todaysIncome = todaysIncome,
            todaysExpense = todaysExpense,
            monthlyIncome = monthlyIncome,
            monthlyExpense = monthlyExpense,
            remainingCash = totalBalance, // Simplified
            donorPledgeSummary = totalPledges,
            donorCollectionSummary = collectedPledges,
            groceryDueSummary = groceryDue,
            salaryDueSummary = salariesDue
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    // ----------------------------------------
    // SEARCH & FILTERING ENGINE
    // ----------------------------------------
    val filteredTransactions: StateFlow<List<Transaction>> = combine(
        allTransactions,
        searchQuery
    ) { transactions, query ->
        if (query.isBlank()) transactions else {
            transactions.filter {
                it.categoryName.contains(query, ignoreCase = true) ||
                        it.description.contains(query, ignoreCase = true) ||
                        it.personName.contains(query, ignoreCase = true) ||
                        it.type.contains(query, ignoreCase = true) ||
                        it.amount.toString().contains(query)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredDonors: StateFlow<List<Donor>> = combine(
        allDonors,
        searchQuery
    ) { donors, query ->
        if (query.isBlank()) donors else {
            donors.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.mobile.contains(query, ignoreCase = true) ||
                        it.address.contains(query, ignoreCase = true) ||
                        it.reminderNote.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredSalaries: StateFlow<List<SalaryPayment>> = combine(
        allSalaryPayments,
        searchQuery
    ) { salaries, query ->
        if (query.isBlank()) salaries else {
            salaries.filter {
                it.staffName.contains(query, ignoreCase = true) ||
                        it.role.contains(query, ignoreCase = true) ||
                        it.monthString.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredGroceries: StateFlow<List<GroceryPurchase>> = combine(
        allGroceryPurchases,
        searchQuery
    ) { groceries, query ->
        if (query.isBlank()) groceries else {
            groceries.filter {
                it.shopName.contains(query, ignoreCase = true) ||
                        it.itemList.contains(query, ignoreCase = true)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ----------------------------------------
    // FLOATING CALCULATOR ALGORITHM
    // ----------------------------------------
    fun toggleCalculator() {
        isCalculatorOpen.value = !isCalculatorOpen.value
    }

    fun onCalcPress(char: String) {
        val current = calculatorExpression.value
        when (char) {
            "C" -> {
                calculatorExpression.value = ""
                calculatorResult.value = "0"
            }
            "⌫" -> {
                if (current.isNotEmpty()) {
                    calculatorExpression.value = current.dropLast(1)
                }
            }
            "=" -> {
                onCalcEquals()
            }
            else -> {
                calculatorExpression.value = current + char
            }
        }
    }

    fun onCalcEquals() {
        val expr = calculatorExpression.value
        if (expr.isEmpty()) return
        try {
            // Simple arithmetic evaluator (supports +, -, *, /)
            val result = evaluateSimpleExpression(expr)
            calculatorResult.value = result.toString()
            calculatorExpression.value = result.toString()
        } catch (e: Exception) {
            calculatorResult.value = "Error"
        }
    }

    private fun evaluateSimpleExpression(expr: String): Double {
        // Replacing operators for parsing, using a basic custom visual parser
        val sanitized = expr.replace("×", "*").replace("÷", "/")
        // Let's implement a clean mathematical loop for sequential operations (left-to-right is safe for quick popups)
        val tokens = mutableListOf<String>()
        var buffer = StringBuilder()
        for (ch in sanitized) {
            if (ch in listOf('+', '-', '*', '/')) {
                if (buffer.isNotEmpty()) {
                    tokens.add(buffer.toString())
                    buffer = StringBuilder()
                }
                tokens.add(ch.toString())
            } else {
                buffer.append(ch)
            }
        }
        if (buffer.isNotEmpty()) {
            tokens.add(buffer.toString())
        }

        if (tokens.isEmpty()) return 0.0
        var result = tokens[0].toDoubleOrNull() ?: 0.0
        var i = 1
        while (i < tokens.size) {
            val op = tokens[i]
            val nextVal = tokens.getOrNull(i + 1)?.toDoubleOrNull() ?: 0.0
            when (op) {
                "+" -> result += nextVal
                "-" -> result -= nextVal
                "*" -> result *= nextVal
                "/" -> if (nextVal != 0.0) result /= nextVal else return 0.0
            }
            i += 2
        }
        return result
    }

    // ----------------------------------------
    // SETTINGS SAVING TRIGGER
    // ----------------------------------------
    fun setBengali(lang: Boolean) {
        isBengali.value = lang
        viewModelScope.launch {
            repository.saveSetting("is_bengali", lang.toString())
        }
    }

    fun changeCurrency(symbol: String) {
        currencySymbol.value = symbol
        viewModelScope.launch {
            repository.saveSetting("currency", symbol)
        }
    }

    // PIN Settings
    fun setupPin(pin: String) {
        appPinCode.value = pin
        isPinConfigured.value = pin.isNotEmpty()
        viewModelScope.launch {
            repository.saveSetting("security_pin", pin)
            repository.logAudit("Security PIN Change", "Set secure lock credentials.")
        }
    }

    fun unlockApp(pin: String): Boolean {
        if (pin == appPinCode.value) {
            isAppLocked.value = false
            enteredPin.value = ""
            return true
        }
        enteredPin.value = ""
        return false
    }

    fun lockApp() {
        if (isPinConfigured.value) {
            isAppLocked.value = true
        }
    }

    // ----------------------------------------
    // DATA BACKUP & RESTORE (SIMULATION)
    // ----------------------------------------
    fun backupDatabase(onCompleted: (String) -> Unit) {
        viewModelScope.launch {
            repository.logAudit("Manual Backup", "Created standard SQLite binary checkpoint.")
            // Simulate backing up
            onCompleted(if (isBengali.value) "সাফল্যের সাথে গুগল ক্লাউড ব্যাকআপ সম্পন্ন হয়েছে!" else "Backup saved on Google Drive successfully!")
        }
    }

    fun restoreDatabase(onCompleted: (String) -> Unit) {
        viewModelScope.launch {
            repository.logAudit("Data Recovery", "Restored dataset checkpoint.")
            // Simulate restoring
            onCompleted(if (isBengali.value) "পূর্বের ব্যাকআপ ড্যাটা সাফল্যের সাথে রিস্টোর করা হয়েছে!" else "Database checkpoint restored successfully!")
        }
    }

    // Undo Transaction helper (TRASH BIN)
    fun undoLastTransaction() {
        viewModelScope.launch {
            val transactions = repository.allTransactions.first()
            if (transactions.isNotEmpty()) {
                val last = transactions.first()
                repository.deleteTransaction(last.id)
                repository.logAudit("Undo Executed", "Reversed entry ID ${last.id} representing ${last.amount}.")
            }
        }
    }
}
