package com.example.util

import android.content.Context
import android.content.Intent
import com.example.data.local.OrderWithItems
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {
    private val turkishLocale = Locale.Builder().setLanguage("tr").setRegion("TR").build()

    fun formatTry(amount: Double): String {
        val formatter = NumberFormat.getNumberInstance(turkishLocale).apply {
            minimumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
            maximumFractionDigits = 2
        }
        return "₺${formatter.format(amount)}"
    }

    fun formatArea(sqm: Double): String {
        val formatter = NumberFormat.getNumberInstance(turkishLocale).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        return "${formatter.format(sqm)} m²"
    }

    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", turkishLocale)
        return sdf.format(Date(timestamp))
    }

    fun shareText(context: Context, title: String, body: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    fun buildOrderShareText(orderWithItems: OrderWithItems): String {
        val order = orderWithItems.order
        val sb = StringBuilder()
        sb.appendLine("Güler Yapı Dekorasyon — ${order.status}")
        sb.appendLine("Sipariş No: ${order.orderCode}")
        sb.appendLine("Tarih: ${formatDate(order.createdAt)}")
        sb.appendLine("Müşteri: ${order.customerName} (${order.phone})")
        sb.appendLine("Teslimat: ${order.address}, ${order.district} / ${order.city}")
        sb.appendLine("Fatura Tipi: ${order.invoiceType} · Ödeme: ${order.paymentMethod}")
        sb.appendLine("")
        sb.appendLine("Ürünler:")
        orderWithItems.items.forEach { item ->
            sb.appendLine("• [${item.sku}] ${item.productName} (${item.dimensionLabel}) x${item.quantity} = ${formatTry(item.lineTotalTry)}")
        }
        sb.appendLine("")
        sb.appendLine("Toplam Kaplama Alanı: ${formatArea(order.totalAreaSqm)}")
        sb.appendLine("Ara Toplam: ${formatTry(order.subtotalTry)}")
        if (order.discountTry > 0) {
            sb.appendLine("İndirim (${order.promoCode}): -${formatTry(order.discountTry)}")
        }
        val shippingLabel = if (order.shippingTry == 0.0) "Ücretsiz" else formatTry(order.shippingTry)
        sb.appendLine("Kargo: $shippingLabel")
        sb.appendLine("GENEL TOPLAM: ${formatTry(order.totalTry)}")
        if (order.note.isNotBlank()) {
            sb.appendLine("Not: ${order.note}")
        }
        return sb.toString()
    }
}
