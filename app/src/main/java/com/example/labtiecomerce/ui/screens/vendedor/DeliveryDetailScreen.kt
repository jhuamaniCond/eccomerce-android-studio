package com.example.labtiecomerce.ui.screens.vendedor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.labtiecomerce.data.model.OrderStatus
import com.example.labtiecomerce.navigation.Routes
import com.example.labtiecomerce.ui.components.*
import com.example.labtiecomerce.ui.theme.*
import com.example.labtiecomerce.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeliveryDetailScreen(
    orderId: String,
    viewModel: AppViewModel,
    navController: NavController
) {
    LaunchedEffect(orderId) { viewModel.loadOrders() }

    val order = viewModel.orders.find { it.id == orderId }
    var showStatusDialog by remember { mutableStateOf(false) }
    var showPhotoDialog  by remember { mutableStateOf(false) }
    var photoUrlInput    by remember { mutableStateOf("") }

    if (order == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(Modifier.height(16.dp))
                Text("Cargando pedido...")
            }
        }
        return
    }

    // Status update dialog
    if (showStatusDialog) {
        AlertDialog(
            onDismissRequest = { showStatusDialog = false },
            title = { Text("Cambiar Estado") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OrderStatus.values().forEach { status ->
                        val color = orderStatusColor(status)
                        val label = orderStatusLabel(status)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (order.status == status) color.copy(0.1f) else Color.Transparent)
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = order.status == status,
                                onClick = {
                                    viewModel.updateOrderStatus(order.id, status)
                                    showStatusDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = color)
                            )
                            StatusChip(label, color)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showStatusDialog = false }) { Text("Cancelar") }
            }
        )
    }

    // Photo dialog
    if (showPhotoDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoDialog = false },
            title = { Text("Foto de Entrega") },
            text = {
                Column {
                    Text("Ingresa la URL de la foto tomada al entregar:", color = TextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = photoUrlInput,
                        onValueChange = { photoUrlInput = it },
                        label = { Text("URL de la foto") },
                        leadingIcon = { Icon(Icons.Filled.PhotoCamera, null) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Tip: Puedes usar links de https://images.unsplash.com",
                        fontSize = 11.sp,
                        color = TextHint
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (photoUrlInput.isNotBlank()) {
                            viewModel.updateOrderStatus(
                                order.id,
                                OrderStatus.ENTREGADO,
                                photoUrlInput
                            )
                            showPhotoDialog = false
                            photoUrlInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Success)
                ) {
                    Text("Guardar y Marcar Entregado")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPhotoDialog = false }) { Text("Cancelar") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle de Entrega #${order.id}") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Status Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = orderStatusColor(order.status).copy(0.1f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusChip(orderStatusLabel(order.status), orderStatusColor(order.status))
                    Spacer(Modifier.weight(1f))
                    Button(
                        onClick = { showStatusDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = SlateBlue),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Filled.Edit, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Cambiar", fontSize = 13.sp)
                    }
                }
            }

            // Client Info
            DetailCard(title = "👤 Información del Cliente") {
                DetailRow(Icons.Filled.Person,     "Nombre",    order.clientName)
                DetailRow(Icons.Filled.LocationOn, "Dirección", order.clientAddress)
                DetailRow(Icons.Filled.Phone,      "Teléfono",  order.clientPhone)
                if (order.notes.isNotBlank()) {
                    DetailRow(Icons.Filled.Note, "Notas", order.notes)
                }
            }

            // Map placeholder
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("📍 Ubicación de Entrega", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFE8F5E9))
                            .border(1.dp, Color(0xFFA5D6A7), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🗺️", fontSize = 40.sp)
                            Text(
                                "Lat: ${String.format("%.4f", order.latitude)}\nLng: ${String.format("%.4f", order.longitude)}",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { /* Open Maps */ },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.Map, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Abrir Mapa")
                        }
                        OutlinedButton(
                            onClick = { /* Call */ },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.Call, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Llamar")
                        }
                    }
                }
            }

            // Products
            DetailCard(title = "📦 Productos del Pedido") {
                order.items.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = item.product.imageUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.product.name, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                            Text("× ${item.quantity}", color = TextSecondary, fontSize = 12.sp)
                        }
                        Text(
                            "S/ ${String.format("%.2f", item.subtotal)}",
                            fontWeight = FontWeight.Bold,
                            color = Brand600
                        )
                    }
                    if (item != order.items.last()) HorizontalDivider()
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total", fontWeight = FontWeight.Bold)
                    Text("S/ ${String.format("%.2f", order.total)}", fontWeight = FontWeight.ExtraBold, color = Brand600)
                }
            }

            // Delivery Photo
            Card(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📸 Foto de Entrega", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        if (order.status != OrderStatus.ENTREGADO) {
                            Button(
                                onClick = { showPhotoDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Brand500),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Filled.PhotoCamera, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Subir foto", fontSize = 12.sp)
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))

                    if (!order.photoPath.isNullOrBlank()) {
                        AsyncImage(
                            model = order.photoPath,
                            contentDescription = "Foto de entrega",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CheckCircle, null, tint = Success, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Entrega documentada", color = Success, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(2.dp, Color(0xFFE0E0E0), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Filled.PhotoCamera, null, tint = TextHint, modifier = Modifier.size(36.dp))
                                Spacer(Modifier.height(6.dp))
                                Text("Sin foto de entrega", color = TextHint, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DetailCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun DetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(icon, null, tint = TextSecondary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(label, fontSize = 11.sp, color = TextHint)
            Text(value, fontWeight = FontWeight.Medium, fontSize = 14.sp)
        }
    }
}
