package com.example.labtiecomerce.ui.screens.vendedor

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.labtiecomerce.data.model.Order
import com.example.labtiecomerce.data.model.OrderStatus
import com.example.labtiecomerce.navigation.Routes
import com.example.labtiecomerce.ui.components.*
import com.example.labtiecomerce.ui.theme.*
import com.example.labtiecomerce.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliveriesScreen(viewModel: AppViewModel, navController: NavController) {
    LaunchedEffect(Unit) { viewModel.loadOrders() }

    var filterStatus by remember { mutableStateOf<OrderStatus?>(null) }

    val allOrders = viewModel.orders
    val filtered  = if (filterStatus == null) allOrders.toList()
                    else allOrders.filter { it.status == filterStatus }

    val filters = listOf<Pair<String, OrderStatus?>>(
        "Todos"    to null,
        "Pendientes" to OrderStatus.PENDIENTE,
        "En camino"  to OrderStatus.EN_CAMINO,
        "Entregados" to OrderStatus.ENTREGADO,
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Entregas") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SlateBlue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Filter chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters) { (label, status) ->
                    FilterChip(
                        selected = filterStatus == status,
                        onClick = { filterStatus = status },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SlateBlue,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay pedidos en esta categoría", color = TextSecondary)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { order ->
                        DeliveryCard(
                            order = order,
                            onClick = {
                                viewModel.selectOrder(order)
                                navController.navigate(Routes.deliveryDetail(order.id))
                            }
                        )
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}

@Composable
fun DeliveryCard(order: Order, onClick: () -> Unit) {
    val statusColor = orderStatusColor(order.status)
    val statusLabel = orderStatusLabel(order.status)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(statusColor.copy(0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(order.clientName.first().toString(), fontWeight = FontWeight.Bold, color = statusColor, fontSize = 18.sp)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(order.clientName, fontWeight = FontWeight.Bold)
                        Text("#${order.id}", fontSize = 12.sp, color = TextHint)
                    }
                }
                StatusChip(statusLabel, statusColor)
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider()
            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LocationOn, null, tint = Info, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(order.clientAddress, fontSize = 13.sp, color = TextSecondary)
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Phone, null, tint = Success, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(order.clientPhone, fontSize = 13.sp, color = TextSecondary)
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ShoppingBag, null, tint = Brand500, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${order.itemCount} producto(s)", fontSize = 13.sp, color = TextSecondary)
                }
                Text(
                    "S/ ${String.format("%.2f", order.total)}",
                    fontWeight = FontWeight.Bold,
                    color = Brand600
                )
            }

            if (order.notes.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Note, null, tint = Warning, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(order.notes, fontSize = 12.sp, color = TextSecondary, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                }
            }
        }
    }
}
