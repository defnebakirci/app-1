package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounting_entries")
data class AccountingEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: String, // "GELIR" | "GIDER"
    val title: String,
    val category: String,
    val amountTry: Double,
    val vatRate: Int = 20, // 0, 1, 10, 20
    val paymentMethod: String, // "Nakit" | "Banka / EFT" | "Kredi Kartı" | "Çek / Senet"
    val status: String, // "Tamamlandı" | "Bekliyor"
    val cariId: Long? = null,
    val cariName: String = "",
    val note: String = "",
    val dateMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "cariler")
data class CariEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val type: String, // "Müşteri" | "Tedarikçi"
    val phone: String = "",
    val city: String = "",
    val taxInfo: String = "",
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val invoiceNo: String,
    val customerName: String,
    val customerPhone: String = "",
    val itemsSummary: String,
    val subtotalTry: Double,
    val discountTry: Double,
    val vatRate: Int,
    val vatAmountTry: Double,
    val totalTry: Double,
    val status: String, // "Bekliyor" | "Onaylandı" | "Tahsil Edildi"
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)
