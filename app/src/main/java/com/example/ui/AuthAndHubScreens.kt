package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.LocalPharmacy
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.cloud.LeaderboardEntryDoc
import com.example.cloud.ShopType
import com.example.cloud.UserProfileDoc
import com.example.cloud.attemptAutoSignIn
import com.example.cloud.onGoogleSignInClicked
import com.example.game.AppCopy
import com.example.game.AppLanguage
import com.example.game.ShopCatalog
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberSoft
import com.example.ui.theme.ChicPlum
import com.example.ui.theme.ChicPlumSoft
import com.example.ui.theme.DeepInk
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RetailCoral
import com.example.ui.theme.RetailCoralSoft
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SoftOutline
import com.example.ui.theme.StealthMint
import com.example.ui.theme.StealthMintSoft
import com.example.ui.theme.TechBlue
import com.example.ui.theme.TechBlueSoft
import com.example.ui.theme.WarmCardTint
import com.example.ui.theme.WarmCreamBg

fun ShopType.iconVector(): ImageVector = when (this) {
    ShopType.ELECTRONICS -> Icons.Rounded.Devices
    ShopType.CLOTHING -> Icons.Rounded.Checkroom
    ShopType.RESTAURANT -> Icons.Rounded.Restaurant
    ShopType.ACCESSORIES -> Icons.Rounded.Diamond
    ShopType.SUPERMARKET -> Icons.Rounded.ShoppingCart
    ShopType.PHARMACY -> Icons.Rounded.LocalPharmacy
    ShopType.TOBACCONIST -> Icons.Rounded.Storefront
    ShopType.CAFE -> Icons.Rounded.Coffee
}

