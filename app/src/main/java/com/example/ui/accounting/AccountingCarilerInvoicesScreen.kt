package com.example.ui.accounting

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.catalog.GulerCatalog
import com.example.data.local.CariEntity
import com.example.data.local.InvoiceEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GulerEmerald
import com.example.ui.theme.GulerGoldDark
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MonoPriceStyle
import com.example.util.Formatters

@Composable
fun AccountingCarilerInvoicesScreen(
    cariBalances: List<CariBalanceUi>,
    invoices: List<InvoiceEntity>,
    onAddCari: () -> Unit,
    onDeleteCari: (Long) -> Unit,
    onAddInvoice: () -> Unit,
    onMarkInvoiceCollected: (InvoiceEntity) -> Unit,
    onDeleteInvoice: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var tabIndex by remember { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(top = 12.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (tabIndex == 0) "Cariler" else "Teklif & Fatura",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Button(
                    onClick = { if (tabIndex == 0) onAddCari() else onAddInvoice() },
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (tabIndex == 0) "Cari Ekle" else "Yeni Fatura")
                }
            }
            PrimaryTabRow(selectedTabIndex = tabIndex) {
                Tab(
                    selected = tabIndex == 0,
                    onClick = { tabIndex = 0 },
                    text = { Text("Cariler (${cariBalances.size})") },
                )
                Tab(
                    selected = tabIndex == 1,
                    onClick = { tabIndex = 1 },
                    text = { Text("Faturalar (${invoices.size})") },
                )
            }
        }

        if (tabIndex == 0) {
            if (cariBalances.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Outlined.Groups,
                    title = "Henüz cari hesap yok",
                    subtitle = "Müşteri ve tedarikçilerinizi ekleyerek bakiye takibi yapabilirsiniz.",
                    actionLabel = "+ Cari Ekle",
                    onAction = onAddCari,
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(cariBalances, key = { it.cari.id }) { cb ->
                        val c = cb.cari
                        val netColor = if (cb.net >= 0) GulerEmerald else ErrorCrimson
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(c.name, style = MaterialTheme.typography.titleSmall)
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                            ) {
                                                Text(c.type, style = MonoCodeStyle.copy(fontSize = 9.sp), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                            }
                                        }
                                        if (c.phone.isNotBlank() || c.city.isNotBlank()) {
                                            Text("${c.phone} ${if (c.city.isNotBlank()) "· ${c.city}" else ""}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(Formatters.formatTry(cb.net), style = MonoPriceStyle.copy(fontSize = 15.sp), color = netColor)
                                        Text(if (cb.pendingAmount > 0) "Bekleyen: ${Formatters.formatTry(cb.pendingAmount)}" else "Net bakiye", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            val text = "Güler Yapı Dekorasyon — Cari Ekstre\n" +
                                                "Cari: ${c.name} (${c.type})\n" +
                                                "Toplam Tahsilat: ${Formatters.formatTry(cb.totalIncome)}\n" +
                                                "Toplam Ödeme: ${Formatters.formatTry(cb.totalExpense)}\n" +
                                                "Bekleyen: ${Formatters.formatTry(cb.pendingAmount)}\n" +
                                                "Net Bakiye: ${Formatters.formatTry(cb.net)}"
                                            Formatters.shareText(context, "Cari Ekstre: ${c.name}", text)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                    ) {
                                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Ekstre Paylaş")
                                    }
                                    IconButton(onClick = { onDeleteCari(c.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Sil", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (invoices.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Outlined.Description,
                    title = "Henüz teklif veya fatura yok",
                    subtitle = "Müşteriye özel KDV dahil proforma teklif oluşturup tek dokunuşla gelire işleyebilirsiniz.",
                    actionLabel = "+ Yeni Fatura",
                    onAction = onAddInvoice,
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(invoices, key = { it.id }) { inv ->
                        val collected = inv.status == "Tahsil Edildi"
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(inv.invoiceNo, style = MonoPriceStyle.copy(fontSize = 14.sp))
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = (if (collected) GulerEmerald else GulerGoldDark).copy(alpha = 0.14f),
                                            ) {
                                                Text(
                                                    inv.status,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                                    color = if (collected) GulerEmerald else GulerGoldDark,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                        Text(inv.customerName, style = MaterialTheme.typography.titleSmall)
                                        Text(inv.itemsSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(Formatters.formatTry(inv.totalTry), style = MonoPriceStyle.copy(fontSize = 16.sp), color = MaterialTheme.colorScheme.primary)
                                        Text("KDV %${inv.vatRate}", style = MonoCodeStyle.copy(fontSize = 10.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (!collected) {
                                        Button(
                                            onClick = { onMarkInvoiceCollected(inv) },
                                            shape = RoundedCornerShape(10.dp),
                                        ) {
                                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Gelire İşle")
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val text = "Güler Yapı Dekorasyon — Proforma / Fatura\n" +
                                                "Belge No: ${inv.invoiceNo}\n" +
                                                "Tarih: ${Formatters.formatDate(inv.createdAt)}\n" +
                                                "Müşteri: ${inv.customerName} ${inv.customerPhone}\n" +
                                                "Kalemler: ${inv.itemsSummary}\n" +
                                                "Ara Toplam: ${Formatters.formatTry(inv.subtotalTry)}\n" +
                                                (if (inv.discountTry > 0) "İndirim: -${Formatters.formatTry(inv.discountTry)}\n" else "") +
                                                "KDV (%${inv.vatRate}): ${Formatters.formatTry(inv.vatAmountTry)}\n" +
                                                "GENEL TOPLAM: ${Formatters.formatTry(inv.totalTry)}"
                                            Formatters.shareText(context, inv.invoiceNo, text)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                    ) {
                                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Paylaş")
                                    }
                                    IconButton(onClick = { onDeleteInvoice(inv.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Sil", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddCariDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, type: String, phone: String, city: String, taxInfo: String, note: String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Müşteri") }
    var phone by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var taxInfo by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni Cari Hesap") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = type == "Müşteri", onClick = { type = "Müşteri" }, label = { Text("Müşteri") })
                    FilterChip(selected = type == "Tedarikçi", onClick = { type = "Tedarikçi" }, label = { Text("Tedarikçi") })
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Ad Soyad / Firma *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Telefon") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Şehir") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = taxInfo, onValueChange = { taxInfo = it }, label = { Text("Vergi Dairesi / No") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Not") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) { onSave(name, type, phone, city, taxInfo, note); onDismiss() } }) { Text("Kaydet") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } },
    )
}

@Composable
fun AddInvoiceDialog(
    cariler: List<CariEntity>,
    onDismiss: () -> Unit,
    onSave: (customerName: String, customerPhone: String, itemsSummary: String, subtotal: Double, discount: Double, vatRate: Int, note: String) -> Unit,
) {
    var customer by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var items by remember { mutableStateOf("") }
    var subtotalStr by remember { mutableStateOf("") }
    var discountStr by remember { mutableStateOf("0") }
    var vatRate by remember { mutableIntStateOf(20) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni Teklif / Fatura") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (cariler.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(cariler) { c ->
                            FilterChip(
                                selected = customer == c.name,
                                onClick = { customer = c.name; phone = c.phone },
                                label = { Text(c.name) },
                            )
                        }
                    }
                }
                OutlinedTextField(value = customer, onValueChange = { customer = it }, label = { Text("Müşteri / Firma *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Telefon") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(GulerCatalog.allProducts.take(8)) { p ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                val line = "${p.shortName} × 20"
                                items = if (items.isBlank()) line else "$items, $line"
                                val cur = subtotalStr.replace(",", ".").toDoubleOrNull() ?: 0.0
                                subtotalStr = (cur + p.unitPriceTry * 20).toInt().toString()
                            },
                            label = { Text(p.shortName) },
                        )
                    }
                }
                OutlinedTextField(value = items, onValueChange = { items = it }, label = { Text("Ürün / Hizmet Kalemleri *") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = subtotalStr, onValueChange = { subtotalStr = it }, label = { Text("Ara Toplam ₺ *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = discountStr, onValueChange = { discountStr = it }, label = { Text("İndirim ₺") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AccountingCategories.vatRates.forEach { rate ->
                        FilterChip(selected = vatRate == rate, onClick = { vatRate = rate }, label = { Text("KDV %$rate") })
                    }
                }
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Teslimat / Not") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val sub = subtotalStr.replace(",", ".").toDoubleOrNull() ?: 0.0
                    val disc = discountStr.replace(",", ".").toDoubleOrNull() ?: 0.0
                    if (customer.isNotBlank() && items.isNotBlank() && sub > 0.0) {
                        onSave(customer, phone, items, sub, disc, vatRate, note)
                        onDismiss()
                    }
                },
            ) { Text("Oluştur") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } },
    )
}
