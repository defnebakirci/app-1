package com.example.ui.accounting

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.AutoGraph
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AccountingEntryEntity
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GulerEmerald
import com.example.ui.theme.GulerGold
import com.example.ui.theme.GulerGoldBright
import com.example.ui.theme.GulerGoldDark
import com.example.ui.theme.GulerNavy
import com.example.ui.theme.GulerNavyDeep
import com.example.ui.theme.GulerNavyLight
import com.example.ui.theme.MonoCodeStyle
import com.example.ui.theme.MonoPriceStyle
import com.example.util.Formatters

@Composable
fun AccountingDashboardScreen(
    summary: AccountingSummary,
    recentEntries: List<AccountingEntryEntity>,
    onQuickAddIncome: () -> Unit,
    onQuickAddExpense: () -> Unit,
    onQuickAddInvoice: () -> Unit,
    onQuickAddCari: () -> Unit,
    onOpenLedger: () -> Unit,
    onLoadDemoData: () -> Unit,
    onSwitchToStore: () -> Unit,
    onToggleEntryStatus: (AccountingEntryEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Brand Header + Switch to Store
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.brand_guler_logo),
                        contentDescription = "Güler Yapı Dekorasyon",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .width(96.dp)
                            .height(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(GulerNavyDeep),
                    )
                    Column {
                        Text(
                            text = "Ön Muhasebe",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "İşletme Kasa Paneli",
                            style = MonoCodeStyle.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Surface(
                    onClick = onSwitchToStore,
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.testTag("switch_to_store_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Storefront,
                            contentDescription = "Mağaza",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Mağaza",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
        }

        // Executive Net Kasa Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(listOf(GulerNavyDeep, GulerNavy, GulerNavyLight))
                    )
                    .padding(20.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = GulerGold.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, GulerGold.copy(alpha = 0.45f)),
                        ) {
                            Text(
                                text = "NET KASA BAKİYESİ",
                                style = MonoCodeStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                color = GulerGoldBright,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        Text(
                            text = "Bu Ay",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.75f),
                        )
                    }

                    Text(
                        text = Formatters.formatTry(summary.netBalance),
                        style = MonoPriceStyle.copy(fontSize = 30.sp),
                        color = Color.White,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MiniHeroMetric(
                            label = "Tahsil Edilen",
                            value = Formatters.formatTry(summary.totalIncomeCompleted),
                            accent = Color(0xFF63E2B7),
                            modifier = Modifier.weight(1f),
                        )
                        MiniHeroMetric(
                            label = "Ödenen Gider",
                            value = Formatters.formatTry(summary.totalExpenseCompleted),
                            accent = Color(0xFFFFA3A3),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Quick Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuickActionTile(
                    icon = Icons.Outlined.Add,
                    label = "Gelir",
                    tint = GulerEmerald,
                    onClick = onQuickAddIncome,
                    testTag = "acc_quick_income",
                    modifier = Modifier.weight(1f),
                )
                QuickActionTile(
                    icon = Icons.Outlined.Remove,
                    label = "Gider",
                    tint = ErrorCrimson,
                    onClick = onQuickAddExpense,
                    testTag = "acc_quick_expense",
                    modifier = Modifier.weight(1f),
                )
                QuickActionTile(
                    icon = Icons.Outlined.Description,
                    label = "Fatura",
                    tint = GulerNavy,
                    onClick = onQuickAddInvoice,
                    testTag = "acc_quick_invoice",
                    modifier = Modifier.weight(1f),
                )
                QuickActionTile(
                    icon = Icons.Outlined.GroupAdd,
                    label = "Cari",
                    tint = GulerGoldDark,
                    onClick = onQuickAddCari,
                    testTag = "acc_quick_cari",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Pending KPIs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                KpiCard(
                    label = "Bekleyen Alacak",
                    value = Formatters.formatTry(summary.pendingReceivables),
                    valueColor = GulerEmerald,
                    modifier = Modifier.weight(1f),
                )
                KpiCard(
                    label = "Bekleyen Borç",
                    value = Formatters.formatTry(summary.pendingPayables),
                    valueColor = ErrorCrimson,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Empty state helper to try with demo data immediately
        if (recentEntries.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, GulerGold.copy(alpha = 0.4f)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoGraph,
                                contentDescription = null,
                                tint = GulerGoldDark,
                            )
                            Text(
                                text = "Temiz kasa ile hazırsınız",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                        Text(
                            text = "İsterseniz ilk gerçek kaydınızı yukarıdan ekleyin veya grafik ve raporları hemen görmek için örnek veri yükleyin.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onLoadDemoData,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GulerNavy,
                                    contentColor = Color.White,
                                ),
                                modifier = Modifier.testTag("acc_load_demo"),
                            ) {
                                Text("Örnek Veri Yükle")
                            }
                            OutlinedButton(
                                onClick = onQuickAddIncome,
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text("İlk Satışı Gir")
                            }
                        }
                    }
                }
            }
        } else {
            // Native Canvas Gelir vs Gider Chart
            item {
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
                            text = "Gelir / Gider Dengesi",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        val inc = summary.totalIncomeCompleted.toFloat().coerceAtLeast(0f)
                        val exp = summary.totalExpenseCompleted.toFloat().coerceAtLeast(0f)
                        val maxVal = maxOf(inc, exp, 1f)
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(104.dp),
                        ) {
                            val barW = size.width * 0.24f
                            val gap = size.width * 0.16f
                            val startX = (size.width - (barW * 2 + gap)) / 2f
                            val baseLine = size.height - 8.dp.toPx()
                            val usableH = baseLine - 8.dp.toPx()

                            val incH = (inc / maxVal) * usableH
                            val expH = (exp / maxVal) * usableH

                            drawLine(
                                color = Color(0xFFDDE2E9),
                                start = Offset(0f, baseLine),
                                end = Offset(size.width, baseLine),
                                strokeWidth = 2f,
                            )
                            drawRoundRect(
                                color = GulerEmerald,
                                topLeft = Offset(startX, baseLine - incH),
                                size = Size(barW, incH.coerceAtLeast(6f)),
                                cornerRadius = CornerRadius(12f, 12f),
                            )
                            drawRoundRect(
                                color = ErrorCrimson,
                                topLeft = Offset(startX + barW + gap, baseLine - expH),
                                size = Size(barW, expH.coerceAtLeast(6f)),
                                cornerRadius = CornerRadius(12f, 12f),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            Text("● Gelir (${Formatters.formatTry(summary.totalIncomeCompleted)})", style = MaterialTheme.typography.labelMedium, color = GulerEmerald)
                            Text("● Gider (${Formatters.formatTry(summary.totalExpenseCompleted)})", style = MaterialTheme.typography.labelMedium, color = ErrorCrimson)
                        }
                    }
                }
            }

            // Recent entries
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Son Hareketler",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "Tümü →",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = GulerGoldDark,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenLedger)
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                    )
                }
            }

            items(recentEntries.take(5), key = { it.id }) { entry ->
                AccountingEntryCompactCard(
                    entry = entry,
                    onToggleStatus = { onToggleEntryStatus(entry) },
                )
            }
        }
    }
}

