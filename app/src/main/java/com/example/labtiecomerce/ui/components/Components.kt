package com.example.labtiecomerce.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import coil.compose.AsyncImage
import com.example.labtiecomerce.data.model.Product
import com.example.labtiecomerce.ui.theme.*

// ── Gradient Button ──────────────────────────────────────────────────────────
@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (enabled)
                    Brush.horizontalGradient(listOf(GradientStart, GradientEnd))
                else
                    Brush.horizontalGradient(listOf(Color.Gray, Color.LightGray))
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
    }
}

// ── Product Card ─────────────────────────────────────────────────────────────
@Composable
fun ProductCard(
    product: Product,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(180.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            Box {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                )
                if (product.isOnSale) {
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .align(Alignment.TopStart)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Error)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "-${product.discountPercent}%",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, null, tint = Warning, modifier = Modifier.size(13.dp))
                    Text(
                        text = " ${product.rating}",
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
                Spacer(Modifier.height(6.dp))

                if (product.isOnSale) {
                    Text(
                        text = "S/ ${String.format("%.0f", product.price)}",
                        fontSize = 11.sp,
                        color = TextHint,
                        textDecoration = TextDecoration.LineThrough
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "S/ ${String.format("%.0f", product.finalPrice)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = Brand600,
                        fontWeight = FontWeight.Bold
                    )
                    SmallAddButton(onClick = onAddToCart)
                }
            }
        }
    }
}

@Composable
fun SmallAddButton(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(GradientStart, GradientEnd)))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Filled.Add, contentDescription = "Agregar", tint = Color.White, modifier = Modifier.size(18.dp))
    }
}

// ── Section Title ─────────────────────────────────────────────────────────────
@Composable
fun SectionTitle(title: String, onSeeAll: (() -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (onSeeAll != null) {
            TextButton(onClick = onSeeAll) {
                Text("Ver todo", color = Brand600)
            }
        }
    }
}

// ── Star Rating ───────────────────────────────────────────────────────────────
@Composable
fun StarRating(rating: Float, reviewCount: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        repeat(5) { i ->
            val tint = if (i < rating.toInt()) Warning else Color.LightGray
            Icon(Icons.Filled.Star, null, tint = tint, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(4.dp))
        Text("$rating ($reviewCount reseñas)", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
    }
}

// ── Badge Count ───────────────────────────────────────────────────────────────
@Composable
fun CartBadge(count: Int, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Box {
            Icon(Icons.Filled.ShoppingCart, contentDescription = "Carrito")
            if (count > 0) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(Error),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (count > 9) "9+" else count.toString(),
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// ── Status Chip ───────────────────────────────────────────────────────────────
@Composable
fun StatusChip(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(text, color = color, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

// ── Order Status Color ────────────────────────────────────────────────────────
fun orderStatusColor(status: com.example.labtiecomerce.data.model.OrderStatus): Color = when (status) {
    com.example.labtiecomerce.data.model.OrderStatus.PENDIENTE   -> Color(0xFFFFA000)
    com.example.labtiecomerce.data.model.OrderStatus.EN_CAMINO   -> Color(0xFF1565C0)
    com.example.labtiecomerce.data.model.OrderStatus.ENTREGADO   -> Color(0xFF2E7D32)
    com.example.labtiecomerce.data.model.OrderStatus.CANCELADO   -> Error
}

fun orderStatusLabel(status: com.example.labtiecomerce.data.model.OrderStatus): String = when (status) {
    com.example.labtiecomerce.data.model.OrderStatus.PENDIENTE   -> "Pendiente"
    com.example.labtiecomerce.data.model.OrderStatus.EN_CAMINO   -> "En camino"
    com.example.labtiecomerce.data.model.OrderStatus.ENTREGADO   -> "Entregado"
    com.example.labtiecomerce.data.model.OrderStatus.CANCELADO   -> "Cancelado"
}
