package com.example.ui

import android.app.DatePickerDialog
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Category
import com.example.data.Transaction
import com.example.ui.theme.EmeraldPrimary
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    viewModel: MadrasaViewModel,
    isBengali: Boolean,
    preFillType: String = "" // can be INCOME or EXPENSE if opened via quick action
) {
    val categories by viewModel.allCategories.collectAsState()
    val transactions by viewModel.filteredTransactions.collectAsState()
    val symbol by viewModel.currencySymbol.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Form inputs state
    var txType by remember { mutableStateOf(if (preFillType.isNotEmpty()) preFillType else "INCOME") }
    val amountState = remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var personName by remember { mutableStateOf("") }
    var selectedMethod by remember { mutableStateOf("Cash") }
    var photoUri by remember { mutableStateOf<String?>(null) }

    // Date setup
    val calendar = Calendar.getInstance()
    var dateMillis by remember { mutableStateOf(calendar.timeInMillis) }
    val dateFormatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    // Category Selector setup
    val incomeCategories = categories.filter { it.type == "INCOME" }
    val expenseCategories = categories.filter { it.type == "EXPENSE" }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }

    // Auto update selected category when list or txType changes
    LaunchedEffect(txType, categories) {
        val list = if (txType == "INCOME") incomeCategories else expenseCategories
        if (list.isNotEmpty()) {
            selectedCategory = list.first()
        }
    }

    // Category Management State
    var isManagingCategories by remember { mutableStateOf(false) }
    var newCatName by remember { mutableStateOf("") }
    var newCatType by remember { mutableStateOf("INCOME") }

    // Success Banner state for visual feedback
    var showSuccessBanner by remember { mutableStateOf(false) }

    // Paste from calculator trigger
    val calcResult by viewModel.calculatorResult.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // TAB FORM HEADER / CRADLE CARD
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = L10n.get(isBengali, "add_transaction"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Segmented Entry Types
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val types = listOf("INCOME", "EXPENSE", "TRANSFER", "ADJUSTMENT")
                        types.forEach { t ->
                            val isSelected = txType == t
                            val label = when(t) {
                                "INCOME" -> L10n.get(isBengali, "income")
                                "EXPENSE" -> L10n.get(isBengali, "expense")
                                "TRANSFER" -> L10n.get(isBengali, "transfer")
                                else -> L10n.get(isBengali, "adjustment")
                            }
                            Button(
                                onClick = { txType = t },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) {
                                Text(text = label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // INPUT BLOCKS
                    // Amount Field with "Paste Calculator" action icon if values present
                    OutlinedTextField(
                        value = amountState.value,
                        onValueChange = { amountState.value = it },
                        label = { Text(L10n.get(isBengali, "amount")) },
                        prefix = { Text("$symbol ") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary),
                        trailingIcon = {
                            if (calcResult != "0" && calcResult != "Error") {
                                IconButton(
                                    onClick = { amountState.value = calcResult }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentPaste,
                                        contentDescription = "Paste from Calculator",
                                        tint = EmeraldPrimary
                                    )
                                }
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Date Select Box
                    OutlinedTextField(
                        value = dateFormatter.format(Date(dateMillis)),
                        onValueChange = {},
                        label = { Text(L10n.get(isBengali, "date")) },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary),
                        trailingIcon = {
                            IconButton(onClick = {
                                DatePickerDialog(
                                    context,
                                    { _, y, m, d ->
                                        calendar.set(y, m, d)
                                        dateMillis = calendar.timeInMillis
                                    },
                                    calendar.get(Calendar.YEAR),
                                    calendar.get(Calendar.MONTH),
                                    calendar.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            }) {
                                Icon(Icons.Default.DateRange, contentDescription = "Select Date", tint = EmeraldPrimary)
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Category Selection
                    if (txType == "INCOME" || txType == "EXPENSE") {
                        val dynamicCats = if (txType == "INCOME") incomeCategories else expenseCategories
                        Text(
                            text = L10n.get(isBengali, "category"),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        // Category Pills Horizontal Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(EmeraldPrimary.copy(alpha = 0.1f))
                                    .clickable { isManagingCategories = !isManagingCategories }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                    .align(Alignment.CenterVertically)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Edit, contentDescription = "Manage", size = 16.dp, tint = EmeraldPrimary)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = L10n.get(isBengali, "categories_mgmt"),
                                        fontSize = 11.sp,
                                        color = EmeraldPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(4.dp))

                        // Filter categories to show a grid of pills
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            dynamicCats.chunked(3).forEach { chunk ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    chunk.forEach { category ->
                                        val isSelected = selectedCategory?.id == category.id
                                        Card(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable { selectedCategory = category },
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (isSelected) EmeraldPrimary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                            ),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Box(modifier = Modifier.padding(8.dp), contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = category.name,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                    // Make sure layout doesn't shrink awkwardly
                                    repeat(3 - chunk.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Person Name & Description
                    OutlinedTextField(
                        value = personName,
                        onValueChange = { personName = it },
                        label = { Text(L10n.get(isBengali, "person_name")) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text(L10n.get(isBengali, "description")) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Payment Method selector (Cash, Bank, bKash, Nagad)
                    Text(
                        text = L10n.get(isBengali, "payment_method"),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val methods = listOf("Cash", "Bank", "bKash", "Nagad")
                        methods.forEach { method ->
                            val isSelected = selectedMethod == method
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { selectedMethod = method }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when(method) {
                                        "Cash" -> L10n.get(isBengali, "cash")
                                        "Bank" -> L10n.get(isBengali, "bank")
                                        "bKash" -> L10n.get(isBengali, "bkash")
                                        else -> L10n.get(isBengali, "nagad")
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Photo Attachment Area
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                            .clickable {
                                // Simulate picture attach
                                photoUri = "content://media/external/images/1"
                            }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AttachFile, contentDescription = "Attach", tint = EmeraldPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (photoUri != null) (if (isBengali) "ছবি সংযুক্ত হয়েছে" else "Memo photo attached ✓") else (if (isBengali) "ক্যাশ মেমোর ছবি তুলুন ও যুক্ত করুন" else "Attach receipt photo"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (photoUri != null) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (photoUri != null) FontWeight.Bold else FontWeight.Normal
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // COMIT SAVE BUTTON
                    Button(
                        onClick = {
                            val amount = amountState.value.toDoubleOrNull() ?: 0.0
                            if (amount > 0) {
                                val finalCategoryName = if (txType == "INCOME" || txType == "EXPENSE") {
                                    selectedCategory?.name ?: ""
                                } else {
                                    txType
                                }
                                val finalCategoryId = selectedCategory?.id ?: 0L

                                val t = Transaction(
                                    type = txType,
                                    dateMillis = dateMillis,
                                    categoryId = finalCategoryId,
                                    categoryName = finalCategoryName,
                                    amount = amount,
                                    description = description,
                                    personName = personName,
                                    paymentMethod = selectedMethod,
                                    photoUri = photoUri
                                )
                                scope.launch {
                                    viewModel.repository.addTransaction(t)
                                    // Clear form
                                    amountState.value = ""
                                    description = ""
                                    personName = ""
                                    photoUri = null
                                    showSuccessBanner = true
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Save")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = L10n.get(isBengali, "save"),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // DYNAMIC CATEGORIES MANAGEMENT OVERLAY DISPLAY
        if (isManagingCategories) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = L10n.get(isBengali, "categories_mgmt"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                            IconButton(onClick = { isManagingCategories = false }) {
                                Icon(Icons.Default.Close, contentDescription = "Close")
                            }
                        }

                        // Add category Form
                        OutlinedTextField(
                            value = newCatName,
                            onValueChange = { newCatName = it },
                            label = { Text(L10n.get(isBengali, "category_name")) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { newCatType = "INCOME" },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (newCatType == "INCOME") EmeraldPrimary else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Text(
                                    text = L10n.get(isBengali, "income"),
                                    color = if (newCatType == "INCOME") Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Button(
                                onClick = { newCatType = "EXPENSE" },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (newCatType == "EXPENSE") EmeraldPrimary else MaterialTheme.colorScheme.surface
                                )
                            ) {
                                Text(
                                    text = L10n.get(isBengali, "expense"),
                                    color = if (newCatType == "EXPENSE") Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                if (newCatName.isNotBlank()) {
                                    scope.launch {
                                        viewModel.repository.addCategory(newCatName, newCatType)
                                        newCatName = ""
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Text(L10n.get(isBengali, "add_category"))
                        }

                        // List current categories to rename/delete
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider()
                        Spacer(modifier = Modifier.height(8.dp))

                        categories.forEach { category ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${category.name} (${if (category.type == "INCOME") L10n.get(isBengali, "income") else L10n.get(isBengali, "expense")})",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                // Delete category button
                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            viewModel.repository.deleteCategory(category)
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Dynamic success message popup
        if (showSuccessBanner) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = EmeraldPrimary.copy(alpha = 0.15f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Success", tint = EmeraldPrimary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = L10n.get(isBengali, "item_added"),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        IconButton(onClick = { showSuccessBanner = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = EmeraldPrimary)
                        }
                    }
                }
            }
        }

        // LIST OF TRANSACTIONS HEADER
        item {
            Text(
                text = "${L10n.get(isBengali, "transactions")} (${transactions.size})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = EmeraldPrimary
            )
        }

        // FULL SCROLLABLE LEDGER ITEMS
        if (transactions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isBengali) "কোন তথ্য পাওয়া যায়নি" else "No matching transactions found.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }
        } else {
            items(transactions) { tr ->
                Box(modifier = Modifier.fillMaxWidth()) {
                    TransactionRowItem(tr, symbol, isBengali)
                    
                    // Simple Trash / Delete trigger swipe button overlay
                    IconButton(
                        onClick = {
                            scope.launch {
                                viewModel.repository.toggleWithdrawal(tr.id) // Move to trash bin
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Move to trash",
                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }
    }
}

// Icon/size helper override
@Composable
fun Icon(
    imageVector: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String?,
    size: androidx.compose.ui.unit.Dp,
    tint: androidx.compose.ui.graphics.Color
) {
    Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        tint = tint,
        modifier = Modifier.size(size)
    )
}
