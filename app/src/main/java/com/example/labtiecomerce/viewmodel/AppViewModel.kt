package com.example.labtiecomerce.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.labtiecomerce.data.AppRepository
import com.example.labtiecomerce.data.model.*

class AppViewModel : ViewModel() {

    // ── Auth ────────────────────────────────────────────────────────────────
    var currentUser = mutableStateOf<User?>(null)
        private set

    var loginError = mutableStateOf<String?>(null)
        private set

    fun login(email: String, password: String): Boolean {
        val user = AppRepository.login(email.trim(), password)
        return if (user != null) {
            currentUser.value = user
            loginError.value = null
            true
        } else {
            loginError.value = "Correo o contraseña incorrectos"
            false
        }
    }

    fun register(name: String, email: String, password: String, role: UserRole): Boolean {
        val user = AppRepository.register(name.trim(), email.trim(), password, role)
        return if (user != null) {
            currentUser.value = user
            true
        } else {
            loginError.value = "Este correo ya está registrado"
            false
        }
    }

    fun logout() {
        currentUser.value = null
        cartItems.clear()
    }

    val isLoggedIn get() = currentUser.value != null
    val isCliente  get() = currentUser.value?.role == UserRole.CLIENTE
    val isVendedor get() = currentUser.value?.role == UserRole.VENDEDOR

    // ── Products ────────────────────────────────────────────────────────────
    var selectedCategory = mutableStateOf<String?>(null)
    var searchQuery      = mutableStateOf("")

    val categories get() = AppRepository.categories

    fun getFilteredProducts(): List<Product> =
        AppRepository.getProducts(selectedCategory.value, searchQuery.value.ifBlank { null })

    fun getFeaturedProducts(): List<Product> = AppRepository.getFeaturedProducts()

    fun getProductById(id: String): Product? = AppRepository.getProductById(id)

    // ── Cart ─────────────────────────────────────────────────────────────────
    val cartItems = mutableStateListOf<CartItem>()

    val cartTotal: Double get() = cartItems.sumOf { it.subtotal }
    val cartCount: Int    get() = cartItems.sumOf { it.quantity }

    fun addToCart(product: Product, qty: Int = 1) {
        val idx = cartItems.indexOfFirst { it.product.id == product.id }
        if (idx >= 0) {
            cartItems[idx] = cartItems[idx].copy(quantity = cartItems[idx].quantity + qty)
        } else {
            cartItems.add(CartItem(product, qty))
        }
    }

    fun removeFromCart(productId: String) {
        cartItems.removeAll { it.product.id == productId }
    }

    fun updateCartQty(productId: String, qty: Int) {
        val idx = cartItems.indexOfFirst { it.product.id == productId }
        if (idx >= 0) {
            if (qty <= 0) cartItems.removeAt(idx)
            else cartItems[idx] = cartItems[idx].copy(quantity = qty)
        }
    }

    fun clearCart() = cartItems.clear()

    // ── Orders (Vendedor) ────────────────────────────────────────────────────
    var orders = mutableStateListOf<Order>()
        private set

    var selectedOrder = mutableStateOf<Order?>(null)

    fun loadOrders() {
        orders.clear()
        orders.addAll(AppRepository.getOrders())
    }

    fun updateOrderStatus(orderId: String, status: OrderStatus, photoPath: String? = null) {
        AppRepository.updateOrderStatus(orderId, status, photoPath)
        loadOrders()
    }

    fun selectOrder(order: Order) { selectedOrder.value = order }

    // ── Inventory (Vendedor) ─────────────────────────────────────────────────
    fun getAllProducts(): List<Product> = AppRepository.getProducts()

    fun updateStock(productId: String, newStock: Int) {
        AppRepository.updateProductStock(productId, newStock)
    }
}
