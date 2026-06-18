package com.example.ui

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
import androidx.compose.material.icons.filled.Payments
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
import com.example.data.SalaryPayment
import com.example.ui.theme.EmeraldPrimary
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalariesScreen(
    viewModel: MadrasaViewModel,
    isBengali: Boolean,
    onClose: () -> Unit
) {
    val salaryRecords by viewModel.allSalaryPayments.collectAsState()
    val symbol by viewModel.currencySymbol.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Input States
    var staffName by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("Teacher") } // "Cook", "Staff", "Teacher", "Worker"
    var monthlySalaryStr by remember { mutableStateOf("") }
    var paidAmountStr by remember { mutableStateOf("") }
    var billingMonth by remember { mutableStateOf("June 2026") }

    // Auto update billingMonth to current
    LaunchedEffect(Unit) {
        val formatter = SimpleDateFormat("MMMM yyyy", Locale.US)
        billingMonth = formatter.format(Date())
    }

    // Auto-calculate dues
    val monthlySalary = monthlySalaryStr.toDoubleOrNull() ?: 0.0
    val paidAmount = paidAmountStr.toDoubleOrNull() ?: 0.0
    val dueAmount = (monthlySalary - paidAmount).coerceAtLeast(0.0)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // OVERLAY TITLE
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Payments, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = L10n.get(isBengali, "salary_mgmt"),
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

        // GENERATION & PAYMENT BOOKING FORM CARD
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
                        text = if (isBengali) "বেতন বিল ইস্যু এবং পরিশোধ করুন" else "Disburse & Log Basic Wages",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )

                    OutlinedTextField(
                        value = staffName,
                        onValueChange = { staffName = it },
                        label = { Text(if (isBengali) "কর্মচারীর নাম" else "Staff / Teacher Name") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary)
                    )

                    // Staff designation / Role selector (Cook, Staff, Teacher, Worker)
                    Text(
                        text = L10n.get(isBengali, "role"),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val roles = listOf("Teacher", "Staff", "Cook", "Worker")
                        roles.forEach { r ->
                            val isSelected = selectedRole == r
                            val label = when(r) {
                                "Teacher" -> L10n.get(isBengali, "teacher")
                                "Staff" -> L10n.get(isBengali, "staff")
                                "Cook" -> L10n.get(isBengali, "cook")
                                else -> L10n.get(isBengali, "worker")
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { selectedRole = r }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = monthlySalaryStr,
                        onValueChange = { monthlySalaryStr = it },
                        label = { Text(L10n.get(isBengali, "monthly_salary")) },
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

                    OutlinedTextField(
                        value = billingMonth,
                        onValueChange = { billingMonth = it },
                        label = { Text(L10n.get(isBengali, "month")) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary)
                    )

                    // Live auto value tracking UI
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
                            Text(text = L10n.get(isBengali, "due_amount"), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                            Text(text = "$symbol $dueAmount", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = if (dueAmount > 0) Color(0xFFC62828) else Color(0xFF2E7D32))
                        }
                    }

                    Button(
                        onClick = {
                            if (staffName.isNotBlank() && monthlySalary > 0) {
                                val status = when {
                                    paidAmount >= monthlySalary -> "Paid"
                                    paidAmount == 0.0 -> "Unpaid"
                                    else -> "Partially Paid"
                                }
                                val p = SalaryPayment(
                                    staffName = staffName,
                                    role = selectedRole,
                                    monthlySalary = monthlySalary,
                                    paidAmount = paidAmount,
                                    dueAmount = dueAmount,
                                    monthString = billingMonth,
                                    dateMillis = System.currentTimeMillis(),
                                    paymentStatus = status
                                )
                                scope.launch {
                                    viewModel.repository.recordSalaryPayment(p)
                                    // Clear
                                    staffName = ""
                                    monthlySalaryStr = ""
                                    paidAmountStr = ""
                                    Toast.makeText(context, "Salary Payment dispersion recorded!", Toast.LENGTH_SHORT).show()
                                    onClose()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Commit log")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = L10n.get(isBengali, "save"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // SALARY LEDGER LOG HEADER
        item {
            Text(
                text = if (isBengali) "বেতন পরিশোধের রেকর্ডসমূহ" else "Staff Payment History Records",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = EmeraldPrimary
            )
        }

        // LIST ITEMS FOR PAYROLLS
        if (salaryRecords.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(text = if (isBengali) "কোন বেতন পরিশোধের রেকর্ড পাওয়া যায়নি" else "No payroll history logs present.", color = Color.Gray)
                }
            }
        } else {
            items(salaryRecords) { log ->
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
                                Text(text = log.staffName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                Text(text = "${log.role} | ${log.monthString}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            }
                            // Status pill
                            val isPaid = log.paymentStatus == "Paid"
                            val isPartial = log.paymentStatus == "Partially Paid"
                            val col = when {
                                isPaid -> Color(0xFF2E7D32)
                                isPartial -> Color(0xFFEF6C00)
                                else -> Color(0xFFC62828)
                            }
                            val bgCol = col.copy(alpha = 0.1f)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bgCol)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(text = log.paymentStatus, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = col)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(text = "${L10n.get(isBengali, "monthly_salary")}: $symbol ${log.monthlySalary}", fontSize = 11.sp, color = Color.Gray)
                                Text(text = "${L10n.get(isBengali, "paid_amount")}: $symbol ${log.paidAmount}", fontSize = 11.sp, color = Color.Gray)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "${L10n.get(isBengali, "due_amount")}: $symbol ${log.dueAmount}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (log.dueAmount > 0) Color(0xFFC62828) else Color(0xFF2E7D32))
                            }
                        }
                    }
                }
            }
        }
    }
}
