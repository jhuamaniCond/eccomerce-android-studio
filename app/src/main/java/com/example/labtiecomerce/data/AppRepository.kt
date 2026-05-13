package com.example.labtiecomerce.data

import com.example.labtiecomerce.data.model.*

/**
 * In-memory repository acting as the single source of truth.
 * In a real app this would be backed by Room + Retrofit.
 */
object AppRepository {

    // ── Demo users ──────────────────────────────────────────────────────────
    private val _users = mutableListOf(
        User("u1", "Ana García",    "ana@mail.com",      "123456", UserRole.CLIENTE),
        User("u2", "Luis Vendedor", "luis@mail.com",     "123456", UserRole.VENDEDOR),
        User("u3", "María López",   "maria@mail.com",    "123456", UserRole.CLIENTE),
        User("u4", "Pedro Ruiz",    "pedro@mail.com",    "123456", UserRole.VENDEDOR),
    )

    fun login(email: String, password: String): User? =
        _users.find { it.email == email && it.password == password }

    fun register(name: String, email: String, password: String, role: UserRole): User? {
        if (_users.any { it.email == email }) return null
        val user = User(
            id = "u${_users.size + 1}",
            name = name, email = email, password = password, role = role
        )
        _users.add(user)
        return user
    }

    // ── Categories ───────────────────────────────────────────────────────────
    val categories = listOf(
        Category("c1", "Electrónica",  "💻", 0xFF1565C0),
        Category("c2", "Ropa",         "👗", 0xFFAD1457),
        Category("c3", "Hogar",        "🏠", 0xFF2E7D32),
        Category("c4", "Deportes",     "⚽", 0xFFE65100),
        Category("c5", "Juguetes",     "🎮", 0xFF6A1B9A),
        Category("c6", "Alimentos",    "🍎", 0xFFC62828),
    )

    // ── Products ─────────────────────────────────────────────────────────────
    private val _products = mutableListOf(
        Product("p1",  "iPhone 15 Pro",        "El smartphone más avanzado de Apple con chip A17.",                   4999.0, "https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=400", "Electrónica", 15, 4.8f, 320, true, 10),
        Product("p2",  "Samsung Galaxy S24",   "Pantalla Dynamic AMOLED 2X, cámara IA de última generación.",         3799.0, "https://images.unsplash.com/photo-1610945415295-d9bbf067e59c?w=400", "Electrónica", 22, 4.7f, 285),
        Product("p3",  "MacBook Air M3",       "Ultra-delgada con chip M3 y batería de todo el día.",                 8499.0, "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400", "Electrónica", 8,  4.9f, 150, true, 5),
        Product("p4",  "Sony WH-1000XM5",      "Auriculares inalámbricos con cancelación de ruido premium.",           1299.0, "https://images.unsplash.com/photo-1546435770-a3e426bf472b?w=400", "Electrónica", 40, 4.8f, 490, true, 15),
        Product("p5",  "iPad Pro 12.9",        "La tablet más potente del mundo con pantalla Liquid Retina XDR.",     6999.0, "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=400", "Electrónica", 12, 4.7f, 210),
        Product("p6",  "Zapatillas Nike Air",  "Comodidad y estilo en cada paso. Diseño moderno Air Max.",              599.0, "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400", "Ropa",        50, 4.6f, 830, true, 20),
        Product("p7",  "Camiseta Deportiva",   "Tejido técnico transpirable. Ideal para entrenamiento intenso.",        149.0, "https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=400", "Ropa",        100,4.4f, 210),
        Product("p8",  "Chaqueta de Cuero",    "Elegante chaqueta de cuero genuino. Estilo urbano clásico.",           899.0, "https://images.unsplash.com/photo-1551028719-00167b16eac5?w=400", "Ropa",        30, 4.5f, 145, true, 10),
        Product("p9",  "Sofá Modular 3P",      "Confort máximo con diseño escandinavo. Tapizado anti-manchas.",        2999.0, "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=400", "Hogar",       5,  4.6f, 89),
        Product("p10", "Lámpara LED Smart",    "Control por voz y app. 16 millones de colores RGB.",                   349.0, "https://images.unsplash.com/photo-1524484485831-a92ffc0de03f?w=400", "Hogar",       75, 4.3f, 320, true, 25),
        Product("p11", "Balón de Fútbol",      "Balón oficial de competencia. Material PU premium resistente.",          129.0, "https://images.unsplash.com/photo-1614632537197-38a17061c2bd?w=400", "Deportes",    60, 4.5f, 180),
        Product("p12", "Consola PlayStation 5","La siguiente generación del juego. Ray tracing y 4K nativo.",           3499.0, "https://images.unsplash.com/photo-1607853202273-797f1c22a38e?w=400", "Juguetes",    7,  4.9f, 650, true, 8),
        Product("p13", "Cesta de Frutas",      "Selección premium de frutas tropicales. 100% orgánicas.",                89.0, "https://images.unsplash.com/photo-1619566636858-adf3ef46400b?w=400", "Alimentos",   200,4.7f, 95),
        Product("p14", "Cafetera Espresso",    "Presión de 15 bares. Prepara café de barista en casa.",                 799.0, "https://images.unsplash.com/photo-1517668808822-9ebb02f2a0e6?w=400", "Hogar",       25, 4.6f, 270, true, 12),
        Product("p15", "Reloj Smartwatch",     "GPS integrado, monitor cardíaco y más de 100 modos deportivos.",        1499.0, "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=400", "Electrónica", 35, 4.5f, 420),
    )

