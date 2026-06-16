@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

import live2d.*
import kotlinx.cinterop.*

/**
 * View layer: manages UI sprites (background, gear icon, power button)
 * and renders the Live2D model.
 *
 * Matches the C++ Demo's LAppView functionality.
 */
class LAppView private constructor() {

    private var shaderInitialized = false

    companion object {
        private var instance: LAppView? = null
        fun getInstance(): LAppView {
            if (instance == null) instance = LAppView()
            return instance!!
        }
    }

    fun initializeSprites() {
        if (shaderInitialized) return

        val vertPath = LAppDefine.ShaderPath + LAppDefine.VertShaderName
        val fragPath = LAppDefine.ShaderPath + LAppDefine.FragShaderName
        val programId = live2d_sprite_shader_init(vertPath, fragPath)
        if (programId == 0u) {
            LAppPal.printLogLn("[APP]Failed to compile sprite shader")
            return
        }
        shaderInitialized = true
    }

    fun resizeSprites() {
    }

    fun render() {
        LAppLive2DManager.getInstance().onUpdate()
    }

    fun onTouchesEnded(pixelX: Float, pixelY: Float) {
        val width = LAppDelegate.getInstance().windowWidth.toFloat()
        val height = LAppDelegate.getInstance().windowHeight.toFloat()
        val viewX = (pixelX - width * 0.5f) / (height * 0.5f)
        val viewY = (height * 0.5f - pixelY) / (height * 0.5f)
        LAppLive2DManager.getInstance().onTap(viewX, viewY)
    }
}
