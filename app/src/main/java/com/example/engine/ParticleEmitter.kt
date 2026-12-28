package com.example.engine

import androidx.compose.ui.graphics.Color
import com.example.model.Direction
import com.example.model.EffectQuality
import com.example.model.ElementType
import com.example.model.ParticleShape
import com.example.model.PixelParticle
import com.example.model.Projectile
import com.example.ui.theme.DarkLight
import com.example.ui.theme.DarkMid
import com.example.ui.theme.DarkShadow
import com.example.ui.theme.EarthLight
import com.example.ui.theme.EarthMid
import com.example.ui.theme.EarthShadow
import com.example.ui.theme.FireLight
import com.example.ui.theme.FireMid
import com.example.ui.theme.FireShadow
import com.example.ui.theme.HolyLight
import com.example.ui.theme.HolyMid
import com.example.ui.theme.LightningLight
import com.example.ui.theme.LightningMid
import com.example.ui.theme.UiShadow
import com.example.ui.theme.UiWhite
import com.example.ui.theme.WaterLight
import com.example.ui.theme.WaterMid
import com.example.ui.theme.WaterShadow
import com.example.ui.theme.WindLight
import com.example.ui.theme.WindMid
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generates crisp nearest-neighbor pixel particles for every element, basic attack, and skill.
 * Particle budgets scale cleanly with [EffectQuality] (HIGH / MEDIUM / LOW) so mid-range
 * devices stay smooth without blur shaders.
 */
object ParticleEmitter {

    fun maxActiveParticles(quality: EffectQuality): Int = when (quality) {
        EffectQuality.HIGH, EffectQuality.VERY_HIGH -> 220
        EffectQuality.MEDIUM -> 110
        EffectQuality.LOW -> 36
    }

    private fun scaleCount(base: Int, quality: EffectQuality): Int {
        val factor = when (quality) {
            EffectQuality.HIGH, EffectQuality.VERY_HIGH -> 1.0f
            EffectQuality.MEDIUM -> 0.55f
            EffectQuality.LOW -> 0.25f
        }
        return (base * factor).toInt().coerceAtLeast(if (base > 0) 2 else 0)
    }

    private fun dirAngle(dir: Direction): Float = when (dir) {
        Direction.RIGHT -> 0f
        Direction.DOWN -> (PI / 2.0).toFloat()
        Direction.LEFT -> PI.toFloat()
        Direction.UP -> (-PI / 2.0).toFloat()
    }

