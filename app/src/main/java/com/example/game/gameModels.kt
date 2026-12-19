package com.example.game

import androidx.compose.runtime.Immutable

sealed interface ScreenRoute {
    data object Title : ScreenRoute
    data object DaySelect : ScreenRoute
    data object Upgrades : ScreenRoute
    data object Playing : ScreenRoute
    data object BonusMine : ScreenRoute
    data object Victory : ScreenRoute
    data object Defeat : ScreenRoute
}

enum class BrotherMood(val statusRu: String) {
    FOCUSED("Брат в игре"),
    SUSPICIOUS("Что-то чует…"),
    WATCHING("СМОТРИТ!"),
    DISTRACTED("Отвлёкся!"),
    GONE("Ушёл из комнаты!")
}

enum class GadgetType(
    val titleRu: String,
    val emoji: String,
    val phraseRu: String,
    val distractSeconds: Float,
    val leavesRoom: Boolean,
    val cooldownSeconds: Float,
    val suspicionDelta: Float,
    val captureBoost: Float
) {
    CAT(
        titleRu = "Кот",
        emoji = "🐱",
        phraseRu = "Эй, Барсик, брысь с полки!",
        distractSeconds = 4.2f,
        leavesRoom = false,
        cooldownSeconds = 6.0f,
        suspicionDelta = -4f,
        captureBoost = 4f
    ),
    SODA(
        titleRu = "Кола",
        emoji = "🥤",
        phraseRu = "Ой, шипит! Сбегаю на кухню…",
        distractSeconds = 5.4f,
        leavesRoom = true,
        cooldownSeconds = 9.0f,
        suspicionDelta = 3f,
        captureBoost = 5f
    ),
    ROUTER(
        titleRu = "Роутер",
        emoji = "📡",
        phraseRu = "ПИНГ 999?! Где интернет?!",
        distractSeconds = 6.6f,
        leavesRoom = true,
        cooldownSeconds = 11.5f,
        suspicionDelta = 10f,
        captureBoost = 6f
    ),
    MOM(
        titleRu = "Мама!",
        emoji = "📣",
        phraseRu = "Щас-щас, мам, доигрываю!",
        distractSeconds = 8.0f,
        leavesRoom = true,
        cooldownSeconds = 16.0f,
        suspicionDelta = 18f,
        captureBoost = 8f
    )
}

enum class UpgradeType(
    val titleRu: String,
    val emoji: String,
    val descRu: String,
    val maxLevel: Int,
    val baseCost: Int,
    val costStep: Int
) {
    SNEAKERS(
        titleRu = "Тихие кеды",
        emoji = "👟",
        descRu = "+18% скорости захвата ПК за уровень",
        maxLevel = 4,
        baseCost = 4,
        costStep = 4
    ),
    PICKAXE(
        titleRu = "Алмазная кирка",
        emoji = "⛏️",
        descRu = "+3с в Майне и сильнее удар по блокам",
        maxLevel = 4,
        baseCost = 5,
        costStep = 5
    ),
    GADGET_BAG(
        titleRu = "Запас трюков",
        emoji = "🎒",
        descRu = "+1 заряд кота/колы и быстрее перезарядка",
        maxLevel = 3,
        baseCost = 6,
        costStep = 6
    ),
    CALM_BRO(
        titleRu = "Дзен-режим",
        emoji = "🧊",
        descRu = "Злость брата растёт медленнее и быстрее остывает",
        maxLevel = 4,
        baseCost = 4,
        costStep = 4
    ),
    NIGHT_OWL(
        titleRu = "Продление",
        emoji = "⏰",
        descRu = "+6с к времени раунда на каждом дне",
        maxLevel = 4,
        baseCost = 3,
        costStep = 4
    );

    fun costForNext(currentLevel: Int): Int = baseCost + currentLevel * costStep
}

enum class RandomEventType(
    val titleRu: String,
    val emoji: String,
    val subtitleRu: String,
    val isPositive: Boolean
) {
    PIZZA("Пицца приехала!", "🍕", "Брат побежал открывать дверь!", true),
    CAT_KEYBOARD("Кот на клаве!", "🐾", "Барсик нажал запуск Майна: +8%!", true),
    GAME_LAG("Лаг в катке!", "💢", "Брат злится на монитор и не видит тебя!", true),
    MOM_STEPS("Шаги мамы!", "👣", "Осторожно! Шум быстрее злит брата!", false)
}

enum class PickupKind(
    val emoji: String,
    val labelRu: String
) {
    GOLDEN_MOUSE("🖱️", "+9% ПК"),
    CHIPS("🍟", "-14% злости"),
    DIAMOND("💎", "+2 алмаза")
}

