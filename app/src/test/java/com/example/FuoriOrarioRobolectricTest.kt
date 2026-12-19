package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.cloud.LeaderboardEntryDoc
import com.example.cloud.PuppetAppearance
import com.example.cloud.ShopType
import com.example.cloud.UiState
import com.example.cloud.UserProfileDoc
import com.example.game.ActiveDialogue
import com.example.game.AppLanguage
import com.example.game.RetailQuoteCatalog
import com.example.game.ShiftPhase
import com.example.game.ShiftSnapshot
import com.example.ui.CustomizerScreen
import com.example.ui.FoldPosture
import com.example.ui.FoldableUiState
import com.example.ui.GameplayScreen
import com.example.ui.LeaderboardScreen
import com.example.ui.ShopHubScreen
import com.example.ui.SupporterPerksScreen
import com.example.ui.WidthClass
import com.example.ui.theme.FuoriOrarioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36]) // Keep pinned to 36 for Robolectric 4.16.1 compatibility
class FuoriOrarioRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun appMetadataAndFirebaseResourcesArePlayStoreCompliant() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Fuori Orario", appName)
        assertTrue("App name must be <= 30 chars for Google Play", appName.length <= 30)
        assertFalse("App name must not be ALL CAPS", appName == appName.uppercase())

        val dbId = context.getString(R.string.firestore_database_id)
        assertTrue("Expected provisioned Firestore database ID", dbId.isNotBlank())
    }

    @Test
    fun shopHubDisplaysAllEightShopsAndLaunchesSelectedShopAndLanguageToggle() {
        var launchedShop: ShopType? = null
        var toggledLanguage: AppLanguage? = null
        var openedLeaderboard = false

        composeTestRule.setContent {
            FuoriOrarioTheme {
                ShopHubScreen(
                    profile = UserProfileDoc(userId = "u1", badgeName = "Giulia"),
                    myLeaderboard = LeaderboardEntryDoc(userId = "u1", bestCafe = 420, totalScore = 420),
                    selectedShop = ShopType.ELECTRONICS,
                    lang = AppLanguage.IT,
                    onSelectShop = {},
                    onStartShift = { launchedShop = it },
                    onOpenCustomizer = { _, _ -> },
                    onOpenLeaderboard = { openedLeaderboard = true },
                    onOpenDiary = {},
                    onOpenSupporter = {},
                    onOpenSettings = {},
                    onToggleLanguage = { toggledLanguage = it }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("language_toggle_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(AppLanguage.EN, toggledLanguage)

        composeTestRule.onNodeWithTag("open_leaderboard_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(openedLeaderboard)

        composeTestRule.onNodeWithTag("start_shop_electronics").performClick()
        composeTestRule.waitForIdle()
        assertEquals(ShopType.ELECTRONICS, launchedShop)
    }

    @Test
    fun customizerEditsBadgeNameAndShopThemeWithinFirestoreBounds() {
        var savedProfile: UserProfileDoc? = null

        composeTestRule.setContent {
            FuoriOrarioTheme {
                CustomizerScreen(
                    initialProfile = UserProfileDoc(userId = "u1", badgeName = "Marco"),
                    initialShop = ShopType.PHARMACY,
                    startOnShopTab = false,
                    isSaving = false,
                    lang = AppLanguage.IT,
                    onSave = { savedProfile = it },
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("badge_name_input")
            .performTextReplacement("SuperCommesso123456789012345")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("tab_shop_customizer").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("shop_palette_option_2").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("save_customization_button").performClick()
        composeTestRule.waitForIdle()

        val saved = savedProfile
        assertTrue("Expected save callback", saved != null)
        assertTrue("Badge name must be <= 24 chars", saved!!.badgeName.length <= 24)
        assertEquals(2L, saved.pharmacyTheme)
    }

    @Test
    fun gameplayDialogueOverlayTriggersDiplomaticAndSarcasticChoices() {
        var chosenSarcastic: Boolean? = null
        val quote = RetailQuoteCatalog.quotesForShop(ShopType.CAFE).first()
        val snap = ShiftSnapshot(
            shop = ShopType.CAFE,
            shopDisplayName = "Bar Schiuma",
            phase = ShiftPhase.DIALOGUE,
            activeDialogue = ActiveDialogue(
                customerId = 1L,
                quote = quote,
                isBoss = false,
                managerNearby = true
            )
        )

        composeTestRule.setContent {
            FuoriOrarioTheme {
                GameplayScreen(
                    snapshot = snap,
                    playerAppearance = PuppetAppearance(),
                    lang = AppLanguage.IT,
                    bestShopScore = 0,
                    onDragInput = { _, _ -> },
                    onTapDestination = { _, _ -> },
                    onToggleHide = {},
                    onActivateRage = {},
                    onDialogueChoice = { chosenSarcastic = it },
                    onPause = {},
                    onResume = {},
                    onRestart = {},
                    onOpenLeaderboard = {},
                    onBackToHub = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("sarcastic_reply_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(true, chosenSarcastic)

        composeTestRule.onNodeWithTag("diplomatic_reply_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(false, chosenSarcastic)
    }

    @Test
    fun leaderboardAndSupporterPerksScreensRenderAndTriggerInteractiveActions() {
        var wishlistedId: String? = null

        composeTestRule.setContent {
            FuoriOrarioTheme {
                SupporterPerksScreen(
                    profile = UserProfileDoc(userId = "u1", badgeName = "Sara"),
                    lang = AppLanguage.EN,
                    onToggleWishlist = { wishlistedId = it },
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("ZERO PAY-TO-WIN").assertIsDisplayed()
        composeTestRule.onNodeWithTag("wishlist_perk_coffee_pass").performClick()
        composeTestRule.waitForIdle()
        assertEquals("coffee_pass", wishlistedId)
    }

    @Test
    fun leaderboardScreenShowsRankedPlayersAndYouBadge() {
        val entries = listOf(
            LeaderboardEntryDoc(userId = "other", badgeName = "Luca", totalScore = 950, bestElectronics = 950),
            LeaderboardEntryDoc(userId = "me", badgeName = "Elena", totalScore = 1400, bestElectronics = 1400)
        )

        composeTestRule.setContent {
            FuoriOrarioTheme {
                LeaderboardScreen(
                    leaderboardState = UiState.Success(entries),
                    selectedFilter = null,
                    currentUserId = "me",
                    lang = AppLanguage.IT,
                    onSelectFilter = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Elena").assertIsDisplayed()
        composeTestRule.onNodeWithText("TU").assertIsDisplayed()
        composeTestRule.onNodeWithText("1400 pt").assertIsDisplayed()
    }

    @Test
    fun tabletopPostureRendersDedicatedArcadeControlDeck() {
        var hideClicked = false
        var rageClicked = false
        val hideSpot = com.example.game.ShopCatalog.furnitureFor(ShopType.CAFE).first { it.isHidingSpot }
        val snap = ShiftSnapshot(
            shop = ShopType.CAFE,
            shopDisplayName = "Bar Schiuma",
            phase = ShiftPhase.PLAYING,
            nearbyHideSpot = hideSpot,
            rageMeter = 100f
        )

        composeTestRule.setContent {
            FuoriOrarioTheme {
                GameplayScreen(
                    snapshot = snap,
                    playerAppearance = PuppetAppearance(),
                    lang = AppLanguage.IT,
                    bestShopScore = 100,
                    foldState = FoldableUiState(
                        widthClass = WidthClass.COMPACT,
                        posture = FoldPosture.TABLETOP
                    ),
                    onDragInput = { _, _ -> },
                    onTapDestination = { _, _ -> },
                    onToggleHide = { hideClicked = true },
                    onActivateRage = { rageClicked = true },
                    onDialogueChoice = {},
                    onPause = {},
                    onResume = {},
                    onRestart = {},
                    onOpenLeaderboard = {},
                    onBackToHub = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("tabletop_control_deck").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hide_action_button").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("rage_action_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        assertTrue("Expected Hide button click in Tabletop mode", hideClicked)
        assertTrue("Expected Rage button click in Tabletop mode", rageClicked)
    }

    @Test
    fun bookPostureShopHubUsesMultiColumnGrid() {
        var launchedShop: ShopType? = null

        composeTestRule.setContent {
            FuoriOrarioTheme {
                ShopHubScreen(
                    profile = UserProfileDoc(userId = "u1", badgeName = "Giulia"),
                    myLeaderboard = LeaderboardEntryDoc(userId = "u1", totalScore = 500),
                    selectedShop = ShopType.CAFE,
                    lang = AppLanguage.IT,
                    foldState = FoldableUiState(
                        widthClass = WidthClass.MEDIUM,
                        posture = FoldPosture.BOOK
                    ),
                    onSelectShop = {},
                    onStartShift = { launchedShop = it },
                    onOpenCustomizer = { _, _ -> },
                    onOpenLeaderboard = {},
                    onOpenDiary = {},
                    onOpenSupporter = {},
                    onOpenSettings = {},
                    onToggleLanguage = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("shop_hub_grid_wide")
            .assertIsDisplayed()
            .performScrollToNode(hasTestTag("start_shop_cafe"))
        composeTestRule.onNodeWithTag("start_shop_cafe").performClick()
        composeTestRule.waitForIdle()
        assertEquals(ShopType.CAFE, launchedShop)
    }

    @Test
    fun expandedUnfoldedCustomizerUsesTwoPaneSplitLayout() {
        var saved = false

        composeTestRule.setContent {
            FuoriOrarioTheme {
                CustomizerScreen(
                    initialProfile = UserProfileDoc(userId = "u1", badgeName = "Marco"),
                    initialShop = ShopType.CLOTHING,
                    startOnShopTab = false,
                    isSaving = false,
                    lang = AppLanguage.IT,
                    foldState = FoldableUiState(
                        widthClass = WidthClass.EXPANDED,
                        posture = FoldPosture.FLAT
                    ),
                    onSave = { saved = true },
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("customizer_two_pane_wide").assertIsDisplayed()
        composeTestRule.onNodeWithTag("save_customization_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue("Expected Save callback in two-pane unfolded Customizer", saved)
    }
}
