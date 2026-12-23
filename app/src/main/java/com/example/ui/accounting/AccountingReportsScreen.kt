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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GulerEmerald
import com.example.ui.theme.GulerGold
import com.example.ui.theme.GulerNavy
import com.example.ui.theme.MonoPriceStyle
import com.example.util.Formatters

@Composable
fun AccountingReportsScreen(
    summary: AccountingSummary,
    onLoadDemoData: () -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val vatDiff = summary.calculatedVat - summary.deductibleVat

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Text("Raporlar & KDV Özeti", style = MaterialTheme.typography.headlineMedium)
        }

        // VAT Summary Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("KDV Özeti (Bilgilendirme)", style = MaterialTheme.typography.titleMedium)
                    ReportLine("Hesaplanan KDV (Satış)", Formatters.formatTry(summary.calculatedVat), GulerEmerald)
                    ReportLine("İndirilecek KDV (Alım)", Formatters.formatTry(summary.deductibleVat), ErrorCrimson)
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ReportLine(
                        if (vatDiff >= 0) "Tahmini Ödenecek KDV" else "Devreden KDV",
                        Formatters.formatTry(kotlin.math.abs(vatDiff)),
                        GulerNavy,
                    )
                }
            }
        }

        // Expense breakdown
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Gider Dağılımı", style = MaterialTheme.typography.titleMedium)
                    if (summary.expenseBreakdown.isEmpty()) {
                        Text("Henüz gider kaydı yok.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        summary.expenseBreakdown.forEach { b ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(b.category, style = MaterialTheme.typography.bodyMedium)
                                    Text("${Formatters.formatTry(b.amountTry)} (%${(b.ratio * 100).toInt()})", style = MonoPriceStyle.copy(fontSize = 13.sp))
                                }
                                LinearProgressIndicator(
                                    progress = { b.ratio },
                                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                                    color = ErrorCrimson,
                                    trackColor = MaterialTheme.colorScheme.outlineVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Income breakdown
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Gelir Dağılımı", style = MaterialTheme.typography.titleMedium)
                    if (summary.incomeBreakdown.isEmpty()) {
                        Text("Henüz gelir kaydı yok.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        summary.incomeBreakdown.forEach { b ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(b.category, style = MaterialTheme.typography.bodyMedium)
                                    Text("${Formatters.formatTry(b.amountTry)} (%${(b.ratio * 100).toInt()})", style = MonoPriceStyle.copy(fontSize = 13.sp))
                                }
                                LinearProgressIndicator(
                                    progress = { b.ratio },
                                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                                    color = GulerEmerald,
                                    trackColor = MaterialTheme.colorScheme.outlineVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Share & Data actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        val text = "Güler Yapı Dekorasyon — Mali Özet\n" +
                            "Tahsil Edilen Gelir: ${Formatters.formatTry(summary.totalIncomeCompleted)}\n" +
                            "Ödenen Gider: ${Formatters.formatTry(summary.totalExpenseCompleted)}\n" +
                            "Net Kasa Bakiyesi: ${Formatters.formatTry(summary.netBalance)}\n" +
                            "Bekleyen Alacak: ${Formatters.formatTry(summary.pendingReceivables)}\n" +
                            "Bekleyen Borç: ${Formatters.formatTry(summary.pendingPayables)}\n" +
                            "Hesaplanan KDV: ${Formatters.formatTry(summary.calculatedVat)}\n" +
                            "İndirilecek KDV: ${Formatters.formatTry(summary.deductibleVat)}"
                        Formatters.shareText(context, "Güler Yapı Mali Özet", text)
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Mali Özeti Paylaş")
                }

                OutlinedButton(
                    onClick = onLoadDemoData,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Icon(Icons.Outlined.AutoGraph, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Örnek Veri Yükle")
                }

                OutlinedButton(
                    onClick = onClearAll,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorCrimson),
                    border = BorderStroke(1.dp, ErrorCrimson.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Icon(Icons.Outlined.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Tüm Muhasebe Verilerini Temizle")
                }
            }
        }
    }
}

@Composable
private fun ReportLine(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MonoPriceStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold), color = color)
    }
}
