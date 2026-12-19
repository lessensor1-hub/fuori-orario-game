package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FaceRetouchingNatural
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cloud.ShiftCloudRepository
import com.example.cloud.ShopType
import com.example.cloud.UiState
import com.example.cloud.UserProfileDoc
import com.example.cloud.authStateFlow
import com.example.cloud.signOutGoogle
import com.example.game.AppCopy
import com.example.game.AppDestination
import com.example.game.AppLanguage
import com.example.game.ShiftPhase
import com.example.game.ShiftViewModel
import com.example.ui.AuthScreen
import com.example.ui.CustomizerScreen
import com.example.ui.FoldableResponsiveContainer
import com.example.ui.FoldableUiState
import com.example.ui.GameplayScreen
import com.example.ui.LeaderboardScreen
import com.example.ui.QuoteDiaryScreen
import com.example.ui.SettingsBottomSheet
import com.example.ui.ShopHubScreen
import com.example.ui.SupporterPerksScreen
import com.example.ui.theme.FuoriOrarioTheme
import com.example.ui.theme.PureWhite
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.isActive

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FuoriOrarioTheme {
                FoldableResponsiveContainer { foldState ->
                    FuoriOrarioRoot(foldState = foldState)
                }
            }
        }
    }
}

@Composable
private fun FuoriOrarioRoot(foldState: FoldableUiState) {
    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val currentUser by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)
    var preAuthLanguage by remember { mutableStateOf(AppLanguage.IT) }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            lang = preAuthLanguage,
            onToggleLanguage = { preAuthLanguage = it },
            credentialManager = credentialManager,
            foldState = foldState
        )
    } else {
        key(user.uid) {
            FuoriOrarioAuthenticatedApp(
                currentUserId = user.uid,
                initialDisplayName = user.displayName,
                credentialManager = credentialManager,
                foldState = foldState
            )
        }
    }
}

