package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.GulerCatalog
import com.example.data.model.CartItemUi
import com.example.data.model.Product
import com.example.ui.CartSummary
import com.example.ui.components.EmptyStateView
import com.example.ui.components.QuantityStepper
import com.example.ui.theme.GulerEmerald
import com.example.ui.theme.GulerGold
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MonoPriceStyle
import com.example.util.Formatters

@Composable
fun CartScreen(
    cartSummary: CartSummary,
    onUpdateQuantity: (String, Int) -> Unit,
    onRemoveItem: (String) -> Unit,
    onClearCart: () -> Unit,
    onApplyPromo: (String) -> Boolean,
    onRemovePromo: () -> Unit,
    onOpenProduct: (Product) -> Unit,
    onStartShopping: () -> Unit,
    onCheckout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var promoInput by remember { mutableStateOf("") }
    var promoError by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = "Sepetim",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = if (cartSummary.totalItemCount > 0) {
                        "${cartSummary.totalItemCount} panel · ${Formatters.formatArea(cartSummary.totalAreaSqm)}"
                    } else {
                        "Projenize ürün ekleyin"
                    },
                    style = MonoCodeStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (cartSummary.items.isNotEmpty()) {
                IconButton(
                    onClick = onClearCart,
                    modifier = Modifier.testTag("cart_clear_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = "Sepeti temizle",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        if (cartSummary.items.isEmpty()) {
            EmptyStateView(
                icon = Icons.Outlined.ShoppingBag,
                title = "Sepetiniz şu an boş",
                subtitle = "Katalogdaki tavan ve duvar panellerini inceleyerek projenizi oluşturabilirsiniz.",
                actionLabel = "Kataloğu İncele",
                onAction = onStartShopping,
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Free shipping progress bar
                item {
                    val progress = ((GulerCatalog.FREE_SHIPPING_THRESHOLD_TRY - cartSummary.remainingForFreeShippingTry) /
                        GulerCatalog.FREE_SHIPPING_THRESHOLD_TRY).toFloat().coerceIn(0f, 1f)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (cartSummary.remainingForFreeShippingTry == 0.0) {
                            GulerEmerald.copy(alpha = 0.10f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            1.dp,
                            if (cartSummary.remainingForFreeShippingTry == 0.0) {
                                GulerEmerald.copy(alpha = 0.35f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocalShipping,
                                    contentDescription = null,
                                    tint = if (cartSummary.remainingForFreeShippingTry == 0.0) GulerEmerald else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = if (cartSummary.remainingForFreeShippingTry == 0.0) {
                                        "Tebrikler! Ücretsiz kargo kazandınız."
                                    } else {
                                        "Ücretsiz kargo için ${Formatters.formatTry(cartSummary.remainingForFreeShippingTry)} kaldı"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (cartSummary.remainingForFreeShippingTry == 0.0) GulerEmerald else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (cartSummary.remainingForFreeShippingTry == 0.0) GulerEmerald else GulerGold,
                                trackColor = MaterialTheme.colorScheme.outlineVariant,
                            )
                        }
                    }
                }

                // Items
                items(cartSummary.items, key = { it.product.id }) { item ->
                    CartItemRow(
                        item = item,
                        onOpenProduct = { onOpenProduct(item.product) },
                        onDecrement = { onUpdateQuantity(item.product.id, item.quantity - 1) },
                        onIncrement = { onUpdateQuantity(item.product.id, item.quantity + 1) },
                        onRemove = { onRemoveItem(item.product.id) },
                    )
                }

                // Promo code card
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (cartSummary.appliedPromoCode.isNotEmpty()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "İndirim uygulandı: ${cartSummary.appliedPromoCode} (%10)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GulerEmerald,
                                    )
                                    IconButton(onClick = onRemovePromo) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "İndirimi kaldır",
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedTextField(
                                        value = promoInput,
                                        onValueChange = {
                                            promoInput = it
                                            promoError = false
                                        },
                                        placeholder = { Text("İndirim kodu (GULER10)") },
                                        isError = promoError,
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("promo_input"),
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            val ok = onApplyPromo(promoInput)
                                            promoError = !ok
                                            if (ok) promoInput = ""
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .height(52.dp)
                                            .testTag("promo_apply_button"),
                                    ) {
                                        Text("Uygula")
                                    }
                                }
                                if (promoError) {
                                    Text(
                                        text = "Geçersiz kod. Demo için GULER10 yazabilirsiniz.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                        }
                    }
                }

                // Order Summary
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SummaryRow("Ara Toplam", Formatters.formatTry(cartSummary.subtotalTry))
                            if (cartSummary.discountTry > 0) {
                                SummaryRow(
                                    "İndirim (%10)",
                                    "-${Formatters.formatTry(cartSummary.discountTry)}",
                                    valueColor = GulerEmerald,
                                )
                            }
                            SummaryRow(
                                "Toplam Alan",
                                Formatters.formatArea(cartSummary.totalAreaSqm),
                            )
                            SummaryRow(
                                "Kargo",
                                if (cartSummary.shippingTry == 0.0) "Ücretsiz" else Formatters.formatTry(cartSummary.shippingTry),
                                valueColor = if (cartSummary.shippingTry == 0.0) GulerEmerald else MaterialTheme.colorScheme.onSurface,
                            )
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 4.dp),
                                color = MaterialTheme.colorScheme.outlineVariant,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Genel Toplam",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = Formatters.formatTry(cartSummary.grandTotalTry),
                                    style = MonoPriceStyle.copy(fontSize = 20.sp),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(6.dp)) }
            }

            // Bottom Checkout CTA
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column {
                        Text(
                            text = "Toplam",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = Formatters.formatTry(cartSummary.grandTotalTry),
                            style = MonoPriceStyle.copy(fontSize = 18.sp),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Button(
                        onClick = onCheckout,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("cart_checkout_button"),
                    ) {
                        Text(
                            text = "Siparişi Tamamla",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItemUi,
    onOpenProduct: () -> Unit,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onRemove: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .clickable(onClick = onOpenProduct),
            ) {
                Image(
                    painter = painterResource(id = item.product.imageRes),
                    contentDescription = item.product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.product.shortName,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${item.product.sku} · ${item.product.dimensionLabel} · ${Formatters.formatArea(item.totalAreaSqm)}",
                            style = MonoCodeStyle.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.testTag("cart_remove_${item.product.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Ürünü sil",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    QuantityStepper(
                        quantity = item.quantity,
                        onDecrement = onDecrement,
                        onIncrement = onIncrement,
                        testTagPrefix = "cart_qty_${item.product.id}",
                    )
                    Text(
                        text = Formatters.formatTry(item.lineTotalTry),
                        style = MonoPriceStyle.copy(fontSize = 15.sp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MonoPriceStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
            color = valueColor,
        )
    }
}