@Composable
fun AuthScreen(
    lang: AppLanguage,
    onToggleLanguage: (AppLanguage) -> Unit,
    credentialManager: CredentialManager,
    foldState: FoldableUiState = FoldableUiState()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isCheckingAuto by remember { mutableStateOf(true) }
    var isSigningIn by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { isCheckingAuto = false },
            onUnauthenticated = { isCheckingAuto = false },
            scope = scope
        )
    }

    val heroCard: @Composable (Modifier) -> Unit = { heroMod ->
        Box(
            modifier = heroMod
                .clip(RoundedCornerShape(28.dp))
                .background(DeepInk)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_retail_hero_1797680374288),
                contentDescription = AppCopy.t(
                    lang,
                    "Diorama isometrico 3D del negozio Fuori Orario",
                    "Fuori Orario 3D isometric retail store diorama"
                ),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, DeepInk.copy(alpha = 0.72f))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    color = CautionAmber,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = AppCopy.t(lang, "8 NEGOZI • PUPPET 3D", "8 SHOPS • 3D PUPPETS"),
                        style = MaterialTheme.typography.labelSmall,
                        color = DeepInk,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Fuori Orario",
                    style = MaterialTheme.typography.displayMedium,
                    color = PureWhite
                )
            }
        }
    }

    val signInColumn: @Composable () -> Unit = {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                LanguageSwitchPill(
                    lang = lang,
                    onToggle = {
                        onToggleLanguage(if (lang == AppLanguage.IT) AppLanguage.EN else AppLanguage.IT)
                    }
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = PureWhite,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.5.dp, SoftOutline),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = AppCopy.t(
                            lang,
                            "Sopravvivi al turno. Evita i clienti assurdi. Scatena lo Sfogo!",
                            "Survive the shift. Dodge absurd customers. Unleash Rage Mode!"
                        ),
                        style = MaterialTheme.typography.headlineMedium,
                        color = DeepInk
                    )
                    Text(
                        text = AppCopy.t(
                            lang,
                            "Timbra il cartellino con Google per salvare il tuo commesso 3D personalizzato, i temi dei tuoi 8 negozi e scalare la classifica online.",
                            "Clock in with Google to save your custom 3D clerk, your 8 store themes, and climb the online leaderboard."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateInk
                    )
                }
            }

            if (errorMessage != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = RetailCoralSoft,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, RetailCoral)
                ) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DeepInk,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            if (isCheckingAuto) {
                Row(
                    modifier = Modifier.padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.5.dp,
                        color = RetailCoral
                    )
                    Text(
                        text = AppCopy.t(lang, "Controllo cartellino...", "Checking shift badge..."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateInk
                    )
                }
            } else {
                Button(
                    onClick = {
                        errorMessage = null
                        isSigningIn = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = { isSigningIn = false },
                            onAuthCancelled = { isSigningIn = false },
                            onAuthError = { msg ->
                                isSigningIn = false
                                errorMessage = msg
                            },
                            scope = scope
                        )
                    },
                    enabled = !isSigningIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .testTag("google_sign_in_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RetailCoral,
                        contentColor = PureWhite
                    )
                ) {
                    if (isSigningIn) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = PureWhite
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Login,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Text(
                        text = AppCopy.t(
                            lang,
                            "TIMBRA CON GOOGLE",
                            "CLOCK IN WITH GOOGLE"
                        ),
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCreamBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        if (foldState.isWideScreen) {
            BookSplitLayout(
                foldState = foldState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                leftWeight = 0.50f,
                leftPane = {
                    heroCard(Modifier.fillMaxSize())
                },
                rightPane = {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        signInColumn()
                    }
                }
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 520.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = if (foldState.isNarrowCover) 12.dp else 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    LanguageSwitchPill(
                        lang = lang,
                        onToggle = {
                            onToggleLanguage(if (lang == AppLanguage.IT) AppLanguage.EN else AppLanguage.IT)
                        }
                    )
                }
                heroCard(
                    Modifier
                        .fillMaxWidth()
                        .height(if (foldState.isCompactHeight) 168.dp else 224.dp)
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = PureWhite,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.5.dp, SoftOutline),
                    shadowElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = AppCopy.t(
                                lang,
                                "Sopravvivi al turno. Evita i clienti assurdi. Scatena lo Sfogo!",
                                "Survive the shift. Dodge absurd customers. Unleash Rage Mode!"
                            ),
                            style = MaterialTheme.typography.headlineMedium,
                            color = DeepInk
                        )
                        Text(
                            text = AppCopy.t(
                                lang,
                                "Timbra il cartellino con Google per salvare il tuo commesso 3D personalizzato, i temi dei tuoi 8 negozi e scalare la classifica online.",
                                "Clock in with Google to save your custom 3D clerk, your 8 store themes, and climb the online leaderboard."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateInk
                        )
                    }
                }
                if (errorMessage != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = RetailCoralSoft,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, RetailCoral)
                    ) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = DeepInk,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
                if (isCheckingAuto) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = RetailCoral
                        )
                        Text(
                            text = AppCopy.t(lang, "Controllo cartellino...", "Checking shift badge..."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateInk
                        )
                    }
                } else {
                    Button(
                        onClick = {
                            errorMessage = null
                            isSigningIn = true
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = { isSigningIn = false },
                                onAuthCancelled = { isSigningIn = false },
                                onAuthError = { msg ->
                                    isSigningIn = false
                                    errorMessage = msg
                                },
                                scope = scope
                            )
                        },
                        enabled = !isSigningIn,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .testTag("google_sign_in_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RetailCoral,
                            contentColor = PureWhite
                        )
                    ) {
                        if (isSigningIn) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.5.dp,
                                color = PureWhite
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Login,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Text(
                            text = AppCopy.t(
                                lang,
                                "TIMBRA CON GOOGLE",
                                "CLOCK IN WITH GOOGLE"
                            ),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ShopHubScreen(
    profile: UserProfileDoc,
    myLeaderboard: LeaderboardEntryDoc?,
    selectedShop: ShopType,
    lang: AppLanguage,
    onSelectShop: (ShopType) -> Unit,
    onStartShift: (ShopType) -> Unit,
    onOpenCustomizer: (ShopType?, Boolean) -> Unit,
    onOpenLeaderboard: () -> Unit,
    onOpenDiary: () -> Unit,
    onOpenSupporter: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleLanguage: (AppLanguage) -> Unit,
    foldState: FoldableUiState = FoldableUiState()
) {
    val totalScore = myLeaderboard?.totalScore?.toInt() ?: 0
    val columns = foldState.shopGridColumns
    val shopRows = remember(columns) { ShopType.entries.chunked(columns) }
    val horizontalSpacing = if (foldState.posture == FoldPosture.BOOK) 22.dp else 12.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCreamBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (foldState.isWideScreen) 1080.dp else 640.dp)
                .testTag(if (columns > 1) "shop_hub_grid_wide" else "shop_hub_list_compact"),
            contentPadding = PaddingValues(
                horizontal = if (foldState.isNarrowCover) 10.dp else 16.dp,
                vertical = 14.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Player 3D Puppet Header Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = PureWhite,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.5.dp, SoftOutline),
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(if (foldState.isNarrowCover) 10.dp else 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = WarmCardTint,
                            shape = CircleShape,
                            border = BorderStroke(1.5.dp, CautionAmber)
                        ) {
                            PuppetPortraitCanvas(
                                appearance = profile.toAppearance(),
                                sizeDp = if (foldState.isNarrowCover) 52.dp else 62.dp
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = profile.badgeName.ifBlank { "Commesso" },
                                style = MaterialTheme.typography.titleLarge,
                                color = DeepInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    color = CautionAmberSoft,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = "$totalScore pt",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontFamily = JetBrainsMonoFamily,
                                        color = DeepInk,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = AppCopy.t(
                                        lang,
                                        "${profile.totalEjected} cacciati",
                                        "${profile.totalEjected} ejected"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateInk
                                )
                            }
                        }

                        LanguageSwitchPill(
                            lang = lang,
                            onToggle = {
                                onToggleLanguage(if (lang == AppLanguage.IT) AppLanguage.EN else AppLanguage.IT)
                            }
                        )

                        if (!foldState.useNavigationRail) {
                            IconButton(
                                onClick = onOpenSettings,
                                modifier = Modifier.testTag("open_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = AppCopy.t(lang, "Impostazioni", "Settings"),
                                    tint = DeepInk
                                )
                            }
                        }
                    }
                }
            }

            // Quick Actions Row (hidden when NavigationRail is active on unfolded screens)
            if (!foldState.useNavigationRail) {
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            HubQuickActionChip(
                                icon = Icons.Rounded.FaceRetouchingNatural,
                                label = AppCopy.t(lang, "Commesso & Temi", "Clerk & Themes"),
                                containerColor = RetailCoralSoft,
                                iconTint = RetailCoral,
                                tag = "open_customizer_button",
                                onClick = { onOpenCustomizer(selectedShop, false) }
                            )
                        }
                        item {
                            HubQuickActionChip(
                                icon = Icons.Rounded.EmojiEvents,
                                label = AppCopy.t(lang, "Classifica Online", "Online Ranks"),
                                containerColor = CautionAmberSoft,
                                iconTint = CautionAmber,
                                tag = "open_leaderboard_button",
                                onClick = onOpenLeaderboard
                            )
                        }
                        item {
                            HubQuickActionChip(
                                icon = Icons.Rounded.MenuBook,
                                label = AppCopy.t(lang, "Diario Perle", "Quote Diary"),
                                containerColor = TechBlueSoft,
                                iconTint = TechBlue,
                                tag = "open_diary_button",
                                onClick = onOpenDiary
                            )
                        }
                        item {
                            HubQuickActionChip(
                                icon = Icons.Rounded.AutoAwesome,
                                label = AppCopy.t(lang, "Extra Sostenitore", "Supporter Perks"),
                                containerColor = ChicPlumSoft,
                                iconTint = ChicPlum,
                                tag = "open_supporter_button",
                                onClick = onOpenSupporter
                            )
                        }
                    }
                }
            }

            // Section Title
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = AppCopy.t(
                            lang,
                            "Scegli il Negozio del Turno (8 Reparti)",
                            "Choose Your Shift Store (8 Shops)"
                        ),
                        style = MaterialTheme.typography.headlineMedium,
                        color = DeepInk
                    )
                    Text(
                        text = AppCopy.t(
                            lang,
                            "Ogni negozio ha arredi isometrici, clienti assurdi, record e tema personalizzabile.",
                            "Each shop has unique isometric aisles, absurd quotes, high scores & custom themes."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateInk
                    )
                }
            }

            // Responsive 1 / 2 / 3 Column Shop Grid across all foldable sizes & Book posture
            items(shopRows, key = { row -> row.joinToString("_") { it.name } }) { rowShops ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(horizontalSpacing)
                ) {
                    rowShops.forEach { shop ->
                        ShopSelectionCard(
                            shop = shop,
                            profile = profile,
                            myLeaderboard = myLeaderboard,
                            isSelected = shop == selectedShop,
                            lang = lang,
                            onSelectShop = onSelectShop,
                            onStartShift = onStartShift,
                            onOpenCustomizer = onOpenCustomizer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(columns - rowShops.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun ShopSelectionCard(
    shop: ShopType,
    profile: UserProfileDoc,
    myLeaderboard: LeaderboardEntryDoc?,
    isSelected: Boolean,
    lang: AppLanguage,
    onSelectShop: (ShopType) -> Unit,
    onStartShift: (ShopType) -> Unit,
    onOpenCustomizer: (ShopType?, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val themePalette = ShopCatalog.themeFor(shop, profile.shopTheme(shop))
    val shopCustomName = profile.shopName(shop)
    val shopBest = myLeaderboard?.scoreFor(shop) ?: 0

    Surface(
        onClick = { onSelectShop(shop) },
        modifier = modifier.testTag("shop_card_${shop.name.lowercase()}"),
        color = PureWhite,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            width = if (isSelected) 2.5.dp else 1.5.dp,
            color = if (isSelected) themePalette.accent else SoftOutline
        ),
        shadowElevation = if (isSelected) 5.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = themePalette.floorB,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, themePalette.accent.copy(alpha = 0.4f))
                ) {
                    Box(
                        modifier = Modifier.size(48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = shop.iconVector(),
                            contentDescription = shop.label(lang),
                            tint = themePalette.accent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = shop.label(lang).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = themePalette.accent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = shopCustomName,
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    color = if (shopBest > 0) StealthMintSoft else WarmCardTint,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = AppCopy.t(lang, "TOP", "BEST"),
                            style = MaterialTheme.typography.labelSmall,
                            color = SlateInk
                        )
                        Text(
                            text = "$shopBest",
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = JetBrainsMonoFamily,
                            color = if (shopBest > 0) StealthMint else DeepInk
                        )
                    }
                }
            }

            Text(
                text = shop.subtitle(lang),
                style = MaterialTheme.typography.bodyMedium,
                color = SlateInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { onStartShift(shop) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("start_shop_${shop.name.lowercase()}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = themePalette.accent,
                        contentColor = PureWhite
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = AppCopy.t(lang, "INIZIA", "PLAY"),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = { onOpenCustomizer(shop, true) },
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("theme_shop_${shop.name.lowercase()}"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, SoftOutline),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = AppCopy.t(lang, "Tema negozio", "Customize shop theme"),
                        tint = DeepInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun LanguageSwitchPill(
    lang: AppLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onToggle,
        modifier = modifier
            .height(48.dp)
            .testTag("language_toggle_button"),
        color = WarmCardTint,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, SoftOutline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Translate,
                contentDescription = AppCopy.t(lang, "Cambia lingua", "Switch language"),
                tint = DeepInk,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = lang.code,
                style = MaterialTheme.typography.labelLarge,
                color = DeepInk,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun HubQuickActionChip(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    iconTint: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .height(48.dp)
            .testTag(tag),
        color = containerColor,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, iconTint.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = DeepInk
            )
        }
    }
}
