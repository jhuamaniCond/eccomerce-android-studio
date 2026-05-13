package com.example.labtiecomerce.data.model

// ── User ────────────────────────────────────────────────────────────────────
enum class UserRole { CLIENTE, VENDEDOR }

data class User(
    val id: String,
    val name: String,
    val email: String,
    val password: String,
    val role: UserRole,
    val avatarUrl: String = ""
)

// ── Product ─────────────────────────────────────────────────────────────────
data class Product(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
    val category: String,
    val stock: Int,
    val rating: Float = 4.5f,
    val reviewCount: Int = 0,
    val isOnSale: Boolean = false,
    val discountPercent: Int = 0
) {
    val finalPrice: Double
        get() = if (isOnSale) price * (1 - discountPercent / 100.0) else price
}

// ── Cart ─────────────────────────────────────────────────────────────────────
data class CartItem(
    val product: Product,
    val quantity: Int
) {
    val subtotal: Double get() = product.finalPrice * quantity
}

// ── Order / Delivery ─────────────────────────────────────────────────────────
enum class OrderStatus { PENDIENTE, EN_CAMINO, ENTREGADO, CANCELADO }

data class Order(
    val id: String,
    val clientName: String,
    val clientAddress: String,
    val clientPhone: String,
    val items: List<CartItem>,
    val total: Double,
    val status: OrderStatus = OrderStatus.PENDIENTE,
    val photoPath: String? = null,
    val latitude: Double = -12.0464,
    val longitude: Double = -77.0428,
    val notes: String = ""
) {
    val itemCount: Int get() = items.sumOf { it.quantity }
}

// ── Category ─────────────────────────────────────────────────────────────────
data class Category(
    val id: String,
    val name: String,
    val iconEmoji: String,
    val color: Long
)
