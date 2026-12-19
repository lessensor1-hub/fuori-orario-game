package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.cloud.ShopType
import com.example.cloud.UserProfileDoc
import com.example.game.AppCopy
import com.example.game.AppLanguage
import com.example.game.PuppetPalettes
import com.example.game.ShopCatalog
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberSoft
import com.example.ui.theme.DeepInk
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RageFlame
import com.example.ui.theme.RetailCoral
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SoftOutline
import com.example.ui.theme.StealthMint
import com.example.ui.theme.WarmCardTint
import com.example.ui.theme.WarmCreamBg

@Composable
fun CustomizerScreen(
    initialProfile: UserProfileDoc,
    initialShop: ShopType,
    startOnShopTab: Boolean,
    isSaving: Boolean,
    lang: AppLanguage,
    onSave: (UserProfileDoc) -> Unit,
    onBack: () -> Unit,
    foldState: FoldableUiState = FoldableUiState()
) {
    var draft by remember(initialProfile.userId, initialProfile.createdAt != null) {
        mutableStateOf(initialProfile)
    }
    var activeTab by remember(startOnShopTab) { mutableIntStateOf(if (startOnShopTab) 1 else 0) }
    var editingShop by remember(initialShop) { mutableStateOf(initialShop) }
    var previewRagePose by remember { mutableStateOf(false) }

    val currentShopTheme = ShopCatalog.themeFor(editingShop, draft.shopTheme(editingShop))

    val previewStage: @Composable (Modifier) -> Unit = { mod ->
        Surface(
            modifier = mod,
            color = currentShopTheme.floorA,
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(2.dp, currentShopTheme.accent.copy(alpha = 0.55f)),
            shadowElevation = 3.dp
        ) {
            if (foldState.isWideScreen && foldState.posture != FoldPosture.TABLETOP) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = PureWhite.copy(alpha = 0.9f),
                        shape = CircleShape,
                        border = BorderStroke(2.5.dp, currentShopTheme.accent)
                    ) {
                        PuppetPortraitCanvas(
                            appearance = draft.toAppearance(),
                            sizeDp = 136.dp,
                            isRaging = previewRagePose
                        )
                    }
                    Text(
                        text = draft.badgeName.ifBlank { "Commesso" },
                        style = MaterialTheme.typography.headlineLarge,
                        color = DeepInk,
                        maxLines = 1
                    )
                    Text(
                        text = "${editingShop.label(lang)}: ${draft.shopName(editingShop)}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = SlateInk,
                        maxLines = 1
                    )
                    Surface(
                        onClick = { previewRagePose = !previewRagePose },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("toggle_rage_preview_button"),
                        color = if (previewRagePose) RageFlame else PureWhite,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, if (previewRagePose) RageFlame else SoftOutline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = if (previewRagePose) CautionAmber else RageFlame,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (previewRagePose) {
                                    AppCopy.t(lang, "Posa Sfogo ON", "Rage Pose ON")
                                } else {
                                    AppCopy.t(lang, "Prova Sfogo", "Preview Rage")
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (previewRagePose) PureWhite else DeepInk
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        color = PureWhite.copy(alpha = 0.85f),
                        shape = CircleShape,
                        border = BorderStroke(2.dp, currentShopTheme.accent)
                    ) {
                        PuppetPortraitCanvas(
                            appearance = draft.toAppearance(),
                            sizeDp = 96.dp,
                            isRaging = previewRagePose
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = draft.badgeName.ifBlank { "Commesso" },
                            style = MaterialTheme.typography.headlineMedium,
                            color = DeepInk,
                            maxLines = 1
                        )
                        Text(
                            text = "${editingShop.label(lang)}: ${draft.shopName(editingShop)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateInk,
                            maxLines = 1
                        )
                        Surface(
                            onClick = { previewRagePose = !previewRagePose },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("toggle_rage_preview_button"),
                            color = if (previewRagePose) RageFlame else PureWhite,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, if (previewRagePose) RageFlame else SoftOutline)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = if (previewRagePose) CautionAmber else RageFlame,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (previewRagePose) {
                                        AppCopy.t(lang, "Posa Sfogo ON", "Rage Pose ON")
                                    } else {
                                        AppCopy.t(lang, "Prova Sfogo", "Preview Rage")
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (previewRagePose) PureWhite else DeepInk
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val saveButton: @Composable (Modifier) -> Unit = { mod ->
        Button(
            onClick = { onSave(draft) },
            enabled = !isSaving,
            modifier = mod
                .height(54.dp)
                .testTag("save_customization_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = RetailCoral,
                contentColor = PureWhite
            )
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.5.dp,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.width(8.dp))
            } else {
                Icon(Icons.Rounded.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = AppCopy.t(lang, "SALVA SUL CLOUD", "SAVE TO CLOUD"),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }

    val editorControls: @Composable (Modifier) -> Unit = { mod ->
        Column(
            modifier = mod.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!foldState.isWideScreen && foldState.posture != FoldPosture.TABLETOP) {
                previewStage(Modifier.fillMaxWidth())
            }

            // 2-Tab Selector: 3D Clerk vs Shop Theme
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TabPillButton(
                    selected = activeTab == 0,
                    icon = Icons.Rounded.FaceRetouchingNatural,
                    label = AppCopy.t(lang, "Commesso 3D", "3D Clerk"),
                    tag = "tab_clerk_customizer",
                    modifier = Modifier.weight(1f),
                    onClick = { activeTab = 0 }
                )
                TabPillButton(
                    selected = activeTab == 1,
                    icon = Icons.Rounded.Palette,
                    label = AppCopy.t(lang, "Tema Negozi", "Shop Themes"),
                    tag = "tab_shop_customizer",
                    modifier = Modifier.weight(1f),
                    onClick = { activeTab = 1 }
                )
            }

            if (activeTab == 0) {
                CustomizerCard {
                    Text(
                        text = AppCopy.t(lang, "Nome sul Badge", "Badge Name"),
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepInk
                    )
                    OutlinedTextField(
                        value = draft.badgeName,
                        onValueChange = { input ->
                            draft = draft.copy(badgeName = input.take(24))
                        },
                        singleLine = true,
                        placeholder = { Text(AppCopy.t(lang, "Es. Mario Rossi", "e.g. Alex")) },
                        supportingText = { Text("${draft.badgeName.length}/24") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("badge_name_input")
                    )
                }

                CustomizerCard {
                    ColorSwatchRow(
                        title = AppCopy.t(lang, "Tonalità Pelle", "Skin Tone"),
                        colors = PuppetPalettes.skinTones,
                        selectedIndex = draft.skinToneIndex.toInt(),
                        onSelect = { draft = draft.copy(skinToneIndex = it.toLong()) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = AppCopy.t(lang, "Acconciatura", "Hairstyle"),
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepInk
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PuppetPalettes.hairStyleLabels.indices.toList()) { idx ->
                            FilterChip(
                                selected = draft.hairStyleIndex.toInt() == idx,
                                onClick = { draft = draft.copy(hairStyleIndex = idx.toLong()) },
                                label = { Text(PuppetPalettes.hairStyleLabels[idx].get(lang)) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    ColorSwatchRow(
                        title = AppCopy.t(lang, "Colore Capelli", "Hair Color"),
                        colors = PuppetPalettes.hairColors,
                        selectedIndex = draft.hairColorIndex.toInt(),
                        onSelect = { draft = draft.copy(hairColorIndex = it.toLong()) }
                    )
                }

                CustomizerCard {
                    Text(
                        text = AppCopy.t(lang, "Accessorio", "Accessory"),
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepInk
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PuppetPalettes.accessoryLabels.indices.toList()) { idx ->
                            FilterChip(
                                selected = draft.accessoryIndex.toInt() == idx,
                                onClick = { draft = draft.copy(accessoryIndex = idx.toLong()) },
                                label = { Text(PuppetPalettes.accessoryLabels[idx].get(lang)) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    ColorSwatchRow(
                        title = AppCopy.t(lang, "Colore Divisa / Grembiule", "Uniform / Apron Color"),
                        colors = PuppetPalettes.uniformColors,
                        selectedIndex = draft.uniformColorIndex.toInt(),
                        onSelect = { draft = draft.copy(uniformColorIndex = it.toLong()) }
                    )
                }
            } else {
                CustomizerCard {
                    Text(
                        text = AppCopy.t(lang, "Seleziona Negozio (8 Reparti)", "Select Shop (8 Stores)"),
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepInk
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ShopType.entries) { shop ->
                            FilterChip(
                                selected = editingShop == shop,
                                onClick = { editingShop = shop },
                                leadingIcon = {
                                    Icon(
                                        imageVector = shop.iconVector(),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(shop.label(lang)) }
                            )
                        }
                    }
                }

                CustomizerCard {
                    Text(
                        text = AppCopy.t(lang, "Insegna del Negozio", "Custom Shop Sign"),
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepInk
                    )
                    val currentSign = draft.rawShopName(editingShop)
                    OutlinedTextField(
                        value = currentSign,
                        onValueChange = { input ->
                            draft = draft.withShopName(editingShop, input.take(28))
                        },
                        singleLine = true,
                        placeholder = { Text(editingShop.defaultName(lang)) },
                        supportingText = { Text("${currentSign.length}/28") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("shop_sign_input")
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = AppCopy.t(lang, "Palette Arredo Isometrico", "Isometric Decor Palette"),
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepInk
                    )
                    val themes = ShopCatalog.themesFor(editingShop)
                    themes.forEachIndexed { idx, palette ->
                        val selected = draft.shopTheme(editingShop) == idx
                        Surface(
                            onClick = { draft = draft.withShopTheme(editingShop, idx) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shop_palette_option_$idx"),
                            color = if (selected) CautionAmberSoft else WarmCardTint,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) palette.accent else SoftOutline
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(palette.floorB)
                                                .border(1.dp, DeepInk.copy(alpha = 0.2f), CircleShape)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(palette.accent)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(palette.furnitureTop)
                                        )
                                    }
                                    Text(
                                        text = palette.name(lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DeepInk
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = StealthMint
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCreamBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (foldState.isWideScreen) 1080.dp else 600.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!foldState.useNavigationRail) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("customizer_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = AppCopy.t(lang, "Torna indietro", "Back"),
                            tint = DeepInk
                        )
                    }
                }
                Text(
                    text = AppCopy.t(lang, "Personalizza", "Customize"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = DeepInk,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = if (foldState.useNavigationRail) 12.dp else 0.dp)
                )
            }

            when {
                foldState.posture == FoldPosture.TABLETOP -> {
                    TabletopSplitLayout(
                        foldState = foldState,
                        modifier = Modifier.weight(1f),
                        topPane = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                previewStage(Modifier.fillMaxWidth())
                            }
                        },
                        bottomPane = {
                            Column(modifier = Modifier.fillMaxSize()) {
                                editorControls(
                                    Modifier
                                        .weight(1f)
                                        .padding(horizontal = 16.dp)
                                )
                                Surface(color = PureWhite, shadowElevation = 8.dp) {
                                    saveButton(
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    )
                }

                foldState.isWideScreen -> {
                    BookSplitLayout(
                        foldState = foldState,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .testTag("customizer_two_pane_wide"),
                        leftWeight = 0.42f,
                        leftPane = {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
                            ) {
                                previewStage(Modifier.fillMaxWidth())
                                saveButton(Modifier.fillMaxWidth())
                            }
                        },
                        rightPane = {
                            editorControls(Modifier.fillMaxSize())
                        }
                    )
                }

                else -> {
                    editorControls(
                        Modifier
                            .weight(1f)
                            .padding(horizontal = 16.dp)
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = PureWhite,
                        shadowElevation = 8.dp
                    ) {
                        saveButton(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun TabPillButton(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(48.dp)
            .testTag(tag),
        color = if (selected) DeepInk else PureWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, if (selected) DeepInk else SoftOutline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) CautionAmber else DeepInk,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) PureWhite else DeepInk
            )
        }
    }
}

@Composable
private fun CustomizerCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = PureWhite,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.5.dp, SoftOutline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun ColorSwatchRow(
    title: String,
    colors: List<Color>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = DeepInk
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            items(colors.indices.toList()) { idx ->
                val selected = selectedIndex == idx
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onSelect(idx) },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (selected) 40.dp else 34.dp)
                            .clip(CircleShape)
                            .background(colors[idx])
                            .border(
                                width = if (selected) 3.dp else 1.5.dp,
                                color = if (selected) DeepInk else SoftOutline,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun UserProfileDoc.rawShopName(shop: ShopType): String = when (shop) {
    ShopType.ELECTRONICS -> electronicsName
    ShopType.CLOTHING -> clothingName
    ShopType.RESTAURANT -> restaurantName
    ShopType.ACCESSORIES -> accessoriesName
    ShopType.SUPERMARKET -> supermarketName
    ShopType.PHARMACY -> pharmacyName
    ShopType.TOBACCONIST -> tobacconistName
    ShopType.CAFE -> cafeName
}

private fun UserProfileDoc.withShopName(shop: ShopType, value: String): UserProfileDoc = when (shop) {
    ShopType.ELECTRONICS -> copy(electronicsName = value)
    ShopType.CLOTHING -> copy(clothingName = value)
    ShopType.RESTAURANT -> copy(restaurantName = value)
    ShopType.ACCESSORIES -> copy(accessoriesName = value)
    ShopType.SUPERMARKET -> copy(supermarketName = value)
    ShopType.PHARMACY -> copy(pharmacyName = value)
    ShopType.TOBACCONIST -> copy(tobacconistName = value)
    ShopType.CAFE -> copy(cafeName = value)
}

private fun UserProfileDoc.withShopTheme(shop: ShopType, themeIdx: Int): UserProfileDoc = when (shop) {
    ShopType.ELECTRONICS -> copy(electronicsTheme = themeIdx.toLong())
    ShopType.CLOTHING -> copy(clothingTheme = themeIdx.toLong())
    ShopType.RESTAURANT -> copy(restaurantTheme = themeIdx.toLong())
    ShopType.ACCESSORIES -> copy(accessoriesTheme = themeIdx.toLong())
    ShopType.SUPERMARKET -> copy(supermarketTheme = themeIdx.toLong())
    ShopType.PHARMACY -> copy(pharmacyTheme = themeIdx.toLong())
    ShopType.TOBACCONIST -> copy(tobacconistTheme = themeIdx.toLong())
    ShopType.CAFE -> copy(cafeTheme = themeIdx.toLong())
}
