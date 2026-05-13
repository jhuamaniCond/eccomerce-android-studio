package com.example.labtiecomerce.navigation

object Routes {
    const val LOGIN       = "login"
    const val REGISTER    = "register"
    // Cliente
    const val HOME        = "home"
    const val PRODUCT_DETAIL = "product/{productId}"
    const val CART        = "cart"
    const val CHECKOUT    = "checkout"
    const val ORDER_SUCCESS = "order_success"
    // Vendedor
    const val SELLER_HOME = "seller_home"
    const val DELIVERIES  = "deliveries"
    const val DELIVERY_DETAIL = "delivery/{orderId}"
    const val INVENTORY   = "inventory"
    const val SELLER_PROFILE = "seller_profile"

    fun productDetail(id: String) = "product/$id"
    fun deliveryDetail(id: String) = "delivery/$id"
}
