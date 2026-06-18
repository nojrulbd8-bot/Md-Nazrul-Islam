package com.example.ui

object L10n {
    private val bnMap = mapOf(
        "app_title" to "মাদরাসা বোর্ডিং ফাইন্যান্স",
        "dashboard" to "ড্যাশবোর্ড",
        "transactions" to "লেনদেন",
        "donors" to "দাতা তালিকা",
        "reports" to "প্রতিবেদন",
        "settings" to "সেটিংস",
        "total_balance" to "মোট ব্যালেন্স",
        "todays_income" to "আজকের আয়",
        "todays_expense" to "আজকের ব্যয়",
        "monthly_income" to "চলতি মাসের আয়",
        "monthly_expense" to "চলতি মাসের ব্যয়",
        "remaining_cash" to "অবশিষ্ট নগদ",
        "donor_summary" to "দাতা সংগ্রহ সামারি",
        "grocery_due" to "মুদি বকেয়া",
        "salary_due" to "বেতন বকেয়া",
        "recent_transactions" to "সাম্প্রতিক লেনদেনসমূহ",
        "quick_actions" to "সহজ বাটন",
        "add_transaction" to "লেনদেন যোগ করুন",
        "add_donor" to "দাতা যোগ করুন",
        "record_salary" to "বেতন প্রদান",
        "record_grocery" to "মুদি সদাই",
        "calculator" to "ক্যালকুলেটর",
        "amount" to "পরিমাণ",
        "type" to "ধরণ",
        "income" to "আয়",
        "expense" to "ব্যয়",
        "transfer" to "স্থানান্তর",
        "adjustment" to "সমন্বয়",
        "date" to "তারিখ",
        "category" to "ক্যাটাগরি",
        "description" to "বর্ণনা",
        "person_name" to "ব্যক্তির নাম (প্রদানকারী/গ্রহীতা)",
        "payment_method" to "পেমেন্ট মাধ্যম",
        "cash" to "নগদ",
        "bank" to "ব্যাংক",
        "bkash" to "বিকাশ",
        "nagad" to "নগদ (মোবাইল)",
        "save" to "সংরক্ষণ করুন",
        "cancel" to "বাতিল",
        "categories_mgmt" to "ক্যাটাগরি ব্যবস্থাপনা",
        "add_category" to "ক্যাটাগরি যোগ করুন",
        "category_name" to "ক্যাটাগরির নাম",
        "donor_name" to "দাতার নাম",
        "mobile" to "মোবাইল নম্বর",
        "address" to "ঠিকানা",
        "monthly_pledge" to "মাসিক প্রতিশ্রুতি (টাকা)",
        "paid_status" to "পরিশোধের অবস্থা",
        "paid" to "পরিশোধিত",
        "unpaid" to "অপরিশোধিত",
        "partially_paid" to "আংশিক পরিশোধিত",
        "reminder_note" to "রিমাইন্ডার নোট",
        "collection_date" to "সংগ্রহের তারিখ (মাসিক)",
        "history" to "ইতিহাস",
        "record_payment" to "পেমেন্ট গ্রহণ করুন",
        "salary_mgmt" to "বেতন ব্যবস্থাপনা",
        "role" to "পদবী",
        "cook" to "বাবুর্চি",
        "staff" to "স্টাফ",
        "teacher" to "শিক্ষক",
        "worker" to "শ্রমিক",
        "monthly_salary" to "মাসিক নির্ধারণ",
        "paid_amount" to "পরিশোধিত টাকা",
        "due_amount" to "বকেয়া টাকা",
        "month" to "মাস",
        "grocery_mgmt" to "মুদি সদাই হিসাব",
        "shop_name" to "দোকানের নাম",
        "items" to "জিনিসপত্রের তালিকা",
        "total" to "মোট দাম",
        "statement_report" to "স্টেটমেন্ট রিপোর্ট",
        "today" to "আজ",
        "last_7_days" to "গত ৭ দিন",
        "last_15_days" to "গত ১৫ দিন",
        "last_30_days" to "গত ৩০ দিন",
        "custom_range" to "কাস্টম তার পরিসর",
        "search" to "অনুসন্ধান...",
        "security" to "নিরাপত্তা লক",
        "pin_lock" to "পিন লক সক্রিয় করুন",
        "enter_pin" to "পিন নম্বর লিখুন",
        "setup_pin" to "নতুন পিন সেট করুন",
        "unlock" to "আনলক করুন",
        "language" to "ভাষা (Language)",
        "toggle_bn" to "বাংলা (Bengali)",
        "backup_restore" to "ব্যাকআপ ও রিস্টোর",
        "backup" to "ব্যাকআপ নিন",
        "restore" to "রিস্টোর করুন",
        "trash_bin" to "রিসাইকেল বিন",
        "undo" to "পূর্বাবস্থায় ফিরুন",
        "audit_logs" to "অডিট লগ",
        "active_admin" to "বর্তমান এডমিন",
        "role_super" to "সুপার এডমিন",
        "currency" to "মুদ্রা",
        "notes_section" to "গুরুত্বপূর্ণ নোটস",
        "add_note" to "নোট যোগ করুন",
        "success" to "সফল হয়েছে!",
        "item_added" to "তথ্য সঠিকভাবে সংরক্ষিত হয়েছে।"
    )

