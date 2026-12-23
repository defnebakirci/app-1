package com.example.ui.accounting

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AccountingEntryEntity
import com.example.data.local.CariEntity
import com.example.data.local.GulerDatabase
import com.example.data.local.InvoiceEntity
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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.random.Random

object AccountingCategories {
    val income = listOf(
        "Panel Satışı",
        "Montaj / Uygulama",
        "Proje Tahsilatı",
        "Toptan Satış",
        "Diğer Gelir",
    )
    val expense = listOf(
        "Malzeme / Tedarik",
        "Kargo / Nakliye",
        "Personel / Usta",
        "Kira & Aidat",
        "Fatura / Enerji",
        "Vergi & SGK",
        "Pazarlama",
        "Diğer Gider",
    )
    val paymentMethods = listOf("Nakit", "Banka / EFT", "Kredi Kartı", "Çek / Senet")
    val vatRates = listOf(20, 10, 1, 0)
}

data class CategoryBreakdown(
    val category: String,
    val amountTry: Double,
    val ratio: Float,
)

data class AccountingSummary(
    val totalIncomeCompleted: Double = 0.0,
    val totalExpenseCompleted: Double = 0.0,
    val netBalance: Double = 0.0,
    val pendingReceivables: Double = 0.0,
    val pendingPayables: Double = 0.0,
    val monthIncome: Double = 0.0,
    val monthExpense: Double = 0.0,
    val calculatedVat: Double = 0.0,
    val deductibleVat: Double = 0.0,
    val expenseBreakdown: List<CategoryBreakdown> = emptyList(),
    val incomeBreakdown: List<CategoryBreakdown> = emptyList(),
)

data class CariBalanceUi(
    val cari: CariEntity,
    val totalIncome: Double,
    val totalExpense: Double,
    val pendingAmount: Double,
) {
    val net: Double get() = totalIncome - totalExpense
}

class AccountingViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = GulerDatabase.getInstance(application).accountingDao()

    private val _entryFilter = MutableStateFlow("Tümü") // "Tümü" | "GELIR" | "GIDER" | "Bekliyor"
    val entryFilter: StateFlow<String> = _entryFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    val entries: StateFlow<List<AccountingEntryEntity>> = dao.observeEntries().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val cariler: StateFlow<List<CariEntity>> = dao.observeCariler().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val invoices: StateFlow<List<InvoiceEntity>> = dao.observeInvoices().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val filteredEntries: StateFlow<List<AccountingEntryEntity>> = combine(
        entries,
        _entryFilter,
        _searchQuery,
    ) { list, filter, query ->
        val q = query.trim().lowercase()
        list.filter { e ->
            val matchFilter = when (filter) {
                "GELIR" -> e.type == "GELIR"
                "GIDER" -> e.type == "GIDER"
                "Bekliyor" -> e.status == "Bekliyor"
                else -> true
            }
            val matchQuery = q.isEmpty() ||
                e.title.lowercase().contains(q) ||
                e.category.lowercase().contains(q) ||
                e.cariName.lowercase().contains(q) ||
                e.paymentMethod.lowercase().contains(q)
            matchFilter && matchQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val summary: StateFlow<AccountingSummary> = entries.combine(MutableStateFlow(Unit)) { list, _ ->
        val cal = Calendar.getInstance()
        val curYear = cal.get(Calendar.YEAR)
        val curMonth = cal.get(Calendar.MONTH)

        var incDone = 0.0
        var expDone = 0.0
        var pendRec = 0.0
        var pendPay = 0.0
        var mInc = 0.0
        var mExp = 0.0
        var calcVat = 0.0
        var dedVat = 0.0
        val expMap = mutableMapOf<String, Double>()
        val incMap = mutableMapOf<String, Double>()

        list.forEach { e ->
            val ec = Calendar.getInstance().apply { timeInMillis = e.dateMillis }
            val isThisMonth = ec.get(Calendar.YEAR) == curYear && ec.get(Calendar.MONTH) == curMonth
            val vatPortion = if (e.vatRate > 0) e.amountTry * e.vatRate / (100.0 + e.vatRate) else 0.0

            if (e.type == "GELIR") {
                if (e.status == "Tamamlandı") {
                    incDone += e.amountTry
                    if (isThisMonth) mInc += e.amountTry
                    calcVat += vatPortion
                } else {
                    pendRec += e.amountTry
                }
                incMap[e.category] = (incMap[e.category] ?: 0.0) + e.amountTry
            } else {
                if (e.status == "Tamamlandı") {
                    expDone += e.amountTry
                    if (isThisMonth) mExp += e.amountTry
                    dedVat += vatPortion
                } else {
                    pendPay += e.amountTry
                }
                expMap[e.category] = (expMap[e.category] ?: 0.0) + e.amountTry
            }
        }

        val maxExp = expMap.values.sum().coerceAtLeast(1.0)
        val maxInc = incMap.values.sum().coerceAtLeast(1.0)

        AccountingSummary(
            totalIncomeCompleted = incDone,
            totalExpenseCompleted = expDone,
            netBalance = incDone - expDone,
            pendingReceivables = pendRec,
            pendingPayables = pendPay,
            monthIncome = mInc,
            monthExpense = mExp,
            calculatedVat = calcVat,
            deductibleVat = dedVat,
            expenseBreakdown = expMap.entries
                .sortedByDescending { it.value }
                .map { CategoryBreakdown(it.key, it.value, (it.value / maxExp).toFloat()) },
            incomeBreakdown = incMap.entries
                .sortedByDescending { it.value }
                .map { CategoryBreakdown(it.key, it.value, (it.value / maxInc).toFloat()) },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AccountingSummary(),
    )

    val cariBalances: StateFlow<List<CariBalanceUi>> = combine(cariler, entries) { cariList, entryList ->
        cariList.map { c ->
            val related = entryList.filter { it.cariId == c.id || (it.cariName.equals(c.name, ignoreCase = true) && it.cariName.isNotBlank()) }
            val inc = related.filter { it.type == "GELIR" && it.status == "Tamamlandı" }.sumOf { it.amountTry }
            val exp = related.filter { it.type == "GIDER" && it.status == "Tamamlandı" }.sumOf { it.amountTry }
            val pend = related.filter { it.status == "Bekliyor" }.sumOf { it.amountTry }
            CariBalanceUi(c, inc, exp, pend)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    fun setEntryFilter(filter: String) { _entryFilter.value = filter }
    fun setSearchQuery(q: String) { _searchQuery.value = q }

    fun addEntry(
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
    ) {
        viewModelScope.launch {
            dao.insertEntry(
                AccountingEntryEntity(
                    type = type,
                    title = title.trim(),
                    category = category,
                    amountTry = amountTry,
                    vatRate = vatRate,
                    paymentMethod = paymentMethod,
                    status = status,
                    cariId = cariId,
                    cariName = cariName.trim(),
                    note = note.trim(),
                )
            )
            _snackbarEvents.tryEmit(if (type == "GELIR") "Gelir kaydı eklendi" else "Gider kaydı eklendi")
        }
    }

    fun toggleEntryStatus(entry: AccountingEntryEntity) {
        viewModelScope.launch {
            val next = if (entry.status == "Tamamlandı") "Bekliyor" else "Tamamlandı"
            dao.updateEntryStatus(entry.id, next)
            _snackbarEvents.tryEmit("Durum güncellendi: $next")
        }
    }

    fun deleteEntry(id: Long) {
        viewModelScope.launch {
            dao.deleteEntry(id)
            _snackbarEvents.tryEmit("Kayıt silindi")
        }
    }

    fun addCari(name: String, type: String, phone: String, city: String, taxInfo: String, note: String) {
        viewModelScope.launch {
            dao.insertCari(
                CariEntity(
                    name = name.trim(),
                    type = type,
                    phone = phone.trim(),
                    city = city.trim(),
                    taxInfo = taxInfo.trim(),
                    note = note.trim(),
                )
            )
            _snackbarEvents.tryEmit("$type hesabı eklendi")
        }
    }

    fun deleteCari(id: Long) {
        viewModelScope.launch {
            dao.deleteCari(id)
            _snackbarEvents.tryEmit("Cari silindi")
        }
    }

    fun addInvoice(
        customerName: String,
        customerPhone: String,
        itemsSummary: String,
        subtotalTry: Double,
        discountTry: Double,
        vatRate: Int,
        note: String,
    ) {
        viewModelScope.launch {
            val year = SimpleDateFormat("yyyy", Locale.getDefault()).format(Date())
            val code = "FT-$year-${Random.nextInt(1000, 9999)}"
            val net = (subtotalTry - discountTry).coerceAtLeast(0.0)
            val vatAmt = net * vatRate / 100.0
            dao.insertInvoice(
                InvoiceEntity(
                    invoiceNo = code,
                    customerName = customerName.trim(),
                    customerPhone = customerPhone.trim(),
                    itemsSummary = itemsSummary.trim(),
                    subtotalTry = subtotalTry,
                    discountTry = discountTry,
                    vatRate = vatRate,
                    vatAmountTry = vatAmt,
                    totalTry = net + vatAmt,
                    status = "Bekliyor",
                    note = note.trim(),
                )
            )
            _snackbarEvents.tryEmit("Teklif / Fatura oluşturuldu: $code")
        }
    }

    fun markInvoiceCollected(invoice: InvoiceEntity) {
        viewModelScope.launch {
            if (invoice.status != "Tahsil Edildi") {
                dao.updateInvoiceStatus(invoice.id, "Tahsil Edildi")
                dao.insertEntry(
                    AccountingEntryEntity(
                        type = "GELIR",
                        title = "${invoice.invoiceNo} · ${invoice.customerName}",
                        category = "Proje Tahsilatı",
                        amountTry = invoice.totalTry,
                        vatRate = invoice.vatRate,
                        paymentMethod = "Banka / EFT",
                        status = "Tamamlandı",
                        cariName = invoice.customerName,
                        note = invoice.itemsSummary,
                    )
                )
                _snackbarEvents.tryEmit("Tahsilat kasaya gelir olarak işlendi")
            }
        }
    }

    fun deleteInvoice(id: Long) {
        viewModelScope.launch {
            dao.deleteInvoice(id)
            _snackbarEvents.tryEmit("Belge silindi")
        }
    }

    fun loadDemoData() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val day = 86_400_000L
            val c1 = dao.insertCari(CariEntity(name = "Yıldız İnşaat Ltd.", type = "Müşteri", phone = "0532 555 12 34", city = "İstanbul", taxInfo = "VD: Kadıköy / 9120458122"))
            val c2 = dao.insertCari(CariEntity(name = "Kafe Riva İç Mimarlık", type = "Müşteri", phone = "0533 410 88 90", city = "Ankara", taxInfo = "VD: Çankaya"))
            val c3 = dao.insertCari(CariEntity(name = "Anadolu Polimer A.Ş.", type = "Tedarikçi", phone = "0216 320 44 10", city = "Bursa", taxInfo = "Hammadde Tedarikçisi"))

            dao.insertEntry(AccountingEntryEntity(type = "GELIR", title = "Akustik Ceviz (AL-01) · 60 adet", category = "Panel Satışı", amountTry = 23700.0, vatRate = 20, paymentMethod = "Banka / EFT", status = "Tamamlandı", cariId = c1, cariName = "Yıldız İnşaat Ltd.", dateMillis = now - 2 * day))
            dao.insertEntry(AccountingEntryEntity(type = "GELIR", title = "Venüs Gold PVC (PVC-10) · 120 adet", category = "Toptan Satış", amountTry = 19200.0, vatRate = 20, paymentMethod = "Banka / EFT", status = "Tamamlandı", cariId = c2, cariName = "Kafe Riva İç Mimarlık", dateMillis = now - 5 * day))
            dao.insertEntry(AccountingEntryEntity(type = "GELIR", title = "Metal Klipin 60×60 · 40 adet", category = "Montaj / Uygulama", amountTry = 14800.0, vatRate = 20, paymentMethod = "Çek / Senet", status = "Bekliyor", cariId = c1, cariName = "Yıldız İnşaat Ltd.", dateMillis = now - day))
            dao.insertEntry(AccountingEntryEntity(type = "GIDER", title = "Lambiri & PVC Toptan Alım", category = "Malzeme / Tedarik", amountTry = 16500.0, vatRate = 20, paymentMethod = "Banka / EFT", status = "Tamamlandı", cariId = c3, cariName = "Anadolu Polimer A.Ş.", dateMillis = now - 6 * day))
            dao.insertEntry(AccountingEntryEntity(type = "GIDER", title = "Depo & Showroom Kirası", category = "Kira & Aidat", amountTry = 9500.0, vatRate = 0, paymentMethod = "Banka / EFT", status = "Tamamlandı", dateMillis = now - 10 * day))
            dao.insertEntry(AccountingEntryEntity(type = "GIDER", title = "Kargo & Nakliye Ödemesi", category = "Kargo / Nakliye", amountTry = 2450.0, vatRate = 20, paymentMethod = "Kredi Kartı", status = "Tamamlandı", dateMillis = now - 3 * day))
            dao.insertEntry(AccountingEntryEntity(type = "GIDER", title = "Usta & Montaj Ekibi Hakediş", category = "Personel / Usta", amountTry = 6000.0, vatRate = 0, paymentMethod = "Nakit", status = "Bekliyor", dateMillis = now))

            dao.insertInvoice(
                InvoiceEntity(
                    invoiceNo = "FT-2026-4812",
                    customerName = "Kafe Riva İç Mimarlık",
                    customerPhone = "0533 410 88 90",
                    itemsSummary = "Dekoratif Labirent Siyah (DK-01) × 30 adet + Montaj",
                    subtotalTry = 8250.0,
                    discountTry = 250.0,
                    vatRate = 20,
                    vatAmountTry = 1600.0,
                    totalTry = 9600.0,
                    status = "Bekliyor",
                    note = "7 iş günü teslim",
                )
            )
            _snackbarEvents.tryEmit("Örnek muhasebe kayıtları yüklendi")
        }
    }

    fun clearAllAccountingData() {
        viewModelScope.launch {
            dao.clearAllEntries()
            dao.clearAllCariler()
            dao.clearAllInvoices()
            _snackbarEvents.tryEmit("Tüm muhasebe kayıtları temizlendi")
        }
    }
}
