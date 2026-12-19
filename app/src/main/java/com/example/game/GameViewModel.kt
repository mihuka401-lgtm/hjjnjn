package com.example.game

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = GamePreferences(application)
    private val sfx = SoundEffects()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var loopJob: Job? = null
    private var moodTimer = 0f
    private var moodDuration = 4f
    private var eventCooldownTimer = 11f
    private var pickupSpawnTimer = 6.5f
    private var sneakTickAccum = 0f
    private var nextPopupId = 1L
    private var nextPickupId = 1L
    private var nextMinePopupId = 1L
    private var pendingWinScore = 0
    private var pendingWinStars = 0
    private var pendingIsNewRecord = false

    private val focusedLines = listOf(
        "Не мешай, у меня катка!",
        "Фармлю голду, отойди!",
        "Ещё один матч и всё…",
        "Хмм, где мой крит?",
        "Кто открыл дверь?"
    )

    private val suspiciousLines = listOf(
        "Эй… ты чё там шуршишь?",
        "Кто трогал мышку?",
        "Кажется, кто-то сзади…",
        "Хм… показалось?"
    )

    private val watchingLines = listOf(
        "АГА! Попался?!",
        "Отойди от моего ПК!",
        "Я ВСЁ ВИЖУ!",
        "Только попробуй!"
    )

    init {
        viewModelScope.launch {
            prefs.progressFlow.collect { progress ->
                sfx.enabled = progress.soundEnabled
                _uiState.update { state ->
                    state.copy(
                        soundEnabled = progress.soundEnabled,
                        bestScore = progress.bestScore,
                        totalDiamonds = progress.totalDiamonds,
                        totalWins = progress.totalWins,
                        totalBlocksBroken = progress.totalBlocksBroken,
                        unlockedDay = progress.unlockedDay,
                        bestStarsByDay = progress.bestStarsByDay,
                        upgrades = progress.upgrades,
                        showTutorial = !progress.seenTutorial
                    )
                }
            }
        }
    }

    fun toggleSound() {
        val target = !_uiState.value.soundEnabled
        sfx.enabled = target
        if (target) sfx.playTap()
        viewModelScope.launch { prefs.setSoundEnabled(target) }
    }

    fun dismissTutorial() {
        sfx.playTap()
        _uiState.update { it.copy(showTutorial = false) }
        viewModelScope.launch { prefs.markTutorialSeen() }
    }

    fun openDaySelect() {
        stopLoop()
        sfx.playTap()
        _uiState.update { it.copy(route = ScreenRoute.DaySelect, isPaused = false) }
    }

    fun openUpgrades() {
        stopLoop()
        sfx.playTap()
        _uiState.update { it.copy(route = ScreenRoute.Upgrades, isPaused = false) }
    }

    fun buyUpgrade(type: UpgradeType) {
        viewModelScope.launch {
            val bought = prefs.purchaseUpgrade(type)
            if (bought) {
                sfx.playUpgrade()
            } else {
                sfx.playWarning()
            }
        }
    }

    fun goToTitle() {
        stopLoop()
        sfx.playTap()
        _uiState.update { it.copy(route = ScreenRoute.Title, isPaused = false) }
    }

    fun startDay(dayNumber: Int = _uiState.value.unlockedDay) {
        val config = CAMPAIGN_DAYS.firstOrNull { it.dayNumber == dayNumber } ?: CAMPAIGN_DAYS.first()
        val cur = _uiState.value
        val bagLvl = cur.upgradeLevel(UpgradeType.GADGET_BAG)
        val timeLvl = cur.upgradeLevel(UpgradeType.NIGHT_OWL)
        val pickaxeLvl = cur.upgradeLevel(UpgradeType.PICKAXE)

        stopLoop()
        sfx.playTap()
        moodTimer = 0f
        moodDuration = randomRange(config.focusMinSec, config.focusMaxSec)
        eventCooldownTimer = randomRange(9.5f, 13.5f)
        pickupSpawnTimer = randomRange(5.0f, 8.0f)
        sneakTickAccum = 0f
        pendingWinScore = 0
        pendingWinStars = 0
        pendingIsNewRecord = false

        val cdFactor = (1f - bagLvl * 0.14f).coerceAtLeast(0.55f)
        val roundTime = config.timeLimitSeconds + timeLvl * 6
        val mineTime = config.bonusMineSeconds + pickaxeLvl * 3

        _uiState.update { state ->
            state.copy(
                route = ScreenRoute.Playing,
                currentDay = config,
                isPaused = false,
                brotherMood = BrotherMood.FOCUSED,
                activeGadgetEffect = null,
                activeEvent = null,
                eventTimeLeftSec = 0f,
                brotherSpeech = focusedLines.random(),
                captureProgress = 0f,
                suspicion = 0f,
                lives = 3,
                timeLeftSec = roundTime.toFloat(),
                isGrabbing = false,
                isHiding = false,
                sneakCombo = 0,
                stealthHitsTaken = 0,
                roundPickupDiamonds = 0,
                gadgets = GadgetType.entries.map { type ->
                    val bonusCharge = if (type == GadgetType.CAT || type == GadgetType.SODA) bagLvl else if (bagLvl >= 2 && type == GadgetType.ROUTER) 1 else 0
                    val maxCd = type.cooldownSeconds * cdFactor
                    GadgetState(
                        type = type,
                        chargesLeft = (config.gadgets[type] ?: 0) + bonusCharge,
                        cooldownLeft = 0f,
                        maxCooldown = maxCd
                    )
                },
                pickups = emptyList(),
                popups = emptyList(),
                watchProgress = 0f,
                mineTimeLeftSec = mineTime.toFloat(),
                mineBlocks = emptyList(),
                mineSessionDiamonds = 0,
                mineSessionScore = 0,
                mineBlocksBroken = 0,
                mineCombo = 0,
                mineComboTimer = 0f,
                minePopups = emptyList(),
                lastMineFlashIndex = -1,
                defeatReason = null
            )
        }
        startStealthLoop()
    }

    fun nextDay() {
        val next = (_uiState.value.currentDay.dayNumber + 1).coerceAtMost(CAMPAIGN_DAYS.size)
        startDay(next)
    }

    fun retryDay() {
        startDay(_uiState.value.currentDay.dayNumber)
    }

    fun togglePause() {
        val st = _uiState.value
        if (st.route != ScreenRoute.Playing) return
        sfx.playTap()
        _uiState.update { it.copy(isPaused = !it.isPaused, isGrabbing = false, isHiding = false) }
    }

    fun setGrabbing(grabbing: Boolean) {
        val st = _uiState.value
        if (st.route != ScreenRoute.Playing || st.isPaused) return
        if (grabbing) {
            if (st.brotherMood == BrotherMood.WATCHING && !st.isHiding) {
                triggerCaught("Поймал за руку!")
                return
            }
            _uiState.update { it.copy(isGrabbing = true, isHiding = false) }
        } else {
            _uiState.update { it.copy(isGrabbing = false) }
        }
    }

    fun quickTapGrab() {
        val st = _uiState.value
        if (st.route != ScreenRoute.Playing || st.isPaused) return
        if (st.brotherMood == BrotherMood.WATCHING) {
            triggerCaught("Прямо на глазах!")
            return
        }
        val sneakerMult = 1f + st.upgradeLevel(UpgradeType.SNEAKERS) * 0.18f
        val baseBonus = when (st.brotherMood) {
            BrotherMood.GONE -> 8.5f
            BrotherMood.DISTRACTED -> 6.0f
            BrotherMood.FOCUSED -> 4.0f
            BrotherMood.SUSPICIOUS -> 2.2f
            BrotherMood.WATCHING -> 0f
        }
        val bonus = baseBonus * sneakerMult
        val nextProgress = (st.captureProgress + bonus).coerceAtMost(100f)
        val momMult = if (st.activeEvent == RandomEventType.MOM_STEPS) 1.35f else 1f
        val extraSusp = if (st.brotherMood == BrotherMood.SUSPICIOUS) 11f * momMult else 0f
        val nextSusp = (st.suspicion + extraSusp).coerceAtMost(100f)
        sfx.playSneakTick()
        addPopup("+${bonus.roundToInt()}%", true, Random.nextFloat() * 0.45f + 0.28f, 0.42f)
        _uiState.update {
            it.copy(
                captureProgress = nextProgress,
                suspicion = nextSusp,
                sneakCombo = it.sneakCombo + 1
            )
        }
        if (nextProgress >= 100f) {
            onPcCaptured()
        } else if (nextSusp >= 100f) {
            finishDefeat(DefeatReason.SUSPICION_FULL)
        }
    }

    fun setHiding(hiding: Boolean) {
        val st = _uiState.value
        if (st.route != ScreenRoute.Playing || st.isPaused) return
        if (hiding && !st.isHiding) {
            sfx.playHide()
            if (st.brotherMood == BrotherMood.SUSPICIOUS || st.brotherMood == BrotherMood.WATCHING) {
                addPopup("ФУХ! Спрятался", true, 0.56f, 0.62f)
            }
        }
        _uiState.update { it.copy(isHiding = hiding, isGrabbing = if (hiding) false else it.isGrabbing) }
    }

    fun collectPickup(pickupId: Long) {
        val st = _uiState.value
        if (st.route != ScreenRoute.Playing || st.isPaused) return
        val pickup = st.pickups.firstOrNull { it.id == pickupId } ?: return
        sfx.playPickup()

        var capture = st.captureProgress
        var susp = st.suspicion
        var extraDiamonds = st.roundPickupDiamonds

        when (pickup.kind) {
            PickupKind.GOLDEN_MOUSE -> capture = (capture + 9f).coerceAtMost(100f)
            PickupKind.CHIPS -> susp = (susp - 14f).coerceAtLeast(0f)
            PickupKind.DIAMOND -> extraDiamonds += 2
        }

        addPopup(
            text = "${pickup.kind.emoji} ${pickup.kind.labelRu}",
            isPositive = true,
            xFraction = pickup.xFraction.coerceIn(0.18f, 0.68f),
            yFraction = pickup.yFraction.coerceIn(0.26f, 0.64f)
        )

        _uiState.update {
            it.copy(
                pickups = it.pickups.filterNot { p -> p.id == pickupId },
                captureProgress = capture,
                suspicion = susp,
                roundPickupDiamonds = extraDiamonds,
                successFlashTick = it.successFlashTick + 1
            )
        }
        if (capture >= 100f) onPcCaptured()
    }

    fun useGadget(type: GadgetType) {
        val st = _uiState.value
        if (st.route != ScreenRoute.Playing || st.isPaused) return
        val gadget = st.gadgets.firstOrNull { it.type == type } ?: return
        if (gadget.chargesLeft <= 0 || gadget.cooldownLeft > 0f) return

        sfx.playGadget(type)
        val lagBoost = if (type == GadgetType.ROUTER && st.activeEvent == RandomEventType.GAME_LAG) 3.5f else 0f
        val newMood = if (type.leavesRoom) BrotherMood.GONE else BrotherMood.DISTRACTED
        moodTimer = 0f
        moodDuration = type.distractSeconds + lagBoost

        val calmFactor = (1f - st.upgradeLevel(UpgradeType.CALM_BRO) * 0.14f).coerceAtLeast(0.45f)
        val suspDelta = if (type.suspicionDelta > 0) type.suspicionDelta * calmFactor else type.suspicionDelta
        val nextSusp = (st.suspicion + suspDelta).coerceIn(0f, 100f)
        val nextCapture = (st.captureProgress + type.captureBoost + if (lagBoost > 0f) 6f else 0f).coerceAtMost(100f)
        val updatedGadgets = st.gadgets.map { item ->
            if (item.type == type) {
                item.copy(
                    chargesLeft = (item.chargesLeft - 1).coerceAtLeast(0),
                    cooldownLeft = item.maxCooldown
                )
            } else item
        }

        val popupText = if (lagBoost > 0f) "⚡ КОМБО РОУТЕР!" else "${type.emoji} ${type.titleRu.uppercase()}!"
        addPopup(popupText, true, 0.45f, 0.32f)

        _uiState.update {
            it.copy(
                brotherMood = newMood,
                activeGadgetEffect = type,
                brotherSpeech = type.phraseRu,
                suspicion = nextSusp,
                captureProgress = nextCapture,
                gadgets = updatedGadgets,
                watchProgress = 0f,
                successFlashTick = it.successFlashTick + 1
            )
        }

        if (nextCapture >= 100f) {
            onPcCaptured()
        } else if (nextSusp >= 100f) {
            finishDefeat(DefeatReason.SUSPICION_FULL)
        }
    }

    private fun startStealthLoop() {
        stopLoop()
        loopJob = viewModelScope.launch {
            val dt = 0.05f // 20 Hz simulation tick
            while (true) {
                delay(50L)
                val st = _uiState.value
                if (st.route != ScreenRoute.Playing) break
                if (st.isPaused) continue

                tickStealth(dt, st)
            }
        }
    }

    private fun tickStealth(dt: Float, st: GameUiState) {
        val config = st.currentDay
        val nextTime = (st.timeLeftSec - dt).coerceAtLeast(0f)
        if (nextTime <= 0f) {
            finishDefeat(DefeatReason.TIME_UP)
            return
        }

        // Update gadget cooldowns
        val nextGadgets = st.gadgets.map { g ->
            if (g.cooldownLeft > 0f) g.copy(cooldownLeft = (g.cooldownLeft - dt).coerceAtLeast(0f)) else g
        }

        // Update active random events
        var activeEvent = st.activeEvent
        var eventLeft = (st.eventTimeLeftSec - dt).coerceAtLeast(0f)
        var eventCaptureBonus = 0f
        var eventMoodOverride: BrotherMood? = null
        var eventSpeechOverride: String? = null

        if (activeEvent != null && eventLeft <= 0f) {
            activeEvent = null
        }

        eventCooldownTimer -= dt
        if (eventCooldownTimer <= 0f && activeEvent == null) {
            eventCooldownTimer = randomRange(13f, 18f)
            val chosen = RandomEventType.entries.random()
            activeEvent = chosen
            eventLeft = when (chosen) {
                RandomEventType.PIZZA -> 5.0f
                RandomEventType.CAT_KEYBOARD -> 3.6f
                RandomEventType.GAME_LAG -> 6.0f
                RandomEventType.MOM_STEPS -> 5.5f
            }
            sfx.playEvent(chosen.isPositive)
            addPopup("${chosen.emoji} ${chosen.titleRu}", chosen.isPositive, 0.36f, 0.25f)

            when (chosen) {
                RandomEventType.PIZZA -> {
                    eventMoodOverride = BrotherMood.GONE
                    moodTimer = 0f
                    moodDuration = 4.6f
                    eventSpeechOverride = "О, пицца! Я мигом к двери!"
                }
                RandomEventType.CAT_KEYBOARD -> {
                    eventCaptureBonus = 8f
                    eventSpeechOverride = "Барсик! Слезай с клавиатуры!"
                }
                RandomEventType.GAME_LAG -> {
                    eventMoodOverride = BrotherMood.DISTRACTED
                    moodTimer = 0f
                    moodDuration = 3.2f
                    eventSpeechOverride = "ДА ЧТО ЗА ЛАГИ?!"
                }
                RandomEventType.MOM_STEPS -> {
                    eventSpeechOverride = "Тсс… вроде мама идёт!"
                }
            }
        }

        // Update tappable floating bedroom pickups
        var pickups = st.pickups.mapNotNull { p ->
            val left = p.ttlSeconds - dt
            if (left > 0f) p.copy(ttlSeconds = left) else null
        }
        pickupSpawnTimer -= dt
        if (pickupSpawnTimer <= 0f && pickups.size < 2) {
            pickupSpawnTimer = randomRange(7.5f, 11.5f)
            val roll = Random.nextInt(100)
            val kind = when {
                roll < 35 -> PickupKind.GOLDEN_MOUSE
                roll < 70 -> PickupKind.CHIPS
                else -> PickupKind.DIAMOND
            }
            pickups = pickups + StagePickup(
                id = nextPickupId++,
                kind = kind,
                xFraction = randomRange(0.18f, 0.72f),
                yFraction = randomRange(0.32f, 0.62f),
                ttlSeconds = 6.5f
            )
        }

        // Mood state machine
        moodTimer += dt
        var mood = eventMoodOverride ?: st.brotherMood
        var speech = eventSpeechOverride ?: st.brotherSpeech
        var activeEffect = st.activeGadgetEffect
        var watchProg = 0f

        if (eventMoodOverride == null) {
            when (mood) {
                BrotherMood.FOCUSED -> {
                    if (moodTimer >= moodDuration) {
                        mood = BrotherMood.SUSPICIOUS
                        moodTimer = 0f
                        moodDuration = config.telegraphSec
                        speech = suspiciousLines.random()
                        sfx.playWarning()
                    }
                }
                BrotherMood.SUSPICIOUS -> {
                    watchProg = (moodTimer / moodDuration).coerceIn(0f, 1f)
                    if (moodTimer >= moodDuration) {
                        mood = BrotherMood.WATCHING
                        moodTimer = 0f
                        moodDuration = config.watchDurationSec
                        speech = watchingLines.random()
                    }
                }
                BrotherMood.WATCHING -> {
                    watchProg = 1f
                    if (moodTimer >= moodDuration) {
                        mood = BrotherMood.FOCUSED
                        moodTimer = 0f
                        moodDuration = randomRange(config.focusMinSec, config.focusMaxSec)
                        speech = focusedLines.random()
                        activeEffect = null
                    }
                }
                BrotherMood.DISTRACTED, BrotherMood.GONE -> {
                    if (moodTimer >= moodDuration) {
                        mood = BrotherMood.FOCUSED
                        moodTimer = 0f
                        moodDuration = randomRange(config.focusMinSec, config.focusMaxSec)
                        speech = "Так, на чём я остановился…"
                        activeEffect = null
                    }
                }
            }
        }

        // Upgrades multipliers
        val sneakerMult = 1f + st.upgradeLevel(UpgradeType.SNEAKERS) * 0.18f
        val calmLvl = st.upgradeLevel(UpgradeType.CALM_BRO)
        val angerRiseMult = (1f - calmLvl * 0.14f).coerceAtLeast(0.45f) *
            if (activeEvent == RandomEventType.MOM_STEPS) 1.35f else 1f
        val angerCoolMult = 1f + calmLvl * 0.2f

        // Handle grabbing & suspicion physics
        var capture = st.captureProgress + eventCaptureBonus
        var suspicion = (st.suspicion + config.suspicionPassiveRise * angerRiseMult * dt).coerceIn(0f, 100f)
        var combo = st.sneakCombo
        var caughtNow = false

        if (st.isHiding) {
            suspicion = (suspicion - 7.8f * angerCoolMult * dt).coerceAtLeast(0f)
        } else if (st.isGrabbing) {
            when (mood) {
                BrotherMood.FOCUSED -> {
                    capture += config.grabRatePerSec * sneakerMult * dt
                    suspicion += 5.5f * angerRiseMult * dt
                    sneakTickAccum += dt
                }
                BrotherMood.DISTRACTED -> {
                    capture += config.grabRatePerSec * config.distractionGrabBonus * sneakerMult * dt
                    suspicion = (suspicion - 3f * angerCoolMult * dt).coerceAtLeast(0f)
                    sneakTickAccum += dt
                }
                BrotherMood.GONE -> {
                    capture += config.grabRatePerSec * (config.distractionGrabBonus + 0.38f) * sneakerMult * dt
                    suspicion = (suspicion - 5f * angerCoolMult * dt).coerceAtLeast(0f)
                    sneakTickAccum += dt
                }
                BrotherMood.SUSPICIOUS -> {
                    capture += config.grabRatePerSec * 0.45f * sneakerMult * dt
                    suspicion += 24f * angerRiseMult * dt
                    sneakTickAccum += dt
                }
                BrotherMood.WATCHING -> {
                    caughtNow = true
                }
            }
            if (sneakTickAccum >= 0.30f && !caughtNow) {
                sneakTickAccum = 0f
                sfx.playSneakTick()
                combo += 1
            }
        } else {
            suspicion = (suspicion - 4.2f * angerCoolMult * dt).coerceAtLeast(0f)
            combo = 0
        }

        _uiState.update { cur ->
            cur.copy(
                timeLeftSec = nextTime,
                brotherMood = mood,
                activeGadgetEffect = activeEffect,
                activeEvent = activeEvent,
                eventTimeLeftSec = eventLeft,
                brotherSpeech = speech,
                watchProgress = watchProg,
                captureProgress = capture.coerceAtMost(100f),
                suspicion = suspicion.coerceIn(0f, 100f),
                sneakCombo = combo,
                gadgets = nextGadgets,
                pickups = pickups
            )
        }

        if (caughtNow) {
            triggerCaught("Брат заметил тебя!")
            return
        }
        if (capture >= 100f) {
            onPcCaptured()
            return
        }
        if (suspicion >= 100f) {
            finishDefeat(DefeatReason.SUSPICION_FULL)
        }
    }

    private fun triggerCaught(reasonText: String) {
        val st = _uiState.value
        val remainingLives = (st.lives - 1).coerceAtLeast(0)
        val calmFactor = (1f - st.upgradeLevel(UpgradeType.CALM_BRO) * 0.12f).coerceAtLeast(0.55f)
        val nextSusp = (st.suspicion + 22f * calmFactor).coerceAtMost(100f)
        sfx.playCaught()
        addPopup("АЙ! $reasonText", false, 0.42f, 0.38f)

        _uiState.update {
            it.copy(
                lives = remainingLives,
                stealthHitsTaken = it.stealthHitsTaken + 1,
                isGrabbing = false,
                isHiding = false,
                sneakCombo = 0,
                suspicion = nextSusp,
                brotherMood = BrotherMood.FOCUSED,
                activeGadgetEffect = null,
                brotherSpeech = "Ещё раз увижу — маме скажу!",
                captureProgress = (it.captureProgress - 8f).coerceAtLeast(0f),
                shakeTick = it.shakeTick + 1,
                dangerFlashTick = it.dangerFlashTick + 1
            )
        }
        moodTimer = 0f
        moodDuration = randomRange(st.currentDay.focusMinSec, st.currentDay.focusMaxSec)

        if (remainingLives <= 0) {
            finishDefeat(DefeatReason.CAUGHT_ALL_LIVES)
        } else if (nextSusp >= 100f) {
            finishDefeat(DefeatReason.SUSPICION_FULL)
        }
    }

    private fun onPcCaptured() {
        stopLoop()
        val st = _uiState.value
        sfx.playVictory()

        val timeBonus = (st.timeLeftSec * 12f).roundToInt()
        val stealthBonus = if (st.stealthHitsTaken == 0) 350 else (st.lives * 90)
        val unusedGadgets = st.gadgets.sumOf { it.chargesLeft } * 60
        pendingWinScore = 500 + st.currentDay.dayNumber * 150 + timeBonus + stealthBonus + unusedGadgets
        pendingWinStars = when {
            st.stealthHitsTaken == 0 && st.timeLeftSec >= st.currentDay.timeLimitSeconds * 0.25f -> 3
            st.lives >= 2 -> 2
            else -> 1
        }
        pendingIsNewRecord = false
        val mineTime = st.currentDay.bonusMineSeconds + st.upgradeLevel(UpgradeType.PICKAXE) * 3

        _uiState.update {
            it.copy(
                route = ScreenRoute.BonusMine,
                isGrabbing = false,
                isHiding = false,
                captureProgress = 100f,
                mineTimeLeftSec = mineTime.toFloat(),
                mineBlocks = generateMineGrid(),
                mineSessionDiamonds = it.roundPickupDiamonds,
                mineSessionScore = 0,
                mineBlocksBroken = 0,
                mineCombo = 0,
                mineComboTimer = 0f,
                minePopups = emptyList(),
                lastMineFlashIndex = -1,
                roundScore = pendingWinScore,
                roundStars = pendingWinStars
            )
        }
        startBonusMineLoop()
    }

    private fun startBonusMineLoop() {
        stopLoop()
        loopJob = viewModelScope.launch {
            val dt = 0.05f
            while (true) {
                delay(50L)
                val st = _uiState.value
                if (st.route != ScreenRoute.BonusMine) break
                val next = (st.mineTimeLeftSec - dt).coerceAtLeast(0f)
                val comboLeft = (st.mineComboTimer - dt).coerceAtLeast(0f)
                _uiState.update {
                    it.copy(
                        mineTimeLeftSec = next,
                        mineComboTimer = comboLeft,
                        mineCombo = if (comboLeft <= 0f) 0 else it.mineCombo
                    )
                }
                if (next <= 0f) {
                    finishVictory()
                    break
                }
            }
        }
    }

    fun hitMineBlock(index: Int) {
        val st = _uiState.value
        if (st.route != ScreenRoute.BonusMine) return
        val block = st.mineBlocks.getOrNull(index) ?: return

        val pickaxeLvl = st.upgradeLevel(UpgradeType.PICKAXE)
        val damage = if (pickaxeLvl >= 2) 2 else 1
        val newHp = block.hp - damage
        val blocks = st.mineBlocks.toMutableList()
        var scoreGain = 0
        var diamondGain = 0
        var brokenGain = 0
        var tntShake = st.mineShakeTick
        var nextCombo = st.mineCombo
        var comboTimer = st.mineComboTimer

        if (newHp <= 0) {
            nextCombo = (st.mineCombo + 1).coerceAtMost(20)
            comboTimer = 1.6f
            val comboMult = when {
                nextCombo >= 12 -> 4
                nextCombo >= 7 -> 3
                nextCombo >= 3 -> 2
                else -> 1
            }

            if (block.type == BlockType.TNT) {
                tntShake += 1
                val row = index / 4
                val col = index % 4
                val neighbors = listOf(
                    (row - 1 to col), (row + 1 to col),
                    (row to col - 1), (row to col + 1)
                ).filter { (r, c) -> r in 0..3 && c in 0..3 }
                    .map { (r, c) -> r * 4 + c }

                scoreGain += block.type.scoreValue * comboMult
                diamondGain += block.type.diamondValue
                brokenGain += 1
                blocks[index] = createRandomBlock(index)

                neighbors.forEach { nIdx ->
                    val nb = blocks[nIdx]
                    scoreGain += nb.type.scoreValue * comboMult
                    diamondGain += nb.type.diamondValue
                    brokenGain += 1
                    blocks[nIdx] = createRandomBlock(nIdx)
                }
                sfx.playTntBoom()
                addMinePopup("БУМ! +$scoreGain", index, true)
            } else {
                val bonusDiamond = if (pickaxeLvl >= 4 && block.type == BlockType.GOLD) 1 else 0
                scoreGain += block.type.scoreValue * comboMult
                diamondGain += block.type.diamondValue + bonusDiamond
                brokenGain += 1
                blocks[index] = createRandomBlock(index)
                val rare = block.type == BlockType.DIAMOND || block.type == BlockType.GOLD
                sfx.playBlockBreak(isDiamond = rare)
                val label = if (diamondGain > 0) "+$diamondGain 💎" else "+$scoreGain"
                addMinePopup(label, index, rare)
            }
        } else {
            blocks[index] = block.copy(hp = newHp, hitPulse = !block.hitPulse)
            sfx.playBlockHit()
        }

        _uiState.update {
            it.copy(
                mineBlocks = blocks,
                mineSessionScore = it.mineSessionScore + scoreGain,
                mineSessionDiamonds = it.mineSessionDiamonds + diamondGain,
                mineBlocksBroken = it.mineBlocksBroken + brokenGain,
                mineCombo = nextCombo,
                mineComboTimer = comboTimer,
                mineShakeTick = tntShake,
                lastMineFlashIndex = index
            )
        }
    }

    fun skipBonusMine() {
        if (_uiState.value.route == ScreenRoute.BonusMine) {
            finishVictory()
        }
    }

    private fun finishVictory() {
        stopLoop()
        val st = _uiState.value
        val finalScore = pendingWinScore + st.mineSessionScore
        val finalDiamonds = st.mineSessionDiamonds + if (pendingWinStars == 3) 2 else 1
        pendingIsNewRecord = finalScore > st.bestScore
        sfx.playVictory()

        _uiState.update {
            it.copy(
                route = ScreenRoute.Victory,
                roundScore = finalScore,
                roundStars = pendingWinStars,
                mineSessionDiamonds = finalDiamonds,
                isNewRecord = pendingIsNewRecord,
                unlockedDay = maxOf(it.unlockedDay, (it.currentDay.dayNumber + 1).coerceAtMost(CAMPAIGN_DAYS.size))
            )
        }

        viewModelScope.launch {
            prefs.recordVictory(
                dayNumber = st.currentDay.dayNumber,
                stars = pendingWinStars,
                score = finalScore,
                diamondsEarned = finalDiamonds,
                blocksBroken = st.mineBlocksBroken
            )
        }
    }

    private fun finishDefeat(reason: DefeatReason) {
        stopLoop()
        sfx.playDefeat()
        _uiState.update {
            it.copy(
                route = ScreenRoute.Defeat,
                isGrabbing = false,
                isHiding = false,
                defeatReason = reason
            )
        }
    }

    private fun addPopup(text: String, isPositive: Boolean, xFraction: Float, yFraction: Float) {
        val popup = FloatingPopup(
            id = nextPopupId++,
            text = text,
            isPositive = isPositive,
            xFraction = xFraction,
            yFraction = yFraction
        )
        _uiState.update { it.copy(popups = (it.popups + popup).takeLast(5)) }
        viewModelScope.launch {
            delay(1050L)
            _uiState.update { it.copy(popups = it.popups.filterNot { p -> p.id == popup.id }) }
        }
    }

    private fun addMinePopup(text: String, cellIndex: Int, isRare: Boolean) {
        val popup = MinePopup(
            id = nextMinePopupId++,
            text = text,
            cellIndex = cellIndex,
            isRare = isRare
        )
        _uiState.update { it.copy(minePopups = (it.minePopups + popup).takeLast(6)) }
        viewModelScope.launch {
            delay(650L)
            _uiState.update { it.copy(minePopups = it.minePopups.filterNot { p -> p.id == popup.id }) }
        }
    }

    private fun generateMineGrid(): List<VoxelBlock> = List(16) { idx -> createRandomBlock(idx) }

    private fun createRandomBlock(index: Int): VoxelBlock {
        val roll = Random.nextInt(100)
        val type = when {
            roll < 11 -> BlockType.DIAMOND
            roll < 24 -> BlockType.GOLD
            roll < 32 -> BlockType.TNT
            roll < 52 -> BlockType.STONE
            roll < 75 -> BlockType.WOOD
            else -> BlockType.GRASS
        }
        return VoxelBlock(index = index, type = type, hp = type.maxHp)
    }

    private fun randomRange(min: Float, max: Float): Float =
        min + Random.nextFloat() * (max - min)

    private fun stopLoop() {
        loopJob?.cancel()
        loopJob = null
    }

    override fun onCleared() {
        stopLoop()
        super.onCleared()
    }
}
