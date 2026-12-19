package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.cloud.PuppetAppearance
import com.example.cloud.ShopType

data class ShopThemePalette(
    val nameIt: String,
    val nameEn: String,
    val floorA: Color,
    val floorB: Color,
    val wallLeft: Color,
    val wallRight: Color,
    val accent: Color,
    val furnitureTop: Color,
    val furnitureSide: Color,
    val hideSpotColor: Color
) {
    fun name(lang: AppLanguage): String = if (lang == AppLanguage.IT) nameIt else nameEn
}

data class FurnitureProp(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val depth: Float,
    val height: Float,
    val isHidingSpot: Boolean = false,
    val labelIt: String = "",
    val labelEn: String = ""
)

data class SupporterPerk(
    val id: String,
    val titleIt: String,
    val titleEn: String,
    val subtitleIt: String,
    val subtitleEn: String,
    val priceHintIt: String,
    val priceHintEn: String,
    val badgeIt: String,
    val badgeEn: String,
    val previewUniformIndex: Int,
    val previewAccessoryIndex: Int
)

object PuppetPalettes {
    val skinTones = listOf(
        Color(0xFFFFDFC4),
        Color(0xFFF3C69F),
        Color(0xFFE0A97D),
        Color(0xFFC68658),
        Color(0xFF9E623D),
        Color(0xFF6B3F26)
    )

    val hairColors = listOf(
        Color(0xFF2B2220),
        Color(0xFF6B4226),
        Color(0xFFD9A441),
        Color(0xFFB83B2A),
        Color(0xFF7B8794),
        Color(0xFF7C3AED)
    )

    val uniformColors = listOf(
        Color(0xFFFF5A5F), // Retail Coral
        Color(0xFF2563EB), // Tech Blue
        Color(0xFF10B981), // Pharmacy Mint
        Color(0xFFF59E0B), // Bistro Amber
        Color(0xFF8B5CF6), // Boutique Violet
        Color(0xFF1F2937)  // Barista Charcoal
    )

    val hairStyleLabels = listOf(
        BilingualText("Ciuffo", "Quiff"),
        BilingualText("Caschetto", "Bob"),
        BilingualText("Riccioli", "Curly"),
        BilingualText("Codino", "Bun"),
        BilingualText("Corti", "Short")
    )

    val accessoryLabels = listOf(
        BilingualText("Nessuno", "None"),
        BilingualText("Occhiali", "Glasses"),
        BilingualText("Auricolare", "Headset"),
        BilingualText("Fascia Zen", "Headband"),
        BilingualText("Papillon", "Bow Tie")
    )

    val supporterPerks = listOf(
        SupporterPerk(
            id = "coffee_pass",
            titleIt = "Pass Caffè del Commesso",
            titleEn = "Clerk Coffee Pass",
            subtitleIt = "Solo cosmetico: badge oro in classifica, auricolare VIP e temi pastello extra. Zero pay-to-win!",
            subtitleEn = "Cosmetic only: gold leaderboard badge, VIP headset & extra pastel themes. Zero pay-to-win!",
            priceHintIt = "In arrivo • 1,99 €",
            priceHintEn = "Coming Soon • €1.99",
            badgeIt = "COSMETICO",
            badgeEn = "COSMETIC",
            previewUniformIndex = 3,
            previewAccessoryIndex = 2
        ),
        SupporterPerk(
            id = "deluxe_uniforms",
            titleIt = "Collezione Divise Deluxe",
            titleEn = "Deluxe Uniform Pack",
            subtitleIt = "Grembiule da Barista Chic, giacca Cyber Neon e papillon da Direttore per personalizzare il tuo puppet 3D.",
            subtitleEn = "Chic Barista apron, Cyber Neon jacket & Director bow tie to style your 3D puppet.",
            priceHintIt = "In arrivo • 2,99 €",
            priceHintEn = "Coming Soon • €2.99",
            badgeIt = "STILE 3D",
            badgeEn = "3D STYLE",
            previewUniformIndex = 4,
            previewAccessoryIndex = 4
        ),
        SupporterPerk(
            id = "tip_jar",
            titleIt = "Offri un Caffè allo Sviluppatore",
            titleEn = "Buy the Dev an Espresso",
            subtitleIt = "Supporto volontario e non invasivo per mantenere il gioco senza pubblicità fastidiose e aggiungere nuovi reparti.",
            subtitleEn = "Optional, non-invasive support to keep the game free of intrusive ads and fund new shops.",
            priceHintIt = "In arrivo • 0,99 €",
            priceHintEn = "Coming Soon • €0.99",
            badgeIt = "SOSTIENI",
            badgeEn = "SUPPORT",
            previewUniformIndex = 5,
            previewAccessoryIndex = 1
        )
    )

