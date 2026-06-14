@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

import live2d.*
import kotlinx.cinterop.*

/**
 * Simple sprite: a textured quad rendered at a given position.
 * Delegates all OpenGL calls to the C wrapper.
 */
class LAppSprite(
    var x: Float,
    var y: Float,
    var width: Float,
    var height: Float,
    val textureId: UInt
) {
    var colorR: Float = 1.0f
    var colorG: Float = 1.0f
    var colorB: Float = 1.0f
    var colorA: Float = 1.0f

    /**
     * Render this sprite.
     */
    fun render(screenW: Float, screenH: Float) {
        live2d_sprite_render(
            textureId,
            x, y, width, height,
            screenW, screenH,
            colorR, colorG, colorB, colorA
        )
    }

    /**
     * Hit test: check if screen coordinates fall inside this sprite.
     */
    fun isHit(pointX: Float, pointY: Float, screenH: Float): Boolean {
        return live2d_sprite_is_hit(
            pointX, pointY,
            x, y, width, height,
            screenH
        ) != 0
    }
}
