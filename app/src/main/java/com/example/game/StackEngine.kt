package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.data.model.GameCatalog
import com.example.data.model.GameMode
import com.example.data.model.LevelConfig
import com.example.data.model.ScoreConfig
import kotlin.math.abs
import kotlin.random.Random

/**
 * Coordinates use normalized horizontal tower space where:
 * - center X = 0.0f
 * - playfield half-width = 1.0f (left wall -1.0f, right wall +1.0f)
 * - tower Y is in block-height units (0 = base pedestal block)
 */
data class TowerBlock(
    val id: Int,
    val levelIndex: Int,
    val centerX: Float,
    val width: Float,
    val color: Color,
    val isPerfect: Boolean = false,
)

data class FallingPiece(
    val id: Int,
    val x: Float,
    val y: Float,
    val width: Float,
    val color: Color,
    val vx: Float,
    val vy: Float,
    val rotationDeg: Float,
    val vRot: Float,
    val alpha: Float = 1f,
)

data class SparkParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val color: Color,
    val life: Float,
    val maxLife: Float,
)

data class FloatingCallout(
    val id: Int,
    val text: String,
    val subText: String?,
    val towerY: Float,
    val color: Color,
    val life: Float,
    val maxLife: Float,
)

data class DropResult(
    val landed: Boolean,
    val perfect: Boolean = false,
    val pointsAwarded: Int = 0,
    val coinsAwarded: Int = 0,
    val combo: Int = 0,
    val milestoneReached: String? = null,
    val levelCompleted: Boolean = false,
    val starsEarned: Int = 0,
)

data class GameFrameState(
    val mode: GameMode = GameMode.CLASSIC,
    val activeLevel: LevelConfig? = null,
    val skinId: String = "classic_pop",
    val stack: List<TowerBlock> = emptyList(),
    val activeBlockX: Float = 0f,
    val activeBlockWidth: Float = 0.62f,
    val activeBlockColor: Color = Color(0xFF9C4DF4),
    val activeDirection: Float = 1f,
    val moveSpeed: Float = 0.68f,
    val fallingPieces: List<FallingPiece> = emptyList(),
    val particles: List<SparkParticle> = emptyList(),
    val callouts: List<FloatingCallout> = emptyList(),
    val score: Int = 0,
    val blocksStacked: Int = 0,
    val combo: Int = 0,
    val maxCombo: Int = 0,
    val perfectCount: Int = 0,
    val coinsEarnedThisRun: Int = 0,
    val cameraY: Float = 0f,
    val screenShake: Float = 0f,
    val perfectRingProgress: Float = 1f,
    val perfectRingY: Float = 0f,
    val isPaused: Boolean = false,
    val isGameOver: Boolean = false,
    val isLevelComplete: Boolean = false,
    val starsEarned: Int = 0,
    val canRevive: Boolean = true,
)

