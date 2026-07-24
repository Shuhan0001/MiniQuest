package com.miniquest.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

@Composable
fun WizardDialog(
    onDismiss: () -> Unit,
    onAsk: (String) -> Unit,
    wizardReply: String?,
    isThinking: Boolean
) {
    var userText by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(4.dp, Color(0xFF4A148C), RectangleShape)
                .background(Color(0xFFF3E5F5))
                .padding(4.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFF6A1B9A),
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    "THE GRAND WIZARD",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    color = Color(0xFF4A148C)
                )
                Text(
                    "Ask for wisdom, traveler.",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = Color(0xFF7B1FA2)
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (isThinking) {
                    CircularProgressIndicator(color = Color(0xFF6A1B9A))
                    Text("Consulting the orbs...", fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                } else if (!wizardReply.isNullOrEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF4A148C))
                            .padding(12.dp)
                    ) {
                        TypewriterText(
                            text = wizardReply,
                            isSpecial = true
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = userText,
                    onValueChange = { userText = it },
                    label = { Text("What troubles you?", fontFamily = FontFamily.Monospace) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF6A1B9A),
                        cursorColor = Color(0xFF6A1B9A)
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { if (userText.isNotBlank()) onAsk(userText) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4A148C)),
                    shape = RectangleShape,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("SUMMON ADVICE", fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}