    fun emitAttackParticles(
        element: ElementType,
        x: Float,
        y: Float,
        dir: Direction,
        isSkill: Boolean,
        quality: EffectQuality
    ): List<PixelParticle> {
        val out = mutableListOf<PixelParticle>()
        val baseAngle = dirAngle(dir)
        val spread = if (isSkill) (PI * 2.0).toFloat() else 1.45f
        val baseSpeed = if (isSkill) 105f else 72f
        val lifeBase = if (isSkill) 0.58f else 0.30f

        when (element) {
            ElementType.FIRE -> {
                // Orange sparks
                val sparkCount = scaleCount(if (isSkill) 16 else 6, quality)
                repeat(sparkCount) {
                    val a = baseAngle + (Random.nextFloat() - 0.5f) * spread
                    val spd = baseSpeed * (0.6f + Random.nextFloat() * 0.9f)
                    val l = lifeBase * (0.7f + Random.nextFloat() * 0.5f)
                    out.add(
                        PixelParticle(
                            x = x + (Random.nextFloat() - 0.5f) * 8f,
                            y = y + (Random.nextFloat() - 0.5f) * 8f,
                            vx = cos(a) * spd,
                            vy = sin(a) * spd - 14f,
                            gravity = -38f,
                            drag = 0.90f,
                            sizePx = if (isSkill) 2.5f else 2f,
                            color = if (Random.nextBoolean()) FireLight else FireMid,
                            shape = ParticleShape.STREAK,
                            life = l,
                            maxLife = l
                        )
                    )
                }
                // Dark rising smoke puffs
                val smokeCount = scaleCount(if (isSkill) 10 else 3, quality)
                repeat(smokeCount) {
                    val a = baseAngle + (Random.nextFloat() - 0.5f) * spread
                    val spd = (baseSpeed * 0.38f) * (0.5f + Random.nextFloat() * 0.6f)
                    val l = lifeBase * (1.05f + Random.nextFloat() * 0.4f)
                    out.add(
                        PixelParticle(
                            x = x + (Random.nextFloat() - 0.5f) * 12f,
                            y = y + (Random.nextFloat() - 0.5f) * 8f,
                            vx = cos(a) * spd,
                            vy = sin(a) * spd - 24f,
                            gravity = -22f,
                            drag = 0.95f,
                            sizePx = if (isSkill) 4f else 3f,
                            color = if (Random.nextBoolean()) UiShadow else FireShadow,
                            shape = ParticleShape.SMOKE,
                            life = l,
                            maxLife = l
                        )
                    )
                }
                // Glowing embers
                val emberCount = scaleCount(if (isSkill) 10 else 3, quality)
                repeat(emberCount) {
                    val l = lifeBase * (0.9f + Random.nextFloat() * 0.6f)
                    out.add(
                        PixelParticle(
                            x = x + (Random.nextFloat() - 0.5f) * (if (isSkill) 24f else 12f),
                            y = y + (Random.nextFloat() - 0.5f) * 10f,
                            vx = (Random.nextFloat() - 0.5f) * 42f,
                            vy = -30f - Random.nextFloat() * 48f,
                            gravity = -18f,
                            drag = 0.96f,
                            sizePx = 2f,
                            color = if (Random.nextInt(3) == 0) UiWhite else FireLight,
                            shape = ParticleShape.SQUARE,
                            life = l,
                            maxLife = l
                        )
                    )
                }
            }

            ElementType.WATER -> {
                // Blue water splashes & falling droplets
                val splashCount = scaleCount(if (isSkill) 24 else 8, quality)
                repeat(splashCount) { i ->
                    val a = baseAngle + (Random.nextFloat() - 0.5f) * spread
                    val spd = baseSpeed * (0.55f + Random.nextFloat() * 0.85f)
                    val l = lifeBase * (0.75f + Random.nextFloat() * 0.45f)
                    val isFoam = i % 3 == 0
                    out.add(
                        PixelParticle(
                            x = x + (Random.nextFloat() - 0.5f) * 8f,
                            y = y + (Random.nextFloat() - 0.5f) * 6f,
                            vx = cos(a) * spd,
                            vy = sin(a) * spd - (if (isSkill) 38f else 22f),
                            gravity = 155f,
                            drag = 0.94f,
                            sizePx = if (isFoam) 2f else 3f,
                            color = when {
                                isFoam -> UiWhite
                                Random.nextBoolean() -> WaterLight
                                else -> WaterMid
                            },
                            outlineColor = if (!isFoam && isSkill) WaterShadow else null,
                            shape = if (i % 4 == 0) ParticleShape.STREAK else ParticleShape.SQUARE,
                            life = l,
                            maxLife = l
                        )
                    )
                }
            }

            ElementType.WIND -> {
                // Thin green lines & swirling vortex streaks
                val streakCount = scaleCount(if (isSkill) 22 else 8, quality)
                repeat(streakCount) { i ->
                    val orbitAngle = if (isSkill) (i.toFloat() / streakCount.coerceAtLeast(1)) * (PI * 2.0).toFloat() else baseAngle + (Random.nextFloat() - 0.5f) * 1.1f
                    val tangAngle = orbitAngle + (PI / 2.0).toFloat()
                    val radius = if (isSkill) 10f + Random.nextFloat() * 18f else 4f
                    val spd = if (isSkill) 95f + Random.nextFloat() * 45f else 85f + Random.nextFloat() * 35f
                    val l = lifeBase * (0.8f + Random.nextFloat() * 0.4f)
                    out.add(
                        PixelParticle(
                            x = x + cos(orbitAngle) * radius,
                            y = y + sin(orbitAngle) * radius,
                            vx = cos(if (isSkill) tangAngle else orbitAngle) * spd,
                            vy = sin(if (isSkill) tangAngle else orbitAngle) * spd,
                            gravity = 0f,
                            drag = 0.97f,
                            sizePx = 1.6f,
                            color = if (i % 3 == 0) UiWhite else if (Random.nextBoolean()) WindLight else WindMid,
                            shape = ParticleShape.STREAK,
                            life = l,
                            maxLife = l,
                            spinRate = if (isSkill) 5.8f else 2.2f
                        )
                    )
                }
            }

            ElementType.EARTH -> {
                // Brown dust clouds
                val dustCount = scaleCount(if (isSkill) 14 else 5, quality)
                repeat(dustCount) {
                    val a = baseAngle + (Random.nextFloat() - 0.5f) * spread
                    val spd = (baseSpeed * 0.52f) * (0.5f + Random.nextFloat() * 0.7f)
                    val l = lifeBase * (0.9f + Random.nextFloat() * 0.45f)
                    out.add(
                        PixelParticle(
                            x = x + (Random.nextFloat() - 0.5f) * 14f,
                            y = y + 4f + (Random.nextFloat() - 0.5f) * 6f,
                            vx = cos(a) * spd,
                            vy = sin(a) * spd * 0.45f - 12f,
                            gravity = -14f,
                            drag = 0.91f,
                            sizePx = if (isSkill) 4.2f else 3f,
                            color = if (Random.nextBoolean()) EarthLight else EarthMid,
                            shape = ParticleShape.SMOKE,
                            life = l,
                            maxLife = l
                        )
                    )
                }
                // Heavy blocky rock shards with gravity & crisp outline
                val shardCount = scaleCount(if (isSkill) 12 else 4, quality)
                repeat(shardCount) {
                    val a = baseAngle + (Random.nextFloat() - 0.5f) * spread
                    val spd = baseSpeed * (0.45f + Random.nextFloat() * 0.65f)
                    val l = lifeBase * (0.85f + Random.nextFloat() * 0.35f)
                    out.add(
                        PixelParticle(
                            x = x + (Random.nextFloat() - 0.5f) * 10f,
                            y = y + (Random.nextFloat() - 0.5f) * 6f,
                            vx = cos(a) * spd,
                            vy = sin(a) * spd * 0.5f - (if (isSkill) 78f else 48f),
                            gravity = 220f,
                            drag = 0.96f,
                            sizePx = if (isSkill) 3.8f else 2.8f,
                            color = if (Random.nextBoolean()) EarthMid else EarthShadow,
                            outlineColor = UiShadow,
                            shape = ParticleShape.SQUARE,
                            life = l,
                            maxLife = l
                        )
                    )
                }
            }

            ElementType.LIGHTNING -> {
                // Jagged branching yellow-white lightning arcs
                val branchCount = scaleCount(if (isSkill) 10 else 4, quality)
                repeat(branchCount) { i ->
                    val a = baseAngle + (Random.nextFloat() - 0.5f) * spread
                    val reach = (if (isSkill) 44f else 22f) * (0.65f + Random.nextFloat() * 0.55f)
                    val l = if (isSkill) 0.34f else 0.20f
                    out.add(
                        PixelParticle(
                            x = x + (Random.nextFloat() - 0.5f) * 8f,
                            y = y + (Random.nextFloat() - 0.5f) * 8f,
                            vx = cos(a) * 18f,
                            vy = sin(a) * 18f,
                            gravity = 0f,
                            drag = 0.90f,
                            sizePx = if (isSkill) 2.2f else 1.7f,
                            color = if (i % 2 == 0) LightningLight else LightningMid,
                            outlineColor = UiWhite,
                            shape = ParticleShape.LIGHTNING_BRANCH,
                            life = l,
                            maxLife = l,
                            endX = x + cos(a) * reach,
                            endY = y + sin(a) * reach
                        )
                    )
                }
                // Electric yellow flash sparks
                val flashCount = scaleCount(if (isSkill) 12 else 4, quality)
                repeat(flashCount) {
                    val a = Random.nextFloat() * (PI * 2.0).toFloat()
                    val spd = baseSpeed * (0.8f + Random.nextFloat() * 0.7f)
                    val l = 0.24f + Random.nextFloat() * 0.14f
                    out.add(
                        PixelParticle(
                            x = x,
                            y = y,
                            vx = cos(a) * spd,
                            vy = sin(a) * spd,
                            drag = 0.88f,
                            sizePx = 2.4f,
                            color = if (Random.nextBoolean()) UiWhite else LightningLight,
                            shape = ParticleShape.SPARK_CROSS,
                            life = l,
                            maxLife = l
                        )
                    )
                }
            }

            ElementType.DARK -> {
                val count = scaleCount(if (isSkill) 22 else 8, quality)
                repeat(count) { i ->
                    val a = baseAngle + (Random.nextFloat() - 0.5f) * spread
                    val spd = baseSpeed * (0.5f + Random.nextFloat() * 0.8f)
                    val l = lifeBase * (0.85f + Random.nextFloat() * 0.4f)
                    out.add(
                        PixelParticle(
                            x = x + (Random.nextFloat() - 0.5f) * 12f,
                            y = y + (Random.nextFloat() - 0.5f) * 12f,
                            vx = cos(a) * spd,
                            vy = sin(a) * spd,
                            drag = 0.93f,
                            sizePx = if (i % 3 == 0) 3.4f else 2.2f,
                            color = if (i % 3 == 0) DarkLight else if (i % 2 == 0) DarkMid else DarkShadow,
                            outlineColor = UiShadow,
                            shape = if (i % 2 == 0) ParticleShape.STREAK else ParticleShape.SMOKE,
                            life = l,
                            maxLife = l,
                            spinRate = if (isSkill) -4.2f else 0f
                        )
                    )
                }
            }

            ElementType.HOLY -> {
                val count = scaleCount(if (isSkill) 24 else 8, quality)
                repeat(count) { i ->
                    val a = baseAngle + (Random.nextFloat() - 0.5f) * spread
                    val spd = baseSpeed * (0.55f + Random.nextFloat() * 0.85f)
                    val l = lifeBase * (0.8f + Random.nextFloat() * 0.45f)
                    out.add(
                        PixelParticle(
                            x = x + (Random.nextFloat() - 0.5f) * 10f,
                            y = y + (Random.nextFloat() - 0.5f) * 10f,
                            vx = cos(a) * spd,
                            vy = sin(a) * spd - 12f,
                            gravity = -18f,
                            drag = 0.94f,
                            sizePx = if (i % 3 == 0) 3f else 2.2f,
                            color = if (i % 3 == 0) UiWhite else if (i % 2 == 0) HolyLight else HolyMid,
                            shape = if (i % 2 == 0) ParticleShape.SPARK_CROSS else ParticleShape.STREAK,
                            life = l,
                            maxLife = l
                        )
                    )
                }
            }

            ElementType.PHYSICAL -> {
                // Crisp steel/white blade slash sparks & dust kick-up
                val count = scaleCount(if (isSkill) 18 else 7, quality)
                repeat(count) { i ->
                    val a = baseAngle + (Random.nextFloat() - 0.5f) * spread
                    val spd = baseSpeed * (0.65f + Random.nextFloat() * 0.7f)
                    val l = lifeBase * (0.75f + Random.nextFloat() * 0.35f)
                    out.add(
                        PixelParticle(
                            x = x + (Random.nextFloat() - 0.5f) * 8f,
                            y = y + (Random.nextFloat() - 0.5f) * 8f,
                            vx = cos(a) * spd,
                            vy = sin(a) * spd,
                            drag = 0.90f,
                            sizePx = if (i % 2 == 0) 2f else 2.6f,
                            color = if (i % 3 == 0) HolyLight else UiWhite,
                            shape = if (i % 3 == 0) ParticleShape.SPARK_CROSS else ParticleShape.STREAK,
                            life = l,
                            maxLife = l
                        )
                    )
                }
            }
        }
        return out
    }

