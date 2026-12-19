package com.example.game

import com.example.cloud.ShopType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

class IsometricStealthEngine(
    private val random: Random = Random.Default
) {
    private var nextId = 1L
    private var spawnTimer = 2.0f
    private var taskTimer = 3.5f
    private var scoreTickAcc = 0f
    private var boss1Spawned = false
    private var boss2Spawned = false

    companion object {
        const val WORLD_MIN = 0.65f
        const val WORLD_MAX = 9.35f
        const val SHIFT_DURATION_SEC = 90f
        const val RAGE_DURATION_SEC = 6.2f
    }

    fun startShift(
        shop: ShopType,
        themeIndex: Int,
        shopDisplayName: String,
        lang: AppLanguage
    ): ShiftSnapshot {
        spawnTimer = 2.4f
        taskTimer = 3.2f
        scoreTickAcc = 0f
        boss1Spawned = false
        boss2Spawned = false

        val furniture = ShopCatalog.furnitureFor(shop)
        val startPlayerX = 4.9f
        val startPlayerY = 8.4f
        val spawn1 = pickFarSpawnPoint(startPlayerX, startPlayerY, furniture)
        val spawn2 = pickFarSpawnPoint(spawn1.first, spawn1.second, furniture)
        val initialCustomers = listOf(
            createCustomer(furniture, BossArchetype.NONE, spawn1.first, spawn1.second),
            createCustomer(furniture, BossArchetype.NONE, spawn2.first, spawn2.second)
        )
        val initialTasks = listOf(createTask(furniture, shop))

        return ShiftSnapshot(
            shop = shop,
            shopThemeIndex = themeIndex,
            shopDisplayName = shopDisplayName,
            phase = ShiftPhase.PLAYING,
            timeRemainingSec = SHIFT_DURATION_SEC,
            totalDurationSec = SHIFT_DURATION_SEC,
            waveNumber = 1,
            score = 0,
            patience = 4,
            maxPatience = 4,
            rageMeter = 20f,
            rageActiveSec = 0f,
            playerX = 4.9f,
            playerY = 8.4f,
            playerFacingRad = -1.57f,
            furniture = furniture,
            customers = initialCustomers,
            manager = ManagerEntity(active = false),
            tasks = initialTasks,
            bannerText = AppCopy.t(lang, "ONDATA 1 • Mattina Tranquilla", "WAVE 1 • Quiet Morning"),
            bannerTimerSec = 2.6f,
            showTouchHint = true
        )
    }

    fun toggleHide(
        current: ShiftSnapshot,
        lang: AppLanguage,
        onEvent: (ShiftFeedbackEvent) -> Unit
    ): ShiftSnapshot {
        if (current.phase != ShiftPhase.PLAYING || current.rageActiveSec > 0f) return current
        if (current.isHidden) {
            onEvent(ShiftFeedbackEvent.HideToggle)
            return current.copy(isHidden = false, hideDurationSec = 0f)
        }
        val spot = current.nearbyHideSpot ?: return current
        onEvent(ShiftFeedbackEvent.HideToggle)
        val pop = ComicPopup(
            id = nextId++,
            x = current.playerX,
            y = current.playerY,
            text = AppCopy.t(lang, "Shhh! ${spot.labelIt}", "Shhh! ${spot.labelEn}"),
            isPositive = true
        )
        return current.copy(
            isHidden = true,
            hideDurationSec = 0f,
            tapTargetX = null,
            tapTargetY = null,
            popups = (current.popups + pop).takeLast(10)
        )
    }

    fun activateRage(
        current: ShiftSnapshot,
        lang: AppLanguage,
        onEvent: (ShiftFeedbackEvent) -> Unit
    ): ShiftSnapshot {
        if (current.phase != ShiftPhase.PLAYING || current.rageMeter < 100f || current.rageActiveSec > 0f) {
            return current
        }
        onEvent(ShiftFeedbackEvent.RageStarted)
        val pop = ComicPopup(
            id = nextId++,
            x = current.playerX,
            y = current.playerY,
            text = AppCopy.t(lang, "BASTA! FUORI TUTTI!", "ENOUGH! GET OUT!"),
            isPositive = true,
            isRage = true,
            lifeSec = 1.6f,
            maxLifeSec = 1.6f
        )
        return current.copy(
            isHidden = false,
            hideDurationSec = 0f,
            rageMeter = 0f,
            rageActiveSec = RAGE_DURATION_SEC,
            shakeIntensity = 0.7f,
            bannerText = AppCopy.t(lang, "MODALITÀ SFOGO! Spazza via i clienti!", "RAGE MODE! Sweep customers out!"),
            bannerTimerSec = 2.4f,
            popups = (current.popups + pop).takeLast(12)
        )
    }

    fun resolveDialogue(
        current: ShiftSnapshot,
        choseSarcastic: Boolean,
        lang: AppLanguage,
        onEvent: (ShiftFeedbackEvent) -> Unit
    ): ShiftSnapshot {
        val dialogue = current.activeDialogue ?: return current
        val quote = dialogue.quote
        val remainingCustomers = current.customers.filterNot { it.id == dialogue.customerId }
        val popups = current.popups.toMutableList()
        var score = current.score
        var patience = current.patience
        var rage = current.rageMeter
        var dodged = current.dodgedCount
        var sarcasticWins = current.sarcasticWins
        var shake = current.shakeIntensity

        if (!choseSarcastic) {
            // Safe Diplomatic Reply: protects patience, charges Sfogo meter!
            score += if (dialogue.isBoss) 80 else 40
            rage = (rage + if (dialogue.isBoss) 34f else 26f).coerceAtMost(100f)
            dodged += 1
            popups += ComicPopup(
                id = nextId++,
                x = current.playerX,
                y = current.playerY,
                text = quote.diplomaticReaction(lang),
                isPositive = true,
                lifeSec = 1.5f,
                maxLifeSec = 1.5f
            )
            onEvent(ShiftFeedbackEvent.DialogueGood)
        } else {
            // Sarcastic Reply: 2x points + huge catharsis, risky if Store Manager is nearby!
            val managerCaught = dialogue.managerNearby && random.nextFloat() < 0.65f
            if (managerCaught) {
                patience = (patience - 1).coerceAtLeast(0)
                rage = (rage + 20f).coerceAtMost(100f)
                shake = 0.8f
                popups += ComicPopup(
                    id = nextId++,
                    x = current.playerX,
                    y = current.playerY,
                    text = AppCopy.t(lang, "Il Capo ti ha sentito! -1 Pazienza", "Manager heard you! -1 Patience"),
                    isPositive = false,
                    lifeSec = 1.6f,
                    maxLifeSec = 1.6f
                )
                onEvent(ShiftFeedbackEvent.DialoguePenalty)
            } else {
                val gain = if (dialogue.isBoss) 220 else 110
                score += gain
                rage = (rage + 20f).coerceAtMost(100f)
                dodged += 1
                sarcasticWins += 1
                popups += ComicPopup(
                    id = nextId++,
                    x = current.playerX,
                    y = current.playerY,
                    text = "+$gain • ${quote.sarcasticReaction(lang)}",
                    isPositive = true,
                    isRage = true,
                    lifeSec = 1.6f,
                    maxLifeSec = 1.6f
                )
                onEvent(ShiftFeedbackEvent.DialogueGood)
            }
        }

        if (patience <= 0) {
            onEvent(ShiftFeedbackEvent.ShiftEnded(survived = false))
            return current.copy(
                phase = ShiftPhase.SHIFT_END,
                score = score,
                patience = 0,
                rageMeter = rage,
                dodgedCount = dodged,
                sarcasticWins = sarcasticWins,
                customers = remainingCustomers,
                activeDialogue = null,
                survived = false,
                popups = popups.takeLast(12)
            )
        }

        return current.copy(
            phase = ShiftPhase.PLAYING,
            score = score,
            patience = patience,
            rageMeter = rage,
            dodgedCount = dodged,
            sarcasticWins = sarcasticWins,
            invulnSec = 1.4f,
            shakeIntensity = shake,
            customers = remainingCustomers,
            activeDialogue = null,
            popups = popups.takeLast(12)
        )
    }

    fun step(
        current: ShiftSnapshot,
        dtRaw: Float,
        dragDirX: Float,
        dragDirY: Float,
        tapTarget: Pair<Float, Float>?,
        lang: AppLanguage,
        onEvent: (ShiftFeedbackEvent) -> Unit
    ): ShiftSnapshot {
        val dt = dtRaw.coerceIn(0f, 0.05f)
        if (dt <= 0f) return current

        if (current.phase == ShiftPhase.DIALOGUE) {
            val dlg = current.activeDialogue ?: return current.copy(phase = ShiftPhase.PLAYING)
            val nextRem = dlg.remainingSec - dt
            if (nextRem <= 0f) {
                // Time ran out during dialogue: customer drains patience
                val nextPatience = (current.patience - 1).coerceAtLeast(0)
                val remaining = current.customers.filterNot { it.id == dlg.customerId }
                if (nextPatience <= 0) {
                    onEvent(ShiftFeedbackEvent.ShiftEnded(survived = false))
                    return current.copy(
                        phase = ShiftPhase.SHIFT_END,
                        patience = 0,
                        customers = remaining,
                        activeDialogue = null,
                        survived = false
                    )
                }
                onEvent(ShiftFeedbackEvent.DialoguePenalty)
                return current.copy(
                    phase = ShiftPhase.PLAYING,
                    patience = nextPatience,
                    invulnSec = 1.3f,
                    customers = remaining,
                    activeDialogue = null
                )
            }
            return current.copy(activeDialogue = dlg.copy(remainingSec = nextRem))
        }

        if (current.phase != ShiftPhase.PLAYING) return current

        val timeRem = (current.timeRemainingSec - dt).coerceAtLeast(0f)
        val elapsed = current.totalDurationSec - timeRem

        // Determine wave progression (4 escalating waves)
        val nextWave = when {
            timeRem <= 22f -> 4
            timeRem <= 45f -> 3
            timeRem <= 68f -> 2
            else -> 1
        }

        var bannerText = current.bannerText
        var bannerTimer = (current.bannerTimerSec - dt).coerceAtLeast(0f)
        if (bannerTimer <= 0f) bannerText = null

        if (nextWave != current.waveNumber) {
            bannerText = when (nextWave) {
                2 -> AppCopy.t(lang, "ONDATA 2 • Ora di Punta + Il Capo!", "WAVE 2 • Rush Hour + Manager!")
                3 -> AppCopy.t(lang, "ONDATA 3 • Saldi Folli!", "WAVE 3 • Sale Madness!")
                else -> AppCopy.t(lang, "ONDATA 4 • Chiusura -1 Minuto!", "WAVE 4 • 1 Minute to Close!")
            }
            bannerTimer = 2.8f
        }

        // Shift survival victory!
        if (timeRem <= 0f) {
            val survivalBonus = 250 + current.patience * 60
            onEvent(ShiftFeedbackEvent.ShiftEnded(survived = true))
            return current.copy(
                phase = ShiftPhase.SHIFT_END,
                timeRemainingSec = 0f,
                score = current.score + survivalBonus,
                survived = true,
                bannerText = null
            )
        }

        val rageActive = (current.rageActiveSec - dt).coerceAtLeast(0f)
        val isRaging = rageActive > 0f
        val invuln = (current.invulnSec - dt).coerceAtLeast(0f)
        var shake = (current.shakeIntensity - dt * 2.6f).coerceAtLeast(0f)

        // Player Movement: Supports BOTH One-Thumb Drag AND Tap-to-Go!
        var px = current.playerX
        var py = current.playerY
        var facing = current.playerFacingRad
        var walkPhase = current.playerWalkPhase
        var isHidden = current.isHidden && !isRaging
        var hideDuration = if (isHidden) current.hideDurationSec + dt else 0f
        var activeTapTarget = tapTarget ?: if (current.tapTargetX != null && current.tapTargetY != null) {
            current.tapTargetX to current.tapTargetY
        } else null

        var moveX = dragDirX
        var moveY = dragDirY
        if (hypot(moveX, moveY) > 0.12f) {
            // Dragging overrides tap waypoint and exits hiding immediately
            activeTapTarget = null
            if (isHidden) {
                isHidden = false
                hideDuration = 0f
            }
        } else if (activeTapTarget != null) {
            val dx = activeTapTarget.first - px
            val dy = activeTapTarget.second - py
            val dist = hypot(dx, dy)
            if (dist < 0.22f) {
                activeTapTarget = null
            } else {
                moveX = dx / dist
                moveY = dy / dist
                if (isHidden) {
                    isHidden = false
                    hideDuration = 0f
                }
            }
        }

        val moveMag = hypot(moveX, moveY)
        val speed = if (isRaging) 4.45f else 3.15f
        if (!isHidden && moveMag > 0.08f) {
            val prevX = px
            val prevY = py
            val nx = moveX / moveMag
            val ny = moveY / moveMag
            val stepX = (px + nx * speed * dt).coerceIn(WORLD_MIN, WORLD_MAX)
            val stepY = (py + ny * speed * dt).coerceIn(WORLD_MIN, WORLD_MAX)
            if (!collidesWithFurniture(stepX, py, 0.34f, current.furniture)) px = stepX
            if (!collidesWithFurniture(px, stepY, 0.34f, current.furniture)) py = stepY
            facing = atan2(ny, nx)
            walkPhase += dt * (if (isRaging) 16f else 11f)
            // Cancel stuck tap-to-go destination if blocked directly by a shelf
            if (activeTapTarget != null && hypot(px - prevX, py - prevY) < 0.002f) {
                activeTapTarget = null
            }
        }

        // Nearby hiding spot detection
        val nearbySpot = current.furniture
            .filter { it.isHidingSpot }
            .minByOrNull { distanceToFurniture(px, py, it) }
            ?.takeIf { distanceToFurniture(px, py, it) < 0.92f }

        var score = current.score
        var patience = current.patience
        var rageMeter = current.rageMeter
        var dodged = current.dodgedCount
        var ejected = current.ejectedCount
        val popups = updatePopups(current.popups, dt).toMutableList()

        // Passive survival score & slight rage charge
        scoreTickAcc += dt * (2.5f + nextWave * 0.9f)
        if (scoreTickAcc >= 1f) {
            val pts = scoreTickAcc.toInt()
            score += pts
            scoreTickAcc -= pts
        }
        if (!isRaging) {
            rageMeter = (rageMeter + dt * 2.1f).coerceAtMost(100f)
        }

        // Quick Mini-Tasks (auto-tidied on brush past!)
        val remainingTasks = mutableListOf<QuickTask>()
        for (task in current.tasks) {
            if (hypot(px - task.x, py - task.y) < 0.72f) {
                score += 50
                rageMeter = (rageMeter + 8f).coerceAtMost(100f)
                popups += ComicPopup(
                    id = nextId++,
                    x = task.x,
                    y = task.y,
                    text = AppCopy.t(lang, "+50 ${task.labelIt}!", "+50 ${task.labelEn}!"),
                    isPositive = true
                )
                onEvent(ShiftFeedbackEvent.TaskTidied)
            } else {
                remainingTasks += task
            }
        }
        taskTimer -= dt
        if (taskTimer <= 0f && remainingTasks.size < 2) {
            remainingTasks += createTask(current.furniture, current.shop)
            taskTimer = 6.5f
        }

        // Store Manager Patrol ("Il Capo") active from Wave 2+
        var manager = current.manager
        if (nextWave >= 2 && !manager.active) {
            val mSpawn = if (!collidesWithFurniture(8.8f, 8.5f, 0.4f, current.furniture)) {
                8.8f to 8.5f
            } else {
                pickFarSpawnPoint(px, py, current.furniture)
            }
            val mTarget = pickOpenPoint(current.furniture)
            manager = manager.copy(
                active = true,
                x = mSpawn.first,
                y = mSpawn.second,
                targetX = mTarget.first,
                targetY = mTarget.second
            )
        }
        if (manager.active) {
            val warnCd = (manager.warningCooldownSec - dt).coerceAtLeast(0f)
            var tx = manager.targetX
            var ty = manager.targetY
            // If player hides too long (> 3.6s), Manager walks straight toward the hiding spot!
            if (isHidden && hideDuration > 3.6f) {
                tx = px
                ty = py
            } else if (hypot(tx - manager.x, ty - manager.y) < 0.55f) {
                val pt = pickOpenPoint(current.furniture)
                tx = pt.first
                ty = pt.second
            }
            val mdx = tx - manager.x
            val mdy = ty - manager.y
            val mdist = hypot(mdx, mdy).coerceAtLeast(0.001f)
            val mSpeed = 1.65f
            var mx = (manager.x + (mdx / mdist) * mSpeed * dt).coerceIn(WORLD_MIN, WORLD_MAX)
            var my = (manager.y + (mdy / mdist) * mSpeed * dt).coerceIn(WORLD_MIN, WORLD_MAX)
            if (collidesWithFurniture(mx, manager.y, 0.34f, current.furniture)) mx = manager.x
            if (collidesWithFurniture(mx, my, 0.34f, current.furniture)) my = manager.y
            if (hypot(mx - manager.x, my - manager.y) < 0.003f && !(isHidden && hideDuration > 3.6f)) {
                val alt = pickOpenPoint(current.furniture)
                tx = alt.first
                ty = alt.second
            }
            val mFacing = atan2(mdy, mdx)

            var nextWarnCd = warnCd
            // Bust player if hiding lazily right next to the Manager
            if (isHidden && hideDuration > 4.2f && hypot(px - mx, py - my) < 2.1f && nextWarnCd <= 0f) {
                isHidden = false
                hideDuration = 0f
                nextWarnCd = 5.0f
                shake = 0.55f
                rageMeter = (rageMeter + 18f).coerceAtMost(100f)
                popups += ComicPopup(
                    id = nextId++,
                    x = mx,
                    y = my,
                    text = AppCopy.t(lang, "Capo: Qui si lavora!", "Boss: Back to work!"),
                    isPositive = false,
                    lifeSec = 1.6f,
                    maxLifeSec = 1.6f
                )
                onEvent(ShiftFeedbackEvent.ManagerScold)
            }

            manager = manager.copy(
                x = mx,
                y = my,
                facingAngleRad = mFacing,
                targetX = tx,
                targetY = ty,
                walkPhase = manager.walkPhase + dt * 8f,
                warningCooldownSec = nextWarnCd
            )
        }

        // Update Customers + Vision Cones + Bosses + Rage Ejection
        val nextCustomers = mutableListOf<CustomerEntity>()
        var triggeredDialogue: ActiveDialogue? = null
        val unlockedQuotes = current.unlockedQuoteIdsInRun.toMutableSet()

        for (c in current.customers) {
            if (c.state == CustomerState.EJECTED) {
                val remLife = c.ejectLifeSec - dt
                if (remLife > 0f) {
                    nextCustomers += c.copy(
                        x = c.x + c.ejectVx * dt,
                        y = c.y + c.ejectVy * dt,
                        ejectLifeSec = remLife,
                        walkPhase = c.walkPhase + dt * 20f
                    )
                }
                continue
            }

            val distToPlayer = hypot(px - c.x, py - c.y)

            // In Modalita Sfogo, touching a customer launches them flying out of the shop!
            if (isRaging && distToPlayer < 1.15f) {
                val angleOut = atan2(c.y - py, c.x - px)
                ejected += 1
                val pts = if (c.bossType != BossArchetype.NONE) 260 else 125
                score += pts
                shake = 0.6f
                val yell = randomEjectYell(lang)
                popups += ComicPopup(
                    id = nextId++,
                    x = c.x,
                    y = c.y,
                    text = "+$pts • $yell",
                    isPositive = true,
                    isRage = true,
                    lifeSec = 1.5f,
                    maxLifeSec = 1.5f
                )
                onEvent(ShiftFeedbackEvent.CustomerEjected)
                nextCustomers += c.copy(
                    state = CustomerState.EJECTED,
                    ejectVx = cos(angleOut) * 10.5f,
                    ejectVy = sin(angleOut) * 10.5f,
                    ejectLifeSec = 0.75f
                )
                continue
            }

            // Vision cone detection (respects solid furniture occlusion; disabled when hidden or raging)
            val visionRange = if (c.bossType != BossArchetype.NONE) 3.45f else 2.75f
            val angleToPlayer = atan2(py - c.y, px - c.x)
            val angleDiff = abs(normalizeRad(angleToPlayer - c.facingAngleRad))
            val inCone = distToPlayer < visionRange && (angleDiff < 0.72f || distToPlayer < 1.1f)
            val seesPlayer = !isHidden && !isRaging && invuln <= 0f && inCone &&
                !isLineBlockedByFurniture(c.x, c.y, px, py, current.furniture)

            var nextState = c.state
            var nextAlert = c.alertProgress
            var tx = c.targetX
            var ty = c.targetY

            if (isRaging && distToPlayer < 4.2f) {
                // Flee in terror from furious clerk!
                val fleeAngle = atan2(c.y - py, c.x - px)
                tx = (c.x + cos(fleeAngle) * 2.5f).coerceIn(WORLD_MIN, WORLD_MAX)
                ty = (c.y + sin(fleeAngle) * 2.5f).coerceIn(WORLD_MIN, WORLD_MAX)
                nextState = CustomerState.PATROL
                nextAlert = 0f
            } else if (seesPlayer) {
                nextAlert = (c.alertProgress + dt * 2.4f).coerceAtMost(1f)
                tx = px
                ty = py
                if (nextAlert >= 0.95f && c.state != CustomerState.CHASING) {
                    nextState = CustomerState.CHASING
                    onEvent(ShiftFeedbackEvent.CustomerAlert)
                } else if (nextState == CustomerState.PATROL) {
                    nextState = CustomerState.SUSPICIOUS
                }
            } else {
                nextAlert = (c.alertProgress - dt * 0.9f).coerceAtLeast(0f)
                if (nextAlert <= 0.05f) {
                    if (c.state == CustomerState.CHASING) {
                        dodged += 1
                        score += 35
                        rageMeter = (rageMeter + 9f).coerceAtMost(100f)
                    }
                    nextState = CustomerState.PATROL
                }
                if (hypot(tx - c.x, ty - c.y) < 0.55f) {
                    val wp = pickOpenPoint(current.furniture)
                    tx = wp.first
                    ty = wp.second
                }
            }

            val cdx = tx - c.x
            val cdy = ty - c.y
            val cdist = hypot(cdx, cdy).coerceAtLeast(0.001f)
            val baseSpeed = when {
                isRaging -> 2.1f
                nextState == CustomerState.CHASING -> if (c.bossType != BossArchetype.NONE) 2.25f else 1.95f
                else -> 1.18f + nextWave * 0.08f
            }
            var cx = (c.x + (cdx / cdist) * baseSpeed * dt).coerceIn(WORLD_MIN, WORLD_MAX)
            var cy = (c.y + (cdy / cdist) * baseSpeed * dt).coerceIn(WORLD_MIN, WORLD_MAX)
            if (collidesWithFurniture(cx, c.y, 0.34f, current.furniture)) cx = c.x
            if (collidesWithFurniture(cx, cy, 0.34f, current.furniture)) cy = c.y
            // Prevent customers from getting permanently stuck on shelf corners
            if (hypot(cx - c.x, cy - c.y) < 0.003f) {
                val slideX = (c.x + (-cdy / cdist) * baseSpeed * dt).coerceIn(WORLD_MIN, WORLD_MAX)
                val slideY = (c.y + (cdx / cdist) * baseSpeed * dt).coerceIn(WORLD_MIN, WORLD_MAX)
                if (!collidesWithFurniture(slideX, c.y, 0.34f, current.furniture)) {
                    cx = slideX
                } else if (!collidesWithFurniture(c.x, slideY, 0.34f, current.furniture)) {
                    cy = slideY
                } else if (nextState == CustomerState.PATROL) {
                    val alt = pickOpenPoint(current.furniture)
                    tx = alt.first
                    ty = alt.second
                }
            }
            val cFacing = atan2(cdy, cdx)

            val updatedCustomer = c.copy(
                x = cx,
                y = cy,
                facingAngleRad = cFacing,
                targetX = tx,
                targetY = ty,
                state = nextState,
                alertProgress = nextAlert,
                walkPhase = c.walkPhase + dt * (if (nextState == CustomerState.CHASING) 11f else 6.5f)
            )
            nextCustomers += updatedCustomer

            // Interception triggers Quick Dialogue Encounter!
            if (triggeredDialogue == null && !isHidden && !isRaging && invuln <= 0f &&
                hypot(px - cx, py - cy) < 0.80f
            ) {
                val isBoss = c.bossType != BossArchetype.NONE
                val quote = RetailQuoteCatalog.pickQuote(current.shop, isBoss, unlockedQuotes)
                unlockedQuotes += quote.id
                val mgrNearby = manager.active && hypot(px - manager.x, py - manager.y) < 3.4f
                triggeredDialogue = ActiveDialogue(
                    customerId = c.id,
                    quote = quote,
                    isBoss = isBoss,
                    managerNearby = mgrNearby
                )
                onEvent(ShiftFeedbackEvent.DialogueOpened)
            }
        }

        // Spawn Waves & Boss Customers
        spawnTimer -= dt
        val maxActiveCustomers = when (nextWave) {
            1 -> 3
            2 -> 4
            3 -> 5
            else -> 6
        }
        val activeCount = nextCustomers.count { it.state != CustomerState.EJECTED }
        if (spawnTimer <= 0f && activeCount < maxActiveCustomers) {
            val pt = pickFarSpawnPoint(px, py, current.furniture)
            nextCustomers += createCustomer(current.furniture, BossArchetype.NONE, pt.first, pt.second)
            spawnTimer = (4.8f - nextWave * 0.65f).coerceAtLeast(2.2f)
        }

        if (!boss1Spawned && timeRem <= 44f) {
            boss1Spawned = true
            val pt = pickFarSpawnPoint(px, py, current.furniture)
            nextCustomers += createCustomer(current.furniture, BossArchetype.KNOWS_THE_OWNER, pt.first, pt.second)
            bannerText = AppCopy.t(lang, "CLIENTE BOSS! 'Conosco il Titolare!'", "BOSS CUSTOMER! 'I Know the Owner!'")
            bannerTimer = 3.0f
            onEvent(ShiftFeedbackEvent.BossSpawned)
        }
        if (!boss2Spawned && timeRem <= 20f) {
            boss2Spawned = true
            val pt = pickFarSpawnPoint(px, py, current.furniture)
            nextCustomers += createCustomer(current.furniture, BossArchetype.CLOSING_MINUTE, pt.first, pt.second)
            bannerText = AppCopy.t(lang, "CLIENTE BOSS! 'Entro a 1 Minuto dalla Chiusura!'", "BOSS CUSTOMER! '1 Minute Before Closing!'")
            bannerTimer = 3.0f
            onEvent(ShiftFeedbackEvent.BossSpawned)
        }

        return current.copy(
            phase = if (triggeredDialogue != null) ShiftPhase.DIALOGUE else ShiftPhase.PLAYING,
            timeRemainingSec = timeRem,
            waveNumber = nextWave,
            score = score,
            patience = patience,
            rageMeter = rageMeter,
            rageActiveSec = rageActive,
            playerX = px,
            playerY = py,
            playerFacingRad = facing,
            playerWalkPhase = walkPhase,
            isHidden = isHidden,
            hideDurationSec = hideDuration,
            nearbyHideSpot = nearbySpot,
            tapTargetX = activeTapTarget?.first,
            tapTargetY = activeTapTarget?.second,
            invulnSec = invuln,
            shakeIntensity = shake,
            customers = nextCustomers,
            manager = manager,
            tasks = remainingTasks,
            popups = popups.takeLast(12),
            activeDialogue = triggeredDialogue,
            bannerText = bannerText,
            bannerTimerSec = bannerTimer,
            dodgedCount = dodged,
            ejectedCount = ejected,
            unlockedQuoteIdsInRun = unlockedQuotes,
            showTouchHint = current.showTouchHint && elapsed < 5.5f && moveMag < 0.1f
        )
    }

    private fun createCustomer(
        furniture: List<FurnitureProp>,
        boss: BossArchetype,
        startX: Float,
        startY: Float
    ): CustomerEntity {
        val wp = pickOpenPoint(furniture)
        return CustomerEntity(
            id = nextId++,
            x = startX,
            y = startY,
            facingAngleRad = random.nextFloat() * 6.28f,
            targetX = wp.first,
            targetY = wp.second,
            bossType = boss,
            shirtColorIndex = random.nextInt(0, 6),
            hairColorIndex = random.nextInt(0, 6),
            skinToneIndex = random.nextInt(0, 6)
        )
    }

    private fun createTask(furniture: List<FurnitureProp>, shop: ShopType): QuickTask {
        val pt = pickOpenPoint(furniture)
        val (itLabel, enLabel) = when (shop) {
            ShopType.ELECTRONICS -> "Scatola" to "Box"
            ShopType.CLOTHING -> "Maglia" to "Shirt"
            ShopType.RESTAURANT -> "Tavolo" to "Table"
            ShopType.ACCESSORIES -> "Fiocco" to "Ribbon"
            ShopType.SUPERMARKET -> "Prezzo" to "Tag"
            ShopType.PHARMACY -> "Ricetta" to "Order"
            ShopType.TOBACCONIST -> "Pacco" to "Parcel"
            ShopType.CAFE -> "Tazzina" to "Cup"
        }
        return QuickTask(nextId++, pt.first, pt.second, itLabel, enLabel)
    }

    private fun pickOpenPoint(furniture: List<FurnitureProp>): Pair<Float, Float> {
        repeat(24) {
            val x = 1.0f + random.nextFloat() * 8.0f
            val y = 1.0f + random.nextFloat() * 8.0f
            if (!collidesWithFurniture(x, y, 0.55f, furniture)) return x to y
        }
        return 5.0f to 5.0f
    }

    private fun pickFarSpawnPoint(px: Float, py: Float, furniture: List<FurnitureProp>): Pair<Float, Float> {
        repeat(20) {
            val pt = pickOpenPoint(furniture)
            if (hypot(pt.first - px, pt.second - py) > 4.2f) return pt
        }
        return 5.0f to 1.2f
    }

    private fun collidesWithFurniture(x: Float, y: Float, pad: Float, list: List<FurnitureProp>): Boolean {
        for (f in list) {
            if (x >= f.x - pad && x <= f.x + f.width + pad &&
                y >= f.y - pad && y <= f.y + f.depth + pad
            ) {
                return true
            }
        }
        return false
    }

    private fun isLineBlockedByFurniture(
        x0: Float,
        y0: Float,
        x1: Float,
        y1: Float,
        list: List<FurnitureProp>
    ): Boolean {
        for (step in 1..4) {
            val t = step / 5f
            val sx = x0 + (x1 - x0) * t
            val sy = y0 + (y1 - y0) * t
            if (collidesWithFurniture(sx, sy, 0.05f, list)) return true
        }
        return false
    }

    private fun distanceToFurniture(x: Float, y: Float, f: FurnitureProp): Float {
        val cx = x.coerceIn(f.x, f.x + f.width)
        val cy = y.coerceIn(f.y, f.y + f.depth)
        return hypot(x - cx, y - cy)
    }

    private fun updatePopups(list: List<ComicPopup>, dt: Float): List<ComicPopup> =
        list.mapNotNull { pop ->
            val rem = pop.lifeSec - dt
            if (rem <= 0f) null else pop.copy(lifeSec = rem)
        }

    private fun randomEjectYell(lang: AppLanguage): String = if (lang == AppLanguage.IT) {
        listOf(
            "LASCIO 1 STELLA!",
            "CHIAMO IL DIRETTORE!",
            "NON TORNO PIÙ!",
            "CHE MALEDUCAZIONE!",
            "CONOSCO IL CAPO!"
        ).random(random)
    } else {
        listOf(
            "1-STAR REVIEW!",
            "CALLING THE MANAGER!",
            "NEVER COMING BACK!",
            "SO RUDE!",
            "I KNOW THE OWNER!"
        ).random(random)
    }

    private fun normalizeRad(rad: Float): Float {
        var r = rad
        while (r > PI) r -= (2 * PI).toFloat()
        while (r < -PI) r += (2 * PI).toFloat()
        return r
    }
}
