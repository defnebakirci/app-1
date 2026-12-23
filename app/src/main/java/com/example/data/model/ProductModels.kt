package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

enum class ProductCategory(
    val id: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val specBadge: String,
    @DrawableRes val coverImage: Int,
) {
    DEKORATIF_KAROPAN(
        id = "dekoratif_karopan",
        title = "Dekoratif Karopan",
        shortTitle = "Dekoratif",
        subtitle = "Fileli · Hava Alan · Işık Geçiren",
        specBadge = "60×60 cm",
        coverImage = R.drawable.prod_dek_labirent_siyah,
    ),
    PVC_KAROPAN(
        id = "pvc_karopan",
        title = "PVC Karopan",
        shortTitle = "PVC",
        subtitle = "Su Geçirmez · Kolay Montaj",
        specBadge = "60×60 cm",
        coverImage = R.drawable.prod_pvc_10_venus_gold,
    ),
    STANDART_KAROPAN(
        id = "standart_karopan",
        title = "Standart Karopan",
        shortTitle = "Standart",
        subtitle = "Ekonomik Seri · Yüksek Yoğunluk",
        specBadge = "60×60 cm",
        coverImage = R.drawable.prod_std_dunya,
    ),
    AKUSTIK_LAMBIRI(
        id = "akustik_lambiri",
        title = "Akustik Lambiri",
        shortTitle = "Akustik",
        subtitle = "12×290 cm · 12 mm · Suya Dayanıklı",
        specBadge = "12×290 cm",
        coverImage = R.drawable.prod_akustik_01_ceviz,
    ),
    METAL_KLIPIN(
        id = "metal_klipin",
        title = "Metal Klipin",
        shortTitle = "Klipin",
        subtitle = "Akustik Perforasyon · Metal Panel",
        specBadge = "30×30 / 60×60",
        coverImage = R.drawable.prod_klipin_60x60,
    ),
    ;

    companion object {
        fun fromId(id: String): ProductCategory = entries.firstOrNull { it.id == id } ?: PVC_KAROPAN
    }
}

enum class SortOption(val label: String) {
    RECOMMENDED("Önerilen"),
    PRICE_ASC("Fiyat: Artan"),
    PRICE_DESC("Fiyat: Azalan"),
    NAME_ASC("İsim: A–Z"),
}

data class Product(
    val id: String,
    val sku: String,
    val name: String,
    val shortName: String,
    val category: ProductCategory,
    val dimensionLabel: String,
    val panelWidthM: Double,
    val panelLengthM: Double,
    val coverageSqm: Double,
    val thicknessLabel: String?,
    val unitPriceTry: Double,
    val unitLabel: String,
    val packInfo: String,
    val material: String,
    val badge: String?,
    val description: String,
    val highlights: List<String>,
    val isFeatured: Boolean,
    @DrawableRes val imageRes: Int,
) {
    val pricePerSqm: Double
        get() = if (coverageSqm > 0.0) unitPriceTry / coverageSqm else unitPriceTry
}

data class CartItemUi(
    val product: Product,
    val quantity: Int,
) {
    val lineTotalTry: Double get() = product.unitPriceTry * quantity
    val totalAreaSqm: Double get() = product.coverageSqm * quantity
}
