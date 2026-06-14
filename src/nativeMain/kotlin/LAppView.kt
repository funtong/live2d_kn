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

    private var backSprite: LAppSprite? = null
    private var gearSprite: LAppSprite? = null
    private var powerSprite: LAppSprite? = null
    private var shaderInitialized = false

    companion object {
        private var instance: LAppView? = null
        fun getInstance(): LAppView {
            if (instance == null) instance = LAppView()
            return instance!!
        }
    }

    /**
     * Initialize the sprite shader and create sprites.
     * Must be called after OpenGL context is set up and GLEW is initialized.
     */
    fun initializeSprites() {
        if (shaderInitialized) return

        // Compile sprite shader
        val vertPath = LAppDefine.ShaderPath + LAppDefine.VertShaderName
        val fragPath = LAppDefine.ShaderPath + LAppDefine.FragShaderName
        val programId = live2d_sprite_shader_init(vertPath, fragPath)
        if (programId == 0u) {
            LAppPal.printLogLn("[APP]Failed to compile sprite shader")
            return
        }
        shaderInitialized = true

        // Create sprites
        resizeSprites()
    }

    /**
     * Create or resize sprites based on current window dimensions.
     */
    fun resizeSprites() {
        if (!shaderInitialized) return

        val width = LAppDelegate.getInstance().windowWidth
        val height = LAppDelegate.getInstance().windowHeight
        val resourcesPath = LAppDefine.ResourcesPath

        // Background sprite
        val bgTexInfo = live2d_load_png_texture(resourcesPath + LAppDefine.BackImageName)
        bgTexInfo.useContents {
            if (textureId != 0u) {
                val fHeight = height.toFloat() * 0.95f
                val ratio = fHeight / this.height.toFloat()
                val fWidth = this.width.toFloat() * ratio
                val x = width.toFloat() * 0.5f
                val y = height.toFloat() * 0.5f
                backSprite = LAppSprite(x, y, fWidth, fHeight, textureId)
            }
        }

        // Gear icon sprite (bottom-right corner)
        val gearTexInfo = live2d_load_png_texture(resourcesPath + LAppDefine.GearImageName)
        gearTexInfo.useContents {
            if (textureId != 0u) {
                val x = width.toFloat() - this.width.toFloat() * 0.5f
                val y = height.toFloat() - this.height.toFloat() * 0.5f
                gearSprite = LAppSprite(x, y, this.width.toFloat(), this.height.toFloat(), textureId)
            }
        }

        // Power button sprite (top-right corner)
        val powerTexInfo = live2d_load_png_texture(resourcesPath + LAppDefine.PowerImageName)
        powerTexInfo.useContents {
            if (textureId != 0u) {
                val x = width.toFloat() - this.width.toFloat() * 0.5f
                val y = this.height.toFloat() * 0.5f
                powerSprite = LAppSprite(x, y, this.width.toFloat(), this.height.toFloat(), textureId)
            }
        }
    }

    /**
     * Render all UI sprites, then the Live2D model.
     */
    fun render() {
        val width = LAppDelegate.getInstance().windowWidth.toFloat()
        val height = LAppDelegate.getInstance().windowHeight.toFloat()

        // Draw sprites (background, gear, power) — normal alpha blending
        backSprite?.render(width, height)
        gearSprite?.render(width, height)
        powerSprite?.render(width, height)

        // Draw Live2D model (premultiplied alpha blending handled by renderer)
        LAppLive2DManager.getInstance().onUpdate()
    }

    /**
     * Handle touch/click release: check gear/power buttons, then model hit test.
     * Receives raw pixel coordinates from GLFW.
     */
    fun onTouchesEnded(pixelX: Float, pixelY: Float) {
        // Sprite hit test uses raw pixel coordinates
        if (gearSprite?.isHit(pixelX, pixelY, LAppDelegate.getInstance().windowHeight.toFloat()) == true) {
            LAppLive2DManager.getInstance().nextScene()
            return
        }

        if (powerSprite?.isHit(pixelX, pixelY, LAppDelegate.getInstance().windowHeight.toFloat()) == true) {
            LAppDelegate.getInstance().appEnd()
            return
        }

        // Convert pixel coordinates to view coordinates for model hit test
        val width = LAppDelegate.getInstance().windowWidth.toFloat()
        val height = LAppDelegate.getInstance().windowHeight.toFloat()
        val viewX = (pixelX - width * 0.5f) / (height * 0.5f)
        val viewY = (height * 0.5f - pixelY) / (height * 0.5f)
        LAppLive2DManager.getInstance().onTap(viewX, viewY)
    }
}
