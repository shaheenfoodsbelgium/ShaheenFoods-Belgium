package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val phone: String,
    val businessName: String,
    val vatNumber: String,
    val address: String,
    val accessCodeEntered: String,
    val hasPriceAccess: Boolean = false,
    val isAdmin: Boolean = false
) : Serializable

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String,
    val sku: String,
    val barcode: String,
    val description: String,
    val price: Double, // Wholesale selling price
    val cost: Double,  // Wholesale purchasing/import cost
    val stockQuantity: Int,
    val imageUrl: String, // Resource name or illustration key
    val unit: String      // e.g. "20kg Bag", "Carton of 12"
) : Serializable {
    val profitAmount: Double
        get() = price - cost

    val profitMarginPercent: Double
        get() = if (price > 0) (profitAmount / price) * 100.0 else 0.0
}

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val customerName: String,
    val customerBusinessName: String,
    val orderDate: Long,
    val status: String,       // "Pending", "Processing", "Shipped", "Delivered"
    val paymentMethod: String, // "Bank Transfer", "Cash on Delivery"
    val paymentStatus: String, // "Unpaid", "Paid"
    val totalAmount: Double,
    val invoiceNumber: String,
    val deliveryNoteNumber: String
) : Serializable

@Entity(tableName = "order_items")
data class OrderItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderId: Int,
    val productId: Int,
    val productName: String,
    val price: Double,
    val quantity: Int,
    val sku: String
) : Serializable
