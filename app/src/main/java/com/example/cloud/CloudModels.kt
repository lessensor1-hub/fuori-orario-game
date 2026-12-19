package com.example.cloud

import androidx.annotation.Keep
import com.example.game.AppLanguage
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ShopType(
    val defaultNameIt: String,
    val defaultNameEn: String,
    val labelIt: String,
    val labelEn: String,
    val subtitleIt: String,
    val subtitleEn: String,
    val hidingLabelIt: String,
    val hidingLabelEn: String
) {
    ELECTRONICS(
        defaultNameIt = "MegaByte Store",
        defaultNameEn = "MegaByte Store",
        labelIt = "Elettronica",
        labelEn = "Electronics",
        subtitleIt = "Garanzie scadute, PC spenti e sconti espositore",
        subtitleEn = "Expired warranties, unplugged PCs & display discounts",
        hidingLabelIt = "Dietro Scaffale TV",
        hidingLabelEn = "Behind TV Shelf"
    ),
    CLOTHING(
        defaultNameIt = "Moda Caos",
        defaultNameEn = "Chaos Fashion",
        labelIt = "Abbigliamento",
        labelEn = "Clothing",
        subtitleIt = "Saldi 50%+50% gratis, camerini e taglie negate",
        subtitleEn = "50%+50% free math, fitting rooms & impossible sizes",
        hidingLabelIt = "Nel Camerino",
        hidingLabelEn = "In Fitting Room"
    ),
    RESTAURANT(
        defaultNameIt = "Bistrot Stress",
        defaultNameEn = "Stress Bistro",
        labelIt = "Ristorazione",
        labelEn = "Restaurant",
        subtitleIt = "Piatti spazzolati ma 'immangiabili' e arrivi alle 22:59",
        subtitleEn = "Clean plates yet 'inedible' & 10:59 PM walk-ins",
        hidingLabelIt = "Dietro il Pass",
        hidingLabelEn = "Behind Kitchen Pass"
    ),
    ACCESSORIES(
        defaultNameIt = "Chic & Luccichii",
        defaultNameEn = "Chic & Sparkle",
        labelIt = "Accessori",
        labelEn = "Accessories",
        subtitleIt = "Pacchetti regalo da 2€ e pagamenti in visibilità",
        subtitleEn = "Luxury gift wrap for €2 items & exposure offers",
        hidingLabelIt = "Sotto Banco Regali",
        hidingLabelEn = "Under Gift Counter"
    ),
    SUPERMARKET(
        defaultNameIt = "IperSclero",
        defaultNameEn = "HyperMart",
        labelIt = "Supermercato",
        labelEn = "Supermarket",
        subtitleIt = "Cassa veloce con 40 pezzi e prezzi del 2019",
        subtitleEn = "40 items in express lane & 'yesterday it was cheaper'",
        hidingLabelIt = "Dietro Pallet Offerte",
        hidingLabelEn = "Behind Promo Pallet"
    ),
    PHARMACY(
        defaultNameIt = "Farmacia Pazienza",
        defaultNameEn = "Patience Pharmacy",
        labelIt = "Farmacia",
        labelEn = "Pharmacy",
        subtitleIt = "Antibiotici senza ricetta e diagnosi da internet",
        subtitleEn = "No-prescription demands & Dr. Internet experts",
        hidingLabelIt = "Dietro Scaffale Rimedi",
        hidingLabelEn = "Behind Remedy Shelf"
    ),
    TOBACCONIST(
        defaultNameIt = "Tabacchi & Corsa",
        defaultNameEn = "Corner Newsstand",
        labelIt = "Tabaccheria",
        labelEn = "Tobacconist",
        subtitleIt = "Gratta e Vinci 'vincenti' e bollette alle 19:59",
        subtitleEn = "'Give me a winning scratch card' & last-second bills",
        hidingLabelIt = "Sotto Banco Lotto",
        hidingLabelEn = "Behind Lotto Desk"
    ),
    CAFE(
        defaultNameIt = "Bar Schiuma",
        defaultNameEn = "Foam Espresso Bar",
        labelIt = "Bar & Caffè",
        labelEn = "Coffee Bar",
        subtitleIt = "Caffè in vetro tiepido deca avena senza schiuma",
        subtitleEn = "Lukewarm decaf oat glass espresso with zero foam",
        hidingLabelIt = "Dietro Macchina Caffè",
        hidingLabelEn = "Behind Espresso Bar"
    );

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.IT) labelIt else labelEn
    fun subtitle(lang: AppLanguage): String = if (lang == AppLanguage.IT) subtitleIt else subtitleEn
    fun defaultName(lang: AppLanguage): String = if (lang == AppLanguage.IT) defaultNameIt else defaultNameEn
    fun hidingLabel(lang: AppLanguage): String = if (lang == AppLanguage.IT) hidingLabelIt else hidingLabelEn

    companion object {
        fun fromRaw(raw: String?): ShopType =
            entries.firstOrNull { it.name == raw } ?: ELECTRONICS
    }
}