class StackEngine(
    private val scoreConfig: ScoreConfig = ScoreConfig(),
) {
    private var nextBlockId = 1
    private var nextCalloutId = 1

    fun createInitialState(
        mode: GameMode,
        skinId: String,
        levelConfig: LevelConfig? = null,
    ): GameFrameState {
        nextBlockId = 1
        nextCalloutId = 1
        val palette = GameCatalog.skinColors(skinId)
        val initialWidth = levelConfig?.initialWidthRatio ?: 0.62f
        val baseColor = palette[0]
        val base = TowerBlock(
            id = nextBlockId++,
            levelIndex = 0,
            centerX = 0f,
            width = initialWidth,
            color = baseColor,
        )
        // Give the tower a juicy starting stack of 3 playful base blocks so it looks immediately iconic
        val starter1 = TowerBlock(
            id = nextBlockId++,
            levelIndex = 1,
            centerX = 0f,
            width = initialWidth,
            color = palette[1 % palette.size],
        )
        val starter2 = TowerBlock(
            id = nextBlockId++,
            levelIndex = 2,
            centerX = 0f,
            width = initialWidth,
            color = palette[2 % palette.size],
        )
        val startSpeed = when (mode) {
            GameMode.CLASSIC -> 0.72f
            GameMode.ENDLESS -> 0.76f
            GameMode.LEVEL -> levelConfig?.baseSpeed ?: 0.70f
        }
        return GameFrameState(
            mode = mode,
            activeLevel = levelConfig,
            skinId = skinId,
            stack = listOf(base, starter1, starter2),
            activeBlockX = -0.82f,
            activeBlockWidth = initialWidth,
            activeBlockColor = palette[3 % palette.size],
            activeDirection = 1f,
            moveSpeed = startSpeed,
            cameraY = 0f,
            canRevive = true,
        )
    }

    fun step(state: GameFrameState, dt: Float): GameFrameState {
        if (state.isPaused) return state
        val clampedDt = dt.coerceIn(0f, 0.05f)

        var activeX = state.activeBlockX
        var direction = state.activeDirection
        if (!state.isGameOver && !state.isLevelComplete) {
            activeX += direction * state.moveSpeed * clampedDt
            val limit = 0.88f
            if (activeX > limit) {
                activeX = limit
                direction = -1f
            } else if (activeX < -limit) {
                activeX = -limit
                direction = 1f
            }
        }

        // Smooth camera follow so top of tower stays comfortably in middle third
        val targetCameraY = (state.stack.size - 5).coerceAtLeast(0).toFloat()
        val cameraY = state.cameraY + (targetCameraY - state.cameraY) * (clampedDt * 6.5f).coerceAtMost(1f)

        // Update falling sliced pieces with gravity & rotation
        val updatedFalling = state.fallingPieces.mapNotNull { p ->
            val nextVy = p.vy - 6.8f * clampedDt
            val nextY = p.y + nextVy * clampedDt
            val nextAlpha = (p.alpha - clampedDt * 0.65f).coerceAtLeast(0f)
            if (nextAlpha <= 0.02f || nextY < cameraY - 8f) {
                null
            } else {
                p.copy(
                    x = p.x + p.vx * clampedDt,
                    y = nextY,
                    vy = nextVy,
                    rotationDeg = p.rotationDeg + p.vRot * clampedDt,
                    alpha = nextAlpha,
                )
            }
        }

        // Update spark particles
        val updatedParticles = state.particles.mapNotNull { pt ->
            val life = pt.life - clampedDt
            if (life <= 0f) null
            else pt.copy(
                x = pt.x + pt.vx * clampedDt,
                y = pt.y + pt.vy * clampedDt,
                vy = pt.vy - 2.6f * clampedDt,
                life = life,
            )
        }

        // Update floating score/combo callouts
        val updatedCallouts = state.callouts.mapNotNull { c ->
            val life = c.life - clampedDt
            if (life <= 0f) null
            else c.copy(
                towerY = c.towerY + clampedDt * 1.1f,
                life = life,
            )
        }

        val shake = (state.screenShake - clampedDt * 4.5f).coerceAtLeast(0f)
        val ring = (state.perfectRingProgress + clampedDt * 2.2f).coerceAtMost(1f)

        return state.copy(
            activeBlockX = activeX,
            activeDirection = direction,
            cameraY = cameraY,
            fallingPieces = updatedFalling,
            particles = updatedParticles,
            callouts = updatedCallouts,
            screenShake = shake,
            perfectRingProgress = ring,
        )
    }

    fun dropActiveBlock(state: GameFrameState, effectId: String): Pair<GameFrameState, DropResult> {
        if (state.isGameOver || state.isLevelComplete || state.isPaused) {
            return state to DropResult(landed = false)
        }
        val top = state.stack.lastOrNull() ?: return state to DropResult(landed = false)
        val delta = state.activeBlockX - top.centerX
        val absDelta = abs(delta)
        val tolerance = maxOf(top.width * scoreConfig.perfectToleranceRatio, scoreConfig.minPerfectTolerancePx)

        val overlap = top.width - absDelta
        if (overlap <= 0.015f) {
            // Complete miss -> drop entire active block with game over shake
            val missedPiece = FallingPiece(
                id = nextBlockId++,
                x = state.activeBlockX,
                y = (top.levelIndex + 1).toFloat(),
                width = state.activeBlockWidth,
                color = state.activeBlockColor,
                vx = if (delta >= 0f) 0.35f else -0.35f,
                vy = 0.25f,
                rotationDeg = 0f,
                vRot = if (delta >= 0f) 110f else -110f,
            )
            return state.copy(
                fallingPieces = state.fallingPieces + missedPiece,
                screenShake = 1f,
                isGameOver = true,
            ) to DropResult(landed = false)
        }

        val isPerfect = absDelta <= tolerance
        val newCombo = if (isPerfect) state.combo + 1 else 0
        val newMaxCombo = maxOf(state.maxCombo, newCombo)
        val newPerfectCount = if (isPerfect) state.perfectCount + 1 else state.perfectCount

        // Slightly widen the block on a 5+ consecutive perfect streak as a rewarding comeback mechanic
        val baseWidth = if (isPerfect) top.width else overlap
        val rewardWidth = if (isPerfect && newCombo >= 5) {
            (baseWidth + 0.032f).coerceAtMost(0.76f)
        } else {
            baseWidth
        }
        val newCenterX = if (isPerfect) top.centerX else top.centerX + delta / 2f
        val newLevelIndex = top.levelIndex + 1
        val newBlock = TowerBlock(
            id = nextBlockId++,
            levelIndex = newLevelIndex,
            centerX = newCenterX,
            width = rewardWidth,
            color = state.activeBlockColor,
            isPerfect = isPerfect,
        )

        val newFallingPieces = state.fallingPieces.toMutableList()
        if (!isPerfect && absDelta > 0.008f) {
            val sliceWidth = absDelta
            val sliceCenterX = if (delta > 0f) {
                newCenterX + rewardWidth / 2f + sliceWidth / 2f
            } else {
                newCenterX - rewardWidth / 2f - sliceWidth / 2f
            }
            newFallingPieces.add(
                FallingPiece(
                    id = nextBlockId++,
                    x = sliceCenterX,
                    y = newLevelIndex.toFloat(),
                    width = sliceWidth,
                    color = state.activeBlockColor,
                    vx = if (delta > 0f) 0.42f else -0.42f,
                    vy = 0.45f,
                    rotationDeg = 0f,
                    vRot = if (delta > 0f) 145f else -145f,
                )
            )
        }

        // Scoring formula matching spec
        var points = if (isPerfect) scoreConfig.perfectPoints else scoreConfig.normalPoints
        var bonusLabel: String? = null
        var coinsAwarded = 0
        if (isPerfect) {
            coinsAwarded += scoreConfig.coinsPerPerfect
            when (newCombo) {
                3 -> {
                    points += scoreConfig.combo3Bonus
                    bonusLabel = "+${scoreConfig.combo3Bonus} STREAK"
                }
                5 -> {
                    points += scoreConfig.combo5Bonus
                    bonusLabel = "+${scoreConfig.combo5Bonus} MEGA"
                }
                10 -> {
                    points += scoreConfig.combo10Bonus
                    bonusLabel = "+${scoreConfig.combo10Bonus} LEGEND"
                }
                else -> if (newCombo > 10 && newCombo % 5 == 0) {
                    points += scoreConfig.combo10Bonus
                    bonusLabel = "+${scoreConfig.combo10Bonus} FIRE"
                }
            }
        }

        val newBlocksStacked = state.blocksStacked + 1
        val milestone = when (newBlocksStacked) {
            10, 25, 50, 75, 100 -> {
                coinsAwarded += scoreConfig.coinsPerMilestone
                "$newBlocksStacked STACKS!"
            }
            else -> null
        }

        val newParticles = state.particles.toMutableList()
        if (isPerfect) {
            val burstColors = when (effectId) {
                "confetti" -> listOf(Color(0xFFFF4DA6), Color(0xFF38D66B), Color(0xFFFFC52F), Color(0xFF29C2FF))
                "nova_ring" -> listOf(Color(0xFF29C2FF), Color(0xFF9C4DF4), Color.White)
                else -> listOf(Color(0xFFFFE169), Color(0xFFFFC52F), Color.White)
            }
            repeat(18) { i ->
                val angle = (i / 18f) * Math.PI * 2.0 + Random.nextFloat() * 0.25f
                val spd = 0.5f + Random.nextFloat() * 1.1f
                newParticles.add(
                    SparkParticle(
                        x = newCenterX,
                        y = newLevelIndex.toFloat() + 0.2f,
                        vx = (kotlin.math.cos(angle) * spd).toFloat(),
                        vy = (kotlin.math.sin(angle) * spd + 0.9f).toFloat(),
                        size = 4f + Random.nextFloat() * 5f,
                        color = burstColors[i % burstColors.size],
                        life = 0.65f,
                        maxLife = 0.65f,
                    )
                )
            }
        }

        val newCallouts = state.callouts.toMutableList()
        if (isPerfect) {
            val title = if (newCombo >= 2) "PERFECT x$newCombo!" else "PERFECT!"
            newCallouts.add(
                FloatingCallout(
                    id = nextCalloutId++,
                    text = title,
                    subText = bonusLabel ?: "+$points",
                    towerY = newLevelIndex + 0.7f,
                    color = Color(0xFFFFE169),
                    life = 0.95f,
                    maxLife = 0.95f,
                )
            )
        } else if (milestone != null) {
            newCallouts.add(
                FloatingCallout(
                    id = nextCalloutId++,
                    text = milestone,
                    subText = "+${scoreConfig.coinsPerMilestone} coins",
                    towerY = newLevelIndex + 0.7f,
                    color = Color(0xFF38D66B),
                    life = 1.1f,
                    maxLife = 1.1f,
                )
            )
        }

        val palette = GameCatalog.skinColors(state.skinId)
        val nextColor = palette[(newLevelIndex + 1) % palette.size]
        val speedInc = state.activeLevel?.speedStep ?: if (state.mode == GameMode.ENDLESS) 0.018f else 0.014f
        val maxSpeed = if (state.mode == GameMode.ENDLESS) 1.55f else 1.42f
        val nextSpeed = (state.moveSpeed + speedInc).coerceAtMost(maxSpeed)
        val nextDir = if (newBlocksStacked % 2 == 0) 1f else -1f

        val levelTarget = state.activeLevel?.targetBlocks
        val levelCompleted = levelTarget != null && newBlocksStacked >= levelTarget
        var stars = 0
        if (levelCompleted && state.activeLevel != null) {
            stars = when {
                newPerfectCount >= state.activeLevel.threeStarPerfects -> 3
                newPerfectCount >= state.activeLevel.twoStarPerfects -> 2
                else -> 1
            }
            coinsAwarded += state.activeLevel.coinReward
        }

        val updatedState = state.copy(
            stack = state.stack + newBlock,
            activeBlockX = if (nextDir > 0f) -0.82f else 0.82f,
            activeBlockWidth = rewardWidth,
            activeBlockColor = nextColor,
            activeDirection = nextDir,
            moveSpeed = nextSpeed,
            fallingPieces = newFallingPieces,
            particles = newParticles,
            callouts = newCallouts,
            score = state.score + points,
            blocksStacked = newBlocksStacked,
            combo = newCombo,
            maxCombo = newMaxCombo,
            perfectCount = newPerfectCount,
            coinsEarnedThisRun = state.coinsEarnedThisRun + coinsAwarded,
            perfectRingProgress = if (isPerfect) 0f else state.perfectRingProgress,
            perfectRingY = if (isPerfect) newLevelIndex.toFloat() else state.perfectRingY,
            isLevelComplete = levelCompleted,
            starsEarned = stars,
        )

        return updatedState to DropResult(
            landed = true,
            perfect = isPerfect,
            pointsAwarded = points,
            coinsAwarded = coinsAwarded,
            combo = newCombo,
            milestoneReached = milestone,
            levelCompleted = levelCompleted,
            starsEarned = stars,
        )
    }

    fun revive(state: GameFrameState): GameFrameState {
        val top = state.stack.lastOrNull() ?: return state
        val boostedWidth = maxOf(top.width, 0.42f)
        return state.copy(
            isGameOver = false,
            isPaused = false,
            canRevive = false,
            activeBlockX = -0.78f,
            activeDirection = 1f,
            activeBlockWidth = boostedWidth,
            moveSpeed = (state.moveSpeed * 0.88f).coerceAtLeast(0.66f),
            screenShake = 0f,
        )
    }
}
