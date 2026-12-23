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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.catalog.GulerCatalog
import com.example.data.model.Product
import com.example.data.model.ProductCategory
import com.example.ui.components.PriceDisclaimerNote
import com.example.ui.components.ProductGridCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TrustPill
import com.example.ui.theme.GulerGold
import com.example.ui.theme.GulerGoldBright
import com.example.ui.theme.GulerNavy
import com.example.ui.theme.GulerNavyDeep
import com.example.ui.theme.GulerNavyLight
import com.example.ui.theme.MonoCodeStyle

@Composable
fun HomeScreen(
    favoriteIds: Set<String>,
    onOpenCatalog: (ProductCategory?) -> Unit,
    onOpenProduct: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val acousticProducts = remember { GulerCatalog.byCategory(ProductCategory.AKUSTIK_LAMBIRI) }
    val decorativeProducts = remember { GulerCatalog.byCategory(ProductCategory.DEKORATIF_KAROPAN) }
    val pvcFeatured = remember {
        GulerCatalog.byCategory(ProductCategory.PVC_KAROPAN).filter { it.isFeatured }
    }
    val klipinProducts = remember { GulerCatalog.byCategory(ProductCategory.METAL_KLIPIN) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        // Brand top bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 10.dp),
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
                            .height(38.dp)
                            .width(102.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(GulerNavyDeep),
                    )
                    Column {
                        Text(
                            text = "Tavan & Duvar",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "27 Katalog Modeli",
                            style = MonoCodeStyle.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier.testTag("home_search_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Ürün ara",
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
        }

        // Architectural Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(GulerNavyDeep, GulerNavy, GulerNavyLight)
                        )
                    )
                    .clickable { onOpenCatalog(null) }
                    .testTag("home_hero_banner"),
            ) {
                // Overlapping decorative swatch tiles on the right edge for architectural depth
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy((-18).dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.prod_dek_labirent_siyah),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White),
                    )
                    Image(
                        painter = painterResource(id = R.drawable.prod_akustik_01_ceviz),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(92.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(GulerGold.copy(alpha = 0.25f))
                            .padding(2.dp)
                            .clip(RoundedCornerShape(14.dp)),
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.68f)
                        .padding(20.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = GulerGold.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, GulerGold.copy(alpha = 0.45f)),
                    ) {
                        Text(
                            text = "2026 ÜRÜN KATALOĞU",
                            style = MonoCodeStyle.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = GulerGoldBright,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Yaşam Alanlarına Mimari Dokunuş",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Akustik lambiri, karopan ve metal klipin sistemleri.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.80f),
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { onOpenCatalog(null) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GulerGold,
                            contentColor = GulerNavyDeep,
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("hero_explore_button"),
                    ) {
                        Text(
                            text = "Kataloğu İncele",
                            style = MaterialTheme.typography.labelLarge,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }

        // Quick trust badges
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                item { TrustPill(Icons.Outlined.WaterDrop, "%100 Suya Dayanıklı") }
                item { TrustPill(Icons.Outlined.Layers, "Kolay Geçme Montaj") }
                item { TrustPill(Icons.Outlined.Verified, "Uzun Ömürlü Yapı") }
            }
        }

        // Category strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "Ürün Kategorileri",
                    actionLabel = "Tümü (27)",
                    onAction = { onOpenCatalog(null) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(ProductCategory.entries) { category ->
                        val count = remember(category) { GulerCatalog.byCategory(category).size }
                        CategoryShowcaseCard(
                            category = category,
                            count = count,
                            onClick = { onOpenCatalog(category) },
                        )
                    }
                }
            }
        }

        // m² Calculator Highlight Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable {
                        onOpenProduct(acousticProducts.first())
                    }
                    .testTag("home_calculator_banner"),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(1.dp, GulerGold.copy(alpha = 0.35f)),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = GulerNavy,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Calculate,
                                contentDescription = null,
                                tint = GulerGoldBright,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "m² Alan & Adet Hesaplayıcı",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Text(
                            text = "Her ürün detayında oda ölçünüzü girip gerekli panel adedini anında hesaplayın.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.80f),
                        )
                    }
                }
            }
        }

        // Featured: Akustik Lambiri Koleksiyonu
        item {
            HorizontalProductSection(
                title = "Akustik Lambiri Modelleri",
                products = acousticProducts,
                favoriteIds = favoriteIds,
                onSeeAll = { onOpenCatalog(ProductCategory.AKUSTIK_LAMBIRI) },
                onOpenProduct = onOpenProduct,
                onAddToCart = onAddToCart,
                onToggleFavorite = onToggleFavorite,
            )
        }

        // Featured: Dekoratif Karopan
        item {
            HorizontalProductSection(
                title = "60×60 Dekoratif Karopan",
                products = decorativeProducts,
                favoriteIds = favoriteIds,
                onSeeAll = { onOpenCatalog(ProductCategory.DEKORATIF_KAROPAN) },
                onOpenProduct = onOpenProduct,
                onAddToCart = onAddToCart,
                onToggleFavorite = onToggleFavorite,
            )
        }

        // Featured: PVC Karopan
        item {
            HorizontalProductSection(
                title = "Öne Çıkan PVC Karopan",
                products = pvcFeatured,
                favoriteIds = favoriteIds,
                onSeeAll = { onOpenCatalog(ProductCategory.PVC_KAROPAN) },
                onOpenProduct = onOpenProduct,
                onAddToCart = onAddToCart,
                onToggleFavorite = onToggleFavorite,
            )
        }

        // Featured: Metal Klipin pair
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SectionHeader(
                    title = "Metal Klipin Tavan Sistemleri",
                    actionLabel = "İncele",
                    onAction = { onOpenCatalog(ProductCategory.METAL_KLIPIN) },
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    klipinProducts.forEach { product ->
                        ProductGridCard(
                            product = product,
                            isFavorite = product.id in favoriteIds,
                            onClick = { onOpenProduct(product) },
                            onAddToCart = { onAddToCart(product) },
                            onToggleFavorite = { onToggleFavorite(product.id) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Transparent reference price notice
        item {
            PriceDisclaimerNote(modifier = Modifier.padding(horizontal = 16.dp))
        }
    }
}

@Composable
private fun CategoryShowcaseCard(
    category: ProductCategory,
    count: Int,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .width(136.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("category_card_${category.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White),
            ) {
                Image(
                    painter = painterResource(id = category.coverImage),
                    contentDescription = category.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = category.shortTitle,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "$count model · ${category.specBadge}",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun HorizontalProductSection(
    title: String,
    products: List<Product>,
    favoriteIds: Set<String>,
    onSeeAll: () -> Unit,
    onOpenProduct: (Product) -> Unit,
    onAddToCart: (Product) -> Unit,
    onToggleFavorite: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionHeader(
            title = title,
            actionLabel = "Tümünü Gör",
            onAction = onSeeAll,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(products, key = { it.id }) { product ->
                ProductGridCard(
                    product = product,
                    isFavorite = product.id in favoriteIds,
                    onClick = { onOpenProduct(product) },
                    onAddToCart = { onAddToCart(product) },
                    onToggleFavorite = { onToggleFavorite(product.id) },
                    modifier = Modifier.width(172.dp),
                )
            }
        }
    }
}
