package com.example.labtiecomerce.ui.screens.vendedor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.labtiecomerce.data.model.Product
import com.example.labtiecomerce.ui.theme.*
import com.example.labtiecomerce.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(viewModel: AppViewModel, navController: NavController) {
    val allProducts = viewModel.getAllProducts()
    var searchQuery  by remember { mutableStateOf("") }
    var editingProductId by remember { mutableStateOf<String?>(null) }
    var newStockInput    by remember { mutableStateOf("") }

    val displayed = if (searchQuery.isBlank()) allProducts
                    else allProducts.filter { it.name.contains(searchQuery, true) || it.category.contains(searchQuery, true) }

    if (editingProductId != null) {
        AlertDialog(
            onDismissRequest = { editingProductId = null; newStockInput = "" },
            title = {
                val p = allProducts.find { it.id == editingProductId }
                Text("Actualizar Stock: ${p?.name ?: ""}")
            },
            text = {
                Column {
                    Text("Stock actual: ${allProducts.find { it.id == editingProductId }?.stock ?: 0}", color = TextSecondary)
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = newStockInput,
                        onValueChange = { newStockInput = it },
                        label = { Text("Nuevo stock") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val newStock = newStockInput.toIntOrNull()
                        if (newStock != null && newStock >= 0) {
                            viewModel.updateStock(editingProductId!!, newStock)
                        }
                        editingProductId = null
                        newStockInput = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Brand500)
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingProductId = null; newStockInput = "" }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Inventario") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF6A1B9A),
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
        ) {
            // Summary bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF6A1B9A).copy(0.08f))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                InventoryStat("Total SKU",   "${allProducts.size}",                    Color(0xFF6A1B9A))
                InventoryStat("Sin Stock",   "${allProducts.count { it.stock == 0 }}", Error)
                InventoryStat("Stock Bajo",  "${allProducts.count { it.stock in 1..10 }}", Warning)
                InventoryStat("Disponibles", "${allProducts.count { it.stock > 10 }}", Success)
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar producto...") },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = Color(0xFFE0E0E0),
                    focusedBorderColor = Color(0xFF6A1B9A)
                )
            )

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(displayed, key = { it.id }) { product ->
                    InventoryProductCard(
                        product = product,
                        onEdit = {
                            editingProductId = product.id
                            newStockInput = product.stock.toString()
                        }
                    )
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun InventoryStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = color)
        Text(label, fontSize = 10.sp, color = TextSecondary)
    }
}

@Composable
private fun InventoryProductCard(product: Product, onEdit: () -> Unit) {
    val stockColor = when {
        product.stock == 0  -> Error
        product.stock <= 10 -> Warning
        else                -> Success
    }
    val stockLabel = when {
        product.stock == 0  -> "Sin stock"
        product.stock <= 10 -> "Stock bajo"
        else                -> "Disponible"
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = product.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(65.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1)
                Text(product.category, fontSize = 11.sp, color = TextSecondary)
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(stockColor.copy(0.12f))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(stockLabel, color = stockColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Text("S/ ${String.format("%.0f", product.finalPrice)}", fontSize = 12.sp, color = Brand600, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    "${product.stock}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    color = stockColor
                )
                Text("unid.", fontSize = 10.sp, color = TextHint)
                Spacer(Modifier.height(4.dp))
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(Icons.Filled.Edit, null, tint = Color(0xFF6A1B9A), modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}