    fun applyPreview(base: PuppetAppearance, perk: SupporterPerk): PuppetAppearance =
        base.copy(
            uniformColorIndex = perk.previewUniformIndex,
            accessoryIndex = perk.previewAccessoryIndex
        )
}

object ShopCatalog {

    fun themesFor(shop: ShopType): List<ShopThemePalette> = when (shop) {
        ShopType.ELECTRONICS -> listOf(
            ShopThemePalette("Tech Blu", "Tech Blue", Color(0xFFE8F1FF), Color(0xFFD9E7FF), Color(0xFF3B82F6), Color(0xFF1D4ED8), Color(0xFF2563EB), Color(0xFF60A5FA), Color(0xFF2563EB), Color(0xFF10B981)),
            ShopThemePalette("Cyber Notte", "Cyber Night", Color(0xFFCBD5E1), Color(0xFFBAC8DC), Color(0xFF334155), Color(0xFF1E293B), Color(0xFF06B6D4), Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFF14B8A6)),
            ShopThemePalette("Showroom Ghiaccio", "Ice Showroom", Color(0xFFF1F5F9), Color(0xFFE2E8F0), Color(0xFF6366F1), Color(0xFF4338CA), Color(0xFF4F46E5), Color(0xFFA5B4FC), Color(0xFF6366F1), Color(0xFF10B981))
        )
        ShopType.CLOTHING -> listOf(
            ShopThemePalette("Boutique Pesca", "Peach Boutique", Color(0xFFFFF1E6), Color(0xFFFFE4D1), Color(0xFFFB7185), Color(0xFFE11D48), Color(0xFFEC4899), Color(0xFFFDA4AF), Color(0xFFF43F5E), Color(0xFF10B981)),
            ShopThemePalette("Minimal Crema", "Minimal Cream", Color(0xFFFAF6F0), Color(0xFFF0E7DA), Color(0xFFD6B588), Color(0xFFB38E5D), Color(0xFFD97706), Color(0xFFE7D3B7), Color(0xFFC29B6B), Color(0xFF10B981)),
            ShopThemePalette("Saldi Corallo", "Sale Coral", Color(0xFFFFEAEA), Color(0xFFFFD6D6), Color(0xFFFF5A5F), Color(0xFFD63840), Color(0xFFFF5A5F), Color(0xFFFF9A9E), Color(0xFFE5484D), Color(0xFF10B981))
        )
        ShopType.RESTAURANT -> listOf(
            ShopThemePalette("Trattoria Legno", "Wood Trattoria", Color(0xFFFFF4E0), Color(0xFFF8E3C0), Color(0xFFEA580C), Color(0xFFC2410C), Color(0xFFEA580C), Color(0xFFD97706), Color(0xFFB45309), Color(0xFF10B981)),
            ShopThemePalette("Bistrot Verde", "Green Bistro", Color(0xFFECFDF5), Color(0xFFD1FAE5), Color(0xFF059669), Color(0xFF047857), Color(0xFF10B981), Color(0xFF34D399), Color(0xFF059669), Color(0xFFF59E0B)),
            ShopThemePalette("Lounge Ambra", "Amber Lounge", Color(0xFFFEF3C7), Color(0xFFFDE68A), Color(0xFFB45309), Color(0xFF92400E), Color(0xFFD97706), Color(0xFFF59E0B), Color(0xFFB45309), Color(0xFF10B981))
        )
        ShopType.ACCESSORIES -> listOf(
            ShopThemePalette("Lavanda & Oro", "Lavender Gold", Color(0xFFF5F3FF), Color(0xFFEDE9FE), Color(0xFF8B5CF6), Color(0xFF6D28D9), Color(0xFF8B5CF6), Color(0xFFC4B5FD), Color(0xFF7C3AED), Color(0xFF10B981)),
            ShopThemePalette("Vetrina Smeraldo", "Emerald Showcase", Color(0xFFE6FFFA), Color(0xFFCCFBF1), Color(0xFF0D9488), Color(0xFF0F766E), Color(0xFF14B8A6), Color(0xFF5EEAD4), Color(0xFF0D9488), Color(0xFFF59E0B)),
            ShopThemePalette("Rosa Chic", "Chic Rose", Color(0xFFFDF2F8), Color(0xFFFCE7F3), Color(0xFFDB2777), Color(0xFFBE185D), Color(0xFFEC4899), Color(0xFFF9A8D4), Color(0xFFDB2777), Color(0xFF10B981))
        )
        ShopType.SUPERMARKET -> listOf(
            ShopThemePalette("Corsia Gialla", "Promo Yellow", Color(0xFFFFFBEB), Color(0xFFFEF3C7), Color(0xFFEF4444), Color(0xFFDC2626), Color(0xFFEF4444), Color(0xFFFBBF24), Color(0xFFD97706), Color(0xFF10B981)),
            ShopThemePalette("Banco Freschi", "Fresh Market", Color(0xFFF0FDF4), Color(0xFFDCFCE7), Color(0xFF16A34A), Color(0xFF15803D), Color(0xFF22C55E), Color(0xFF86EFAC), Color(0xFF16A34A), Color(0xFF2563EB)),
            ShopThemePalette("Iper Blu", "Hyper Blue", Color(0xFFEFF6FF), Color(0xFFDBEAFE), Color(0xFF0284C7), Color(0xFF0369A1), Color(0xFF0284C7), Color(0xFF7DD3FC), Color(0xFF0284C7), Color(0xFF10B981))
        )
        ShopType.PHARMACY -> listOf(
            ShopThemePalette("Croce Verde", "Green Cross", Color(0xFFF0FDF4), Color(0xFFDCFCE7), Color(0xFF10B981), Color(0xFF059669), Color(0xFF10B981), Color(0xFF6EE7B7), Color(0xFF059669), Color(0xFF2563EB)),
            ShopThemePalette("Clinica Azzurra", "Sky Clinic", Color(0xFFF0F9FF), Color(0xFFE0F2FE), Color(0xFF0EA5E9), Color(0xFF0284C7), Color(0xFF0EA5E9), Color(0xFF7DD3FC), Color(0xFF0284C7), Color(0xFF10B981)),
            ShopThemePalette("Erboristeria", "Herbal Calm", Color(0xFFF7FEE7), Color(0xFFECFCCB), Color(0xFF65A30D), Color(0xFF4D7C0F), Color(0xFF84CC16), Color(0xFFBEF264), Color(0xFF65A30D), Color(0xFF0D9488))
        )
        ShopType.TOBACCONIST -> listOf(
            ShopThemePalette("Tabacchi Classico", "Classic Corner", Color(0xFFF8FAFC), Color(0xFFE2E8F0), Color(0xFF1D4ED8), Color(0xFF1E3A8A), Color(0xFF1D4ED8), Color(0xFF93C5FD), Color(0xFF2563EB), Color(0xFF10B981)),
            ShopThemePalette("Edicola Retro", "Retro Newsstand", Color(0xFFFFF7ED), Color(0xFFFFEDD5), Color(0xFFD97706), Color(0xFFB45309), Color(0xFFEA580C), Color(0xFFFDBA74), Color(0xFFEA580C), Color(0xFF10B981)),
            ShopThemePalette("Lotto Oro", "Lucky Gold", Color(0xFFFEFCE8), Color(0xFFFEF9C3), Color(0xFFCA8A04), Color(0xFFA16207), Color(0xFFEAB308), Color(0xFFFDE047), Color(0xFFCA8A04), Color(0xFF10B981))
        )
        ShopType.CAFE -> listOf(
            ShopThemePalette("Espresso Crema", "Espresso Cream", Color(0xFFFFF7ED), Color(0xFFF5E6D3), Color(0xFF92400E), Color(0xFF78350F), Color(0xFFB45309), Color(0xFFD97706), Color(0xFF92400E), Color(0xFF10B981)),
            ShopThemePalette("Pasticceria Menta", "Mint Pastry", Color(0xFFECFDF5), Color(0xFFD1FAE5), Color(0xFF14B8A6), Color(0xFF0F766E), Color(0xFF14B8A6), Color(0xFF5EEAD4), Color(0xFF0D9488), Color(0xFFF59E0B)),
            ShopThemePalette("Caffè Lampone", "Berry Cafe", Color(0xFFFFF1F2), Color(0xFFFFE4E6), Color(0xFFE11D48), Color(0xFFBE123C), Color(0xFFF43F5E), Color(0xFFFDA4AF), Color(0xFFE11D48), Color(0xFF10B981))
        )
    }

    fun themeFor(shop: ShopType, index: Int): ShopThemePalette {
        val list = themesFor(shop)
        return list[index.coerceIn(0, list.lastIndex)]
    }

    /**
     * Generates distinct, playable isometric furniture & hiding spot layouts on a 10x10 floor grid.
     */
    fun furnitureFor(shop: ShopType): List<FurnitureProp> = when (shop) {
        ShopType.ELECTRONICS -> listOf(
            FurnitureProp("tv_wall", 1.2f, 1.0f, 2.2f, 0.9f, 1.35f, true, "Scaffale TV", "TV Wall"),
            FurnitureProp("phone_isle", 4.4f, 3.8f, 1.7f, 1.5f, 0.95f, false, "Isola Telefoni", "Phone Island"),
            FurnitureProp("help_desk", 7.2f, 1.3f, 1.6f, 2.0f, 1.05f, true, "Banco Assistenza", "Tech Desk"),
            FurnitureProp("fridge_row", 1.4f, 6.7f, 1.9f, 1.2f, 1.45f, true, "Frigoriferi", "Appliances"),
            FurnitureProp("console_rack", 6.8f, 6.8f, 1.8f, 1.0f, 1.1f, false, "Console", "Consoles")
        )
        ShopType.CLOTHING -> listOf(
            FurnitureProp("fitting_1", 1.0f, 1.1f, 1.6f, 1.6f, 1.55f, true, "Camerino 1", "Fitting Booth"),
            FurnitureProp("sale_table", 4.3f, 3.6f, 1.8f, 1.4f, 0.85f, false, "Tavolo Saldi", "Sale Table"),
            FurnitureProp("coat_rack", 7.1f, 1.5f, 1.7f, 1.1f, 1.35f, true, "Stand Cappotti", "Coat Rack"),
            FurnitureProp("mannequins", 1.6f, 6.8f, 1.8f, 1.1f, 1.3f, true, "Manichini", "Mannequins"),
            FurnitureProp("denim_stack", 6.7f, 6.5f, 1.9f, 1.2f, 0.95f, false, "Scaffale Jeans", "Denim Table")
        )
        ShopType.RESTAURANT -> listOf(
            FurnitureProp("kitchen_pass", 1.1f, 1.0f, 2.4f, 1.0f, 1.15f, true, "Pass Cucina", "Kitchen Pass"),
            FurnitureProp("table_a", 4.4f, 2.8f, 1.4f, 1.4f, 0.82f, false, "Tavolo 1", "Table 1"),
            FurnitureProp("table_b", 4.4f, 6.2f, 1.4f, 1.4f, 0.82f, false, "Tavolo 2", "Table 2"),
            FurnitureProp("bar_desk", 7.3f, 1.5f, 1.4f, 2.3f, 1.1f, true, "Bancone Bar", "Bar Counter"),
            FurnitureProp("plant_div", 1.4f, 6.7f, 1.8f, 1.0f, 1.35f, true, "Separé Piante", "Plant Divider")
        )
        ShopType.ACCESSORIES -> listOf(
            FurnitureProp("gift_counter", 1.1f, 1.2f, 2.2f, 1.1f, 1.1f, true, "Banco Regali", "Gift Counter"),
            FurnitureProp("jewel_case", 4.4f, 4.1f, 1.6f, 1.6f, 1.05f, false, "Vetrina Gioielli", "Jewelry Case"),
            FurnitureProp("bag_wall", 7.2f, 1.4f, 1.5f, 2.1f, 1.4f, true, "Espositore Borse", "Bag Display"),
            FurnitureProp("mirror_col", 1.5f, 6.7f, 1.5f, 1.5f, 1.5f, true, "Colonna Specchi", "Mirror Pillar"),
            FurnitureProp("shades_stand", 6.9f, 6.7f, 1.6f, 1.2f, 1.15f, false, "Occhiali", "Sunglasses")
        )
        ShopType.SUPERMARKET -> listOf(
            FurnitureProp("aisle_1", 1.4f, 1.4f, 1.3f, 3.0f, 1.45f, true, "Corsia Offerte", "Promo Aisle"),
            FurnitureProp("aisle_2", 4.5f, 2.4f, 1.3f, 3.2f, 1.45f, false, "Corsia Pasta", "Pasta Aisle"),
            FurnitureProp("deli_counter", 7.2f, 1.2f, 1.5f, 2.4f, 1.1f, true, "Banco Salumi", "Deli Counter"),
            FurnitureProp("pallet_box", 1.5f, 6.9f, 1.9f, 1.3f, 1.15f, true, "Pallet Scorte", "Stock Pallet"),
            FurnitureProp("checkout", 6.8f, 6.8f, 1.9f, 1.1f, 0.95f, false, "Cassa Veloce", "Express Lane")
        )
        ShopType.PHARMACY -> listOf(
            FurnitureProp("rx_counter", 1.2f, 1.0f, 2.5f, 1.0f, 1.1f, true, "Banco Ricette", "Rx Counter"),
            FurnitureProp("vitamins", 4.4f, 3.9f, 1.6f, 1.5f, 1.2f, false, "Integratori", "Vitamins"),
            FurnitureProp("remedy_shelf", 7.3f, 1.4f, 1.4f, 2.2f, 1.45f, true, "Scaffale Rimedi", "Remedy Shelf"),
            FurnitureProp("dermo_stand", 1.4f, 6.7f, 1.8f, 1.1f, 1.3f, true, "Dermocosmesi", "Skincare"),
            FurnitureProp("scale_corner", 6.9f, 6.8f, 1.5f, 1.2f, 1.0f, false, "Bilancia", "Scale Booth")
        )
        ShopType.TOBACCONIST -> listOf(
            FurnitureProp("lotto_desk", 1.1f, 1.1f, 2.3f, 1.1f, 1.15f, true, "Banco Lotto", "Lotto Desk"),
            FurnitureProp("magazine_rack", 4.5f, 3.8f, 1.5f, 1.6f, 1.25f, false, "Espositore Riviste", "Magazines"),
            FurnitureProp("parcel_shelf", 7.2f, 1.4f, 1.5f, 2.0f, 1.4f, true, "Ritiro Pacchi", "Parcel Wall"),
            FurnitureProp("scratch_stand", 1.5f, 6.7f, 1.7f, 1.2f, 1.2f, true, "Gratta & Vinci", "Scratch Desk"),
            FurnitureProp("candy_isle", 6.8f, 6.8f, 1.7f, 1.1f, 0.95f, false, "Caramelle", "Sweets Rack")
        )
        ShopType.CAFE -> listOf(
            FurnitureProp("espresso_bar", 1.1f, 1.0f, 2.6f, 1.1f, 1.15f, true, "Macchina Caffè", "Espresso Bar"),
            FurnitureProp("pastry_case", 4.3f, 3.4f, 1.7f, 1.3f, 1.05f, false, "Vetrina Cornetti", "Pastry Case"),
            FurnitureProp("high_bar", 7.3f, 1.5f, 1.3f, 2.3f, 1.2f, true, "Bancone Alto", "High Counter"),
            FurnitureProp("coffee_bags", 1.5f, 6.8f, 1.8f, 1.1f, 1.3f, true, "Sacchi Caffè", "Roast Shelf"),
            FurnitureProp("bistro_tbl", 6.8f, 6.6f, 1.5f, 1.5f, 0.85f, false, "Tavolino", "Cafe Table")
        )
    }
}
