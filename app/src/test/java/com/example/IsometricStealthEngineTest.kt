package com.example

import com.example.cloud.LeaderboardEntryDoc
import com.example.cloud.ShopType
import com.example.cloud.UserProfileDoc
import com.example.game.ActiveDialogue
import com.example.game.AppLanguage
import com.example.game.BossArchetype
import com.example.game.CustomerEntity
import com.example.game.CustomerState
import com.example.game.FurnitureProp
import com.example.game.IsometricStealthEngine
import com.example.game.ManagerEntity
import com.example.game.RetailQuoteCatalog
import com.example.game.ShiftFeedbackEvent
import com.example.game.ShiftPhase
import com.example.game.ShopCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class IsometricStealthEngineTest {

    @Test
    fun allEightShopsHaveValidLayoutsQuotesThemesAndSafeSpawns() {
        val engine = IsometricStealthEngine(Random(42))

        for (shop in ShopType.entries) {
            val themes = ShopCatalog.themesFor(shop)
            assertEquals("Expected 3 themes for $shop", 3, themes.size)

            val quotes = RetailQuoteCatalog.quotesForShop(shop)
            assertTrue("Expected regular quotes for $shop", quotes.any { !it.isBoss })
            assertTrue("Expected boss quote for $shop", quotes.any { it.isBoss })
            for (q in quotes) {
                assertTrue(q.question(AppLanguage.IT).isNotBlank())
                assertTrue(q.question(AppLanguage.EN).isNotBlank())
                assertTrue(q.diplomatic(AppLanguage.IT).isNotBlank())
                assertTrue(q.sarcastic(AppLanguage.EN).isNotBlank())
            }

            val snap = engine.startShift(shop, 0, shop.defaultNameIt, AppLanguage.IT)
            assertTrue("Expected at least 2 hiding spots in $shop", snap.furniture.count { it.isHidingSpot } >= 2)
            assertFalse("Player spawned inside furniture in $shop", overlapsAny(snap.playerX, snap.playerY, 0.3f, snap.furniture))
            for (c in snap.customers) {
                assertFalse("Customer spawned inside furniture in $shop", overlapsAny(c.x, c.y, 0.3f, snap.furniture))
            }
            for (t in snap.tasks) {
                assertFalse("Task spawned inside furniture in $shop", overlapsAny(t.x, t.y, 0.3f, snap.furniture))
            }
        }
    }

    @Test
    fun rageModeEjectsRegularAndBossCustomersForExpectedScore() {
        val engine = IsometricStealthEngine(Random(7))
        val base = engine.startShift(ShopType.CAFE, 0, "Bar Schiuma", AppLanguage.IT)
        val regular = CustomerEntity(
            id = 100L,
            x = base.playerX + 0.4f,
            y = base.playerY,
            facingAngleRad = 0f,
            targetX = base.playerX + 0.4f,
            targetY = base.playerY,
            bossType = BossArchetype.NONE
        )
        val boss = CustomerEntity(
            id = 101L,
            x = base.playerX - 0.4f,
            y = base.playerY,
            facingAngleRad = 0f,
            targetX = base.playerX - 0.4f,
            targetY = base.playerY,
            bossType = BossArchetype.CLOSING_MINUTE
        )
        val ready = base.copy(rageMeter = 100f, customers = listOf(regular, boss), tasks = emptyList())
        val events = mutableListOf<ShiftFeedbackEvent>()

        val raging = engine.activateRage(ready, AppLanguage.IT) { events += it }
        assertTrue(raging.rageActiveSec > 5f)
        assertEquals(0f, raging.rageMeter, 0.01f)
        assertTrue(events.contains(ShiftFeedbackEvent.RageStarted))

        val afterStep = engine.step(raging, 0.04f, 0f, 0f, null, AppLanguage.IT) { events += it }
        assertEquals(2, afterStep.ejectedCount)
        assertTrue(afterStep.customers.all { it.state == CustomerState.EJECTED })
        assertTrue(afterStep.score >= 385) // 125 + 260
        assertEquals(2, events.count { it == ShiftFeedbackEvent.CustomerEjected })
    }

    @Test
    fun furnitureBlocksCustomerLineOfSight() {
        val engine = IsometricStealthEngine(Random(11))
        val wall = FurnitureProp("blocker", x = 4.0f, y = 4.0f, width = 2.0f, depth = 1.0f, height = 1.4f, isHidingSpot = true)
        val base = engine.startShift(ShopType.ELECTRONICS, 0, "MegaByte", AppLanguage.IT).copy(
            furniture = listOf(wall),
            playerX = 5.0f,
            playerY = 6.0f,
            tasks = emptyList(),
            customers = listOf(
                CustomerEntity(
                    id = 200L,
                    x = 5.0f,
                    y = 3.2f,
                    facingAngleRad = 1.57f, // looking straight down toward player through wall
                    targetX = 5.0f,
                    targetY = 3.2f
                )
            )
        )

        val stepped = engine.step(base, 0.05f, 0f, 0f, null, AppLanguage.IT) {}
        val customer = stepped.customers.first { it.id == 200L }
        assertEquals(CustomerState.PATROL, customer.state)
        assertEquals(0f, customer.alertProgress, 0.01f)
    }

    @Test
    fun diplomaticAndSarcasticDialogueOutcomesWorkProperly() {
        val engine = IsometricStealthEngine(Random(3))
        val quote = RetailQuoteCatalog.quotesForShop(ShopType.PHARMACY).first()
        val base = engine.startShift(ShopType.PHARMACY, 0, "Farmacia Pazienza", AppLanguage.EN).copy(
            phase = ShiftPhase.DIALOGUE,
            score = 100,
            rageMeter = 20f,
            patience = 2,
            activeDialogue = ActiveDialogue(
                customerId = 55L,
                quote = quote,
                isBoss = false,
                managerNearby = false
            )
        )

        val afterDiplomatic = engine.resolveDialogue(base, choseSarcastic = false, lang = AppLanguage.EN) {}
        assertEquals(ShiftPhase.PLAYING, afterDiplomatic.phase)
        assertEquals(140, afterDiplomatic.score)
        assertEquals(46f, afterDiplomatic.rageMeter, 0.01f)
        assertEquals(2, afterDiplomatic.patience)

        val afterSarcastic = engine.resolveDialogue(base, choseSarcastic = true, lang = AppLanguage.EN) {}
        assertEquals(ShiftPhase.PLAYING, afterSarcastic.phase)
        assertEquals(210, afterSarcastic.score)
        assertEquals(1, afterSarcastic.sarcasticWins)
    }

    @Test
    fun managerScoldsPlayerWhoHidesTooLong() {
        val engine = IsometricStealthEngine(Random(9))
        val events = mutableListOf<ShiftFeedbackEvent>()
        val base = engine.startShift(ShopType.CLOTHING, 0, "Moda Caos", AppLanguage.IT).copy(
            timeRemainingSec = 60f,
            waveNumber = 2,
            isHidden = true,
            hideDurationSec = 4.3f,
            playerX = 3.0f,
            playerY = 3.0f,
            customers = emptyList(),
            tasks = emptyList(),
            manager = ManagerEntity(active = true, x = 3.8f, y = 3.0f, targetX = 3.0f, targetY = 3.0f)
        )

        val stepped = engine.step(base, 0.05f, 0f, 0f, null, AppLanguage.IT) { events += it }
        assertFalse("Player should be forced out of hiding by Manager", stepped.isHidden)
        assertTrue(events.contains(ShiftFeedbackEvent.ManagerScold))
    }

    @Test
    fun survivingFullShiftClockTriggersVictoryAndBonus() {
        val engine = IsometricStealthEngine(Random(19))
        val events = mutableListOf<ShiftFeedbackEvent>()
        val nearEnd = engine.startShift(ShopType.SUPERMARKET, 0, "IperSclero", AppLanguage.IT).copy(
            timeRemainingSec = 0.03f,
            score = 500,
            patience = 3,
            customers = emptyList(),
            tasks = emptyList()
        )

        val ended = engine.step(nearEnd, 0.05f, 0f, 0f, null, AppLanguage.IT) { events += it }
        assertEquals(ShiftPhase.SHIFT_END, ended.phase)
        assertTrue(ended.survived)
        assertEquals(500 + 250 + 3 * 60, ended.score)
        assertTrue(events.contains(ShiftFeedbackEvent.ShiftEnded(survived = true)))
    }

    @Test
    fun cloudModelsComputeScoresAndClampAppearanceSafely() {
        val lb = LeaderboardEntryDoc(
            userId = "u1",
            bestElectronics = 100,
            bestClothing = 200,
            bestRestaurant = 300,
            bestAccessories = 400,
            bestSupermarket = 500,
            bestPharmacy = 600,
            bestTobacconist = 700,
            bestCafe = 800,
            totalScore = 3600
        )
        assertEquals(3600, lb.scoreFor(null))
        assertEquals(100, lb.scoreFor(ShopType.ELECTRONICS))
        assertEquals(800, lb.scoreFor(ShopType.CAFE))

        val profile = UserProfileDoc(
            badgeName = "",
            skinToneIndex = 99L,
            hairStyleIndex = -4L,
            electronicsTheme = 9L
        )
        val appearance = profile.toAppearance()
        assertEquals("Commesso", appearance.badgeName)
        assertEquals(5, appearance.skinToneIndex)
        assertEquals(0, appearance.hairStyleIndex)
        assertEquals(2, profile.shopTheme(ShopType.ELECTRONICS))
        assertNotNull(profile.shopName(ShopType.TOBACCONIST))
    }

    private fun overlapsAny(x: Float, y: Float, pad: Float, list: List<FurnitureProp>): Boolean =
        list.any { f ->
            x >= f.x - pad && x <= f.x + f.width + pad &&
                y >= f.y - pad && y <= f.y + f.depth + pad
        }
}
