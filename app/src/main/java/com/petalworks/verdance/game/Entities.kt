package com.petalworks.verdance.game

/** Who owns a plot of soil — the only two colors territory can be. */
enum class Owner { NONE, PLAYER, BLIGHT }

/** A plant's life stage. Only a MATURE plant attempts to spread into a neighboring plot. */
enum class Stage { SPROUT, BLOOM, MATURE }

/** One plot of soil. [stageTimer] counts down to the next stage (SPROUT->BLOOM->MATURE);
 * once MATURE, [spreadTimer] counts down to the next spread attempt instead. */
class Cell(
    var owner: Owner = Owner.NONE,
    var stage: Stage = Stage.SPROUT,
    var stageTimer: Float = 0f,
    var spreadTimer: Float = 0f,
)

class Particle(
    var x: Float, var y: Float,
    var vx: Float, var vy: Float,
    var life: Float, val maxLife: Float,
    val colorCode: Int, val size: Float,
)

class Popup(var worldX: Float, var worldY: Float, val text: String, var life: Float, val colorCode: Int)

object Tint {
    const val PLAYER = 0
    const val BLIGHT = 1
}

enum class Cause { NONE, OVERRUN }