    fun emitHitImpact(
        element: ElementType,
        x: Float,
        y: Float,
        isCrit: Boolean,
        quality: EffectQuality
    ): List<PixelParticle> {
        val base = if (isCrit) 11 else 6
        val count = scaleCount(base, quality)
        val out = mutableListOf<PixelParticle>()
        repeat(count) { i ->
            val a = (i.toFloat() / count.coerceAtLeast(1)) * (PI * 2.0).toFloat() + Random.nextFloat() * 0.4f
            val spd = (if (isCrit) 95f else 65f) + Random.nextFloat() * 40f
            val l = if (isCrit) 0.36f else 0.25f
            out.add(
                PixelParticle(
                    x = x,
                    y = y - 8f,
                    vx = cos(a) * spd,
                    vy = sin(a) * spd,
                    gravity = if (element == ElementType.EARTH || element == ElementType.WATER) 130f else 0f,
                    drag = 0.89f,
                    sizePx = if (isCrit) 2.8f else 2.2f,
                    color = if (i % 2 == 0) element.light else if (isCrit) HolyLight else element.mid,
                    shape = if (i % 3 == 0) ParticleShape.SPARK_CROSS else ParticleShape.STREAK,
                    life = l,
                    maxLife = l
                )
            )
        }
        return out
    }

