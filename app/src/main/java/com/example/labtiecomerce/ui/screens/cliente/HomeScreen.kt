package com.example.labtiecomerce.ui.screens.cliente

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.labtiecomerce.navigation.Routes
import com.example.labtiecomerce.ui.components.*
import com.example.labtiecomerce.ui.theme.*
import com.example.labtiecomerce.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: AppViewModel, navController: NavController) {
    val products  = viewModel.getFilteredProducts()
    val featured  = viewModel.getFeaturedProducts()
    val categories = viewModel.categories
    val cartCount = viewModel.cartCount
    val user      = viewModel.currentUser.value

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Hola, ${user?.name?.split(" ")?.first() ?: "Usuario"} 👋",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "¿Qué buscas hoy?",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(0.8f)
                        )
                    }
                },
                actions = {
                    CartBadge(cartCount) { navController.navigate(Routes.CART) }
                    IconButton(onClick = {
                        viewModel.logout()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    }) {
                        Icon(Icons.Filled.Logout, contentDescription = "Salir")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Brand500,
                    titleContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search bar
            item {
                OutlinedTextField(
                    value = viewModel.searchQuery.value,
                    onValueChange = { viewModel.searchQuery.value = it },
                    placeholder = { Text("Buscar productos...") },
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    trailingIcon = if (viewModel.searchQuery.value.isNotBlank()) {
                        { IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                            Icon(Icons.Filled.Close, null)
                        }}
                    } else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = Color(0xFFE0E0E0),
                        focusedBorderColor = Brand500
                    )
                )
            }

            // Hero Banner
            if (viewModel.searchQuery.value.isBlank() && viewModel.selectedCategory.value == null) {
                item { HeroBanner() }
            }

            // Categories
            item {
                SectionTitle("Categorías")
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        CategoryChip(
                            label = "Todo",
                            emoji = "🛍️",
                            selected = viewModel.selectedCategory.value == null,
                            color = Color(0xFF455A64)
                        ) { viewModel.selectedCategory.value = null }
                    }
                    items(categories) { cat ->
                        CategoryChip(
                            label = cat.name,
                            emoji = cat.iconEmoji,
                            selected = viewModel.selectedCategory.value == cat.name,
                            color = Color(cat.color)
                        ) { viewModel.selectedCategory.value = cat.name }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            // Featured / Offers
            if (viewModel.searchQuery.value.isBlank() && viewModel.selectedCategory.value == null) {
                item {
                    SectionTitle("🔥 Ofertas Especiales")
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(featured) { product ->
                            ProductCard(
                                product = product,
                                onClick = { navController.navigate(Routes.productDetail(product.id)) },
                                onAddToCart = { viewModel.addToCart(product) }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            // All products
            item {
                SectionTitle(
                    if (viewModel.selectedCategory.value != null)
                        viewModel.selectedCategory.value!!
                    else if (viewModel.searchQuery.value.isNotBlank())
                        "Resultados (${products.size})"
                    else "Todos los Productos"
                )
            }

            // Grid-like with 2 columns using chunked
            items(products.chunked(2)) { row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    row.forEach { product ->
                        ProductCard(
                            product = product,
                            onClick = { navController.navigate(Routes.productDetail(product.id)) },
                            onAddToCart = { viewModel.addToCart(product) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun HeroBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(DeepBlue, SlateBlue)))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Ofertas", color = Brand300, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    "Hasta 25%\nde Descuento",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 24.sp,
                    lineHeight = 28.sp
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brand500)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Ver Ofertas", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
            Text("🛍️", fontSize = 72.sp)
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    emoji: String,
    selected: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) color else MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(emoji, fontSize = 22.sp)
            Spacer(Modifier.height(2.dp))
            Text(
                label,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (selected) Color.White else TextSecondary
            )
        }
    }
}
