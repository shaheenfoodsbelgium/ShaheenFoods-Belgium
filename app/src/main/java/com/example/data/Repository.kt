package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.util.Calendar

class Repository(private val db: AppDatabase) {
    private val userDao = db.userDao()
    private val productDao = db.productDao()
    private val orderDao = db.orderDao()
    private val orderItemDao = db.orderItemDao()

    // Users
    fun getUserById(id: Int): Flow<User?> = userDao.getUserById(id)
    suspend fun getUserByEmail(email: String): User? = withContext(Dispatchers.IO) {
        userDao.getUserByEmail(email)
    }
    suspend fun insertUser(user: User): Long = withContext(Dispatchers.IO) {
        userDao.insertUser(user)
    }
    suspend fun updateUser(user: User) = withContext(Dispatchers.IO) {
        userDao.updateUser(user)
    }
    val allUsers: Flow<List<User>> = userDao.getAllUsers()

    // Products
    val allProducts: Flow<List<Product>> = productDao.getAllProducts()
    fun getProductById(id: Int): Flow<Product?> = productDao.getProductById(id)
    suspend fun getProductByBarcode(barcode: String): Product? = withContext(Dispatchers.IO) {
        productDao.getProductByBarcode(barcode)
    }
    suspend fun insertProduct(product: Product): Long = withContext(Dispatchers.IO) {
        productDao.insertProduct(product)
    }
    suspend fun updateProduct(product: Product) = withContext(Dispatchers.IO) {
        productDao.updateProduct(product)
    }
    suspend fun deleteProduct(product: Product) = withContext(Dispatchers.IO) {
        productDao.deleteProduct(product)
    }
    suspend fun updateStock(id: Int, stock: Int) = withContext(Dispatchers.IO) {
        productDao.updateStock(id, stock)
    }

    // Orders
    val allOrders: Flow<List<Order>> = orderDao.getAllOrders()
    fun getOrdersByUserId(userId: Int): Flow<List<Order>> = orderDao.getOrdersByUserId(userId)
    fun getOrderById(id: Int): Flow<Order?> = orderDao.getOrderById(id)
    fun getOrderItems(orderId: Int): Flow<List<OrderItem>> = orderItemDao.getItemsForOrder(orderId)
    val allOrderItems: Flow<List<OrderItem>> = orderItemDao.getAllOrderItems()

    suspend fun createOrder(order: Order, items: List<OrderItem>): Long = withContext(Dispatchers.IO) {
        val orderId = orderDao.insertOrder(order).toInt()
        val updatedItems = items.map { it.copy(orderId = orderId) }
        orderItemDao.insertOrderItems(updatedItems)
        
        // Decrement stock for products
        for (item in updatedItems) {
            val product = productDao.getProductById(item.productId).first()
            if (product != null) {
                val newStock = (product.stockQuantity - item.quantity).coerceAtLeast(0)
                productDao.updateStock(product.id, newStock)
            }
        }
        orderId.toLong()
    }

    suspend fun updateOrderStatus(id: Int, status: String) = withContext(Dispatchers.IO) {
        orderDao.updateOrderStatus(id, status)
    }

    suspend fun updatePaymentStatus(id: Int, paymentStatus: String) = withContext(Dispatchers.IO) {
        orderDao.updatePaymentStatus(id, paymentStatus)
    }

