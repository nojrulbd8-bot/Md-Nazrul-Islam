package com.example.ui

import android.widget.Toast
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
import com.example.data.AuditLog
import com.example.ui.theme.EmeraldPrimary
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun SettingsScreen(
    viewModel: MadrasaViewModel,
    isBengali: Boolean
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val currencyNow by viewModel.currencySymbol.collectAsState()
    val auditLogs by viewModel.allAuditLogs.collectAsState()
    val isPinSet by viewModel.isPinConfigured.collectAsState()
    val appPinCode by viewModel.appPinCode.collectAsState()

    var showPinSetup by remember { mutableStateOf(false) }
    var pinValueInput by remember { mutableStateOf("") }

    var customAppNameSetting by remember { mutableStateOf("Madrasa Boarding") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // GENERAL BRAND SETTINGS CARD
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
                        text = if (isBengali) "সাধারণ সেটিংস" else "App Brand Configuration",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )

                    // App Name config
                    OutlinedTextField(
                        value = customAppNameSetting,
                        onValueChange = { customAppNameSetting = it },
                        label = { Text(if (isBengali) "কাস্টম অ্যাপের নাম" else "App Display Brand") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary),
                        trailingIcon = {
                            IconButton(onClick = {
                                Toast.makeText(context, if (isBengali) "অ্যাপ ব্রান্ড নাম সফল হয়েছে!" else "Display brand committed!", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.BorderColor, contentDescription = "Edit brand", tint = EmeraldPrimary)
                            }
                        }
                    )

                    // Language toggles (instant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = L10n.get(isBengali, "language"),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            // English Pill
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (!isBengali) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { viewModel.setBengali(false) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(text = "EN", color = if (!isBengali) Color.White else Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                            // Bengali Pill
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isBengali) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { viewModel.setBengali(true) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(text = "বাং", color = if (isBengali) Color.White else Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }

                    HorizontalDivider()

                    // Currency chooser
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = L10n.get(isBengali, "currency"),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("৳", "$", "Rs", "€").forEach { symbol ->
                                val isSelected = currencyNow == symbol
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { viewModel.changeCurrency(symbol) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(text = symbol, color = if (isSelected) Color.White else Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // SECURITY PIN LOCK CARD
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
                        Column {
                            Text(
                                text = L10n.get(isBengali, "security"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                            Text(
                                text = if (isPinSet) (if (isBengali) "সুরক্ষা পিন সক্রিয় রয়েছে" else "PIN Protection is ACTIVE ✓") else (if (isBengali) "কোন নিরাপত্তা লক সেট করা নেই" else "Safety lock is empty"),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isPinSet) EmeraldPrimary else Color.Gray
                            )
                        }
                        Switch(
                            checked = isPinSet,
                            onCheckedChange = { checkValue ->
                                if (!checkValue) {
                                    viewModel.setupPin("") // clear PIN lock
                                } else {
                                    showPinSetup = true
                                }
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = EmeraldPrimary, checkedTrackColor = EmeraldPrimary.copy(alpha = 0.3f))
                        )
                    }

                    if (showPinSetup) {
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = pinValueInput,
                            onValueChange = { if (it.length <= 4) pinValueInput = it },
                            label = { Text(L10n.get(isBengali, "setup_pin")) },
                            placeholder = { Text("e.g. 1234") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = EmeraldPrimary)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                if (pinValueInput.length == 4) {
                                    viewModel.setupPin(pinValueInput)
                                    pinValueInput = ""
                                    showPinSetup = false
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Text(L10n.get(isBengali, "save"))
                        }
                    }
                }
            }
        }

        // CLOUD & ONSITE BACKUP RECOVERY CARD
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
                        text = L10n.get(isBengali, "backup_restore"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EmeraldPrimary
                    )
                    Text(
                        text = if (isBengali) "আপনার মাদরাসার হিসাব ফাইল নিরাপদে গুগল ড্রাইভে সংরক্ষণ ও আনয়ন করুন।" else "Sync and restore SQLite records securely to the clouds.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.backupDatabase { msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = "Backup", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(L10n.get(isBengali, "backup"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                viewModel.restoreDatabase { msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = Color.Black),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.CloudDownload, contentDescription = "Restore", modifier = Modifier.size(16.dp), tint = Color.Black)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(L10n.get(isBengali, "restore"), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // UNDO ACTION TRIGGER (TRASH CAN CHECKS)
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
                        text = L10n.get(isBengali, "trash_bin"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = if (isBengali) "ভুল এন্ট্রি মুছতে সাহায্য করতে শেষ লেনদেনটি দ্রুত বাতিল করুন।" else "Restore the last deleted or mistaken entry in the bookkeeping ledger.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )

                    Button(
                        onClick = {
                            viewModel.undoLastTransaction()
                            Toast.makeText(context, if (isBengali) "লেনদেন বাতিল করা হয়েছে!" else "Last Transaction reversed!", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(Icons.Default.Undo, contentDescription = "Undo", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(L10n.get(isBengali, "undo"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // SYSTEM AUDIT LOGS TREE LIST FOR SECURITY AUDITABILITY
        item {
            Text(
                text = "${L10n.get(isBengali, "audit_logs")} (${auditLogs.size})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = EmeraldPrimary
            )
        }

        if (auditLogs.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isBengali) "কোন অডিট লগ রেকর্ড নেই" else "System security audits empty.",
                        color = Color.Gray
                    )
                }
            }
        } else {
            items(auditLogs.take(15)) { log ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                            Text(text = log.action, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                            Text(text = log.details, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                        Text(
                            text = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(log.timestamp)),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}
