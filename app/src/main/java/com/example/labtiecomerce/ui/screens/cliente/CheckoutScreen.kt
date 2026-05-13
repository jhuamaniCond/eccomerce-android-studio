package com.example.labtiecomerce.ui.screens.cliente

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.labtiecomerce.navigation.Routes
import com.example.labtiecomerce.ui.components.GradientButton
import com.example.labtiecomerce.ui.theme.*
import com.example.labtiecomerce.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(viewModel: AppViewModel, navController: NavController) {
    var fullName by remember { mutableStateOf(viewModel.currentUser.value?.name ?: "") }
    var address  by remember { mutableStateOf("") }
    var phone    by remember { mutableStateOf("") }
    var city     by remember { mutableStateOf("Lima") }
    var notes    by remember { mutableStateOf("") }

    // Payment
    var selectedPayment by remember { mutableStateOf(0) }
    val paymentMethods = listOf("💳 Tarjeta de Crédito", "📱 Yape / Plin", "💵 Contra entrega")

    val items = viewModel.cartItems
    val total = viewModel.cartTotal

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Finalizar Compra") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Brand500,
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section: Delivery
            SectionCard(title = "📦 Datos de Entrega") {
                CheckoutField("Nombre completo", fullName, Icons.Filled.Person) { fullName = it }
                Spacer(Modifier.height(10.dp))
                CheckoutField("Dirección", address, Icons.Filled.Home) { address = it }
                Spacer(Modifier.height(10.dp))
                CheckoutField("Ciudad", city, Icons.Filled.LocationCity) { city = it }
                Spacer(Modifier.height(10.dp))
                CheckoutField("Teléfono", phone, Icons.Filled.Phone, KeyboardType.Phone) { phone = it }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notas de entrega (opcional)") },
                    leadingIcon = { Icon(Icons.Filled.Note, null) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    maxLines = 3
                )
            }

            // Section: Payment
            SectionCard(title = "💳 Método de Pago") {
                paymentMethods.forEachIndexed { idx, method ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selectedPayment == idx) Brand50
                                else Color.Transparent
                            )
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedPayment == idx,
                            onClick = { selectedPayment = idx },
                            colors = RadioButtonDefaults.colors(selectedColor = Brand500)
                        )
                        Text(method, fontWeight = if (selectedPayment == idx) FontWeight.SemiBold else FontWeight.Normal)
                    }
                }
            }

            // Section: Order Summary
            SectionCard(title = "🛒 Resumen del Pedido") {
                items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "${item.product.name} × ${item.quantity}",
                            modifier = Modifier.weight(1f),
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                        Text(
                            "S/ ${String.format("%.2f", item.subtotal)}",
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Envío")
                    Text("Gratis 🎉", color = Success, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(
                        "S/ ${String.format("%.2f", total)}",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = Brand600
                    )
                }
            }

            val canCheckout = fullName.isNotBlank() && address.isNotBlank() && phone.isNotBlank()

            GradientButton(
                text = "Confirmar Pedido",
                onClick = {
                    viewModel.clearCart()
                    navController.navigate(Routes.ORDER_SUCCESS) {
                        popUpTo(Routes.HOME)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = canCheckout
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun CheckoutField(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        leadingIcon = { Icon(icon, null) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        singleLine = true
    )
}
