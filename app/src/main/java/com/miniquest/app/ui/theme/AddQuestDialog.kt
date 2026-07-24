package com.miniquest.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.miniquest.app.model.Difficulty

@Composable
fun InputQuestDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Difficulty) -> Unit
) {
    var text by remember { mutableStateOf("") }
    var selectedDifficulty by remember { mutableStateOf(Difficulty.EASY) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Quest", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text("Title", fontFamily = FontFamily.Monospace) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text("Difficulty:", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Difficulty.values().forEach { diff ->
                        DifficultySelectorItem(
                            difficulty = diff,
                            isSelected = selectedDifficulty == diff,
                            onSelect = { selectedDifficulty = diff }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (text.isNotBlank()) onConfirm(text, selectedDifficulty) },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
            ) {
                Text("Confirm", fontFamily = FontFamily.Monospace)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", fontFamily = FontFamily.Monospace, color = Color.Gray) }
        },
        containerColor = Color.White,
        shape = RectangleShape
    )
}

@Composable
fun DifficultySelectorItem(difficulty: Difficulty, isSelected: Boolean, onSelect: () -> Unit) {
    val color = when (difficulty) {
        Difficulty.EASY -> Color(0xFF81C784)
        Difficulty.MEDIUM -> Color(0xFF64B5F6)
        Difficulty.HARD -> Color(0xFFFFB74D)
        Difficulty.EPIC -> Color(0xFFB388FF)
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(40.dp)
            .background(color)
            .border(if (isSelected) 3.dp else 1.dp, if (isSelected) Color.Black else Color.Transparent)
            .clickable { onSelect() }
    ) {
        Text(difficulty.name.take(1), fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
    }
}