@Immutable
data class StagePickup(
    val id: Long,
    val kind: PickupKind,
    val xFraction: Float,
    val yFraction: Float,
    val ttlSeconds: Float
)

@Immutable
data class DayConfig(
    val dayNumber: Int,
    val titleRu: String,
    val subtitleRu: String,
    val difficultyLabel: String,
    val timeLimitSeconds: Int,
    val focusMinSec: Float,
    val focusMaxSec: Float,
    val telegraphSec: Float,
    val watchDurationSec: Float,
    val grabRatePerSec: Float,
    val distractionGrabBonus: Float,
    val suspicionPassiveRise: Float,
    val gadgets: Map<GadgetType, Int>,
    val bonusMineSeconds: Int
)

val CAMPAIGN_DAYS: List<DayConfig> = listOf(
    DayConfig(
        dayNumber = 1,
        titleRu = "День 1: Домашка",
        subtitleRu = "Брат скучает за рефератом",
        difficultyLabel = "Легко",
        timeLimitSeconds = 65,
        focusMinSec = 3.8f,
        focusMaxSec = 5.5f,
        telegraphSec = 1.15f,
        watchDurationSec = 1.7f,
        grabRatePerSec = 18f,
        distractionGrabBonus = 1.45f,
        suspicionPassiveRise = 0f,
        gadgets = mapOf(
            GadgetType.CAT to 3,
            GadgetType.SODA to 2,
            GadgetType.ROUTER to 1,
            GadgetType.MOM to 1
        ),
        bonusMineSeconds = 18
    ),
    DayConfig(
        dayNumber = 2,
        titleRu = "День 2: Катка",
        subtitleRu = "Надел наушники, но оглядывается",
        difficultyLabel = "Нормально",
        timeLimitSeconds = 60,
        focusMinSec = 3.1f,
        focusMaxSec = 4.6f,
        telegraphSec = 0.98f,
        watchDurationSec = 1.9f,
        grabRatePerSec = 16f,
        distractionGrabBonus = 1.5f,
        suspicionPassiveRise = 0.35f,
        gadgets = mapOf(
            GadgetType.CAT to 2,
            GadgetType.SODA to 2,
            GadgetType.ROUTER to 2,
            GadgetType.MOM to 1
        ),
        bonusMineSeconds = 18
    ),
    DayConfig(
        dayNumber = 3,
        titleRu = "День 3: Стрим",
        subtitleRu = "Чаще проверяет комнату",
        difficultyLabel = "Бодро",
        timeLimitSeconds = 58,
        focusMinSec = 2.5f,
        focusMaxSec = 3.9f,
        telegraphSec = 0.85f,
        watchDurationSec = 2.0f,
        grabRatePerSec = 14.5f,
        distractionGrabBonus = 1.55f,
        suspicionPassiveRise = 0.65f,
        gadgets = mapOf(
            GadgetType.CAT to 2,
            GadgetType.SODA to 2,
            GadgetType.ROUTER to 1,
            GadgetType.MOM to 1
        ),
        bonusMineSeconds = 20
    ),
    DayConfig(
        dayNumber = 4,
        titleRu = "День 4: Рейд",
        subtitleRu = "Очень злой и быстрый!",
        difficultyLabel = "Сложно",
        timeLimitSeconds = 56,
        focusMinSec = 2.1f,
        focusMaxSec = 3.2f,
        telegraphSec = 0.72f,
        watchDurationSec = 2.15f,
        grabRatePerSec = 13.5f,
        distractionGrabBonus = 1.6f,
        suspicionPassiveRise = 1.0f,
        gadgets = mapOf(
            GadgetType.CAT to 2,
            GadgetType.SODA to 1,
            GadgetType.ROUTER to 2,
            GadgetType.MOM to 1
        ),
        bonusMineSeconds = 20
    ),
    DayConfig(
        dayNumber = 5,
        titleRu = "День 5: Финал",
        subtitleRu = "Брат-чемпион и мама рядом",
        difficultyLabel = "Хардкор",
        timeLimitSeconds = 55,
        focusMinSec = 1.8f,
        focusMaxSec = 2.7f,
        telegraphSec = 0.62f,
        watchDurationSec = 2.25f,
        grabRatePerSec = 12.5f,
        distractionGrabBonus = 1.65f,
        suspicionPassiveRise = 1.3f,
        gadgets = mapOf(
            GadgetType.CAT to 1,
            GadgetType.SODA to 2,
            GadgetType.ROUTER to 1,
            GadgetType.MOM to 1
        ),
        bonusMineSeconds = 22
    )
)

