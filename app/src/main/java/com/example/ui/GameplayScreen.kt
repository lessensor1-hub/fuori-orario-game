package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.hypot
import com.example.cloud.PuppetAppearance
import com.example.game.ActiveDialogue
import com.example.game.AppCopy
import com.example.game.AppLanguage
import com.example.game.ShiftPhase
import com.example.game.ShiftSnapshot
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberSoft
import com.example.ui.theme.DeepInk
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RageFlame
import com.example.ui.theme.RageOrange
import com.example.ui.theme.RetailCoral
import com.example.ui.theme.RetailCoralSoft
import com.example.ui.theme.SlateInk
import com.example.ui.theme.SoftOutline
import com.example.ui.theme.StealthMint
import com.example.ui.theme.StealthMintSoft
import com.example.ui.theme.WarmCreamBg
import kotlin.math.ceil

@Composable
fun GameplayScreen(
    snapshot: ShiftSnapshot,
    playerAppearance: PuppetAppearance,
    lang: AppLanguage,
    bestShopScore: Int,
    onDragInput: (Float, Float) -> Unit,
    onTapDestination: (Float, Float) -> Unit,
    onToggleHide: () -> Unit,
    onActivateRage: () -> Unit,
    onDialogueChoice: (Boolean) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onBackToHub: () -> Unit,
    foldState: FoldableUiState = FoldableUiState()
) {
    if (foldState.posture == FoldPosture.TABLETOP) {
        TabletopGameplayLayout(
            snapshot = snapshot,
            playerAppearance = playerAppearance,
            lang = lang,
            bestShopScore = bestShopScore,
            foldState = foldState,
            onDragInput = onDragInput,
            onTapDestination = onTapDestination,
            onToggleHide = onToggleHide,
            onActivateRage = onActivateRage,
            onDialogueChoice = onDialogueChoice,
            onPause = onPause,
            onResume = onResume,
            onRestart = onRestart,
            onOpenLeaderboard = onOpenLeaderboard,
            onBackToHub = onBackToHub
        )
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Live 60fps Isometric 3D Diorama Arena
        IsometricArenaCanvas(
            snapshot = snapshot,
            playerAppearance = playerAppearance,
            onDragInput = onDragInput,
            onTapDestination = onTapDestination,
            modifier = Modifier.fillMaxSize()
        )

        // Top & Bottom Minimal Tactile HUD
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = if (foldState.isNarrowCover) 8.dp else 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TopShiftHudRow(
                    snapshot = snapshot,
                    lang = lang,
                    onPause = onPause
                )

                // Dynamic wave / boss / rage alert banner
                AnimatedVisibility(
                    visible = snapshot.bannerText != null,
                    enter = scaleIn() + fadeIn(),
                    exit = scaleOut() + fadeOut()
                ) {
                    snapshot.bannerText?.let { text ->
                        Surface(
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            color = if (snapshot.rageActiveSec > 0f) RageFlame else DeepInk.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.5.dp, CautionAmber)
                        ) {
                            Text(
                                text = text,
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // Bottom One-Thumb Controls & Rage Bar
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AnimatedVisibility(
                    visible = snapshot.showTouchHint && snapshot.phase == ShiftPhase.PLAYING,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        color = DeepInk.copy(alpha = 0.84f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = CautionAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = AppCopy.t(
                                    lang,
                                    "Tocca un punto o trascina per muovere",
                                    "Tap floor or drag to move"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = PureWhite
                            )
                        }
                    }
                }

                // Giant One-Thumb Action Row: Hide + Rage (Sfogo)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Contextual Hide Button (lights up near Shelves / Fitting Rooms / Counters)
                    val canHide = snapshot.isHidden || snapshot.nearbyHideSpot != null
                    Button(
                        onClick = onToggleHide,
                        enabled = canHide && snapshot.rageActiveSec <= 0f,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("hide_action_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (snapshot.isHidden) CautionAmber else StealthMint,
                            contentColor = if (snapshot.isHidden) DeepInk else PureWhite,
                            disabledContainerColor = DeepInk.copy(alpha = 0.65f),
                            disabledContentColor = PureWhite.copy(alpha = 0.45f)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VisibilityOff,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                snapshot.isHidden -> AppCopy.t(lang, "ESCI", "EXIT")
                                snapshot.nearbyHideSpot != null -> AppCopy.t(lang, "NASCONDITI", "HIDE")
                                else -> AppCopy.t(lang, "NASCONDIGLIO", "HIDE SPOT")
                            },
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }

                    // Sfogo / Rage Button & Live Progress
                    val rageReady = snapshot.rageMeter >= 100f && snapshot.rageActiveSec <= 0f
                    val isRaging = snapshot.rageActiveSec > 0f
                    Button(
                        onClick = onActivateRage,
                        enabled = rageReady,
                        modifier = Modifier
                            .weight(1.2f)
                            .height(54.dp)
                            .testTag("rage_action_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (rageReady || isRaging) RageFlame else DeepInk.copy(alpha = 0.82f),
                            contentColor = PureWhite,
                            disabledContainerColor = if (isRaging) RageOrange else DeepInk.copy(alpha = 0.80f),
                            disabledContentColor = PureWhite
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = if (rageReady || isRaging) CautionAmber else RageOrange,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                isRaging -> AppCopy.t(lang, "SFOGO ${ceil(snapshot.rageActiveSec).toInt()}s!", "RAGE ${ceil(snapshot.rageActiveSec).toInt()}s!")
                                rageReady -> AppCopy.t(lang, "SFOGO! 100%", "RAGE! 100%")
                                else -> AppCopy.t(lang, "SFOGO ${snapshot.rageMeter.toInt()}%", "RAGE ${snapshot.rageMeter.toInt()}%")
                            },
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Quick Diplomatic vs Sarcastic Dialogue Overlay
        if (snapshot.phase == ShiftPhase.DIALOGUE && snapshot.activeDialogue != null) {
            DialogueEncounterOverlay(
                dialogue = snapshot.activeDialogue,
                lang = lang,
                onChoose = onDialogueChoice
            )
        }

        // Pause Overlay
        if (snapshot.phase == ShiftPhase.PAUSED) {
            ShiftPauseOverlay(
                shopName = snapshot.shopDisplayName,
                score = snapshot.score,
                lang = lang,
                onResume = onResume,
                onRestart = onRestart,
                onBackToHub = onBackToHub
            )
        }

        // Shift End Report Card
        if (snapshot.phase == ShiftPhase.SHIFT_END) {
            ShiftResultOverlay(
                snapshot = snapshot,
                bestShopScore = bestShopScore,
                lang = lang,
                onPlayAgain = onRestart,
                onOpenLeaderboard = onOpenLeaderboard,
                onBackToHub = onBackToHub
            )
        }
    }
}

@Composable
private fun TopShiftHudRow(
    snapshot: ShiftSnapshot,
    lang: AppLanguage,
    onPause: () -> Unit
) {
    val totalSecs = ceil(snapshot.timeRemainingSec.toDouble()).toInt().coerceAtLeast(0)
    val mins = totalSecs / 60
    val secs = totalSecs % 60
    val clockFormatted = "%d:%02d".format(mins, secs)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        // Left: Shop sign, Wave, Score & Patience hearts
        Surface(
            color = WarmCreamBg.copy(alpha = 0.94f),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.5.dp, SoftOutline),
            shadowElevation = 4.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = snapshot.shopDisplayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepInk,
                        maxLines = 1
                    )
                    Surface(
                        color = CautionAmberSoft,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = AppCopy.t(lang, "Ondata ${snapshot.waveNumber}", "Wave ${snapshot.waveNumber}"),
                            style = MaterialTheme.typography.labelSmall,
                            color = DeepInk,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${snapshot.score} pt",
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = JetBrainsMonoFamily,
                        color = RetailCoral,
                        modifier = Modifier.testTag("shift_score_value")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(snapshot.maxPatience) { idx ->
                            Icon(
                                imageVector = if (idx < snapshot.patience) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = null,
                                tint = if (idx < snapshot.patience) RetailCoral else SlateInk.copy(alpha = 0.35f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Right: Closing Clock + Pause Button (48.dp touch target)
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = if (totalSecs <= 20) RetailCoral else DeepInk.copy(alpha = 0.9f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, PureWhite.copy(alpha = 0.25f))
            ) {
                Text(
                    text = clockFormatted,
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = JetBrainsMonoFamily,
                    color = PureWhite,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            Surface(
                color = WarmCreamBg.copy(alpha = 0.94f),
                shape = CircleShape,
                border = BorderStroke(1.5.dp, SoftOutline)
            ) {
                IconButton(
                    onClick = onPause,
                    modifier = Modifier.testTag("shift_pause_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pause,
                        contentDescription = AppCopy.t(lang, "Metti in pausa", "Pause shift"),
                        tint = DeepInk,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DialogueEncounterOverlay(
    dialogue: ActiveDialogue,
    lang: AppLanguage,
    onChoose: (Boolean) -> Unit
) {
    val quote = dialogue.quote
    val progress = (dialogue.remainingSec / dialogue.maxSec).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepInk.copy(alpha = 0.72f))
            .padding(18.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp),
            color = WarmCreamBg,
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(2.dp, if (dialogue.isBoss) RageFlame else CautionAmber),
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header with Customer 3D Portrait & Role
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = if (dialogue.isBoss) RetailCoralSoft else CautionAmberSoft,
                        shape = CircleShape
                    ) {
                        PuppetPortraitCanvas(
                            appearance = PuppetAppearance(
                                skinToneIndex = (dialogue.customerId % 6).toInt(),
                                hairStyleIndex = (dialogue.customerId % 5).toInt(),
                                hairColorIndex = ((dialogue.customerId + 2) % 6).toInt(),
                                uniformColorIndex = ((dialogue.customerId + 1) % 6).toInt()
                            ),
                            sizeDp = 58.dp,
                            role = if (dialogue.isBoss) PuppetRole.BOSS else PuppetRole.CUSTOMER
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (dialogue.isBoss) {
                                AppCopy.t(lang, "CLIENTE BOSS!", "BOSS CUSTOMER!")
                            } else {
                                AppCopy.t(lang, "RICHIESTA ASSURDA!", "ABSURD REQUEST!")
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (dialogue.isBoss) RageFlame else RetailCoral
                        )
                        Text(
                            text = quote.role(lang),
                            style = MaterialTheme.typography.titleLarge,
                            color = DeepInk
                        )
                    }
                }

                // Tension countdown bar
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (progress < 0.35f) RageFlame else CautionAmber,
                    trackColor = SoftOutline
                )

                // Speech bubble with authentic retail horror quote
                Surface(
                    color = PureWhite,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, SoftOutline)
                ) {
                    Text(
                        text = "“${quote.question(lang)}”",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = DeepInk,
                        modifier = Modifier.padding(14.dp)
                    )
                }

                // Manager proximity warning if nearby!
                if (dialogue.managerNearby) {
                    Surface(
                        color = RetailCoralSoft,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = RageFlame,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = AppCopy.t(
                                    lang,
                                    "Attento: il Capo è vicino! Il sarcasmo è rischioso!",
                                    "Watch out: Manager is nearby! Sarcasm is risky!"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = RageFlame
                            )
                        }
                    }
                }

                // Option 1: Diplomatic Reply (Safe + charges Sfogo)
                Button(
                    onClick = { onChoose(false) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("diplomatic_reply_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StealthMintSoft,
                        contentColor = DeepInk
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = AppCopy.t(lang, "DIPLOMATICA", "DIPLOMATIC"),
                                style = MaterialTheme.typography.labelMedium,
                                color = StealthMint
                            )
                            Text(
                                text = AppCopy.t(lang, "Sicura • +Sfogo", "Safe • +Rage"),
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateInk
                            )
                        }
                        Text(
                            text = quote.diplomatic(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = DeepInk
                        )
                    }
                }

                // Option 2: Sarcastic Reply (2x Points + Catharsis, risky near Manager)
                Button(
                    onClick = { onChoose(true) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sarcastic_reply_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RetailCoral,
                        contentColor = PureWhite
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = AppCopy.t(lang, "SARCASTICA", "SARCASTIC"),
                                style = MaterialTheme.typography.labelMedium,
                                color = CautionAmberSoft
                            )
                            Text(
                                text = AppCopy.t(lang, "Punti x2 • Sfogo!", "2x Points • Vent!"),
                                style = MaterialTheme.typography.labelSmall,
                                color = PureWhite.copy(alpha = 0.9f)
                            )
                        }
                        Text(
                            text = quote.sarcastic(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = PureWhite
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ShiftPauseOverlay(
    shopName: String,
    score: Int,
    lang: AppLanguage,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onBackToHub: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepInk.copy(alpha = 0.72f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp),
            color = WarmCreamBg,
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(2.dp, SoftOutline)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = AppCopy.t(lang, "Pausa Caffè", "Coffee Break"),
                    style = MaterialTheme.typography.headlineLarge,
                    color = DeepInk
                )
                Text(
                    text = "$shopName • $score pt",
                    style = MaterialTheme.typography.titleMedium,
                    color = SlateInk
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onResume,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("resume_shift_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(AppCopy.t(lang, "RIPRENDI TURNO", "RESUME SHIFT"))
                }
                OutlinedButton(
                    onClick = onRestart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("restart_shift_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(AppCopy.t(lang, "RICOMINCIA", "RESTART"))
                }
                OutlinedButton(
                    onClick = onBackToHub,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("pause_back_hub_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(AppCopy.t(lang, "TORNA AI NEGOZI", "BACK TO SHOPS"))
                }
            }
        }
    }
}

@Composable
private fun ShiftResultOverlay(
    snapshot: ShiftSnapshot,
    bestShopScore: Int,
    lang: AppLanguage,
    onPlayAgain: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onBackToHub: () -> Unit
) {
    val isNewRecord = snapshot.score > bestShopScore && snapshot.score > 0
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepInk.copy(alpha = 0.78f))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp),
            color = WarmCreamBg,
            shape = RoundedCornerShape(30.dp),
            border = BorderStroke(2.dp, if (snapshot.survived) StealthMint else RetailCoral)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isNewRecord) {
                    Surface(
                        color = CautionAmberSoft,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, CautionAmber)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = CautionAmber, modifier = Modifier.size(16.dp))
                            Text(
                                text = AppCopy.t(lang, "NUOVO RECORD ONLINE!", "NEW ONLINE RECORD!"),
                                style = MaterialTheme.typography.labelMedium,
                                color = DeepInk
                            )
                        }
                    }
                }

                Icon(
                    imageVector = if (snapshot.survived) Icons.Rounded.SentimentVerySatisfied else Icons.Rounded.LocalFireDepartment,
                    contentDescription = null,
                    tint = if (snapshot.survived) StealthMint else RetailCoral,
                    modifier = Modifier.size(44.dp)
                )

                Text(
                    text = if (snapshot.survived) {
                        AppCopy.t(lang, "Turno Sopravvissuto!", "Shift Survived!")
                    } else {
                        AppCopy.t(lang, "Esaurimento Nervoso!", "Total Burnout!")
                    },
                    style = MaterialTheme.typography.headlineLarge,
                    color = DeepInk,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "${snapshot.score} pt",
                    style = MaterialTheme.typography.displayMedium,
                    fontFamily = JetBrainsMonoFamily,
                    color = RetailCoral
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ResultMetricBox(
                        label = AppCopy.t(lang, "Schivati", "Dodged"),
                        value = snapshot.dodgedCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    ResultMetricBox(
                        label = AppCopy.t(lang, "Cacciati", "Ejected"),
                        value = snapshot.ejectedCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    ResultMetricBox(
                        label = AppCopy.t(lang, "Frecciatine", "Comebacks"),
                        value = snapshot.sarcasticWins.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }

                Button(
                    onClick = onPlayAgain,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("play_again_shift_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(AppCopy.t(lang, "ALTRO TURNO", "PLAY AGAIN"))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenLeaderboard,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("result_leaderboard_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(AppCopy.t(lang, "Classifica", "Ranks"), maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onBackToHub,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("result_hub_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(AppCopy.t(lang, "Negozi", "Shops"), maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultMetricBox(label: String, value: String, modifier: Modifier = Modifier) {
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
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = SlateInk, maxLines = 1)
        }
    }
}

/**
 * Tabletop Arcade Mode for half-folded Flip and Fold devices:
 * Top screen displays the unobstructed 3D isometric diorama + HUD;
 * Bottom screen becomes a tactile controller deck (thumb steering pad + Hide + Sfogo buttons).
 */
@Composable
private fun TabletopGameplayLayout(
    snapshot: ShiftSnapshot,
    playerAppearance: PuppetAppearance,
    lang: AppLanguage,
    bestShopScore: Int,
    foldState: FoldableUiState,
    onDragInput: (Float, Float) -> Unit,
    onTapDestination: (Float, Float) -> Unit,
    onToggleHide: () -> Unit,
    onActivateRage: () -> Unit,
    onDialogueChoice: (Boolean) -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onBackToHub: () -> Unit
) {
    TabletopSplitLayout(
        foldState = foldState,
        modifier = Modifier
            .fillMaxSize()
            .background(DeepInk),
        topPane = {
            Box(modifier = Modifier.fillMaxSize()) {
                IsometricArenaCanvas(
                    snapshot = snapshot,
                    playerAppearance = playerAppearance,
                    onDragInput = onDragInput,
                    onTapDestination = onTapDestination,
                    modifier = Modifier.fillMaxSize()
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TopShiftHudRow(snapshot = snapshot, lang = lang, onPause = onPause)
                    snapshot.bannerText?.let { text ->
                        Surface(
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            color = if (snapshot.rageActiveSec > 0f) RageFlame else DeepInk.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.5.dp, CautionAmber)
                        ) {
                            Text(
                                text = text,
                                style = MaterialTheme.typography.labelMedium,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomPane = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(WarmCreamBg)
                    .navigationBarsPadding()
                    .testTag("tabletop_control_deck")
            ) {
                when {
                    snapshot.phase == ShiftPhase.DIALOGUE && snapshot.activeDialogue != null -> {
                        DialogueEncounterOverlay(
                            dialogue = snapshot.activeDialogue,
                            lang = lang,
                            onChoose = onDialogueChoice
                        )
                    }
                    snapshot.phase == ShiftPhase.PAUSED -> {
                        ShiftPauseOverlay(
                            shopName = snapshot.shopDisplayName,
                            score = snapshot.score,
                            lang = lang,
                            onResume = onResume,
                            onRestart = onRestart,
                            onBackToHub = onBackToHub
                        )
                    }
                    snapshot.phase == ShiftPhase.SHIFT_END -> {
                        ShiftResultOverlay(
                            snapshot = snapshot,
                            bestShopScore = bestShopScore,
                            lang = lang,
                            onPlayAgain = onRestart,
                            onOpenLeaderboard = onOpenLeaderboard,
                            onBackToHub = onBackToHub
                        )
                    }
                    else -> {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Left: Tactile Isometric Thumb Steering Pad
                            TabletopTouchPad(
                                isRaging = snapshot.rageActiveSec > 0f,
                                lang = lang,
                                onDragInput = onDragInput,
                                modifier = Modifier
                                    .weight(1.1f)
                                    .fillMaxHeight()
                            )

                            // Right: Giant Hide + Sfogo Arcade Buttons
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
                            ) {
                                val canHide = snapshot.isHidden || snapshot.nearbyHideSpot != null
                                Button(
                                    onClick = onToggleHide,
                                    enabled = canHide && snapshot.rageActiveSec <= 0f,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(60.dp)
                                        .testTag("hide_action_button"),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (snapshot.isHidden) CautionAmber else StealthMint,
                                        contentColor = if (snapshot.isHidden) DeepInk else PureWhite
                                    )
                                ) {
                                    Icon(Icons.Rounded.VisibilityOff, contentDescription = null)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when {
                                            snapshot.isHidden -> AppCopy.t(lang, "ESCI", "EXIT")
                                            snapshot.nearbyHideSpot != null -> AppCopy.t(lang, "NASCONDITI", "HIDE")
                                            else -> AppCopy.t(lang, "NASCONDIGLIO", "HIDE SPOT")
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1
                                    )
                                }

                                val rageReady = snapshot.rageMeter >= 100f && snapshot.rageActiveSec <= 0f
                                val isRaging = snapshot.rageActiveSec > 0f
                                Button(
                                    onClick = onActivateRage,
                                    enabled = rageReady,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(64.dp)
                                        .testTag("rage_action_button"),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (rageReady || isRaging) RageFlame else DeepInk,
                                        contentColor = PureWhite,
                                        disabledContainerColor = if (isRaging) RageOrange else DeepInk.copy(alpha = 0.85f),
                                        disabledContentColor = PureWhite
                                    )
                                ) {
                                    Icon(
                                        Icons.Rounded.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = if (rageReady || isRaging) CautionAmber else RageOrange
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when {
                                            isRaging -> AppCopy.t(lang, "SFOGO ${ceil(snapshot.rageActiveSec).toInt()}s!", "RAGE ${ceil(snapshot.rageActiveSec).toInt()}s!")
                                            rageReady -> AppCopy.t(lang, "SFOGO! 100%", "RAGE! 100%")
                                            else -> AppCopy.t(lang, "SFOGO ${snapshot.rageMeter.toInt()}%", "RAGE ${snapshot.rageMeter.toInt()}%")
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun TabletopTouchPad(
    isRaging: Boolean,
    lang: AppLanguage,
    onDragInput: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var origin by remember { mutableStateOf<Offset?>(null) }
    var current by remember { mutableStateOf<Offset?>(null) }

    Surface(
        modifier = modifier,
        color = PureWhite,
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, if (isRaging) RageFlame else SoftOutline)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        origin = down.position
                        current = down.position
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull() ?: break
                            if (!change.pressed) {
                                origin = null
                                current = null
                                onDragInput(0f, 0f)
                                break
                            }
                            current = change.position
                            val dx = change.position.x - down.position.x
                            val dy = change.position.y - down.position.y
                            if (hypot(dx, dy) > 14f) {
                                // Map touchpad drag cleanly to 2:1 isometric axes
                                val isoX = dx + dy * 1.9f
                                val isoY = dy * 1.9f - dx
                                val len = hypot(isoX, isoY).coerceAtLeast(0.001f)
                                onDragInput(isoX / len, isoY / len)
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = origin ?: Offset(size.width * 0.5f, size.height * 0.5f)
                val ringR = (size.minDimension * 0.34f).coerceAtLeast(36.dp.toPx())
                drawCircle(
                    color = (if (isRaging) RageFlame else RetailCoral).copy(alpha = 0.12f),
                    radius = ringR,
                    center = center
                )
                drawCircle(
                    color = (if (isRaging) RageFlame else SoftOutline),
                    radius = ringR,
                    center = center,
                    style = Stroke(width = 2.5.dp.toPx())
                )
                val cur = current ?: center
                val dx = cur.x - center.x
                val dy = cur.y - center.y
                val d = hypot(dx, dy).coerceAtLeast(1f)
                val puck = if (d > ringR) Offset(center.x + dx / d * ringR, center.y + dy / d * ringR) else cur
                drawCircle(
                    color = if (isRaging) RageFlame else RetailCoral,
                    radius = 22.dp.toPx(),
                    center = puck
                )
            }
            if (origin == null) {
                Text(
                    text = AppCopy.t(lang, "TRASCINA QUI", "DRAG TO STEER"),
                    style = MaterialTheme.typography.labelSmall,
                    color = SlateInk,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 10.dp)
                )
            }
        }
    }
}
