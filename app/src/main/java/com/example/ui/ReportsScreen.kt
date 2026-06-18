package com.example.ui

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Transaction
import com.example.ui.theme.EmeraldPrimary
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ReportsScreen(
    viewModel: MadrasaViewModel,
    isBengali: Boolean
) {
    val transactions by viewModel.allTransactions.collectAsState()
    val symbol by viewModel.currencySymbol.collectAsState()
    val context = LocalContext.current

    // Statement range selector
    var selectedRange by remember { mutableStateOf("LAST_30") } // "TODAY", "LAST_7", "LAST_15", "LAST_30", "MONTHLY"

    // Calculate dates
    val now = System.currentTimeMillis()
    val dayMillis = 24 * 60 * 60 * 1000L
    
    val filteredTx = remember(transactions, selectedRange) {
        val cutoff = when(selectedRange) {
            "TODAY" -> now - dayMillis
            "LAST_7" -> now - (7 * dayMillis)
            "LAST_15" -> now - (15 * dayMillis)
            "LAST_30" -> now - (30 * dayMillis)
            "MONTHLY" -> {
                val cal = Calendar.getInstance()
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.timeInMillis
            }
            else -> 0L
        }
        transactions.filter { it.dateMillis >= cutoff }
    }

    // Mathematical values for statement
    val statementIncome = filteredTx.filter { it.type == "INCOME" }.sumOf { it.amount }
    val statementExpense = filteredTx.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    val netCashFlow = statementIncome - statementExpense

    // Categories Breakdown
    val categoryBreakdown = remember(filteredTx) {
        filteredTx.groupBy { it.categoryName }.mapValues { entry ->
            entry.value.sumOf { it.amount }
        }.toList().sortedByDescending { it.second }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // STATEMENT HEADER WITH DATES FILTER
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
                        text = L10n.get(isBengali, "statement_report"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    // Date selectors row
                    val ranges = listOf(
                        "TODAY" to L10n.get(isBengali, "today"),
                        "LAST_7" to L10n.get(isBengali, "last_7_days"),
                        "LAST_15" to L10n.get(isBengali, "last_15_days"),
                        "LAST_30" to L10n.get(isBengali, "last_30_days"),
                        "MONTHLY" to L10n.get(isBengali, "month")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ranges.chunked(3).forEach { chunk ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                chunk.forEach { pair ->
                                    val isSelected = selectedRange == pair.first
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant)
                                            .clickable { selectedRange = pair.first }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = pair.second,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                repeat(3 - chunk.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // STATEMENT SUMMARY STATS
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFE8F5E9))
                                .padding(12.dp)
                        ) {
                            Text(text = L10n.get(isBengali, "income"), fontSize = 11.sp, color = Color(0xFF2E7D32))
                            Text(text = "$symbol $statementIncome", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFFEBEE))
                                .padding(12.dp)
                        ) {
                            Text(text = L10n.get(isBengali, "expense"), fontSize = 11.sp, color = Color(0xFFC62828))
                            Text(text = "$symbol $statementExpense", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(EmeraldPrimary.copy(alpha = 0.1f))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isBengali) "নিট ক্যাশ ফ্লো" else "Net Cash Flow",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$symbol $netCashFlow",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (netCashFlow >= 0) Color(0xFF2E7D32) else Color(0xFFC62828)
                            )
                        }
                    }

                    // EXPORT ACTIONS
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = if (isBengali) "রিপোর্ট এবং স্টেটমেন্ট এক্সপোর্ট" else "Export Statements",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                // Simulate print
                                Toast.makeText(context, if (isBengali) "আপনার প্রিন্টার সংযুক্তি চেক করুন!" else "Printer spool trigger set! Check prints.", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Print, contentDescription = "Print", size = 16.dp, tint = Color.Black)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Print", fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                // Compile statement string
                                val summaryText = """
                                    --- ${L10n.get(isBengali, "app_title")} ---
                                    Statement for Range: $selectedRange
                                    Date: ${SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())}
                                    ----------------------------
                                    ${L10n.get(isBengali, "income")}: $symbol $statementIncome
                                    ${L10n.get(isBengali, "expense")}: $symbol $statementExpense
                                    Net Cash Flow: $symbol $netCashFlow
                                    ----------------------------
                                    Generated on offline SQLite ledger.
                                """.trimIndent()

                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, summaryText)
                                    type = "text/plain"
                                }
                                val shareIntent = Intent.createChooser(sendIntent, "Share statements summary")
                                context.startActivity(shareIntent)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.White),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share", size = 16.dp, tint = Color.White)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Share / PDF", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // VISUAL CHARTS CARD (Canvas plot)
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
                        text = if (isBengali) "আয় বনাম ব্যয় চার্ট" else "Income vs Expense Charts",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Pure canvas rendering of comparative bars
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val maxAmount = maxOf(statementIncome, statementExpense, 1.0)
                            val padLeft = 80f
                            val padRight = 50f
                            val canvasWidth = size.width
                            val canvasHeight = size.height
                            
                            val graphHeight = canvasHeight - 80f
                            val barWidth = (canvasWidth - padLeft - padRight) / 4f

                            // Baseline
                            drawLine(
                                color = Color.LightGray,
                                start = Offset(padLeft, graphHeight),
                                end = Offset(canvasWidth - padRight, graphHeight),
                                strokeWidth = 5f
                            )

                            // INCOME Bar (Green)
                            val incomeBarHeight = (statementIncome / maxAmount) * graphHeight
                            drawRect(
                                color = Color(0xFF2E7D32),
                                size = Size(barWidth, incomeBarHeight.toFloat()),
                                topLeft = Offset(padLeft + 50f, (graphHeight - incomeBarHeight).toFloat())
                            )

                            // EXPENSE Bar (Red)
                            val expenseBarHeight = (statementExpense / maxAmount) * graphHeight
                            drawRect(
                                color = Color(0xFFC62828),
                                size = Size(barWidth, expenseBarHeight.toFloat()),
                                topLeft = Offset(padLeft + barWidth + 120f, (graphHeight - expenseBarHeight).toFloat())
                            )
                        }

                        // Overlay texts describing chart labels values
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 40.dp),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                Text(text = L10n.get(isBengali, "income"), fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                                Text(text = L10n.get(isBengali, "expense"), fontSize = 11.sp, color = Color(0xFFC62828), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // CATEGORY ANALYSIS ANALYSIS STATS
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
                        text = if (isBengali) "ক্যাটাগরি ভিত্তিক গতিবিধি" else "Category Analysis Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (categoryBreakdown.isEmpty()) {
                        Text(
                            text = if (isBengali) "এই পরিসরে কোন তথ্য নেই" else "No category records within this range.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(16.dp)
                        )
                    } else {
                        categoryBreakdown.forEach { item ->
                            val totalSum = categoryBreakdown.sumOf { it.second }.coerceAtLeast(1.0)
                            val ratio = (item.second / totalSum).toFloat()

                            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = item.first, style = MaterialTheme.typography.bodyMedium)
                                    Text(text = "$symbol ${item.second}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                // Ratio Bar
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.LightGray.copy(alpha = 0.3f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .fillMaxWidth(ratio)
                                            .background(EmeraldPrimary)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
