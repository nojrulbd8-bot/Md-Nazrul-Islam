package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldSecondary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                // Initialize modern View State flow
                val viewModel: MadrasaViewModel = viewModel()
                
                val isLocked by viewModel.isAppLocked.collectAsState()
                val isBengali by viewModel.isBengali.collectAsState()

                if (isLocked) {
                    PinLockScreen(viewModel, isBengali)
                } else {
                    MainAppScaffold(viewModel, isBengali)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainAppScaffold(
    viewModel: MadrasaViewModel,
    isBengali: Boolean
) {
    val activeTab by viewModel.selectedTab.collectAsState()
    val searchQueryState = viewModel.searchQuery.collectAsState()

    // Screen overlay controls for deep modules triggered via Dashboard Actions
    var activeOverlayModule by remember { mutableStateOf("") } // "salary", "grocery"

    // Capture transactions prefill type
    var transactionsPrefillType by remember { mutableStateOf("") }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column(
                modifier = Modifier.background(MaterialTheme.colorScheme.surface)
            ) {
                // Large styled title banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isBengali) "মাদরাসা বোর্ডিং" else "MADRASA BOARDING",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                                fontWeight = FontWeight.SemiBold,
                                color = EmeraldSecondary,
                                fontSize = 11.sp
                            )
                            Text(
                                text = when(activeTab) {
                                    AppTab.DASHBOARD -> L10n.get(isBengali, "dashboard")
                                    AppTab.TRANSACTIONS -> L10n.get(isBengali, "transactions")
                                    AppTab.DONORS -> L10n.get(isBengali, "donors")
                                    AppTab.REPORTS -> L10n.get(isBengali, "reports")
                                    AppTab.SETTINGS -> L10n.get(isBengali, "settings")
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 20.sp
                            )
                        }

                        // Quick Lock Button if pin configured
                        val isPinConfigured by viewModel.isPinConfigured.collectAsState()
                        if (isPinConfigured) {
                            IconButton(
                                onClick = { viewModel.lockApp() },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MaterialTheme.colorScheme.surfaceVariant, shape = CircleShape)
                            ) {
                                Icon(
                                    Icons.Default.Lock,
                                    contentDescription = "Lock App",
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Global Search Bar under top bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    OutlinedTextField(
                        value = searchQueryState.value,
                        onValueChange = { viewModel.searchQuery.value = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        placeholder = { 
                            Text(
                                text = L10n.get(isBengali, "search"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            ) 
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background
                        ),
                        leadingIcon = { 
                            Icon(
                                Icons.Default.Search, 
                                contentDescription = "Search", 
                                tint = EmeraldSecondary,
                                modifier = Modifier.size(18.dp)
                            ) 
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        textStyle = MaterialTheme.typography.bodySmall
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
            }
        },
        bottomBar = {
            // Respect proper insets spacing using default navigationBar tokens
            NavigationBar(
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                val items = listOf(
                    AppTab.DASHBOARD to (Icons.Default.Dashboard to L10n.get(isBengali, "dashboard")),
                    AppTab.TRANSACTIONS to (Icons.Default.ReceiptLong to L10n.get(isBengali, "transactions")),
                    AppTab.DONORS to (Icons.Default.SupervisorAccount to L10n.get(isBengali, "donors")),
                    AppTab.REPORTS to (Icons.Default.BarChart to L10n.get(isBengali, "reports")),
                    AppTab.SETTINGS to (Icons.Default.Settings to L10n.get(isBengali, "settings"))
                )

                items.forEach { (tab, info) ->
                    NavigationBarItem(
                        selected = activeTab == tab,
                        onClick = { viewModel.selectedTab.value = tab },
                        icon = { Icon(info.first, contentDescription = info.second) },
                        label = { Text(info.second, maxLines = 1, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = EmeraldPrimary,
                            selectedTextColor = EmeraldPrimary,
                            indicatorColor = EmeraldPrimary.copy(alpha = 0.12f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Dynamic Screen view routers
            when (activeTab) {
                AppTab.DASHBOARD -> DashboardScreen(
                    viewModel = viewModel,
                    isBengali = isBengali,
                    onQuickAction = { moduleName ->
                        when (moduleName) {
                            "entry" -> {
                                transactionsPrefillType = ""
                                viewModel.selectedTab.value = AppTab.TRANSACTIONS
                            }
                            "donor" -> {
                                viewModel.selectedTab.value = AppTab.DONORS
                            }
                            "salary" -> {
                                activeOverlayModule = "salary"
                            }
                            "grocery" -> {
                                activeOverlayModule = "grocery"
                            }
                        }
                    }
                )
                AppTab.TRANSACTIONS -> TransactionsScreen(
                    viewModel = viewModel,
                    isBengali = isBengali,
                    preFillType = transactionsPrefillType
                )
                AppTab.DONORS -> DonorsScreen(
                    viewModel = viewModel,
                    isBengali = isBengali
                )
                AppTab.REPORTS -> ReportsScreen(
                    viewModel = viewModel,
                    isBengali = isBengali
                )
                AppTab.SETTINGS -> SettingsScreen(
                    viewModel = viewModel,
                    isBengali = isBengali
                )
            }

            // OVERLAY MODULE FOR SALARIES
            AnimatedVisibility(
                visible = activeOverlayModule == "salary",
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                    SalariesScreen(
                        viewModel = viewModel,
                        isBengali = isBengali,
                        onClose = { activeOverlayModule = "" }
                    )
                }
            }

            // OVERLAY MODULE FOR GROCERIES
            AnimatedVisibility(
                visible = activeOverlayModule == "grocery",
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                    GroceryScreen(
                        viewModel = viewModel,
                        isBengali = isBengali,
                        onClose = { activeOverlayModule = "" }
                    )
                }
            }

            // GLOBAL COHERENT FLOATING CALCULATOR icon & popup overlay
            FloatingCalculator(
                viewModel = viewModel,
                isBengali = isBengali,
                onInsertResult = { calculatedSum ->
                    // Set latest calculation directly into transaction insertion active clipboard text!
                }
            )
        }
    }
}