@Composable
private fun MiniHeroMetric(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.08f),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = Color.White.copy(alpha = 0.72f),
            )
            Text(
                text = value,
                style = MonoPriceStyle.copy(fontSize = 14.sp),
                color = accent,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(19.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun KpiCard(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MonoPriceStyle.copy(fontSize = 17.sp),
                color = valueColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun AccountingEntryCompactCard(
    entry: AccountingEntryEntity,
    onToggleStatus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isIncome = entry.type == "GELIR"
    val color = if (isIncome) GulerEmerald else ErrorCrimson
    val isDone = entry.status == "Tamamlandı"

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isIncome) Icons.Outlined.ArrowDownward else Icons.Outlined.ArrowUpward,
                    contentDescription = entry.type,
                    tint = color,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${entry.category} · ${entry.paymentMethod}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = (if (isIncome) "+" else "-") + Formatters.formatTry(entry.amountTry),
                    style = MonoPriceStyle.copy(fontSize = 14.sp),
                    color = color,
                )
                Surface(
                    onClick = onToggleStatus,
                    shape = RoundedCornerShape(6.dp),
                    color = if (isDone) GulerEmerald.copy(alpha = 0.12f) else GulerGold.copy(alpha = 0.2f),
                ) {
                    Text(
                        text = entry.status,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (isDone) GulerEmerald else GulerGoldDark,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
            }
        }
    }
}
