package com.example.ui

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldPrimary

@Composable
fun PinLockScreen(
    viewModel: MadrasaViewModel,
    isBengali: Boolean
) {
    val context = LocalContext.current
    var inputBuffer by remember { mutableStateOf("") }
    
    // Grid buttons definition
    val buttons = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("C", "0", "⌫")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EmeraldPrimary.copy(alpha = 0.05f))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Vault Lock Icon Header
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(EmeraldPrimary.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Lock State",
                tint = EmeraldPrimary,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Titles
        Text(
            text = L10n.get(isBengali, "app_title"),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = EmeraldPrimary,
            textAlign = TextAlign.Center
        )
        Text(
            text = L10n.get(isBengali, "enter_pin"),
            style = MaterialTheme.typography.titleSmall,
            color = Color.Gray,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // DOTS indicator buffer
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(4) { index ->
                val filled = index < inputBuffer.length
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(
                            if (filled) EmeraldPrimary else Color.LightGray.copy(alpha = 0.6f)
                        )
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // KEYPAD GRID
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.width(280.dp)
        ) {
            buttons.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    row.forEach { char ->
                        val isClear = char == "C"
                        val isDelete = char == "⌫"

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isClear || isDelete -> MaterialTheme.colorScheme.surfaceVariant
                                        else -> MaterialTheme.colorScheme.surface
                                    }
                                )
                                .clickable {
                                    when {
                                        isClear -> {
                                            inputBuffer = ""
                                        }
                                        isDelete -> {
                                            if (inputBuffer.isNotEmpty()) {
                                                inputBuffer = inputBuffer.dropLast(1)
                                            }
                                        }
                                        else -> {
                                            if (inputBuffer.length < 4) {
                                                inputBuffer += char
                                            }
                                        }
                                    }
                                    
                                    // Trigger authentication check if fully filled!
                                    if (inputBuffer.length == 4) {
                                        val success = viewModel.unlockApp(inputBuffer)
                                        if (!success) {
                                            Toast.makeText(context, if (isBengali) "ভুল পিন কোড!" else "Incorrect PIN Code!", Toast.LENGTH_SHORT).show()
                                            inputBuffer = ""
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = char,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isClear || isDelete) MaterialTheme.colorScheme.onSurfaceVariant else EmeraldPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}
