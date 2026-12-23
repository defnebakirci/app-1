package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: String,
    val quantity: Int,
    val addedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val productId: String,
    val savedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val orderCode: String,
    val createdAt: Long,
    val customerName: String,
    val phone: String,
    val city: String,
    val district: String,
    val address: String,
    val invoiceType: String,
    val paymentMethod: String,
    val note: String,
    val promoCode: String,
    val subtotalTry: Double,
    val discountTry: Double,
    val shippingTry: Double,
    val totalTry: Double,
    val totalAreaSqm: Double,
    val status: String,
)

@Entity(
    tableName = "order_items",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("orderId")],
)
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val orderId: Long,
    val productId: String,
    val sku: String,
    val productName: String,
    val dimensionLabel: String,
    val unitPriceTry: Double,
    val quantity: Int,
    val lineTotalTry: Double,
)
