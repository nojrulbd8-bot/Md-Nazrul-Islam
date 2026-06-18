package com.example.ui

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Save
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
import com.example.data.GroceryPurchase
import com.example.ui.theme.EmeraldPrimary
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroceryScreen(
    viewModel: MadrasaViewModel,
    isBengali: Boolean,
    onClose: () -> Unit
) {
    val groceryHistory by viewModel.allGroceryPurchases.collectAsState()
    val symbol by viewModel.currencySymbol.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Form states
    var shopName by remember { mutableStateOf("") }
    var itemList by remember { mutableStateOf("") }
    var totalAmountStr by remember { mutableStateOf("") }
    var paidAmountStr by remember { mutableStateOf("") }

    // Date
    val calendar = Calendar.getInstance()
    var purchaseDateMillis by remember { mutableStateOf(calendar.timeInMillis) }
    val dateFormatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    // Auto math
    val totalAmount = totalAmountStr.toDoubleOrNull() ?: 0.0
    val paidAmount = paidAmountStr.toDoubleOrNull() ?: 0.0
    val dueAmount = (totalAmount - paidAmount).coerceAtLeast(0.0)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // MODULE HEADER TITLE
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Kitchen, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = L10n.get(isBengali, "grocery_mgmt"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }
        }

        // ENTRY FORM CARD
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (isBengali) "নতুন মুদি সদাই হিসাব যুক্ত করুন" else "Log Grocery Purchase Invoice",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )

                    OutlinedTextField(
                        value = shopName,
                        onValueChange = { shopName = it },
                        label = { Text(L10n.get(isBengali, "shop_name")) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary)
                    )

                    OutlinedTextField(
                        value = itemList,
                        onValueChange = { itemList = it },
                        label = { Text(L10n.get(isBengali, "items")) },
                        placeholder = { Text("e.g. Rice 50kg, Oil 5L, Vegetables") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary)
                    )

                    // Date selector
                    OutlinedTextField(
                        value = dateFormatter.format(Date(purchaseDateMillis)),
                        onValueChange = {},
                        label = { Text(if (isBengali) "ক্রয়ের তারিখ" else "Purchase Date") },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary),
                        trailingIcon = {
                            IconButton(onClick = {
                                DatePickerDialog(
                                    context,
                                    { _, y, m, d ->
                                        calendar.set(y, m, d)
                                        purchaseDateMillis = calendar.timeInMillis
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

                    OutlinedTextField(
                        value = totalAmountStr,
                        onValueChange = { totalAmountStr = it },
                        label = { Text(L10n.get(isBengali, "total")) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary)
                    )

                    OutlinedTextField(
                        value = paidAmountStr,
                        onValueChange = { paidAmountStr = it },
                        label = { Text(L10n.get(isBengali, "paid_amount")) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary)
                    )

                    // Auto-math display
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = if (isBengali) "বকেয়া হ্মতিপূরণ" else "Due Vendor Balance", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text(text = "$symbol $dueAmount", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = if (dueAmount > 0) Color(0xFFC62828) else Color(0xFF2E7D32))
                        }
                    }

                    // Save Trigger
                    Button(
                        onClick = {
                            if (shopName.isNotBlank() && totalAmount > 0) {
                                val invoice = GroceryPurchase(
                                    shopName = shopName,
                                    purchaseDateMillis = purchaseDateMillis,
                                    itemList = itemList,
                                    totalAmount = totalAmount,
                                    paidAmount = paidAmount,
                                    isPaid = paidAmount >= totalAmount
                                )
                                scope.launch {
                                    viewModel.repository.recordGroceryPurchase(invoice)
                                    // Reset fields
                                    shopName = ""
                                    itemList = ""
                                    totalAmountStr = ""
                                    paidAmountStr = ""
                                    Toast.makeText(context, "Grocery Bill committed!", Toast.LENGTH_SHORT).show()
                                    onClose()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Commit")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = L10n.get(isBengali, "save"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // HISTORICAL LIST HEADER
        item {
            Text(
                text = if (isBengali) "মুদি সদাই ক্রয় সংকলন" else "Grocery Procurement History Logs",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = EmeraldPrimary
            )
        }

        // HISTORICAL PURCHASE ITEMS
        if (groceryHistory.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(text = if (isBengali) "কোন ক্রয়ের ইতিহাস লগ নেই" else "No grocery purchase records yet.", color = Color.Gray)
                }
            }
        } else {
            items(groceryHistory) { log ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(text = log.shopName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                Text(
                                    text = dateFormatter.format(Date(log.purchaseDateMillis)),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.Gray
                                )
                            }
                            // Status tag
                            val isCompleted = log.isPaid
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isCompleted) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (isCompleted) L10n.get(isBengali, "paid") else L10n.get(isBengali, "unpaid"),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCompleted) Color(0xFF2E7D32) else Color(0xFFC62828)
                                )
                            }
                        }
                        if (log.itemList.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = "${L10n.get(isBengali, "items")}: ${log.itemList}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(text = "${L10n.get(isBengali, "total")}: $symbol ${log.totalAmount}", fontSize = 11.sp, color = Color.Gray)
                                Text(text = "${L10n.get(isBengali, "paid_amount")}: $symbol ${log.paidAmount}", fontSize = 11.sp, color = Color.Gray)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                val due = log.totalAmount - log.paidAmount
                                Text(text = "${L10n.get(isBengali, "grocery_due")}: $symbol $due", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (due > 0) Color(0xFFC62828) else Color(0xFF2E7D32))
                            }
                        }
                    }
                }
            }
        }
    }
}
