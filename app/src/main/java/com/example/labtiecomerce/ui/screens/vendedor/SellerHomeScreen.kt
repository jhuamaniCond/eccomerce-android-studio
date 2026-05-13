package com.example.labtiecomerce.ui.screens.vendedor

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.labtiecomerce.data.model.OrderStatus
import com.example.labtiecomerce.navigation.Routes
import com.example.labtiecomerce.ui.components.*
import com.example.labtiecomerce.ui.theme.*
import com.example.labtiecomerce.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SellerHomeScreen(viewModel: AppViewModel, navController: NavController) {
    val user = viewModel.currentUser.value
    LaunchedEffect(Unit) { viewModel.loadOrders() }
    val orders = viewModel.orders

    val pending   = orders.count { it.status == OrderStatus.PENDIENTE }
    val onRoute   = orders.count { it.status == OrderStatus.EN_CAMINO }
    val delivered = orders.count { it.status == OrderStatus.ENTREGADO }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Panel Vendedor", fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Bienvenido, ${user?.name?.split(" ")?.first() ?: ""}", fontSize = 12.sp, color = Color.White.copy(0.8f))
                    }
                },
                actions = {
                    IconButton(onClick = {
                        viewModel.logout()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.SELLER_HOME) { inclusive = true }
                        }
                    }) {
                        Icon(Icons.Filled.Logout, null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SlateBlue)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Stats
            item {
                Text("Resumen de hoy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("Pendientes", "$pending", Icons.Filled.HourglassTop, Color(0xFFFFA000), Modifier.weight(1f))
                    StatCard("En camino",  "$onRoute", Icons.Filled.LocalShipping, Info,             Modifier.weight(1f))
                    StatCard("Entregados", "$delivered", Icons.Filled.CheckCircle, Success,          Modifier.weight(1f))
                }
            }

            // Nav Menu
            item {
                Text("Acciones", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SellerMenuCard(
                        icon = Icons.Filled.LocalShipping,
                        title = "Mis Entregas",
                        subtitle = "Gestiona los pedidos y rutas de entrega",
                        color = Info,
                        onClick = { navController.navigate(Routes.DELIVERIES) }
                    )
                    SellerMenuCard(
                        icon = Icons.Filled.Inventory,
                        title = "Inventario",
                        subtitle = "Administra el stock de productos",
                        color = Color(0xFF6A1B9A),
                        onClick = { navController.navigate(Routes.INVENTORY) }
                    )
                }
            }

            // Recent orders
            item {
                Text("Pedidos Recientes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(orders.take(3)) { order ->
                RecentOrderRow(order = order, onClick = {
                    viewModel.selectOrder(order)
                    navController.navigate(Routes.deliveryDetail(order.id))
                })
            }
            if (orders.size > 3) {
                item {
                    TextButton(
                        onClick = { navController.navigate(Routes.DELIVERIES) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ver todos los pedidos →", color = Brand500)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, icon: ImageVector, color: Color, modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = color, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(6.dp))
            Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, color = color)
            Text(label, fontSize = 11.sp, color = TextSecondary)
        }
    }
}

@Composable
private fun SellerMenuCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(subtitle, fontSize = 12.sp, color = TextSecondary)
            }
            Icon(Icons.Filled.ChevronRight, null, tint = TextHint)
        }
    }
}

@Composable
private fun RecentOrderRow(order: com.example.labtiecomerce.data.model.Order, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(orderStatusColor(order.status).copy(0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.ShoppingBag,
                    null,
                    tint = orderStatusColor(order.status),
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(order.clientName, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(order.clientAddress, fontSize = 12.sp, color = TextSecondary, maxLines = 1)
            }
            Column(horizontalAlignment = Alignment.End) {
                StatusChip(orderStatusLabel(order.status), orderStatusColor(order.status))
                Spacer(Modifier.height(4.dp))
                Text("S/ ${String.format("%.0f", order.total)}", fontWeight = FontWeight.Bold, color = Brand600, fontSize = 13.sp)
            }
        }
    }
}
