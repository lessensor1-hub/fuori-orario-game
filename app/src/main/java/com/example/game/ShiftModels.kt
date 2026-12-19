package com.example.game

import com.example.cloud.ShopType

enum class ShiftPhase {
    PLAYING,
    DIALOGUE,
    PAUSED,
    SHIFT_END
}

enum class CustomerState {
    PATROL,
    SUSPICIOUS,
    CHASING,
    EJECTED
}

enum class BossArchetype {
    NONE,
    CLOSING_MINUTE,
    KNOWS_THE_OWNER,
    INFLUENCER
}

data class CustomerEntity(
    val id: Long,
    val x: Float,
    val y: Float,
    val facingAngleRad: Float,
    val targetX: Float,
    val targetY: Float,
    val state: CustomerState = CustomerState.PATROL,
    val bossType: BossArchetype = BossArchetype.NONE,
    val shirtColorIndex: Int = 0,
    val hairColorIndex: Int = 0,
    val skinToneIndex: Int = 0,
    val alertProgress: Float = 0f,
    val walkPhase: Float = 0f,
    val ejectVx: Float = 0f,
    val ejectVy: Float = 0f,
    val ejectLifeSec: Float = 0f
)

data class ManagerEntity(
    val active: Boolean = false,
    val x: Float = 8.6f,
    val y: Float = 8.4f,
    val facingAngleRad: Float = 3.14f,
    val targetX: Float = 2.0f,
    val targetY: Float = 8.0f,
    val walkPhase: Float = 0f,
    val warningCooldownSec: Float = 0f
)

data class QuickTask(
    val id: Long,
    val x: Float,
    val y: Float,
    val labelIt: String,
    val labelEn: String
)

data class ComicPopup(
    val id: Long,
    val x: Float,
    val y: Float,
    val text: String,
    val isPositive: Boolean,
    val isRage: Boolean = false,
    val lifeSec: Float = 1.2f,
    val maxLifeSec: Float = 1.2f
)

data class ActiveDialogue(
    val customerId: Long,
    val quote: RetailQuote,
    val isBoss: Boolean,
    val managerNearby: Boolean,
    val remainingSec: Float = 8.5f,
    val maxSec: Float = 8.5f
)

sealed interface ShiftFeedbackEvent {
    data object HideToggle : ShiftFeedbackEvent
    data object TaskTidied : ShiftFeedbackEvent
    data object CustomerAlert : ShiftFeedbackEvent
    data object BossSpawned : ShiftFeedbackEvent
    data object DialogueOpened : ShiftFeedbackEvent
    data object DialogueGood : ShiftFeedbackEvent
    data object DialoguePenalty : ShiftFeedbackEvent
    data object RageStarted : ShiftFeedbackEvent
    data object CustomerEjected : ShiftFeedbackEvent
    data object ManagerScold : ShiftFeedbackEvent
    data class ShiftEnded(val survived: Boolean) : ShiftFeedbackEvent
}

data class ShiftSnapshot(
    val shop: ShopType = ShopType.ELECTRONICS,
    val shopThemeIndex: Int = 0,
    val shopDisplayName: String = ShopType.ELECTRONICS.defaultNameIt,
    val phase: ShiftPhase = ShiftPhase.PLAYING,
    val timeRemainingSec: Float = 90f,
    val totalDurationSec: Float = 90f,
    val waveNumber: Int = 1,
    val score: Int = 0,
    val patience: Int = 4,
    val maxPatience: Int = 4,
    val rageMeter: Float = 0f,
    val rageActiveSec: Float = 0f,
    val playerX: Float = 5.0f,
    val playerY: Float = 8.3f,
    val playerFacingRad: Float = -1.57f,
    val playerWalkPhase: Float = 0f,
    val isHidden: Boolean = false,
    val hideDurationSec: Float = 0f,
    val nearbyHideSpot: FurnitureProp? = null,
    val tapTargetX: Float? = null,
    val tapTargetY: Float? = null,
    val invulnSec: Float = 0f,
    val shakeIntensity: Float = 0f,
    val furniture: List<FurnitureProp> = ShopCatalog.furnitureFor(ShopType.ELECTRONICS),
    val customers: List<CustomerEntity> = emptyList(),
    val manager: ManagerEntity = ManagerEntity(),
    val tasks: List<QuickTask> = emptyList(),
    val popups: List<ComicPopup> = emptyList(),
    val activeDialogue: ActiveDialogue? = null,
    val bannerText: String? = null,
    val bannerTimerSec: Float = 0f,
    val dodgedCount: Int = 0,
    val ejectedCount: Int = 0,
    val sarcasticWins: Int = 0,
    val survived: Boolean = false,
    val unlockedQuoteIdsInRun: Set<String> = emptySet(),
    val showTouchHint: Boolean = true
)
