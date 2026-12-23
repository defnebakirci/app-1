package com.example.data

import com.example.data.catalog.GulerCatalog
import com.example.data.local.CartItemEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.OrderEntity
import com.example.data.local.OrderItemEntity
import com.example.data.local.OrderWithItems
import com.example.data.local.ShopDao
import com.example.data.model.CartItemUi
import com.example.data.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class ShopRepository(private val dao: ShopDao) {

    val allProducts: List<Product> = GulerCatalog.allProducts

    val cartItems: Flow<List<CartItemUi>> = dao.observeCartItems().map { entities ->
        entities.mapNotNull { entity ->
            GulerCatalog.findById(entity.productId)?.let { product ->
                CartItemUi(product = product, quantity = entity.quantity)
            }
        }
    }

    val favoriteIds: Flow<Set<String>> = dao.observeFavoriteIds().map { it.toSet() }

    val orders: Flow<List<OrderWithItems>> = dao.observeOrdersWithItems()

    suspend fun addToCart(productId: String, amount: Int = 1) {
        val safeAmount = amount.coerceAtLeast(1)
        val existing = dao.getCartItem(productId)
        val newQuantity = ((existing?.quantity ?: 0) + safeAmount).coerceAtMost(999)
        dao.upsertCartItem(
            CartItemEntity(
                productId = productId,
                quantity = newQuantity,
                addedAt = existing?.addedAt ?: System.currentTimeMillis(),
            )
        )
    }

    suspend fun setCartQuantity(productId: String, quantity: Int) {
        if (quantity <= 0) {
            dao.deleteCartItem(productId)
        } else {
            val existing = dao.getCartItem(productId)
            dao.upsertCartItem(
                CartItemEntity(
                    productId = productId,
                    quantity = quantity.coerceAtMost(999),
                    addedAt = existing?.addedAt ?: System.currentTimeMillis(),
                )
            )
        }
    }

    suspend fun removeFromCart(productId: String) {
        dao.deleteCartItem(productId)
    }

    suspend fun clearCart() {
        dao.clearCart()
    }

    suspend fun toggleFavorite(productId: String) {
        if (dao.isFavorite(productId) > 0) {
            dao.deleteFavorite(productId)
        } else {
            dao.insertFavorite(FavoriteEntity(productId = productId))
        }
    }

    suspend fun placeOrder(
        items: List<CartItemUi>,
        customerName: String,
        phone: String,
        city: String,
        district: String,
        address: String,
        invoiceType: String,
        paymentMethod: String,
        note: String,
        promoCode: String,
        subtotalTry: Double,
        discountTry: Double,
        shippingTry: Double,
        totalTry: Double,
        totalAreaSqm: Double,
    ): OrderWithItems {
        val now = System.currentTimeMillis()
        val yearStr = SimpleDateFormat("yyyy", Locale.getDefault()).format(Date(now))
        val randomSuffix = Random.nextInt(1000, 9999)
        val orderCode = "GY-$yearStr-$randomSuffix"
        val status = if (paymentMethod == "Kurumsal Teklif") "Teklif Talebi" else "Sipariş Alındı"

        val orderEntity = OrderEntity(
            orderCode = orderCode,
            createdAt = now,
            customerName = customerName.trim(),
            phone = phone.trim(),
            city = city.trim(),
            district = district.trim(),
            address = address.trim(),
            invoiceType = invoiceType,
            paymentMethod = paymentMethod,
            note = note.trim(),
            promoCode = promoCode.trim(),
            subtotalTry = subtotalTry,
            discountTry = discountTry,
            shippingTry = shippingTry,
            totalTry = totalTry,
            totalAreaSqm = totalAreaSqm,
            status = status,
        )

        val orderItems = items.map { item ->
            OrderItemEntity(
                orderId = 0L,
                productId = item.product.id,
                sku = item.product.sku,
                productName = item.product.name,
                dimensionLabel = item.product.dimensionLabel,
                unitPriceTry = item.product.unitPriceTry,
                quantity = item.quantity,
                lineTotalTry = item.lineTotalTry,
            )
        }

        val orderId = dao.createOrderTransaction(orderEntity, orderItems)
        return OrderWithItems(
            order = orderEntity.copy(id = orderId),
            items = orderItems.map { it.copy(orderId = orderId) },
        )
    }
}
