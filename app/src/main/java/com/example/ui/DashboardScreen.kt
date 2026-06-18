package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Transaction
import com.example.ui.theme.EmeraldPrimary
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    viewModel: MadrasaViewModel,
    isBengali: Boolean,
    onQuickAction: (String) -> Unit // "entry", "donor", "salary", "grocery"
) {
    val stats by viewModel.dashboardStats.collectAsState()
    val transactions by viewModel.allTransactions.collectAsState()
    val notes by viewModel.adminNotes.collectAsState()
    val symbol by viewModel.currencySymbol.collectAsState()

    var noteText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 100.dp, top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Image Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_madrasa_hero),
                    contentDescription = "Madrasa Hero",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Dark translucent overlay at bottom for title readability
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f))
                            )
                        )
                )
                Text(
                    text = L10n.get(isBengali, "app_title"),
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                )
            }
        }

        // --- Core Stat Cards Grid ---
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Total Balance Card (Large Display)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = EmeraldPrimary
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = L10n.get(isBengali, "total_balance"),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$symbol ${String.format(Locale.US, "%,.2f", stats.totalBalance)}",
                            style = MaterialTheme.typography.headlineLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${L10n.get(isBengali, "remaining_cash")}: $symbol ${String.format(Locale.US, "%,.1f", stats.remainingCash)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = "Bank",
                                tint = Color.White.copy(alpha = 0.6f)
                            )
                        }
                    }
                }

                // Row 1: Today's Income / Expenses
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MiniStatCard(
                        modifier = Modifier.weight(1f),
                        title = L10n.get(isBengali, "todays_income"),
                        value = "$symbol ${String.format(Locale.US, "%,.1f", stats.todaysIncome)}",
                        icon = Icons.Default.TrendingUp,
                        tint = Color(0xFF2E7D32)
                    )
                    MiniStatCard(
                        modifier = Modifier.weight(1f),
                        title = L10n.get(isBengali, "todays_expense"),
                        value = "$symbol ${String.format(Locale.US, "%,.1f", stats.todaysExpense)}",
                        icon = Icons.Default.TrendingDown,
                        tint = Color(0xFFC62828)
                    )
                }

                // Row 2: Monthly Income / Expenses
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MiniStatCard(
                        modifier = Modifier.weight(1f),
                        title = L10n.get(isBengali, "monthly_income"),
                        value = "$symbol ${String.format(Locale.US, "%,.1f", stats.monthlyIncome)}",
                        icon = Icons.Default.CalendarToday,
                        tint = Color(0xFF1565C0)
                    )
                    MiniStatCard(
                        modifier = Modifier.weight(1f),
                        title = L10n.get(isBengali, "monthly_expense"),
                        value = "$symbol ${String.format(Locale.US, "%,.1f", stats.monthlyExpense)}",
                        icon = Icons.Default.ReceiptLong,
                        tint = Color(0xFFEF6C00)
                    )
                }

                // Row 3: Donor Collection and Grocery/Salary dues
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MiniStatCard(
                        modifier = Modifier.weight(1f),
                        title = L10n.get(isBengali, "donor_summary"),
                        value = "$symbol ${String.format(Locale.US, "%,.1f", stats.donorCollectionSummary)} / ${String.format(Locale.US, "%,.0f", stats.donorPledgeSummary)}",
                        icon = Icons.Default.People,
                        tint = EmeraldPrimary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MiniStatCard(
                        modifier = Modifier.weight(1f),
                        title = L10n.get(isBengali, "grocery_due"),
                        value = "$symbol ${String.format(Locale.US, "%,.1f", stats.groceryDueSummary)}",
                        icon = Icons.Default.Kitchen,
                        tint = Color(0xFFE65100)
                    )
                    MiniStatCard(
                        modifier = Modifier.weight(1f),
                        title = L10n.get(isBengali, "salary_due"),
                        value = "$symbol ${String.format(Locale.US, "%,.1f", stats.salaryDueSummary)}",
                        icon = Icons.Default.Face,
                        tint = Color(0xFF37474F)
                    )
                }
            }
        }

        // --- Quick Action Buttons Row ---
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text(
                    text = L10n.get(isBengali, "quick_actions"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    QuickActionButton(
                        icon = Icons.Default.AddCard,
                        label = L10n.get(isBengali, "add_transaction"),
                        bgColor = EmeraldPrimary.copy(alpha = 0.12f),
                        tint = EmeraldPrimary,
                        onClick = { onQuickAction("entry") }
                    )
                    QuickActionButton(
                        icon = Icons.Default.PersonAdd,
                        label = L10n.get(isBengali, "add_donor"),
                        bgColor = Color(0xFF1565C0).copy(alpha = 0.12f),
                        tint = Color(0xFF1565C0),
                        onClick = { onQuickAction("donor") }
                    )
                    QuickActionButton(
                        icon = Icons.Default.Payments,
                        label = L10n.get(isBengali, "record_salary"),
                        bgColor = Color(0xFF37474F).copy(alpha = 0.12f),
                        tint = Color(0xFF37474F),
                        onClick = { onQuickAction("salary") }
                    )
                    QuickActionButton(
                        icon = Icons.Default.ShoppingBasket,
                        label = L10n.get(isBengali, "record_grocery"),
                        bgColor = Color(0xFFEF6C00).copy(alpha = 0.12f),
                        tint = Color(0xFFEF6C00),
                        onClick = { onQuickAction("grocery") }
                    )
                }
            }
        }

        // --- Administrative Notes Section ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = L10n.get(isBengali, "notes_section"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(L10n.get(isBengali, "add_note")) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary
                        ),
                        trailingIcon = {
                            IconButton(onClick = {
                                if (noteText.isNotBlank()) {
                                    viewModel.addNote(noteText)
                                    noteText = ""
                                }
                            }) {
                                Icon(Icons.Default.Send, contentDescription = "Add note", tint = EmeraldPrimary)
                            }
                        }
                    )
                    if (notes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        notes.forEachIndexed { idx, pair ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = pair.second,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = SimpleDateFormat("dd MMM hh:mm a", Locale.getDefault()).format(Date(pair.first)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    )
                                }
                                IconButton(onClick = { viewModel.deleteNoteAt(idx) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete note", modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            HorizontalDivider()
                        }
                    }
                }
            }
        }

        // --- Recent Transactions Ledger ---
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = L10n.get(isBengali, "recent_transactions"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldPrimary
                )
            }
        }

        if (transactions.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isBengali) "কোন তথ্য পাওয়া যায়নি" else "No recent transactions booked.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            items(transactions.take(5)) { transaction ->
                TransactionRowItem(transaction, symbol, isBengali)
            }
        }
    }
}

@Composable
fun MiniStatCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(tint.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun QuickActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    bgColor: Color,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(80.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .background(bgColor, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun TransactionRowItem(
    transaction: Transaction,
    symbol: String,
    isBengali: Boolean
) {
    val isIncome = transaction.type == "INCOME"
    val color = if (isIncome) Color(0xFF2E7D32) else Color(0xFFC62828)
    val dirIcon = if (isIncome) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(dirIcon, contentDescription = null, tint = color)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.categoryName,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = transaction.description.ifEmpty { transaction.personName },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(transaction.dateMillis)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (isIncome) "+" else "-"} $symbol ${transaction.amount}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = color
                )
                Text(
                    text = transaction.paymentMethod,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }
    }
}
