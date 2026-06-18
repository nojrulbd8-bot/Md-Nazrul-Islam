package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldPrimary

@Composable
fun FloatingCalculator(
    viewModel: MadrasaViewModel,
    isBengali: Boolean,
    onInsertResult: (String) -> Unit
) {
    val isOpen by viewModel.isCalculatorOpen.collectAsState()
    val expression by viewModel.calculatorExpression.collectAsState()
    val result by viewModel.calculatorResult.collectAsState()
    val clipboardManager = LocalClipboardManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = 80.dp, end = 16.dp),
        contentAlignment = Alignment.BottomEnd
    ) {
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Calculator Body Popup
            AnimatedVisibility(
                visible = isOpen,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 })
            ) {
                Card(
                    modifier = Modifier
                        .width(280.dp)
                        .padding(bottom = 8.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = L10n.get(isBengali, "calculator"),
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { viewModel.toggleCalculator() }) {
                                Icon(Icons.Default.Close, contentDescription = "Close")
                            }
                        }

                        // Display
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.surface,
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(12.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = expression.ifEmpty { "0" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                            Text(
                                text = result,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary,
                                maxLines = 1
                            )
                        }

                        // Grid of buttons
                        val buttons = listOf(
                            listOf("7", "8", "9", "÷"),
                            listOf("4", "5", "6", "×"),
                            listOf("1", "2", "3", "-"),
                            listOf("0", ".", "C", "+"),
                            listOf("⌫", "=")
                        )

                        buttons.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                row.forEach { char ->
                                    val isAction = char in listOf("+", "-", "×", "÷", "=")
                                    val isClear = char == "C" || char == "⌫"
                                    
                                    val buttonColor = when {
                                        isAction -> EmeraldPrimary
                                        isClear -> MaterialTheme.colorScheme.errorContainer
                                        else -> MaterialTheme.colorScheme.surface
                                    }
                                    val textColor = when {
                                        isAction -> MaterialTheme.colorScheme.onPrimary
                                        isClear -> MaterialTheme.colorScheme.onErrorContainer
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(if (row.size == 2) 2f else 1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(buttonColor)
                                            .clickable { viewModel.onCalcPress(char) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = char,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = textColor
                                        )
                                    }
                                }
                            }
                        }

                        // Copy / Apply Result Button
                        Button(
                            onClick = {
                                onInsertResult(result)
                                clipboardManager.setText(AnnotatedString(result))
                                viewModel.toggleCalculator()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary
                            )
                        ) {
                            Text(
                                text = if (isBengali) "হিসাব প্রবেশ করান" else "Insert calculated amount",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Floating Toggle Button
            FloatingActionButton(
                onClick = { viewModel.toggleCalculator() },
                containerColor = EmeraldPrimary,
                contentColor = Color.White,
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Calculate,
                    contentDescription = "Calculator Action",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}
