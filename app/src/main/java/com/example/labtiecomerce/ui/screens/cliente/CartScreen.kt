package com.example.labtiecomerce.ui.screens.cliente

import androidx.compose.foundation.background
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.labtiecomerce.navigation.Routes
import com.example.labtiecomerce.ui.components.GradientButton
import com.example.labtiecomerce.ui.theme.*
import com.example.labtiecomerce.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(viewModel: AppViewModel, navController: NavController) {
    val items = viewModel.cartItems

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mi Carrito") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, null)
                    }
                },
                actions = {
                    if (items.isNotEmpty()) {
                        TextButton(onClick = { viewModel.clearCart() }) {
                            Text("Vaciar", color = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Brand500,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            if (items.isNotEmpty()) {
                Surface(shadowElevation = 8.dp) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Totals
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Subtotal", color = TextSecondary)
                            Text("S/ ${String.format("%.2f", viewModel.cartTotal)}")
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Envío", color = TextSecondary)
                            Text("Gratis", color = Success, fontWeight = FontWeight.SemiBold)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(
                                "S/ ${String.format("%.2f", viewModel.cartTotal)}",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = Brand600
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        GradientButton(
                            text = "Proceder al Pago →",
                            onClick = { navController.navigate(Routes.CHECKOUT) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    ) { padding ->
        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🛒", fontSize = 72.sp)
                    Spacer(Modifier.height(16.dp))
                    Text("Tu carrito está vacío", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text("Agrega productos para comenzar", color = TextSecondary)
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = { navController.popBackStack() },
                        colors = ButtonDefaults.buttonColors(containerColor = Brand500)
                    ) {
                        Text("Ver Productos")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        "${items.size} producto(s)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                items(items, key = { it.product.id }) { cartItem ->
                    CartItemCard(
                        cartItem = cartItem,
                        onIncrease = { viewModel.updateCartQty(cartItem.product.id, cartItem.quantity + 1) },
                        onDecrease = { viewModel.updateCartQty(cartItem.product.id, cartItem.quantity - 1) },
                        onRemove   = { viewModel.removeFromCart(cartItem.product.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CartItemCard(
    cartItem: com.example.labtiecomerce.data.model.CartItem,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = cartItem.product.imageUrl,
                contentDescription = cartItem.product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    cartItem.product.name,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "S/ ${String.format("%.2f", cartItem.product.finalPrice)} c/u",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QtyButton("-", onDecrease)
                    Text("${cartItem.quantity}", fontWeight = FontWeight.Bold)
                    QtyButton("+", onIncrease)
                    Spacer(Modifier.weight(1f))
                    Text(
                        "S/ ${String.format("%.2f", cartItem.subtotal)}",
                        fontWeight = FontWeight.Bold,
                        color = Brand600
                    )
                }
            }
            Spacer(Modifier.width(4.dp))
            IconButton(onClick = onRemove) {
                Icon(Icons.Filled.Delete, null, tint = Error)
            }
        }
    }
}

@Composable
private fun QtyButton(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Box(
            modifier = Modifier.size(28.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(label, fontWeight = FontWeight.Bold, color = Brand600)
        }
    }
}
