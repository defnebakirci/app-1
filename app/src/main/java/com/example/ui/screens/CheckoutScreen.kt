package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.OrderWithItems
import com.example.ui.CartSummary
import com.example.ui.components.PriceDisclaimerNote
import com.example.ui.theme.GulerEmerald
import com.example.ui.theme.GulerGold
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MonoPriceStyle
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    cartSummary: CartSummary,
    placedOrder: OrderWithItems?,
    onBack: () -> Unit,
    onSubmitOrder: (
        customerName: String,
        phone: String,
        city: String,
        district: String,
        address: String,
        invoiceType: String,
        paymentMethod: String,
        note: String,
    ) -> Unit,
    onGoToOrders: () -> Unit,
    onContinueShopping: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (placedOrder != null) {
        OrderSuccessView(
            orderWithItems = placedOrder,
            onGoToOrders = onGoToOrders,
            onContinueShopping = onContinueShopping,
            modifier = modifier,
        )
        return
    }

    var fullName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var invoiceType by remember { mutableStateOf("Bireysel") }
    var paymentMethod by remember { mutableStateOf("Havale / EFT") }
    var showValidationError by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Sipariş Onayı",
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Geri dön",
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (showValidationError) {
                        Text(
                            text = "Lütfen ad, telefon, il ve açık adres alanlarını eksiksiz doldurun.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    Button(
                        onClick = {
                            if (fullName.isBlank() || phone.isBlank() || city.isBlank() || address.isBlank()) {
                                showValidationError = true
                            } else {
                                showValidationError = false
                                onSubmitOrder(
                                    fullName, phone, city, district, address,
                                    invoiceType, paymentMethod, note,
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("checkout_confirm_button"),
                    ) {
                        Text(
                            text = "Siparişi Onayla · ${Formatters.formatTry(cartSummary.grandTotalTry)}",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Delivery form
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "Teslimat Bilgileri",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Bireysel", "Kurumsal").forEach { type ->
                            FilterChip(
                                selected = invoiceType == type,
                                onClick = { invoiceType = type },
                                label = { Text(type) },
                                modifier = Modifier.testTag("invoice_$type"),
                            )
                        }
                    }

                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it; showValidationError = false },
                        label = { Text(if (invoiceType == "Kurumsal") "Firma Adı / Yetkili *" else "Ad Soyad *") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_name_input"),
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it; showValidationError = false },
                        label = { Text("Telefon Numarası *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_phone_input"),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it; showValidationError = false },
                            label = { Text("İl *") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("checkout_city_input"),
                        )
                        OutlinedTextField(
                            value = district,
                            onValueChange = { district = it },
                            label = { Text("İlçe") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("checkout_district_input"),
                        )
                    }

                    OutlinedTextField(
                        value = address,
                        onValueChange = { address = it; showValidationError = false },
                        label = { Text("Açık Adres *") },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_address_input"),
                    )

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Sipariş Notu (isteğe bağlı)") },
                        singleLine = false,
                        minLines = 2,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Payment / Order Request Method
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Ödeme & Teklif Yöntemi",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    PaymentOptionRow(
                        icon = Icons.Outlined.AccountBalance,
                        title = "Havale / EFT",
                        subtitle = "Banka bilgileri sipariş onayında paylaşılır",
                        selected = paymentMethod == "Havale / EFT",
                        onClick = { paymentMethod = "Havale / EFT" },
                    )
                    PaymentOptionRow(
                        icon = Icons.Outlined.LocalShipping,
                        title = "Kapıda Ödeme",
                        subtitle = "Teslimat sırasında nakit veya kart ile",
                        selected = paymentMethod == "Kapıda Ödeme",
                        onClick = { paymentMethod = "Kapıda Ödeme" },
                    )
                    PaymentOptionRow(
                        icon = Icons.Outlined.Description,
                        title = "Kurumsal Teklif",
                        subtitle = "Toplu proje alımları için özel fiyat teklifi al",
                        selected = paymentMethod == "Kurumsal Teklif",
                        onClick = { paymentMethod = "Kurumsal Teklif" },
                    )
                }
            }

            // Order Breakdown
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Sipariş Özeti (${cartSummary.totalItemCount} ürün)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    cartSummary.items.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${item.product.shortName} × ${item.quantity}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = Formatters.formatTry(item.lineTotalTry),
                                style = MonoPriceStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Toplam Alan", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(Formatters.formatArea(cartSummary.totalAreaSqm), style = MonoCodeStyle, color = MaterialTheme.colorScheme.onSurface)
                    }
                    if (cartSummary.discountTry > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("İndirim (${cartSummary.appliedPromoCode})", style = MaterialTheme.typography.bodyMedium, color = GulerEmerald)
                            Text("-${Formatters.formatTry(cartSummary.discountTry)}", style = MonoPriceStyle.copy(fontSize = 13.sp), color = GulerEmerald)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Kargo", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            if (cartSummary.shippingTry == 0.0) "Ücretsiz" else Formatters.formatTry(cartSummary.shippingTry),
                            style = MonoPriceStyle.copy(fontSize = 13.sp),
                            color = if (cartSummary.shippingTry == 0.0) GulerEmerald else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Genel Toplam", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(
                            Formatters.formatTry(cartSummary.grandTotalTry),
                            style = MonoPriceStyle.copy(fontSize = 18.sp),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            PriceDisclaimerNote()
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun PaymentOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.background,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun OrderSuccessView(
    orderWithItems: OrderWithItems,
    onGoToOrders: () -> Unit,
    onContinueShopping: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val order = orderWithItems.order

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = GulerEmerald.copy(alpha = 0.14f),
            modifier = Modifier.size(92.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = GulerEmerald,
                    modifier = Modifier.size(54.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = if (order.paymentMethod == "Kurumsal Teklif") "Teklif Talebiniz Alındı" else "Siparişiniz Alındı",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            border = BorderStroke(1.dp, GulerGold.copy(alpha = 0.4f)),
        ) {
            Text(
                text = order.orderCode,
                style = MonoPriceStyle.copy(fontSize = 18.sp),
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Sipariş özetiniz kaydedildi. Ekibimiz teslimat ve onay detayları için en kısa sürede sizinle iletişime geçecektir.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(20.dp))

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "${order.customerName} · ${order.city}",
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = "${orderWithItems.items.sumOf { it.quantity }} panel · ${Formatters.formatArea(order.totalAreaSqm)} · ${order.paymentMethod}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Toplam: ${Formatters.formatTry(order.totalTry)}",
                    style = MonoPriceStyle.copy(fontSize = 17.sp),
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = {
                Formatters.shareText(
                    context,
                    "Güler Yapı Sipariş Özeti (${order.orderCode})",
                    Formatters.buildOrderShareText(orderWithItems),
                )
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("order_share_button"),
        ) {
            Icon(
                imageVector = Icons.Outlined.Share,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sipariş Özetini Paylaş")
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onGoToOrders,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("order_go_orders_button"),
        ) {
            Text("Siparişlerime Git")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onContinueShopping,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
        ) {
            Text("Mağazaya Dön")
        }
    }
}
