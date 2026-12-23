package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ShopRepository
import com.example.data.catalog.GulerCatalog
import com.example.data.local.GulerDatabase
import com.example.data.local.OrderWithItems
import com.example.data.model.CartItemUi
import com.example.data.model.Product
import com.example.data.model.ProductCategory
import com.example.data.model.SortOption
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CartSummary(
    val items: List<CartItemUi> = emptyList(),
    val totalItemCount: Int = 0,
    val totalAreaSqm: Double = 0.0,
    val subtotalTry: Double = 0.0,
    val appliedPromoCode: String = "",
    val discountTry: Double = 0.0,
    val shippingTry: Double = 0.0,
    val grandTotalTry: Double = 0.0,
    val remainingForFreeShippingTry: Double = GulerCatalog.FREE_SHIPPING_THRESHOLD_TRY,
)

class ShopViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ShopRepository =
        ShopRepository(GulerDatabase.getInstance(application).shopDao())

    val allProducts: List<Product> = repository.allProducts

    // Filters
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<ProductCategory?>(null)
    val selectedCategory: StateFlow<ProductCategory?> = _selectedCategory.asStateFlow()

    private val _selectedSort = MutableStateFlow(SortOption.RECOMMENDED)
    val selectedSort: StateFlow<SortOption> = _selectedSort.asStateFlow()

    // Promo
    private val _appliedPromo = MutableStateFlow("")
    val appliedPromo: StateFlow<String> = _appliedPromo.asStateFlow()

    // Last placed order for confirmation view
    private val _lastPlacedOrder = MutableStateFlow<OrderWithItems?>(null)
    val lastPlacedOrder: StateFlow<OrderWithItems?> = _lastPlacedOrder.asStateFlow()

    // Events
    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val favoriteIds: StateFlow<Set<String>> = repository.favoriteIds.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptySet(),
    )

    val favoriteProducts: StateFlow<List<Product>> = favoriteIds.combine(
        MutableStateFlow(allProducts)
    ) { ids, products ->
        products.filter { it.id in ids }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val filteredProducts: StateFlow<List<Product>> = combine(
        _searchQuery,
        _selectedCategory,
        _selectedSort,
    ) { query, category, sort ->
        val trimmed = query.trim().lowercase()
        val filtered = allProducts.filter { product ->
            val matchesCategory = category == null || product.category == category
            val matchesQuery = trimmed.isEmpty() ||
                product.name.lowercase().contains(trimmed) ||
                product.shortName.lowercase().contains(trimmed) ||
                product.sku.lowercase().contains(trimmed) ||
                product.category.title.lowercase().contains(trimmed) ||
                product.dimensionLabel.lowercase().contains(trimmed)
            matchesCategory && matchesQuery
        }
        when (sort) {
            SortOption.RECOMMENDED -> filtered.sortedByDescending { it.isFeatured }
            SortOption.PRICE_ASC -> filtered.sortedBy { it.unitPriceTry }
            SortOption.PRICE_DESC -> filtered.sortedByDescending { it.unitPriceTry }
            SortOption.NAME_ASC -> filtered.sortedBy { it.name.lowercase() }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = allProducts.sortedByDescending { it.isFeatured },
    )

    val cartSummary: StateFlow<CartSummary> = combine(
        repository.cartItems,
        _appliedPromo,
    ) { items, promo ->
        val count = items.sumOf { it.quantity }
        val area = items.sumOf { it.totalAreaSqm }
        val subtotal = items.sumOf { it.lineTotalTry }
        val discount = if (promo.equals(GulerCatalog.PROMO_CODE_DEMO, ignoreCase = true) && subtotal > 0) {
            subtotal * GulerCatalog.PROMO_DISCOUNT_RATE
        } else {
            0.0
        }
        val discountedSubtotal = (subtotal - discount).coerceAtLeast(0.0)
        val shipping = when {
            items.isEmpty() -> 0.0
            discountedSubtotal >= GulerCatalog.FREE_SHIPPING_THRESHOLD_TRY -> 0.0
            else -> GulerCatalog.STANDARD_SHIPPING_TRY
        }
        val remaining = (GulerCatalog.FREE_SHIPPING_THRESHOLD_TRY - discountedSubtotal).coerceAtLeast(0.0)
        CartSummary(
            items = items,
            totalItemCount = count,
            totalAreaSqm = area,
            subtotalTry = subtotal,
            appliedPromoCode = if (discount > 0) GulerCatalog.PROMO_CODE_DEMO else "",
            discountTry = discount,
            shippingTry = shipping,
            grandTotalTry = discountedSubtotal + shipping,
            remainingForFreeShippingTry = remaining,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CartSummary(),
    )

    val orders: StateFlow<List<OrderWithItems>> = repository.orders.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: ProductCategory?) {
        _selectedCategory.value = category
    }

    fun selectSort(sort: SortOption) {
        _selectedSort.value = sort
    }

    fun clearFilters() {
        _searchQuery.value = ""
        _selectedCategory.value = null
        _selectedSort.value = SortOption.RECOMMENDED
    }

    fun addToCart(product: Product, amount: Int = 1) {
        viewModelScope.launch {
            repository.addToCart(product.id, amount)
            val label = if (amount > 1) "$amount adet ${product.shortName}" else product.shortName
            _snackbarEvents.tryEmit("$label sepete eklendi")
        }
    }

    fun updateCartQuantity(productId: String, newQuantity: Int) {
        viewModelScope.launch {
            repository.setCartQuantity(productId, newQuantity)
        }
    }

    fun removeFromCart(productId: String) {
        viewModelScope.launch {
            repository.removeFromCart(productId)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
            _appliedPromo.value = ""
        }
    }

    fun toggleFavorite(productId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(productId)
        }
    }

    fun applyPromoCode(rawCode: String): Boolean {
        val code = rawCode.trim().uppercase()
        return if (code == GulerCatalog.PROMO_CODE_DEMO) {
            _appliedPromo.value = code
            _snackbarEvents.tryEmit("%10 katalog indirimi uygulandı")
            true
        } else {
            false
        }
    }

    fun removePromoCode() {
        _appliedPromo.value = ""
    }

    fun findProductById(productId: String): Product? = GulerCatalog.findById(productId)

    fun submitOrder(
        customerName: String,
        phone: String,
        city: String,
        district: String,
        address: String,
        invoiceType: String,
        paymentMethod: String,
        note: String,
        onComplete: () -> Unit,
    ) {
        val summary = cartSummary.value
        if (summary.items.isEmpty()) return
        viewModelScope.launch {
            val placed = repository.placeOrder(
                items = summary.items,
                customerName = customerName,
                phone = phone,
                city = city,
                district = district,
                address = address,
                invoiceType = invoiceType,
                paymentMethod = paymentMethod,
                note = note,
                promoCode = summary.appliedPromoCode,
                subtotalTry = summary.subtotalTry,
                discountTry = summary.discountTry,
                shippingTry = summary.shippingTry,
                totalTry = summary.grandTotalTry,
                totalAreaSqm = summary.totalAreaSqm,
            )
            _appliedPromo.value = ""
            _lastPlacedOrder.value = placed
            onComplete()
        }
    }

    fun clearLastPlacedOrder() {
        _lastPlacedOrder.value = null
    }
}