@Composable
private fun FuoriOrarioAuthenticatedApp(
    currentUserId: String,
    initialDisplayName: String?,
    credentialManager: CredentialManager,
    foldState: FoldableUiState
) {
    val appContext = LocalContext.current.applicationContext as Application
    val viewModel: ShiftViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                ShiftViewModel(
                    application = appContext,
                    repository = ShiftCloudRepository(appContext),
                    currentUserId = currentUserId,
                    initialDisplayName = initialDisplayName
                )
            }
        }
    )

    val destination by viewModel.destination.collectAsStateWithLifecycle()
    val selectedShop by viewModel.selectedShop.collectAsStateWithLifecycle()
    val leaderboardFilter by viewModel.leaderboardFilter.collectAsStateWithLifecycle()
    val shiftSnapshot by viewModel.shiftSnapshot.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val showSettings by viewModel.showSettingsSheet.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    var customizerInitialShop by remember { mutableStateOf(ShopType.ELECTRONICS) }
    var customizerStartOnShopTab by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val profile = (profileState as? UiState.Success)?.data
        ?: UserProfileDoc(userId = currentUserId, badgeName = initialDisplayName?.take(24).orEmpty().ifBlank { "Commesso" })
    val lang = profile.appLanguage()
    val myLeaderboardEntry = (leaderboardState as? UiState.Success)?.data
        ?.firstOrNull { it.userId == currentUserId || it.docId == currentUserId }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearStatusMessage()
    }

    // 60fps VSync game loop while actively in a shift
    LaunchedEffect(destination) {
        if (destination == AppDestination.PLAYING) {
            var lastNanos = 0L
            while (isActive) {
                withFrameNanos { frameNanos ->
                    if (lastNanos != 0L) {
                        val dtSec = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                        viewModel.onFrameTick(dtSec)
                    }
                    lastNanos = frameNanos
                }
            }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        viewModel.pauseShift()
    }

    BackHandler(enabled = destination != AppDestination.HUB) {
        when (destination) {
            AppDestination.PLAYING -> {
                when (shiftSnapshot.phase) {
                    ShiftPhase.PLAYING -> viewModel.pauseShift()
                    ShiftPhase.PAUSED -> viewModel.resumeShift()
                    ShiftPhase.SHIFT_END -> viewModel.returnToHub()
                    ShiftPhase.DIALOGUE -> Unit
                }
            }
            AppDestination.CUSTOMIZER,
            AppDestination.LEADERBOARD,
            AppDestination.DIARY,
            AppDestination.SUPPORTER -> viewModel.navigateTo(AppDestination.HUB)
            AppDestination.HUB -> Unit
        }
    }

    val showRail = foldState.useNavigationRail && destination != AppDestination.PLAYING

    Box(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxSize()) {
            if (showRail) {
                NavigationRail(
                    containerColor = PureWhite,
                    modifier = Modifier
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .testTag("foldable_navigation_rail")
                ) {
                    NavigationRailItem(
                        selected = destination == AppDestination.HUB,
                        onClick = { viewModel.navigateTo(AppDestination.HUB) },
                        icon = { Icon(Icons.Rounded.Storefront, contentDescription = null) },
                        label = { Text(AppCopy.t(lang, "Negozi", "Shops")) }
                    )
                    NavigationRailItem(
                        selected = destination == AppDestination.CUSTOMIZER,
                        onClick = {
                            customizerInitialShop = selectedShop
                            customizerStartOnShopTab = false
                            viewModel.navigateTo(AppDestination.CUSTOMIZER)
                        },
                        icon = { Icon(Icons.Rounded.FaceRetouchingNatural, contentDescription = null) },
                        label = { Text(AppCopy.t(lang, "Commesso", "Clerk")) }
                    )
                    NavigationRailItem(
                        selected = destination == AppDestination.LEADERBOARD,
                        onClick = {
                            viewModel.setLeaderboardFilter(null)
                            viewModel.navigateTo(AppDestination.LEADERBOARD)
                        },
                        icon = { Icon(Icons.Rounded.EmojiEvents, contentDescription = null) },
                        label = { Text(AppCopy.t(lang, "Classifica", "Ranks")) }
                    )
                    NavigationRailItem(
                        selected = destination == AppDestination.DIARY,
                        onClick = { viewModel.navigateTo(AppDestination.DIARY) },
                        icon = { Icon(Icons.Rounded.MenuBook, contentDescription = null) },
                        label = { Text(AppCopy.t(lang, "Perle", "Quotes")) }
                    )
                    NavigationRailItem(
                        selected = destination == AppDestination.SUPPORTER,
                        onClick = { viewModel.navigateTo(AppDestination.SUPPORTER) },
                        icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null) },
                        label = { Text(AppCopy.t(lang, "Extra", "Perks")) }
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    NavigationRailItem(
                        selected = showSettings,
                        onClick = { viewModel.setSettingsVisible(true) },
                        icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                        label = { Text(AppCopy.t(lang, "Opzioni", "Settings")) }
                    )
                }
            }

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                when (destination) {
                    AppDestination.HUB -> {
                        ShopHubScreen(
                            profile = profile,
                            myLeaderboard = myLeaderboardEntry,
                            selectedShop = selectedShop,
                            lang = lang,
                            onSelectShop = viewModel::selectShop,
                            onStartShift = { shop -> viewModel.startShift(shop) },
                            onOpenCustomizer = { shop, startOnShopTab ->
                                customizerInitialShop = shop ?: selectedShop
                                customizerStartOnShopTab = startOnShopTab
                                viewModel.navigateTo(AppDestination.CUSTOMIZER)
                            },
                            onOpenLeaderboard = {
                                viewModel.setLeaderboardFilter(null)
                                viewModel.navigateTo(AppDestination.LEADERBOARD)
                            },
                            onOpenDiary = { viewModel.navigateTo(AppDestination.DIARY) },
                            onOpenSupporter = { viewModel.navigateTo(AppDestination.SUPPORTER) },
                            onOpenSettings = { viewModel.setSettingsVisible(true) },
                            onToggleLanguage = viewModel::toggleLanguage,
                            foldState = foldState
                        )
                    }

                    AppDestination.PLAYING -> {
                        GameplayScreen(
                            snapshot = shiftSnapshot,
                            playerAppearance = profile.toAppearance(),
                            lang = lang,
                            bestShopScore = myLeaderboardEntry?.scoreFor(shiftSnapshot.shop) ?: 0,
                            onDragInput = viewModel::setDragInput,
                            onTapDestination = viewModel::setTapDestination,
                            onToggleHide = viewModel::onHideToggle,
                            onActivateRage = viewModel::onActivateRage,
                            onDialogueChoice = viewModel::onDialogueChoice,
                            onPause = viewModel::pauseShift,
                            onResume = viewModel::resumeShift,
                            onRestart = { viewModel.startShift(shiftSnapshot.shop) },
                            onOpenLeaderboard = {
                                viewModel.setLeaderboardFilter(shiftSnapshot.shop)
                                viewModel.navigateTo(AppDestination.LEADERBOARD)
                            },
                            onBackToHub = viewModel::returnToHub,
                            foldState = foldState
                        )
                    }

                    AppDestination.CUSTOMIZER -> {
                        CustomizerScreen(
                            initialProfile = profile,
                            initialShop = customizerInitialShop,
                            startOnShopTab = customizerStartOnShopTab,
                            isSaving = isSaving,
                            lang = lang,
                            onSave = { updated -> viewModel.saveCustomization(updated) },
                            onBack = { viewModel.navigateTo(AppDestination.HUB) },
                            foldState = foldState
                        )
                    }

                    AppDestination.LEADERBOARD -> {
                        LeaderboardScreen(
                            leaderboardState = leaderboardState,
                            selectedFilter = leaderboardFilter,
                            currentUserId = currentUserId,
                            lang = lang,
                            onSelectFilter = viewModel::setLeaderboardFilter,
                            onBack = { viewModel.navigateTo(AppDestination.HUB) },
                            foldState = foldState
                        )
                    }

                    AppDestination.DIARY -> {
                        QuoteDiaryScreen(
                            unlockedQuoteIds = profile.unlockedQuoteIds,
                            lang = lang,
                            onBack = { viewModel.navigateTo(AppDestination.HUB) },
                            foldState = foldState
                        )
                    }

                    AppDestination.SUPPORTER -> {
                        SupporterPerksScreen(
                            profile = profile,
                            lang = lang,
                            onToggleWishlist = viewModel::togglePerkWishlist,
                            onBack = { viewModel.navigateTo(AppDestination.HUB) },
                            foldState = foldState
                        )
                    }
                }
            }
        }

        if (showSettings) {
            SettingsBottomSheet(
                profile = profile,
                lang = lang,
                onToggleLanguage = viewModel::toggleLanguage,
                onUpdateAudio = viewModel::updateAudioSettings,
                onSignOut = {
                    viewModel.setSettingsVisible(false)
                    signOutGoogle(
                        credentialManager = credentialManager,
                        scope = scope
                    )
                },
                onDismiss = { viewModel.setSettingsVisible(false) }
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 12.dp)
        )
    }
}