@Immutable
data class GadgetState(
    val type: GadgetType,
    val chargesLeft: Int,
    val cooldownLeft: Float = 0f,
    val maxCooldown: Float = type.cooldownSeconds
)

@Immutable
data class FloatingPopup(
    val id: Long,
    val text: String,
    val isPositive: Boolean,
    val xFraction: Float,
    val yFraction: Float
)

@Immutable
data class MinePopup(
    val id: Long,
    val text: String,
    val cellIndex: Int,
    val isRare: Boolean
)

enum class BlockType(
    val titleRu: String,
    val maxHp: Int,
    val scoreValue: Int,
    val diamondValue: Int
) {
    GRASS("Трава", 1, 15, 0),
    WOOD("Дерево", 1, 25, 0),
    STONE("Камень", 2, 40, 0),
    GOLD("Золото", 2, 70, 1),
    DIAMOND("Алмаз", 2, 130, 3),
    TNT("ТНТ", 1, 90, 1)
}

@Immutable
data class VoxelBlock(
    val index: Int,
    val type: BlockType,
    val hp: Int,
    val hitPulse: Boolean = false
)

enum class DefeatReason(val titleRu: String, val messageRu: String) {
    CAUGHT_ALL_LIVES(
        titleRu = "ПОПАЛСЯ!",
        messageRu = "Брат трижды спалил тебя у компа и запер мышку в ящике."
    ),
    SUSPICION_FULL(
        titleRu = "БУНТ НА КОРАБЛЕ!",
        messageRu = "Злость брата зашкалила — он позвал маму раньше тебя!"
    ),
    TIME_UP(
        titleRu = "ВРЕМЯ ВЫШЛО!",
        messageRu = "Пора спать, так и не успел запустить Майн. Попробуй снова!"
    )
}

@Immutable
data class GameUiState(
    val route: ScreenRoute = ScreenRoute.Title,
    val soundEnabled: Boolean = true,
    val bestScore: Int = 0,
    val totalDiamonds: Int = 0,
    val totalWins: Int = 0,
    val totalBlocksBroken: Int = 0,
    val unlockedDay: Int = 1,
    val bestStarsByDay: Map<Int, Int> = emptyMap(),
    val upgrades: Map<UpgradeType, Int> = emptyMap(),
    val showTutorial: Boolean = true,

    // Active Stealth Round
    val currentDay: DayConfig = CAMPAIGN_DAYS.first(),
    val isPaused: Boolean = false,
    val brotherMood: BrotherMood = BrotherMood.FOCUSED,
    val activeGadgetEffect: GadgetType? = null,
    val activeEvent: RandomEventType? = null,
    val eventTimeLeftSec: Float = 0f,
    val brotherSpeech: String = "Не мешай, у меня катка…",
    val captureProgress: Float = 0f, // 0..100
    val suspicion: Float = 0f,       // 0..100
    val lives: Int = 3,
    val maxLives: Int = 3,
    val timeLeftSec: Float = 65f,
    val isGrabbing: Boolean = false,
    val isHiding: Boolean = false,
    val sneakCombo: Int = 0,
    val stealthHitsTaken: Int = 0,
    val roundPickupDiamonds: Int = 0,
    val gadgets: List<GadgetState> = emptyList(),
    val pickups: List<StagePickup> = emptyList(),
    val popups: List<FloatingPopup> = emptyList(),
    val shakeTick: Int = 0,
    val dangerFlashTick: Int = 0,
    val successFlashTick: Int = 0,
    val watchProgress: Float = 0f, // 0..1 during telegraph/watch

    // Bonus Mine Mini-game
    val mineTimeLeftSec: Float = 18f,
    val mineBlocks: List<VoxelBlock> = emptyList(),
    val mineSessionDiamonds: Int = 0,
    val mineSessionScore: Int = 0,
    val mineBlocksBroken: Int = 0,
    val mineCombo: Int = 0,
    val mineComboTimer: Float = 0f,
    val mineShakeTick: Int = 0,
    val minePopups: List<MinePopup> = emptyList(),
    val lastMineFlashIndex: Int = -1,

    // Results
    val roundScore: Int = 0,
    val roundStars: Int = 0,
    val isNewRecord: Boolean = false,
    val defeatReason: DefeatReason? = null
) {
    fun upgradeLevel(type: UpgradeType): Int = upgrades[type] ?: 0

    val canAffordAnyUpgrade: Boolean
        get() = UpgradeType.entries.any { type ->
            val lvl = upgradeLevel(type)
            lvl < type.maxLevel && totalDiamonds >= type.costForNext(lvl)
        }
}