    private val enMap = bnMap.keys.associateWith { k ->
        // Convert camelcase/underscore keys into beautiful English equivalents
        when(k) {
            "app_title" -> "Madrasa Boarding Finance Manager"
            "dashboard" -> "Dashboard"
            "transactions" -> "Transactions"
            "donors" -> "Donors"
            "reports" -> "Reports"
            "settings" -> "Settings"
            "total_balance" -> "Total Balance"
            "todays_income" -> "Today's Income"
            "todays_expense" -> "Today's Expense"
            "monthly_income" -> "Monthly Income"
            "monthly_expense" -> "Monthly Expense"
            "remaining_cash" -> "Remaining Cash"
            "donor_summary" -> "Donor Summary"
            "grocery_due" -> "Grocery Due"
            "salary_due" -> "Salary Due"
            "recent_transactions" -> "Recent Transactions"
            "quick_actions" -> "Quick Actions"
            "add_transaction" -> "New Entry"
            "add_donor" -> "Add Donor"
            "record_salary" -> "Pay Salary"
            "record_grocery" -> "Grocery Bill"
            "calculator" -> "Calculator"
            "amount" -> "Amount"
            "type" -> "Type"
            "income" -> "Income"
            "expense" -> "Expense"
            "transfer" -> "Transfer"
            "adjustment" -> "Adjustment"
            "date" -> "Date"
            "category" -> "Category"
            "description" -> "Description"
            "person_name" -> "Person / Stakeholder Name"
            "payment_method" -> "Payment Method"
            "cash" -> "Cash"
            "bank" -> "Bank"
            "bkash" -> "bKash"
            "nagad" -> "Nagad"
            "save" -> "Save Entry"
            "cancel" -> "Cancel"
            "categories_mgmt" -> "Manage Categories"
            "add_category" -> "Add Category"
            "category_name" -> "Category Name"
            "donor_name" -> "Donor Name"
            "mobile" -> "Mobile No"
            "address" -> "Address"
            "monthly_pledge" -> "Monthly Pledge (Tk)"
            "paid_status" -> "Payment Status"
            "paid" -> "Paid"
            "unpaid" -> "Unpaid"
            "partially_paid" -> "Partially Paid"
            "reminder_note" -> "Reminder Note"
            "collection_date" -> "Pledge Day (Monthly)"
            "history" -> "History"
            "record_payment" -> "Record Payment"
            "salary_mgmt" -> "Salary Roll"
            "role" -> "Staff Designation"
            "cook" -> "Cook"
            "staff" -> "General Staff"
            "teacher" -> "Teacher"
            "worker" -> "Worker"
            "monthly_salary" -> "Pledging Salary"
            "paid_amount" -> "Amount Paid"
            "due_amount" -> "Due Remaining"
            "month" -> "Billing Month"
            "grocery_mgmt" -> "Grocery Procurement"
            "shop_name" -> "Shop Name"
            "items" -> "Item Descriptions"
            "total" -> "Invoice Grand Total"
            "statement_report" -> "Financial Statements"
            "today" -> "Today"
            "last_7_days" -> "Last 7 Days"
            "last_15_days" -> "Last 15 Days"
            "last_30_days" -> "Last 30 Days"
            "custom_range" -> "Custom Date Range"
            "search" -> "Search transactions, donor, salaries..."
            "security" -> "Security Vault"
            "pin_lock" -> "Enable Security PIN"
            "enter_pin" -> "Enter 4-Digit Security PIN"
            "setup_pin" -> "Create Security PIN"
            "unlock" -> "Unlock Ledger"
            "language" -> "App Language (ভাষা)"
            "toggle_bn" -> "Bengali (বাংলা)"
            "backup_restore" -> "Cloud & Local Backups"
            "backup" -> "Backup Database"
            "restore" -> "Restore Database"
            "trash_bin" -> "Trash Bin"
            "undo" -> "Undo Last"
            "audit_logs" -> "Security Audit Logs"
            "active_admin" -> "Active Admin Profile"
            "role_super" -> "Super Administrator"
            "currency" -> "Preferred Currency Symbol"
            "notes_section" -> "Administrative Scribbles"
            "add_note" -> "Append Note"
            "success" -> "Operation Executed!"
            "item_added" -> "Entry committed successfully into local ledger."
            else -> k.replace("_", " ").replaceFirstChar { it.uppercase() }
        }
    }

    fun get(isBn: Boolean, key: String): String {
        return if (isBn) bnMap[key] ?: key else enMap[key] ?: key
    }
}
