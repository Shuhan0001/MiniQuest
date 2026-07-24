package com.miniquest.app.ui.theme

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ShopItem(
    val name: String,
    val description: String,
    val price: Int
)

// shopitems (add more later)
val shopItems = listOf(
    ShopItem("Slack Pass", "Allow yourself to rest for 30 minutes without doing anything.", 50),
    ShopItem("Happy Juice", "Treat yourself to a milk tea / coffee.", 100),
    ShopItem("Food Delivery Pass", "Skip cooking tonight and order something nice.", 150),
    ShopItem("Sleep in", "Wake up naturally on the weekend, without an alarm.", 300),
    ShopItem("Be a little indulgent", "Finally buy that little thing in your cart.", 500)
)

@Composable
fun ShopDialog(
    currentGold: Int,
    onDismiss: () -> Unit,
    onBuy: (Int) -> Boolean
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ShoppingCart, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Rewards Shop")
            }
        },
        text = {
            Column {
                Text("Current Balance: $currentGold Gold", fontWeight = FontWeight.Bold, color = Color(0xFFDAA520))
                Spacer(modifier = Modifier.height(8.dp))
                Divider()

                LazyColumn(
                    modifier = Modifier.height(300.dp)
                ) {
                    items(shopItems) { item ->
                        ShopItemRow(item = item, canAfford = currentGold >= item.price, onBuy = onBuy)
                        Divider()
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun ShopItemRow(item: ShopItem, canAfford: Boolean, onBuy: (Int) -> Boolean) {
    var purchaseMsg by remember { mutableStateOf("") }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(item.name, fontWeight = FontWeight.Bold)
            Text(item.description, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            if (purchaseMsg.isNotEmpty()) {
                Text(purchaseMsg, style = MaterialTheme.typography.labelSmall, color = Color(0xFF4CAF50))
            }
        }

        Button(
            onClick = {
                if (onBuy(item.price)) {
                    purchaseMsg = "Redeemed ✓"
                }
            },
            enabled = canAfford,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (canAfford) MaterialTheme.colorScheme.primary else Color.Gray
            )
        ) {
            Text("＄ ${item.price}")
        }
    }
}