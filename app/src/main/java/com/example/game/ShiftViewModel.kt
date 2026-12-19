package com.example.game

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEngine
import com.example.cloud.LeaderboardEntryDoc
import com.example.cloud.ShiftCloudRepository
import com.example.cloud.ShopType
import com.example.cloud.UiState
import com.example.cloud.UserProfileDoc
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppDestination {
    HUB,
    PLAYING,
    CUSTOMIZER,
    LEADERBOARD,
    DIARY,
    SUPPORTER
}

class ShiftViewModel(
    private val application: Application,
    private val repository: ShiftCloudRepository,
    val currentUserId: String,
    initialDisplayName: String?
) : ViewModel() {

    private val engine = IsometricStealthEngine()
    private val soundEngine = SoundEngine()

    private val _destination = MutableStateFlow(AppDestination.HUB)
    val destination: StateFlow<AppDestination> = _destination.asStateFlow()

    private val _selectedShop = MutableStateFlow(ShopType.ELECTRONICS)
    val selectedShop: StateFlow<ShopType> = _selectedShop.asStateFlow()

    private val _leaderboardFilter = MutableStateFlow<ShopType?>(null) // null = General Total
    val leaderboardFilter: StateFlow<ShopType?> = _leaderboardFilter.asStateFlow()

    private val _shiftSnapshot = MutableStateFlow(ShiftSnapshot())
    val shiftSnapshot: StateFlow<ShiftSnapshot> = _shiftSnapshot.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _showSettingsSheet = MutableStateFlow(false)
    val showSettingsSheet: StateFlow<Boolean> = _showSettingsSheet.asStateFlow()

    private var dragDirX = 0f
    private var dragDirY = 0f
    private var pendingTapTarget: Pair<Float, Float>? = null

    val profileState: StateFlow<UiState<UserProfileDoc>> = repository.observeUserProfile(currentUserId)
        .map<UserProfileDoc, UiState<UserProfileDoc>> { UiState.Success(it) }
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            val root = fsErr ?: error
            Log.w(TAG, "Error observing profile", root)
            emit(UiState.Error(root.localizedMessage ?: "Errore caricamento profilo"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UiState.Loading
        )

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntryDoc>>> =
        repository.observePublicLeaderboard(currentUserId)
            .map<List<LeaderboardEntryDoc>, UiState<List<LeaderboardEntryDoc>>> { UiState.Success(it) }
            .catch { error ->
                val fsErr = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsErr == null && error is CancellationException) throw error
                val root = fsErr ?: error
                Log.w(TAG, "Error observing leaderboard", root)
                emit(UiState.Error(root.localizedMessage ?: "Errore caricamento classifica"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = UiState.Loading
            )

    init {
        viewModelScope.launch {
            repository.ensureUserInitialized(initialDisplayName)
        }
    }

    fun currentProfile(): UserProfileDoc =
        (profileState.value as? UiState.Success)?.data ?: UserProfileDoc(userId = currentUserId)

    fun currentLanguage(): AppLanguage = currentProfile().appLanguage()

    fun selectShop(shop: ShopType) {
        _selectedShop.value = shop
    }

    fun navigateTo(dest: AppDestination) {
        _destination.value = dest
    }

    fun setLeaderboardFilter(shop: ShopType?) {
        _leaderboardFilter.value = shop
    }

    fun setSettingsVisible(visible: Boolean) {
        _showSettingsSheet.value = visible
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun startShift(shop: ShopType = _selectedShop.value) {
        _selectedShop.value = shop
        val profile = currentProfile()
        dragDirX = 0f
        dragDirY = 0f
        pendingTapTarget = null
        _shiftSnapshot.value = engine.startShift(
            shop = shop,
            themeIndex = profile.shopTheme(shop),
            shopDisplayName = profile.shopName(shop),
            lang = profile.appLanguage()
        )
        _destination.value = AppDestination.PLAYING
        vibrate(18L, 110)
    }

    fun setDragInput(dx: Float, dy: Float) {
        dragDirX = dx
        dragDirY = dy
        if (dx != 0f || dy != 0f) pendingTapTarget = null
    }

    fun setTapDestination(worldX: Float, worldY: Float) {
        pendingTapTarget = worldX.coerceIn(0.8f, 9.2f) to worldY.coerceIn(0.8f, 9.2f)
    }

    fun onFrameTick(dtSec: Float) {
        if (_destination.value != AppDestination.PLAYING) return
        val current = _shiftSnapshot.value
        val tapTarget = pendingTapTarget
        pendingTapTarget = null

        val updated = engine.step(
            current = current,
            dtRaw = dtSec,
            dragDirX = dragDirX,
            dragDirY = dragDirY,
            tapTarget = tapTarget,
            lang = currentLanguage(),
            onEvent = ::handleFeedback
        )
        _shiftSnapshot.value = updated
        if (updated.phase != ShiftPhase.PLAYING) {
            dragDirX = 0f
            dragDirY = 0f
        }

        if (current.phase != ShiftPhase.SHIFT_END && updated.phase == ShiftPhase.SHIFT_END) {
            persistShiftResult(updated)
        }
    }

    fun onHideToggle() {
        _shiftSnapshot.value = engine.toggleHide(_shiftSnapshot.value, currentLanguage(), ::handleFeedback)
    }

    fun onActivateRage() {
        _shiftSnapshot.value = engine.activateRage(_shiftSnapshot.value, currentLanguage(), ::handleFeedback)
    }

    fun onDialogueChoice(choseSarcastic: Boolean) {
        val current = _shiftSnapshot.value
        val updated = engine.resolveDialogue(current, choseSarcastic, currentLanguage(), ::handleFeedback)
        _shiftSnapshot.value = updated
        if (current.phase != ShiftPhase.SHIFT_END && updated.phase == ShiftPhase.SHIFT_END) {
            persistShiftResult(updated)
        }
    }

    fun pauseShift() {
        val cur = _shiftSnapshot.value
        if (_destination.value == AppDestination.PLAYING && cur.phase == ShiftPhase.PLAYING) {
            dragDirX = 0f
            dragDirY = 0f
            _shiftSnapshot.value = cur.copy(phase = ShiftPhase.PAUSED)
        }
    }

    fun resumeShift() {
        val cur = _shiftSnapshot.value
        if (cur.phase == ShiftPhase.PAUSED) {
            _shiftSnapshot.value = cur.copy(phase = ShiftPhase.PLAYING)
        }
    }

    fun returnToHub() {
        dragDirX = 0f
        dragDirY = 0f
        pendingTapTarget = null
        _destination.value = AppDestination.HUB
    }

    fun saveCustomization(updatedProfile: UserProfileDoc) {
        viewModelScope.launch {
            _isSaving.value = true
            val res = repository.saveCustomization(updatedProfile, _selectedShop.value)
            _isSaving.value = false
            _statusMessage.value = if (res.isSuccess) {
                AppCopy.t(updatedProfile.appLanguage(), "Personalizzazione salvata sul cloud!", "Customization saved to cloud!")
            } else {
                AppCopy.t(updatedProfile.appLanguage(), "Errore nel salvataggio cloud.", "Cloud save failed.")
            }
        }
    }

    fun toggleLanguage(lang: AppLanguage) {
        viewModelScope.launch {
            repository.updateLanguage(lang)
        }
    }

    fun updateAudioSettings(sound: Boolean, haptics: Boolean) {
        viewModelScope.launch {
            repository.updateSettings(sound, haptics)
            if (haptics) vibrate(16L, 110)
        }
    }

    fun togglePerkWishlist(perkId: String) {
        val profile = currentProfile()
        viewModelScope.launch {
            val res = repository.toggleWishlistedPerk(perkId, profile.wishlistedPerks)
            if (res.isSuccess) {
                val added = perkId !in profile.wishlistedPerks
                _statusMessage.value = if (added) {
                    AppCopy.t(profile.appLanguage(), "Aggiunto alla lista desideri!", "Added to wishlist!")
                } else {
                    AppCopy.t(profile.appLanguage(), "Rimosso dalla lista desideri.", "Removed from wishlist.")
                }
            }
        }
    }

    private fun persistShiftResult(finalSnapshot: ShiftSnapshot) {
        val profile = currentProfile()
        viewModelScope.launch {
            repository.recordCompletedShift(
                shop = finalSnapshot.shop,
                shopDisplayName = finalSnapshot.shopDisplayName,
                score = finalSnapshot.score,
                ejectedCount = finalSnapshot.ejectedCount,
                newlyUnlockedQuoteIds = finalSnapshot.unlockedQuoteIdsInRun.toList(),
                currentProfile = profile
            )
        }
    }

    private fun handleFeedback(event: ShiftFeedbackEvent) {
        val profile = currentProfile()
        val soundOn = profile.soundEnabled
        val hapticsOn = profile.hapticsEnabled
        when (event) {
            ShiftFeedbackEvent.HideToggle -> {
                if (soundOn) soundEngine.playOrbitSwitch(false)
                if (hapticsOn) vibrate(12L, 80)
            }
            ShiftFeedbackEvent.TaskTidied -> {
                if (soundOn) soundEngine.playShardCollect(3)
                if (hapticsOn) vibrate(15L, 100)
            }
            ShiftFeedbackEvent.CustomerAlert -> {
                if (soundOn) soundEngine.playOrbitSwitch(true)
                if (hapticsOn) vibrate(20L, 120)
            }
            ShiftFeedbackEvent.BossSpawned -> {
                if (soundOn) soundEngine.playShieldBreak()
                if (hapticsOn) vibrate(45L, 200)
            }
            ShiftFeedbackEvent.DialogueOpened -> {
                if (soundOn) soundEngine.playPortalFlip()
                if (hapticsOn) vibrate(28L, 150)
            }
            ShiftFeedbackEvent.DialogueGood -> {
                if (soundOn) soundEngine.playShardCollect(5)
                if (hapticsOn) vibrate(18L, 110)
            }
            ShiftFeedbackEvent.DialoguePenalty -> {
                if (soundOn) soundEngine.playSoftHit()
                if (hapticsOn) vibrate(50L, 210)
            }
            ShiftFeedbackEvent.RageStarted -> {
                if (soundOn) soundEngine.playShieldReady()
                if (hapticsOn) vibrate(55L, 240)
            }
            ShiftFeedbackEvent.CustomerEjected -> {
                if (soundOn) soundEngine.playShardCollect(7)
                if (hapticsOn) vibrate(24L, 170)
            }
            ShiftFeedbackEvent.ManagerScold -> {
                if (soundOn) soundEngine.playSoftHit()
                if (hapticsOn) vibrate(40L, 190)
            }
            is ShiftFeedbackEvent.ShiftEnded -> {
                if (soundOn) soundEngine.playGameOver(event.survived)
                if (hapticsOn) vibrate(60L, 220)
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun vibrate(durationMs: Long, amplitude: Int) {
        runCatching {
            val ctx = application.applicationContext
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                ctx.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255)))
                } else {
                    vibrator.vibrate(durationMs)
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEngine.release()
    }

    private companion object {
        const val TAG = "ShiftViewModel"
    }
}
