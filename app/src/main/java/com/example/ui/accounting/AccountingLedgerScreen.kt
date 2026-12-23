package com.example.ui.accounting

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.catalog.GulerCatalog
import com.example.data.local.AccountingEntryEntity
import com.example.data.local.CariEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GulerEmerald
import com.example.ui.theme.MonoCodeStyle
import com.example.util.Formatters

@Composable
fun AccountingLedgerScreen(
    entries: List<AccountingEntryEntity>,
    filter: String,
    searchQuery: String,
    onFilterChange: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onAddIncome: () -> Unit,
    onAddExpense: () -> Unit,
    onToggleStatus: (AccountingEntryEntity) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp, 12.dp, 16.dp, 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Gelir & Gider", style = MaterialTheme.typography.headlineMedium)
                    Text("${entries.size} kayıt", style = MonoCodeStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        onClick = onAddIncome,
                        shape = RoundedCornerShape(10.dp),
                        color = GulerEmerald.copy(alpha = 0.14f),
                        modifier = Modifier.testTag("ledger_add_income"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, tint = GulerEmerald, modifier = Modifier.size(16.dp))
                            Text("Gelir", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = GulerEmerald)
                        }
                    }
                    Surface(
                        onClick = onAddExpense,
                        shape = RoundedCornerShape(10.dp),
                        color = ErrorCrimson.copy(alpha = 0.12f),
                        modifier = Modifier.testTag("ledger_add_expense"),
                    ) {
                        Text(
                            text = "− Gider",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = ErrorCrimson,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                        )
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Açıklama, kategori veya cari ara…") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("Tümü" to "Tümü", "GELIR" to "Gelir", "GIDER" to "Gider", "Bekliyor" to "Bekliyor")) { (key, label) ->
                    FilterChip(
                        selected = filter == key,
                        onClick = { onFilterChange(key) },
                        label = { Text(label) },
                    )
                }
            }
        }

        if (entries.isEmpty()) {
            EmptyStateView(
                icon = Icons.Outlined.ReceiptLong,
                title = "Kayıt bulunamadı",
                subtitle = "Gelir veya gider eklemek için sağ üstteki butonları kullanabilirsiniz.",
                actionLabel = "+ Gelir Ekle",
                onAction = onAddIncome,
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(entries, key = { it.id }) { entry ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            AccountingEntryCompactCard(
                                entry = entry,
                                onToggleStatus = { onToggleStatus(entry) },
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = buildString {
                                        append(Formatters.formatDate(entry.dateMillis))
                                        if (entry.cariName.isNotBlank()) append(" · ${entry.cariName}")
                                        if (entry.vatRate > 0) append(" · KDV %${entry.vatRate}")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(onClick = { onDelete(entry.id) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Sil",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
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
fun AddEntryDialog(
    initialType: String,
    cariler: List<CariEntity>,
    onDismiss: () -> Unit,
    onSave: (
        type: String,
        title: String,
        category: String,
        amountTry: Double,
        vatRate: Int,
        paymentMethod: String,
        status: String,
        cariId: Long?,
        cariName: String,
        note: String,
    ) -> Unit,
) {
    var type by remember { mutableStateOf(initialType) }
    val cats = if (type == "GELIR") AccountingCategories.income else AccountingCategories.expense
    var title by remember { mutableStateOf("") }
    var amountStr by remember { mutableStateOf("") }
    var category by remember(type) { mutableStateOf(cats.first()) }
    var vatRate by remember { mutableIntStateOf(20) }
    var paymentMethod by remember { mutableStateOf("Banka / EFT") }
    var status by remember { mutableStateOf("Tamamlandı") }
    var cariName by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var showCatalogPick by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (type == "GELIR") "Yeni Gelir Kaydı" else "Yeni Gider Kaydı") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = type == "GELIR", onClick = { type = "GELIR" }, label = { Text("Gelir") })
                    FilterChip(selected = type == "GIDER", onClick = { type = "GIDER" }, label = { Text("Gider") })
                }

                if (type == "GELIR") {
                    TextButton(onClick = { showCatalogPick = !showCatalogPick }) {
                        Text(if (showCatalogPick) "Kataloğu Gizle" else "Katalogdan Hızlı Ürün Seç (27 Model)")
                    }
                    if (showCatalogPick) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(GulerCatalog.allProducts) { p ->
                                FilterChip(
                                    selected = false,
                                    onClick = {
                                        title = "${p.shortName} (${p.sku}) × 10 adet"
                                        amountStr = (p.unitPriceTry * 10).toInt().toString()
                                        category = "Panel Satışı"
                                        showCatalogPick = false
                                    },
                                    label = { Text(p.shortName) },
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Açıklama *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it },
                    label = { Text("Tutar (₺) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Kategori", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(cats) { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c) })
                    }
                }
                Text("KDV Oranı", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AccountingCategories.vatRates.forEach { rate ->
                        FilterChip(selected = vatRate == rate, onClick = { vatRate = rate }, label = { Text("%$rate") })
                    }
                }
                Text("Ödeme Yöntemi", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(AccountingCategories.paymentMethods) { pm ->
                        FilterChip(selected = paymentMethod == pm, onClick = { paymentMethod = pm }, label = { Text(pm) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = status == "Tamamlandı", onClick = { status = "Tamamlandı" }, label = { Text("Tamamlandı") })
                    FilterChip(selected = status == "Bekliyor", onClick = { status = "Bekliyor" }, label = { Text("Bekliyor") })
                }
                OutlinedTextField(
                    value = cariName,
                    onValueChange = { cariName = it },
                    label = { Text("Cari / Müşteri (isteğe bağlı)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (cariler.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(cariler) { c ->
                            FilterChip(selected = cariName == c.name, onClick = { cariName = c.name }, label = { Text(c.name) })
                        }
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Not") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amt = amountStr.replace(",", ".").toDoubleOrNull() ?: 0.0
                    if (title.isNotBlank() && amt > 0.0) {
                        val matched = cariler.firstOrNull { it.name.equals(cariName.trim(), ignoreCase = true) }
                        onSave(type, title, category, amt, vatRate, paymentMethod, status, matched?.id, cariName, note)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (type == "GELIR") GulerEmerald else ErrorCrimson,
                ),
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Vazgeç") }
        },
    )
}