    fun emitProjectileTrail(
        proj: Projectile,
        tickCounter: Long,
        quality: EffectQuality
    ): List<PixelParticle> {
        when (quality) {
            EffectQuality.LOW -> return emptyList()
            EffectQuality.MEDIUM -> if (tickCounter % 2L != 0L) return emptyList()
            EffectQuality.HIGH, EffectQuality.VERY_HIGH -> Unit
        }
        val color = when (proj.element) {
            ElementType.FIRE -> if (tickCounter % 2L == 0L) FireMid else UiShadow
            ElementType.WATER -> WaterLight
            ElementType.WIND -> WindLight
            ElementType.EARTH -> EarthLight
            ElementType.LIGHTNING -> LightningLight
            ElementType.DARK -> DarkLight
            ElementType.HOLY -> HolyLight
            ElementType.PHYSICAL -> UiWhite
        }
        return listOf(
            PixelParticle(
                x = proj.x + (Random.nextFloat() - 0.5f) * 4f,
                y = proj.y + (Random.nextFloat() - 0.5f) * 4f,
                vx = -proj.vx * 0.08f + (Random.nextFloat() - 0.5f) * 14f,
                vy = -proj.vy * 0.08f + (if (proj.element == ElementType.FIRE) -16f else (Random.nextFloat() - 0.5f) * 14f),
                drag = 0.90f,
                sizePx = if (proj.element == ElementType.FIRE && tickCounter % 2L != 0L) 3.2f else 2.2f,
                color = color,
                shape = if (proj.element == ElementType.WIND) ParticleShape.STREAK else ParticleShape.SQUARE,
                life = 0.20f,
                maxLife = 0.20f
            )
        )
    }