data class PuppetAppearance(
    val badgeName: String = "Commesso",
    val skinToneIndex: Int = 1,
    val hairStyleIndex: Int = 0,
    val hairColorIndex: Int = 0,
    val accessoryIndex: Int = 0,
    val uniformColorIndex: Int = 0
)

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val badgeName: String = "Commesso",
    val language: String = "IT",
    val skinToneIndex: Long = 1L,
    val hairStyleIndex: Long = 0L,
    val hairColorIndex: Long = 0L,
    val accessoryIndex: Long = 0L,
    val uniformColorIndex: Long = 0L,
    val electronicsName: String = ShopType.ELECTRONICS.defaultNameIt,
    val electronicsTheme: Long = 0L,
    val clothingName: String = ShopType.CLOTHING.defaultNameIt,
    val clothingTheme: Long = 0L,
    val restaurantName: String = ShopType.RESTAURANT.defaultNameIt,
    val restaurantTheme: Long = 0L,
    val accessoriesName: String = ShopType.ACCESSORIES.defaultNameIt,
    val accessoriesTheme: Long = 0L,
    val supermarketName: String = ShopType.SUPERMARKET.defaultNameIt,
    val supermarketTheme: Long = 0L,
    val pharmacyName: String = ShopType.PHARMACY.defaultNameIt,
    val pharmacyTheme: Long = 0L,
    val tobacconistName: String = ShopType.TOBACCONIST.defaultNameIt,
    val tobacconistTheme: Long = 0L,
    val cafeName: String = ShopType.CAFE.defaultNameIt,
    val cafeTheme: Long = 0L,
    val unlockedQuoteIds: List<String> = emptyList(),
    val wishlistedPerks: List<String> = emptyList(),
    val totalEjected: Long = 0L,
    val gamesPlayed: Long = 0L,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun appLanguage(): AppLanguage = AppLanguage.fromCode(language)

    fun toAppearance(): PuppetAppearance = PuppetAppearance(
        badgeName = badgeName.ifBlank { "Commesso" },
        skinToneIndex = skinToneIndex.toInt().coerceIn(0, 5),
        hairStyleIndex = hairStyleIndex.toInt().coerceIn(0, 4),
        hairColorIndex = hairColorIndex.toInt().coerceIn(0, 5),
        accessoryIndex = accessoryIndex.toInt().coerceIn(0, 4),
        uniformColorIndex = uniformColorIndex.toInt().coerceIn(0, 5)
    )

    fun shopName(shop: ShopType): String = when (shop) {
        ShopType.ELECTRONICS -> electronicsName
        ShopType.CLOTHING -> clothingName
        ShopType.RESTAURANT -> restaurantName
        ShopType.ACCESSORIES -> accessoriesName
        ShopType.SUPERMARKET -> supermarketName
        ShopType.PHARMACY -> pharmacyName
        ShopType.TOBACCONIST -> tobacconistName
        ShopType.CAFE -> cafeName
    }.ifBlank { shop.defaultName(appLanguage()) }

    fun shopTheme(shop: ShopType): Int = when (shop) {
        ShopType.ELECTRONICS -> electronicsTheme
        ShopType.CLOTHING -> clothingTheme
        ShopType.RESTAURANT -> restaurantTheme
        ShopType.ACCESSORIES -> accessoriesTheme
        ShopType.SUPERMARKET -> supermarketTheme
        ShopType.PHARMACY -> pharmacyTheme
        ShopType.TOBACCONIST -> tobacconistTheme
        ShopType.CAFE -> cafeTheme
    }.toInt().coerceIn(0, 2)
}

@Keep
@IgnoreExtraProperties
data class LeaderboardEntryDoc(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val visibility: String = "public",
    val badgeName: String = "Commesso",
    val skinToneIndex: Long = 1L,
    val hairStyleIndex: Long = 0L,
    val hairColorIndex: Long = 0L,
    val accessoryIndex: Long = 0L,
    val uniformColorIndex: Long = 0L,
    val favoriteShop: String = ShopType.ELECTRONICS.name,
    val favoriteShopName: String = ShopType.ELECTRONICS.defaultNameIt,
    val bestElectronics: Long = 0L,
    val bestClothing: Long = 0L,
    val bestRestaurant: Long = 0L,
    val bestAccessories: Long = 0L,
    val bestSupermarket: Long = 0L,
    val bestPharmacy: Long = 0L,
    val bestTobacconist: Long = 0L,
    val bestCafe: Long = 0L,
    val totalScore: Long = 0L,
    val totalEjected: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toAppearance(): PuppetAppearance = PuppetAppearance(
        badgeName = badgeName.ifBlank { "Commesso" },
        skinToneIndex = skinToneIndex.toInt().coerceIn(0, 5),
        hairStyleIndex = hairStyleIndex.toInt().coerceIn(0, 4),
        hairColorIndex = hairColorIndex.toInt().coerceIn(0, 5),
        accessoryIndex = accessoryIndex.toInt().coerceIn(0, 4),
        uniformColorIndex = uniformColorIndex.toInt().coerceIn(0, 5)
    )

    fun scoreFor(shop: ShopType?): Int = when (shop) {
        null -> totalScore.toInt()
        ShopType.ELECTRONICS -> bestElectronics.toInt()
        ShopType.CLOTHING -> bestClothing.toInt()
        ShopType.RESTAURANT -> bestRestaurant.toInt()
        ShopType.ACCESSORIES -> bestAccessories.toInt()
        ShopType.SUPERMARKET -> bestSupermarket.toInt()
        ShopType.PHARMACY -> bestPharmacy.toInt()
        ShopType.TOBACCONIST -> bestTobacconist.toInt()
        ShopType.CAFE -> bestCafe.toInt()
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
