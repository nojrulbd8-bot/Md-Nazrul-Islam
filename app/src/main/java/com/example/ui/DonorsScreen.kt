package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Donor
import com.example.data.DonorPayment
import com.example.ui.theme.EmeraldPrimary
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DonorsScreen(
    viewModel: MadrasaViewModel,
    isBengali: Boolean
) {
    val donors by viewModel.filteredDonors.collectAsState()
    val allPayments by viewModel.allDonorPayments.collectAsState()
    val symbol by viewModel.currencySymbol.collectAsState()
    
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    // Register Donor states
    var showRegisterForm by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var mobile by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var pledgeStr by remember { mutableStateOf("") }
    var reminderNote by remember { mutableStateOf("") }
    var collectionDate by remember { mutableStateOf("10th of Month") }

    // Dropdowns / list selection details
    var selectedDonorForDetails by remember { mutableStateOf<Donor?>(null) }
    var selectedDonorForPayment by remember { mutableStateOf<Donor?>(null) }
    var donorPayments by remember { mutableStateOf<List<DonorPayment>>(emptyList()) }

    // Payment collection states
    var paymentAmountStr by remember { mutableStateOf("") }
    var paymentMonth by remember { mutableStateOf("June 2026") }
    var paymentMethod by remember { mutableStateOf("bKash") }

    // Filter status
    var activeFilter by remember { mutableStateOf("ALL") } // "ALL", "PAID", "UNPAID"

    // Load payments when selectedDonor changes
    LaunchedEffect(selectedDonorForDetails) {
        selectedDonorForDetails?.let { d ->
            viewModel.repository.getPaymentsForDonor(d.id).collect { list ->
                donorPayments = list
            }
        }
    }

    // Auto set default collection month
    LaunchedEffect(Unit) {
        val formatter = SimpleDateFormat("MMMM yyyy", Locale.US)
        paymentMonth = formatter.format(Date())
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // SUMMARY PANEL CARD
        item {
            val totalPledges = donors.sumOf { it.monthlyCommitment }
            val paidDonors = donors.filter { it.paidStatus == "Paid" }
            val unpaidDonors = donors.filter { it.paidStatus != "Paid" }
            val totalCollected = allPayments.sumOf { it.amount }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = L10n.get(isBengali, "donor_summary"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(text = if (isBengali) "মোট মাসিক প্রতিশ্রুতি" else "Total Monthly Committment", fontSize = 11.sp, color = Color.Gray)
                            Text(text = "$symbol $totalPledges", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(text = if (isBengali) "মোট সংগৃহীত দান" else "Total Collected Charity", fontSize = 11.sp, color = Color.Gray)
                            Text(text = "$symbol $totalCollected", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isBengali) "দাশ বোর্ডে দাতা অনুপাত:" else "Donor ratio:",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                        Text(
                            text = "${paidDonors.size} ${L10n.get(isBengali, "paid")} / ${unpaidDonors.size} ${L10n.get(isBengali, "unpaid")}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary
                        )
                    }
                }
            }
        }

        // ADD NEW DONOR EXPANDABLE BUTTON
        item {
            Button(
                onClick = { showRegisterForm = !showRegisterForm },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(if (showRegisterForm) Icons.Default.Close else Icons.Default.PersonAdd, contentDescription = "Toggle Register Form")
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (showRegisterForm) (if (isBengali) "বন্ধ করুন" else "Close Form") else L10n.get(isBengali, "add_donor"),
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // REGISTER DONOR FORM
        if (showRegisterForm) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (isBengali) "নতুন দাতার প্রোফাইল" else "Register Donor Profile",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldPrimary
                        )

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text(L10n.get(isBengali, "donor_name")) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary)
                        )

                        OutlinedTextField(
                            value = mobile,
                            onValueChange = { mobile = it },
                            label = { Text(L10n.get(isBengali, "mobile")) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary)
                        )

                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text(L10n.get(isBengali, "address")) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary)
                        )

                        OutlinedTextField(
                            value = pledgeStr,
                            onValueChange = { pledgeStr = it },
                            label = { Text(L10n.get(isBengali, "monthly_pledge")) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary)
                        )

                        OutlinedTextField(
                            value = collectionDate,
                            onValueChange = { collectionDate = it },
                            label = { Text(L10n.get(isBengali, "collection_date")) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary)
                        )

                        OutlinedTextField(
                            value = reminderNote,
                            onValueChange = { reminderNote = it },
                            label = { Text(L10n.get(isBengali, "reminder_note")) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary)
                        )

                        Button(
                            onClick = {
                                val pledge = pledgeStr.toDoubleOrNull() ?: 0.0
                                if (name.isNotBlank() && pledge > 0) {
                                    val d = Donor(
                                        name = name,
                                        mobile = mobile,
                                        address = address,
                                        monthlyCommitment = pledge,
                                        paidStatus = "Unpaid",
                                        reminderNote = reminderNote,
                                        collectionDate = collectionDate
                                    )
                                    scope.launch {
                                        viewModel.repository.addDonor(d)
                                        // Clear fields
                                        name = ""
                                        mobile = ""
                                        address = ""
                                        pledgeStr = ""
                                        reminderNote = ""
                                        showRegisterForm = false
                                        Toast.makeText(context, "Donor saved!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(text = L10n.get(isBengali, "save"), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // PAY RECORD COLLECTION SHEET POPUP
        selectedDonorForPayment?.let { donor ->
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${L10n.get(isBengali, "record_payment")} -> ${donor.name}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                            IconButton(onClick = { selectedDonorForPayment = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Close")
                            }
                        }

                        // Auto prefill commitment
                        LaunchedEffect(donor) {
                            paymentAmountStr = donor.monthlyCommitment.toString()
                        }

                        OutlinedTextField(
                            value = paymentAmountStr,
                            onValueChange = { paymentAmountStr = it },
                            label = { Text(L10n.get(isBengali, "amount")) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary)
                        )

                        OutlinedTextField(
                            value = paymentMonth,
                            onValueChange = { paymentMonth = it },
                            label = { Text(L10n.get(isBengali, "month")) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary)
                        )

                        // Payment Methods row
                        Text(text = L10n.get(isBengali, "payment_method"), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Cash", "bKash", "Nagad", "Bank").forEach { method ->
                                val isSelected = paymentMethod == method
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { paymentMethod = method },
                                    shape = RoundedCornerShape(8.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.surface
                                    ),
                                    border = BorderStroke(1.dp, if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.outline),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                ) {
                                    Box(modifier = Modifier.padding(8.dp), contentAlignment = Alignment.Center) {
                                        Text(text = method, fontSize = 11.sp, color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                val amt = paymentAmountStr.toDoubleOrNull() ?: 0.0
                                if (amt > 0) {
                                    val payment = DonorPayment(
                                        donorId = donor.id,
                                        donorName = donor.name,
                                        amount = amt,
                                        dateMillis = System.currentTimeMillis(),
                                        monthString = paymentMonth,
                                        paymentMethod = paymentMethod
                                    )
                                    scope.launch {
                                        viewModel.repository.addDonorPayment(payment, donor.name)
                                        selectedDonorForPayment = null
                                        Toast.makeText(context, "Donation recorded successfully!", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Text(text = L10n.get(isBengali, "save"))
                        }
                    }
                }
            }
        }

        // HISTORICAL PAYMENT LOG FOR CURRENT SELECTED DONOR
        selectedDonorForDetails?.let { donor ->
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
                                text = "${donor.name} - ${L10n.get(isBengali, "history")}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                            IconButton(onClick = { selectedDonorForDetails = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Close")
                            }
                        }

                        if (donorPayments.isEmpty()) {
                            Text(
                                text = if (isBengali) "কোন পেমেন্ট রেকর্ড পাওয়া যায়নি" else "No payments recorded for this donor yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        } else {
                            donorPayments.forEach { pay ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(text = pay.monthString, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(pay.dateMillis)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.Gray
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(text = "$symbol ${pay.amount}", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                                        Text(text = pay.paymentMethod, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                HorizontalDivider()
                            }
                        }
                    }
                }
            }
        }

        // FILTER PILLS (All, Paid, Unpaid)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isBengali) "ফিল্টার:" else "Filter:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                listOf("ALL", "PAID", "UNPAID").forEach { filterType ->
                    val isSelected = activeFilter == filterType
                    val label = when(filterType) {
                        "ALL" -> if (isBengali) "সব" else "All"
                        "PAID" -> L10n.get(isBengali, "paid")
                        else -> L10n.get(isBengali, "unpaid")
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { activeFilter = filterType }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // LIST OF REGISTERED DONORS
        val filteredDonorsList = when(activeFilter) {
            "PAID" -> donors.filter { it.paidStatus == "Paid" }
            "UNPAID" -> donors.filter { it.paidStatus != "Paid" }
            else -> donors
        }

        if (filteredDonorsList.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isBengali) "কোন দাতা পাওয়া যায়নি" else "No matching donors registered.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }
        } else {
            items(filteredDonorsList) { donor ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = donor.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(text = "${L10n.get(isBengali, "mobile")}: ${donor.mobile}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                if (donor.address.isNotEmpty()) {
                                    Text(text = "${L10n.get(isBengali, "address")}: ${donor.address}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                }
                            }
                            // Paid status indicator pill
                            val isPaidRef = donor.paidStatus == "Paid"
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isPaidRef) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (isPaidRef) L10n.get(isBengali, "paid") else L10n.get(isBengali, "unpaid"),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPaidRef) Color(0xFF2E7D32) else Color(0xFFC62828)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = if (isBengali) "প্রতিশ্রুতি: $symbol ${donor.monthlyCommitment}/মাস" else "Pledge: $symbol ${donor.monthlyCommitment}/mo", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                                Text(text = "${L10n.get(isBengali, "collection_date")}: ${donor.collectionDate}", fontSize = 11.sp, color = Color.Gray)
                            }

                            // Quick Action Buttons for Donor row
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                // History button
                                IconButton(onClick = { selectedDonorForDetails = donor }) {
                                    Icon(Icons.Default.History, contentDescription = "History", tint = EmeraldPrimary)
                                }
                                // Collect donation button
                                IconButton(onClick = { selectedDonorForPayment = donor }) {
                                    Icon(Icons.Default.Paid, contentDescription = "Collect Payment", tint = Color(0xFF2E7D32))
                                }
                                // Send payment reminder clipboard link
                                IconButton(
                                    onClick = {
                                        val memo = if (isBengali) {
                                            "আসসালামু আলাইকুম ${donor.name} ভাই, মাদরাসার মাসিক অনুদানের তারিখ ${donor.collectionDate}। আপনার শান্তিময় সহায়তার জন্য আন্তরিক ধন্যবাদ। মোবা: ${donor.mobile}"
                                        } else {
                                            "Assalamu Alaikum ${donor.name}, your madrasa monthly donation pledge is up on ${donor.collectionDate} ($symbol ${donor.monthlyCommitment}). Jazakumullah!"
                                        }
                                        clipboardManager.setText(AnnotatedString(memo))
                                        Toast.makeText(context, if (isBengali) "রিমাইন্ডার কপি করা হয়েছে!" else "Reminder text copied to clipboard!", Toast.LENGTH_SHORT).show()
                                    }
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "Remind", tint = Color(0xFF1565C0))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