    suspend fun prePopulateIfEmpty() = withContext(Dispatchers.IO) {
        val existingProducts = productDao.getAllProducts().first()
        if (existingProducts.isEmpty()) {
            val defaultProducts = listOf(
                Product(
                    name = "Premium Basmati Rice",
                    category = "Basmati Rice",
                    sku = "SF-BR-SH-10",
                    barcode = "5400012345671",
                    description = "Ultra-premium Kernel Basmati rice. Aged for 12 months for exceptional aroma, dry cooking qualities, and long fluffy grains.",
                    price = 19.50,
                    cost = 12.00,
                    stockQuantity = 120,
                    imageUrl = "ic_rice",
                    unit = "10kg Bag"
                ),
                Product(
                    name = "Golden Sella Basmati Rice",
                    category = "Basmati Rice",
                    sku = "SF-SR-SH-20",
                    barcode = "5400012345672",
                    description = "Shaheen Gold Sella XXL Extra Long Grain parboiled rice. Ideal for massive catering portions and biryani.",
                    price = 34.00,
                    cost = 22.50,
                    stockQuantity = 4, // Set low to trigger low-stock push notification alert!
                    imageUrl = "ic_sella",
                    unit = "20kg Bag"
                ),
                Product(
                    name = "Kashmiri Chili Powder",
                    category = "Spices & Herbs",
                    sku = "SF-SP-CH-01",
                    barcode = "5400012345673",
                    description = "Vibrant deep-red, low-heat ground chili powder. Sourced directly from farms, sun-dried, and moisture-controlled.",
                    price = 8.50,
                    cost = 5.10,
                    stockQuantity = 180,
                    imageUrl = "ic_chili",
                    unit = "1kg Pack"
                ),
                Product(
                    name = "Rich Curcumin Turmeric Ground",
                    category = "Spices & Herbs",
                    sku = "SF-SP-TM-02",
                    barcode = "5400012345674",
                    description = "High curcumin ground turmeric root. Cleaned, dried under hygenic shade, and milled into a fine golden dust.",
                    price = 7.20,
                    cost = 4.00,
                    stockQuantity = 8, // Near low-stock!
                    imageUrl = "ic_turmeric",
                    unit = "1kg Pack"
                ),
                Product(
                    name = "Premium Jumbo Medjool Dates",
                    category = "Premium Dates",
                    sku = "SF-DT-MJ-05",
                    barcode = "5400012345675",
                    description = "Delectable, large, and pillowy jumbo Medjool dates with natural caramel sweetness, premium select grade.",
                    price = 29.90,
                    cost = 18.00,
                    stockQuantity = 85,
                    imageUrl = "ic_dates",
                    unit = "5kg Box"
                ),
                Product(
                    name = "Extra Virgin Olive Oil Can",
                    category = "Vegetable Oils",
                    sku = "SF-OL-EV-05",
                    barcode = "5400012345676",
                    description = "Cold pressed Greek premium extra virgin olive oil. Beautiful grassy peppery aroma, rich in antioxidants.",
                    price = 39.50,
                    cost = 27.00,
                    stockQuantity = 60,
                    imageUrl = "ic_olive_oil",
                    unit = "5L Metal Can"
                ),
                Product(
                    name = "A-Grade Split Red Lentils",
                    category = "Grains & Pulses",
                    sku = "SF-LN-RD-10",
                    barcode = "5400012345677",
                    description = "Crimson-colored split red lentils. Double polished and sorted to ensure zero stone particles and swift cooking.",
                    price = 14.50,
                    cost = 9.20,
                    stockQuantity = 200,
                    imageUrl = "ic_lentils",
                    unit = "10kg Bag"
                ),
                Product(
                    name = "Premium Large Kabuli Chickpeas",
                    category = "Grains & Pulses",
                    sku = "SF-CP-KB-15",
                    barcode = "5400012345678",
                    description = "Uniformly sorted large 8mm chickpeas. Perfectly hydrates for creamy hummus or hearty stews.",
                    price = 22.00,
                    cost = 14.00,
                    stockQuantity = 140,
                    imageUrl = "ic_chickpeas",
                    unit = "15kg Bag"
                )
            )

            for (p in defaultProducts) {
                productDao.insertProduct(p)
            }

            // Also seed a default admin account
            val adminUser = User(
                name = "Shaheen Admin",
                email = "admin@shaheenfoods.be",
                phone = "+32 460 12 34 56",
                businessName = "Shaheen Foods Head Office",
                vatNumber = "BE0123456789",
                address = "Kon. Astridlaan 222, 8200 Brugge, Belgium",
                accessCodeEntered = "SHAHEEN-B2B",
                hasPriceAccess = true,
                isAdmin = true
            )
            val customerUser = User(
                name = "Youssef Alimentation",
                email = "youssef@supermarket.be",
                phone = "+32 470 98 76 54",
                businessName = "Youssef Supermarket Antwerp",
                vatNumber = "BE0987654321",
                address = "Turnhoutsebaan 112, 2000 Antwerp",
                accessCodeEntered = "SHAHEEN-B2B",
                hasPriceAccess = true,
                isAdmin = false
            )

            val adminId = userDao.insertUser(adminUser).toInt()
            val customerId = userDao.insertUser(customerUser).toInt()

            // To construct meaningful historical charts, let's inject 3 months of simulated sales!
            // May 2026, April 2026, March 2026
            val cal = Calendar.getInstance()
            
            // --- MARCH ORDERS ---
            cal.add(Calendar.MONTH, -2)
            val marchOrder1 = Order(
                userId = customerId,
                customerName = "Youssef Alimentation",
                customerBusinessName = "Youssef Supermarket Antwerp",
                orderDate = cal.timeInMillis,
                status = "Delivered",
                paymentMethod = "Bank Transfer",
                paymentStatus = "Paid",
                totalAmount = 845.00,
                invoiceNumber = "INV-2026-101",
                deliveryNoteNumber = "DN-2026-101"
            )
            val m1Id = orderDao.insertOrder(marchOrder1).toInt()
            orderItemDao.insertOrderItem(OrderItem(orderId = m1Id, productId = 1, productName = "Premium Basmati Rice", price = 19.50, quantity = 20, sku = "SF-BR-SH-10"))
            orderItemDao.insertOrderItem(OrderItem(orderId = m1Id, productId = 5, productName = "Premium Jumbo Medjool Dates", price = 29.90, quantity = 10, sku = "SF-DT-MJ-05"))
            orderItemDao.insertOrderItem(OrderItem(orderId = m1Id, productId = 6, productName = "Extra Virgin Olive Oil Can", price = 39.50, quantity = 4, sku = "SF-OL-EV-05"))

            cal.add(Calendar.DAY_OF_YEAR, 3)
            val marchOrder2 = Order(
                userId = customerId,
                customerName = "Youssef Alimentation",
                customerBusinessName = "Youssef Supermarket Antwerp",
                orderDate = cal.timeInMillis,
                status = "Delivered",
                paymentMethod = "Cash on Delivery",
                paymentStatus = "Paid",
                totalAmount = 525.00,
                invoiceNumber = "INV-2026-102",
                deliveryNoteNumber = "DN-2026-102"
            )
            val m2Id = orderDao.insertOrder(marchOrder2).toInt()
            orderItemDao.insertOrderItem(OrderItem(orderId = m2Id, productId = 2, productName = "Golden Sella Basmati Rice", price = 34.00, quantity = 10, sku = "SF-SR-SH-20"))
            orderItemDao.insertOrderItem(OrderItem(orderId = m2Id, productId = 7, productName = "A-Grade Split Red Lentils", price = 14.50, quantity = 10, sku = "SF-LN-RD-10"))
            orderItemDao.insertOrderItem(OrderItem(orderId = m2Id, productId = 3, productName = "Kashmiri Chili Powder", price = 8.50, quantity = 5, sku = "SF-SP-CH-01"))

            // --- APRIL ORDERS ---
            cal.setTimeInMillis(System.currentTimeMillis())
            cal.add(Calendar.MONTH, -1)
            val aprilOrder1 = Order(
                userId = customerId,
                customerName = "Youssef Alimentation",
                customerBusinessName = "Youssef Supermarket Antwerp",
                orderDate = cal.timeInMillis,
                status = "Delivered",
                paymentMethod = "Bank Transfer",
                paymentStatus = "Paid",
                totalAmount = 1450.00,
                invoiceNumber = "INV-2026-103",
                deliveryNoteNumber = "DN-2026-103"
            )
            val a1Id = orderDao.insertOrder(aprilOrder1).toInt()
            orderItemDao.insertOrderItem(OrderItem(orderId = a1Id, productId = 1, productName = "Premium Basmati Rice", price = 19.50, quantity = 40, sku = "SF-BR-SH-10"))
            orderItemDao.insertOrderItem(OrderItem(orderId = a1Id, productId = 5, productName = "Premium Jumbo Medjool Dates", price = 29.90, quantity = 15, sku = "SF-DT-MJ-05"))
            orderItemDao.insertOrderItem(OrderItem(orderId = a1Id, productId = 6, productName = "Extra Virgin Olive Oil Can", price = 39.50, quantity = 5, sku = "SF-OL-EV-05"))

            // --- MAY ORDERS ---
            cal.setTimeInMillis(System.currentTimeMillis())
            cal.add(Calendar.DAY_OF_YEAR, -5)
            val mayOrder1 = Order(
                userId = customerId,
                customerName = "Youssef Alimentation",
                customerBusinessName = "Youssef Supermarket Antwerp",
                orderDate = cal.timeInMillis,
                status = "Delivered",
                paymentMethod = "Bank Transfer",
                paymentStatus = "Paid",
                totalAmount = 1890.00,
                invoiceNumber = "INV-2026-104",
                deliveryNoteNumber = "DN-2026-104"
            )
            val my1Id = orderDao.insertOrder(mayOrder1).toInt()
            orderItemDao.insertOrderItem(OrderItem(orderId = my1Id, productId = 1, productName = "Premium Basmati Rice", price = 19.50, quantity = 50, sku = "SF-BR-SH-10"))
            orderItemDao.insertOrderItem(OrderItem(orderId = my1Id, productId = 6, productName = "Extra Virgin Olive Oil Can", price = 39.50, quantity = 15, sku = "SF-OL-EV-05"))
            orderItemDao.insertOrderItem(OrderItem(orderId = my1Id, productId = 8, productName = "Premium Large Kabuli Chickpeas", price = 22.00, quantity = 15, sku = "SF-CP-KB-15"))

            cal.setTimeInMillis(System.currentTimeMillis())
            cal.add(Calendar.DAY_OF_YEAR, -1)
            val mayOrder2 = Order(
                userId = customerId,
                customerName = "Youssef Alimentation",
                customerBusinessName = "Youssef Supermarket Antwerp",
                orderDate = cal.timeInMillis,
                status = "Processing",
                paymentMethod = "Cash on Delivery",
                paymentStatus = "Unpaid",
                totalAmount = 450.00,
                invoiceNumber = "INV-2026-105",
                deliveryNoteNumber = "DN-2026-105"
            )
            val my2Id = orderDao.insertOrder(mayOrder2).toInt()
            orderItemDao.insertOrderItem(OrderItem(orderId = my2Id, productId = 3, productName = "Kashmiri Chili Powder", price = 8.50, quantity = 20, sku = "SF-SP-CH-01"))
            orderItemDao.insertOrderItem(OrderItem(orderId = my2Id, productId = 4, productName = "Rich Curcumin Turmeric Ground", price = 7.20, quantity = 20, sku = "SF-SP-TM-02"))
            orderItemDao.insertOrderItem(OrderItem(orderId = my2Id, productId = 7, productName = "A-Grade Split Red Lentils", price = 14.50, quantity = 10, sku = "SF-LN-RD-10"))
        }
    }
}
