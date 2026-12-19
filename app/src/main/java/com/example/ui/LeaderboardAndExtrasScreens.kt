package com.example.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.cloud.LeaderboardEntryDoc
import com.example.cloud.ShopType
import com.example.cloud.UiState
import com.example.cloud.UserProfileDoc
import com.example.game.AppCopy
import com.example.game.AppLanguage
import com.example.game.PuppetPalettes
import com.example.game.RetailQuoteCatalog
import com.example.game.SupporterPerk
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
import com.example.ui.theme.WarmCardTint
import com.example.ui.theme.WarmCreamBg

@Composable
fun LeaderboardScreen(
    leaderboardState: UiState<List<LeaderboardEntryDoc>>,
    selectedFilter: ShopType?,
    currentUserId: String,
    lang: AppLanguage,
    onSelectFilter: (ShopType?) -> Unit,
    onBack: () -> Unit,
    foldState: FoldableUiState = FoldableUiState()
) {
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
                .widthIn(max = if (foldState.isWideScreen) 1040.dp else 640.dp)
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
                        modifier = Modifier.testTag("leaderboard_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = AppCopy.t(lang, "Torna indietro", "Back"),
                            tint = DeepInk
                        )
                    }
                }
                Text(
                    text = AppCopy.t(lang, "Classifica Online", "Online Leaderboard"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = DeepInk,
                    modifier = Modifier.padding(start = if (foldState.useNavigationRail) 12.dp else 0.dp)
                )
            }

            // General + 8 Shop Tabs
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = selectedFilter == null,
                        onClick = { onSelectFilter(null) },
                        modifier = Modifier.testTag("leaderboard_tab_general"),
                        leadingIcon = {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(AppCopy.t(lang, "Generale", "Overall")) }
                    )
                }
                items(ShopType.entries) { shop ->
                    FilterChip(
                        selected = selectedFilter == shop,
                        onClick = { onSelectFilter(shop) },
                        modifier = Modifier.testTag("leaderboard_tab_${shop.name.lowercase()}"),
                        leadingIcon = {
                            Icon(shop.iconVector(), contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text(shop.label(lang)) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (leaderboardState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = RetailCoral)
                    }
                }
                is UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = leaderboardState.message,
                            style = MaterialTheme.typography.bodyLarge,
                            color = RetailCoral,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                is UiState.Success -> {
                    val sorted = remember(leaderboardState.data, selectedFilter) {
                        leaderboardState.data.sortedWith(
                            compareByDescending<LeaderboardEntryDoc> { it.scoreFor(selectedFilter) }
                                .thenByDescending { it.totalEjected }
                                .thenBy { it.badgeName }
                        )
                    }

                    if (sorted.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = AppCopy.t(
                                    lang,
                                    "Completa il tuo primo turno per entrare in classifica!",
                                    "Complete your first shift to enter the rankings!"
                                ),
                                style = MaterialTheme.typography.titleMedium,
                                color = SlateInk,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            itemsIndexed(sorted, key = { _, item -> item.userId.ifBlank { item.docId } }) { idx, entry ->
                                val rank = idx + 1
                                val isMe = entry.userId == currentUserId || entry.docId == currentUserId
                                val score = entry.scoreFor(selectedFilter)
                                val medalBg = when (rank) {
                                    1 -> CautionAmber
                                    2 -> Color(0xFFCBD5E1)
                                    3 -> Color(0xFFD97706)
                                    else -> WarmCardTint
                                }

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = if (isMe) CautionAmberSoft else PureWhite,
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(
                                        width = if (isMe) 2.dp else 1.5.dp,
                                        color = if (isMe) CautionAmber else SoftOutline
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            color = medalBg,
                                            shape = CircleShape
                                        ) {
                                            Box(
                                                modifier = Modifier.size(32.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "#$rank",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontFamily = JetBrainsMonoFamily,
                                                    color = if (rank == 3) PureWhite else DeepInk
                                                )
                                            }
                                        }

                                        Surface(
                                            color = WarmCardTint,
                                            shape = CircleShape
                                        ) {
                                            PuppetPortraitCanvas(
                                                appearance = entry.toAppearance(),
                                                sizeDp = 48.dp
                                            )
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = entry.badgeName,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = DeepInk,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (isMe) {
                                                    Surface(
                                                        color = RetailCoral,
                                                        shape = RoundedCornerShape(50)
                                                    ) {
                                                        Text(
                                                            text = AppCopy.t(lang, "TU", "YOU"),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = PureWhite,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = "${entry.favoriteShopName} • ${entry.totalEjected} ${AppCopy.t(lang, "cacciati", "ejected")}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SlateInk,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        Text(
                                            text = "$score pt",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontFamily = JetBrainsMonoFamily,
                                            color = RetailCoral
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuoteDiaryScreen(
    unlockedQuoteIds: List<String>,
    lang: AppLanguage,
    onBack: () -> Unit,
    foldState: FoldableUiState = FoldableUiState()
) {
    var filterShop by remember { mutableStateOf<ShopType?>(null) }
    val unlockedSet = remember(unlockedQuoteIds) { unlockedQuoteIds.toSet() }
    val quotes = remember(filterShop) {
        if (filterShop == null) RetailQuoteCatalog.allQuotes
        else RetailQuoteCatalog.quotesForShop(filterShop!!)
    }
    val columns = if (foldState.isWideScreen) 2 else 1
    val quoteRows = remember(quotes, columns) { quotes.chunked(columns) }
    val colGap = if (foldState.posture == FoldPosture.BOOK) 22.dp else 12.dp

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
                .widthIn(max = if (foldState.isWideScreen) 1040.dp else 640.dp)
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
                        modifier = Modifier.testTag("diary_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = AppCopy.t(lang, "Torna indietro", "Back"),
                            tint = DeepInk
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = if (foldState.useNavigationRail) 12.dp else 0.dp)
                ) {
                    Text(
                        text = AppCopy.t(lang, "Diario delle Perle", "Absurd Quote Diary"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = DeepInk
                    )
                    Text(
                        text = AppCopy.t(
                            lang,
                            "${unlockedSet.size} / ${RetailQuoteCatalog.allQuotes.size} richieste sbloccate",
                            "${unlockedSet.size} / ${RetailQuoteCatalog.allQuotes.size} quotes unlocked"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = SlateInk
                    )
                }
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = filterShop == null,
                        onClick = { filterShop = null },
                        label = { Text(AppCopy.t(lang, "Tutti", "All")) }
                    )
                }
                items(ShopType.entries) { shop ->
                    FilterChip(
                        selected = filterShop == shop,
                        onClick = { filterShop = shop },
                        label = { Text(shop.label(lang)) }
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(quoteRows, key = { row -> row.joinToString("_") { it.id } }) { rowQuotes ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(colGap)
                    ) {
                        rowQuotes.forEach { quote ->
                            val unlocked = quote.id in unlockedSet
                            Surface(
                                modifier = Modifier.weight(1f),
                                color = if (unlocked) PureWhite else WarmCardTint,
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(
                                    1.5.dp,
                                    if (unlocked && quote.isBoss) RetailCoral else SoftOutline
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(15.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${quote.shop.label(lang)} • ${if (unlocked) quote.role(lang) else "???"}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (quote.isBoss) RetailCoral else DeepInk
                                        )
                                        if (!unlocked) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lock,
                                                contentDescription = null,
                                                tint = SlateInk,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    if (unlocked) {
                                        Text(
                                            text = "“${quote.question(lang)}”",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = DeepInk
                                        )
                                        Text(
                                            text = "${AppCopy.t(lang, "Sarcastica:", "Sarcastic:")} ${quote.sarcastic(lang)}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = RetailCoral
                                        )
                                    } else {
                                        Text(
                                            text = AppCopy.t(
                                                lang,
                                                "Fatti fermare da un cliente in ${quote.shop.label(lang)} per sbloccare questa perla!",
                                                "Get caught by a customer in ${quote.shop.label(lang)} to unlock this quote!"
                                            ),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = SlateInk
                                        )
                                    }
                                }
                            }
                        }
                        repeat(columns - rowQuotes.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SupporterPerksScreen(
    profile: UserProfileDoc,
    lang: AppLanguage,
    onToggleWishlist: (String) -> Unit,
    onBack: () -> Unit,
    foldState: FoldableUiState = FoldableUiState()
) {
    var previewingPerk by remember { mutableStateOf<SupporterPerk?>(null) }
    val previewAppearance = remember(profile, previewingPerk) {
        val base = profile.toAppearance()
        val perk = previewingPerk
        if (perk != null) PuppetPalettes.applyPreview(base, perk) else base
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
                .widthIn(max = if (foldState.isWideScreen) 920.dp else 600.dp)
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
                        modifier = Modifier.testTag("supporter_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = AppCopy.t(lang, "Torna indietro", "Back"),
                            tint = DeepInk
                        )
                    }
                }
                Text(
                    text = AppCopy.t(lang, "Bottega Sostenitore", "Supporter Perks"),
                    style = MaterialTheme.typography.headlineMedium,
                    color = DeepInk,
                    modifier = Modifier.padding(start = if (foldState.useNavigationRail) 12.dp else 0.dp)
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Non-Invasive Philosophy Banner + Live 3D Preview
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = ChicPlumSoft,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.5.dp, ChicPlum.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Surface(
                                    color = PureWhite,
                                    shape = CircleShape,
                                    border = BorderStroke(2.dp, ChicPlum)
                                ) {
                                    PuppetPortraitCanvas(
                                        appearance = previewAppearance,
                                        sizeDp = 78.dp
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = ChicPlum,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = AppCopy.t(lang, "ZERO PAY-TO-WIN", "ZERO PAY-TO-WIN"),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = ChicPlum
                                        )
                                    }
                                    Text(
                                        text = AppCopy.t(
                                            lang,
                                            "Opzioni future 100% cosmetiche e facoltative: niente pubblicità a tradimento né vantaggi in classifica. Prova i look qui e salva quelli che preferisci!",
                                            "100% optional future cosmetics & tip jar: no intrusive ads and zero pay-to-win advantages. Preview looks below and wishlist your favorites!"
                                        ),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DeepInk
                                    )
                                }
                            }

                            if (previewingPerk != null) {
                                OutlinedButton(
                                    onClick = { previewingPerk = null },
                                    modifier = Modifier.height(48.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(AppCopy.t(lang, "Ripristina divisa attuale", "Reset to current outfit"))
                                }
                            }
                        }
                    }
                }

                items(PuppetPalettes.supporterPerks, key = { it.id }) { perk ->
                    val wishlisted = perk.id in profile.wishlistedPerks
                    val isPreviewed = previewingPerk?.id == perk.id

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = PureWhite,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(
                            width = if (isPreviewed) 2.dp else 1.5.dp,
                            color = if (isPreviewed) ChicPlum else SoftOutline
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = CautionAmberSoft,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = if (lang == AppLanguage.IT) perk.badgeIt else perk.badgeEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DeepInk,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = if (lang == AppLanguage.IT) perk.priceHintIt else perk.priceHintEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = JetBrainsMonoFamily,
                                    color = ChicPlum
                                )
                            }

                            Text(
                                text = if (lang == AppLanguage.IT) perk.titleIt else perk.titleEn,
                                style = MaterialTheme.typography.titleLarge,
                                color = DeepInk
                            )
                            Text(
                                text = if (lang == AppLanguage.IT) perk.subtitleIt else perk.subtitleEn,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateInk
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        previewingPerk = if (isPreviewed) null else perk
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("preview_perk_${perk.id}"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = if (isPreviewed) {
                                            AppCopy.t(lang, "In Anteprima", "Previewing")
                                        } else {
                                            AppCopy.t(lang, "Prova Look", "Try Look")
                                        },
                                        maxLines = 1
                                    )
                                }

                                Button(
                                    onClick = { onToggleWishlist(perk.id) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("wishlist_perk_${perk.id}"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (wishlisted) StealthMint else DeepInk,
                                        contentColor = PureWhite
                                    )
                                ) {
                                    Icon(
                                        imageVector = if (wishlisted) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = if (wishlisted) {
                                            AppCopy.t(lang, "In Lista!", "Wishlisted!")
                                        } else {
                                            AppCopy.t(lang, "Avvisami", "Wishlist")
                                        },
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    profile: UserProfileDoc,
    lang: AppLanguage,
    onToggleLanguage: (AppLanguage) -> Unit,
    onUpdateAudio: (Boolean, Boolean) -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = WarmCreamBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = AppCopy.t(lang, "Impostazioni Turno", "Shift Settings"),
                style = MaterialTheme.typography.headlineMedium,
                color = DeepInk
            )

            // Bilingual Language Switcher
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = PureWhite,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, SoftOutline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppCopy.t(lang, "Lingua / Language", "Language / Lingua"),
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepInk
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = lang == AppLanguage.IT,
                            onClick = { onToggleLanguage(AppLanguage.IT) },
                            label = { Text("Italiano") }
                        )
                        FilterChip(
                            selected = lang == AppLanguage.EN,
                            onClick = { onToggleLanguage(AppLanguage.EN) },
                            label = { Text("English") }
                        )
                    }
                }
            }

            // Sound & Haptics
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = PureWhite,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, SoftOutline)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppCopy.t(lang, "Effetti Sonori", "Sound Effects"),
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepInk
                        )
                        Switch(
                            checked = profile.soundEnabled,
                            onCheckedChange = { onUpdateAudio(it, profile.hapticsEnabled) }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = AppCopy.t(lang, "Vibrazione Tattile", "Haptic Feedback"),
                            style = MaterialTheme.typography.titleMedium,
                            color = DeepInk
                        )
                        Switch(
                            checked = profile.hapticsEnabled,
                            onCheckedChange = { onUpdateAudio(profile.soundEnabled, it) }
                        )
                    }
                }
            }

            // Career Stats Summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SettingsStatTile(
                    label = AppCopy.t(lang, "Turni", "Shifts"),
                    value = profile.gamesPlayed.toString(),
                    modifier = Modifier.weight(1f)
                )
                SettingsStatTile(
                    label = AppCopy.t(lang, "Cacciati", "Ejected"),
                    value = profile.totalEjected.toString(),
                    modifier = Modifier.weight(1f)
                )
                SettingsStatTile(
                    label = AppCopy.t(lang, "Perle", "Quotes"),
                    value = "${profile.unlockedQuoteIds.size}/${RetailQuoteCatalog.allQuotes.size}",
                    modifier = Modifier.weight(1f)
                )
            }

            // Sign Out
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button"),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, RetailCoral)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    tint = RetailCoral
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = AppCopy.t(lang, "TIMBRA USCITA (ESCI)", "CLOCK OUT (SIGN OUT)"),
                    color = RetailCoral,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun SettingsStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = PureWhite,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, SoftOutline)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.titleLarge, fontFamily = JetBrainsMonoFamily, color = DeepInk)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = SlateInk)
        }
    }
}
