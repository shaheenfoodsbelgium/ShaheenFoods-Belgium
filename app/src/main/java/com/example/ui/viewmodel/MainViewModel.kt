package com.example.ui.viewmodel

import android.app.Application
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.Serializable
import java.util.*

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    val repository = Repository(database)

    // Current app screens
    enum class Screen {
        Register,
        Login,
        Catalog,
        ProductDetail,
        Cart,
        PastOrders,
        AdminDashboard,
        InvoiceNoteViewer
    }

    var currentScreen by mutableStateOf(Screen.Register)
    var previousScreen by mutableStateOf(Screen.Register)

    // Current App Language
    var currentLanguage by mutableStateOf(com.example.ui.AppLanguage.English)

    // Logged in User state
    var currentUserState = MutableStateFlow<User?>(null)
    val currentUser = currentUserState.asStateFlow()

    // B2B Pre-approved Wholesale Price Access Code
    val VALID_ACCESS_CODE = "SHAHEEN-B2B"

    // App state flows from Room
    val products = repository.allProducts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val orders = repository.allOrders.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Local lists
    val lowStockAlerts = mutableStateListOf<LowStockAlert>()
    
    // Barcode scanner simulator input
    var barcodeInput by mutableStateOf("")

    // Selected product for detailing and zoom
    var selectedProduct by mutableStateOf<Product?>(null)

    // Selected order for Invoices and Delivery Note
    var selectedOrder by mutableStateOf<Order?>(null)
    var selectedOrderItems = mutableStateListOf<OrderItem>()

    // Cart state (product_id to quantity)
    val cartItems = mutableStateListOf<CartEntry>()

    // Filter properties
    var searchQuery by mutableStateOf("")
    var selectedCategory by mutableStateOf("All")

    // Stats calculated dynamically
    val inventoryMetrics = products.map { list ->
        val totalItems = list.size
        var totalValuation = 0.0
        var totalCostBasis = 0.0
        
        for (p in list) {
            totalValuation += p.price * p.stockQuantity
            totalCostBasis += p.cost * p.stockQuantity
        }
        val totalPotentialProfit = totalValuation - totalCostBasis
        val avgMargin = if (totalValuation > 0) (totalPotentialProfit / totalValuation) * 100.0 else 0.0
        
        InventoryStats(
            totalCount = totalItems,
            totalValuation = totalValuation,
            totalCostBasis = totalCostBasis,
            potentialProfit = totalPotentialProfit,
            averageMarginPercent = avgMargin
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), InventoryStats())

    init {
        viewModelScope.launch {
            repository.prePopulateIfEmpty()
            checkLowStockAlerts()
        }
    }

    fun navigateTo(screen: Screen) {
        previousScreen = currentScreen
        currentScreen = screen
    }

    // Checking stock levels to send low stock notification alerts
    fun checkLowStockAlerts() {
        viewModelScope.launch {
            products.collectLatest { list ->
                lowStockAlerts.clear()
                for (p in list) {
                    if (p.stockQuantity <= 5) {
                        lowStockAlerts.add(
                            LowStockAlert(
                                id = p.id,
                                productName = p.name,
                                currentStock = p.stockQuantity,
                                sku = p.sku
                            )
                        )
                    }
                }
            }
        }
    }

    // SignUp
    fun signUp(
        name: String,
        email: String,
        phone: String,
        businessName: String,
        vatNumber: String,
        address: String,
        accessCode: String,
        isAdmin: Boolean = false,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        viewModelScope.launch {
            if (name.isBlank() || email.isBlank() || phone.isBlank() || businessName.isBlank()) {
                onFailure("Please fill in all mandatory fields.")
                return@launch
            }
            val existing = repository.getUserByEmail(email)
            if (existing != null) {
                onFailure("Account with this email already exists.")
                return@launch
            }

            val hasAccess = accessCode.trim().equals(VALID_ACCESS_CODE, ignoreCase = true) || isAdmin

            val newUser = User(
                name = name,
                email = email,
                phone = phone,
                businessName = businessName,
                vatNumber = vatNumber,
                address = address,
                accessCodeEntered = accessCode,
                hasPriceAccess = hasAccess,
                isAdmin = isAdmin
            )

            val newId = repository.insertUser(newUser)
            currentUserState.value = newUser.copy(id = newId.toInt())
            onSuccess()
            navigateTo(Screen.Catalog)
        }
    }

    // Login
    fun login(email: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        viewModelScope.launch {
            if (email.isBlank()) {
                onFailure("Please enter your registered email.")
                return@launch
            }
            val user = repository.getUserByEmail(email)
            if (user != null) {
                currentUserState.value = user
                onSuccess()
                navigateTo(Screen.Catalog)
            } else {
                onFailure("Email not found. Please sign up first.")
            }
        }
    }

    // Logout
    fun logout() {
        currentUserState.value = null
        cartItems.clear()
        navigateTo(Screen.Login)
    }

    // Unlock prices after sign up (if they entered code later)
    fun unlockPriceAccess(code: String, onSuccess: () -> Unit, onFailure: () -> Unit) {
        val user = currentUser.value ?: return
        if (code.trim().equals(VALID_ACCESS_CODE, ignoreCase = true)) {
            viewModelScope.launch {
                val updated = user.copy(hasPriceAccess = true, accessCodeEntered = code)
                repository.updateUser(updated)
                currentUserState.value = updated
                onSuccess()
            }
        } else {
            onFailure()
        }
    }

    // Cart Management
    fun addToCart(product: Product, quantity: Int = 1) {
        val entry = cartItems.find { it.product.id == product.id }
        if (entry != null) {
            val newQty = entry.quantity + quantity
            if (newQty <= product.stockQuantity) {
                cartItems.remove(entry)
                cartItems.add(CartEntry(product, newQty))
            } else {
                // Cant add more than stock
                Toast.makeText(getApplication(), "Cannot add more than available stock limit (${product.stockQuantity})", Toast.LENGTH_SHORT).show()
            }
        } else {
            if (quantity <= product.stockQuantity) {
                cartItems.add(CartEntry(product, quantity))
            } else {
                Toast.makeText(getApplication(), "Only ${product.stockQuantity} items in stock", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun updateCartQuantity(product: Product, newQuantity: Int) {
        val entry = cartItems.find { it.product.id == product.id } ?: return
        if (newQuantity <= 0) {
            cartItems.remove(entry)
        } else if (newQuantity <= product.stockQuantity) {
            cartItems.remove(entry)
            cartItems.add(CartEntry(product, newQuantity))
        } else {
            Toast.makeText(getApplication(), "Cannot exceed available stock limit (${product.stockQuantity})", Toast.LENGTH_SHORT).show()
        }
    }

    fun removeFromCart(product: Product) {
        cartItems.removeAll { it.product.id == product.id }
    }

    // Order Checkout
    fun checkout(paymentMethod: String, onSuccess: () -> Unit) {
        val user = currentUser.value ?: return
        if (cartItems.isEmpty()) return

        viewModelScope.launch {
            val total = cartItems.sumOf { it.product.price * it.quantity }
            val orderNumber = (100000..999999).random()
            
            val newOrder = Order(
                userId = user.id,
                customerName = user.name,
                customerBusinessName = user.businessName,
                orderDate = System.currentTimeMillis(),
                status = "Pending",
                paymentMethod = paymentMethod,
                paymentStatus = "Unpaid",
                totalAmount = total,
                invoiceNumber = "INV-2026-$orderNumber",
                deliveryNoteNumber = "DN-2026-$orderNumber"
            )

            val itemsToCreate = cartItems.map {
                OrderItem(
                    orderId = 0, // Auto-configured in Repository
                    productId = it.product.id,
                    productName = it.product.name,
                    price = it.product.price,
                    quantity = it.quantity,
                    sku = it.product.sku
                )
            }

            repository.createOrder(newOrder, itemsToCreate)
            cartItems.clear()
            onSuccess()
            navigateTo(Screen.PastOrders)
        }
    }

    // View Order Details
    fun viewOrderInvoiceNote(order: Order) {
        selectedOrder = order
        selectedOrderItems.clear()
        viewModelScope.launch {
            repository.getOrderItems(order.id).collectLatest { list ->
                selectedOrderItems.clear()
                selectedOrderItems.addAll(list)
            }
        }
        navigateTo(Screen.InvoiceNoteViewer)
    }

    // Manage Catalogue (Admin)
    fun addOrUpdateProduct(
        id: Int = 0,
        name: String,
        category: String,
        sku: String,
        barcode: String,
        description: String,
        price: Double,
        cost: Double,
        stock: Int,
        unit: String,
        imageKey: String,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            val newProduct = Product(
                id = id,
                name = name,
                category = category,
                sku = sku,
                barcode = barcode,
                description = description,
                price = price,
                cost = cost,
                stockQuantity = stock,
                imageUrl = imageKey.ifBlank() { "ic_default" },
                unit = unit
            )
            if (id == 0) {
                repository.insertProduct(newProduct)
            } else {
                repository.updateProduct(newProduct)
            }
            checkLowStockAlerts()
            onComplete()
        }
    }

    fun deleteCatalogProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
            checkLowStockAlerts()
        }
    }

    // Simulating scanning barcode
    fun handleBarcodeScannerSubmit(code: String, onFound: (Product) -> Unit, onNotFound: () -> Unit) {
        viewModelScope.launch {
            val p = repository.getProductByBarcode(code.trim())
            if (p != null) {
                selectedProduct = p
                onFound(p)
            } else {
                onNotFound()
            }
        }
    }

    // Send Automated Billing Reminder Emails to Customers
    fun sendEmailReminder(order: Order, customerEmail: String) {
        // Mock email remit dispatch
        Toast.makeText(
            getApplication(),
            "Automated payment email reminder successfully sent to $customerEmail for invoice ${order.invoiceNumber}!",
            Toast.LENGTH_LONG
        ).show()
    }
}

// Data structures
data class CartEntry(val product: Product, val quantity: Int) : Serializable

data class LowStockAlert(
    val id: Int,
    val productName: String,
    val currentStock: Int,
    val sku: String
)

data class InventoryStats(
    val totalCount: Int = 0,
    val totalValuation: Double = 0.0,
    val totalCostBasis: Double = 0.0,
    val potentialProfit: Double = 0.0,
    val averageMarginPercent: Double = 0.0
)