    fun getProducts(category: String? = null, query: String? = null): List<Product> {
        var list = _products.toList()
        if (!category.isNullOrBlank()) list = list.filter { it.category == category }
        if (!query.isNullOrBlank()) list = list.filter {
            it.name.contains(query, ignoreCase = true) ||
            it.description.contains(query, ignoreCase = true)
        }
        return list
    }

    fun getProductById(id: String): Product? = _products.find { it.id == id }

    fun getFeaturedProducts(): List<Product> = _products.filter { it.isOnSale }.take(6)

    fun updateProductStock(productId: String, newStock: Int) {
        val idx = _products.indexOfFirst { it.id == productId }
        if (idx >= 0) _products[idx] = _products[idx].copy(stock = newStock)
    }

    // ── Orders ───────────────────────────────────────────────────────────────
    private val _orders = mutableListOf(
        Order("o1", "Carlos Mendoza", "Av. Arequipa 1234, Lima",     "987654321",
            listOf(CartItem(_products[0], 1), CartItem(_products[3], 2)),
            _products[0].price + _products[3].price * 2,
            OrderStatus.EN_CAMINO, null, -12.0464, -77.0428, "Dejar en portería"
        ),
        Order("o2", "Sofía Torres",   "Jr. Huallaga 567, Lima",      "976543210",
            listOf(CartItem(_products[5], 2)),
            _products[5].price * 2,
            OrderStatus.PENDIENTE, null, -12.0531, -77.0282, "Llamar al llegar"
        ),
        Order("o3", "Diego Ramírez",  "Calle Las Flores 890, Lima",  "965432109",
            listOf(CartItem(_products[11], 1)),
            _products[11].price,
            OrderStatus.ENTREGADO, "delivery_photo_o3.jpg", -12.0700, -77.0550
        ),
        Order("o4", "Valentina Cruz", "Av. Universitaria 234, Lima", "954321098",
            listOf(CartItem(_products[8], 1), CartItem(_products[9], 3)),
            _products[8].price + _products[9].price * 3,
            OrderStatus.PENDIENTE, null, -12.0350, -77.0650, "Edificio rojo, piso 5"
        ),
        Order("o5", "Miguel Ángel",   "Jr. Cusco 111, Lima",         "943210987",
            listOf(CartItem(_products[1], 1)),
            _products[1].price,
            OrderStatus.EN_CAMINO, null, -12.0800, -77.0200
        ),
    )

    fun getOrders(): List<Order> = _orders.toList()

    fun updateOrderStatus(orderId: String, status: OrderStatus, photoPath: String? = null) {
        val idx = _orders.indexOfFirst { it.id == orderId }
        if (idx >= 0) {
            _orders[idx] = _orders[idx].copy(
                status = status,
                photoPath = photoPath ?: _orders[idx].photoPath
            )
        }
    }
}