    fun emitHealOrBuffParticles(
        isHeal: Boolean,
        x: Float,
        y: Float,
        quality: EffectQuality
    ): List<PixelParticle> {
        val count = scaleCount(16, quality)
        val out = mutableListOf<PixelParticle>()
        repeat(count) { i ->
            val l = 0.55f + Random.nextFloat() * 0.25f
            out.add(
                PixelParticle(
                    x = x + (Random.nextFloat() - 0.5f) * 24f,
                    y = y - Random.nextFloat() * 14f,
                    vx = (Random.nextFloat() - 0.5f) * 18f,
                    vy = -28f - Random.nextFloat() * 34f,
                    gravity = -12f,
                    drag = 0.95f,
                    sizePx = if (i % 2 == 0) 2.6f else 2.0f,
                    color = if (isHeal) {
                        if (i % 3 == 0) UiWhite else WindLight
                    } else {
                        if (i % 3 == 0) UiWhite else HolyLight
                    },
                    shape = ParticleShape.SPARK_CROSS,
                    life = l,
                    maxLife = l
                )
            )
        }
        return out
    }

    fun emitDodgeDust(x: Float, y: Float, dir: Direction, quality: EffectQuality): List<PixelParticle> {
        val count = scaleCount(6, quality)
        val backAngle = dirAngle(dir) + PI.toFloat()
        val out = mutableListOf<PixelParticle>()
        repeat(count) {
            val a = backAngle + (Random.nextFloat() - 0.5f) * 0.9f
            val spd = 30f + Random.nextFloat() * 25f
            val l = 0.26f + Random.nextFloat() * 0.1f
            out.add(
                PixelParticle(
                    x = x + (Random.nextFloat() - 0.5f) * 8f,
                    y = y + 2f,
                    vx = cos(a) * spd,
                    vy = sin(a) * spd - 8f,
                    gravity = -10f,
                    drag = 0.90f,
                    sizePx = 3f,
                    color = EarthLight,
                    shape = ParticleShape.SMOKE,
                    life = l,
                    maxLife = l
                )
            )
        }
        return out
    }
}
