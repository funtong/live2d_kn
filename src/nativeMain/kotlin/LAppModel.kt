@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

import live2d.*
import kotlinx.cinterop.*

/**
 * Model wrapper: delegates to live2d C API for all Framework operations.
 * Each instance wraps a native model pointer.
 */
class LAppModel {

    /** Native model pointer (opaque handle) */
    var modelPtr: Long = 0L
        private set

    /** Model home directory path */
    private var modelHomeDir: String = ""

    /** Model JSON file name */
    private var modelJsonName: String = ""

    /** Whether model is loaded successfully */
    var loaded: Boolean = false
        private set

    /**
     * Load model assets from the given directory and json filename.
     */
    fun loadAssets(dir: String, fileName: String) {
        modelHomeDir = dir
        modelJsonName = fileName

        modelPtr = live2d_load_model(dir, fileName)
        if (modelPtr == 0L) {
            LAppPal.printLogLn("Failed to load model: %s%s", dir, fileName)
            loaded = false
            return
        }
        loaded = true

        // Setup textures: load PNGs and bind to renderer
        setupTextures()

        if (LAppDefine.DebugLogEnable) {
            LAppPal.printLogLn("[APP]load model: %s", fileName)
        }
    }

    /**
     * Load model textures and bind them to the renderer.
     */
    private fun setupTextures() {
        val textureCount = live2d_get_texture_count(modelPtr)
        for (i in 0 until textureCount) {
            val texFileNamePtr = live2d_get_texture_filename(modelPtr, i)
            if (texFileNamePtr == null) continue
            val texFileName = texFileNamePtr.toKString()
            if (texFileName.isEmpty()) continue

            val fullPath = modelHomeDir + texFileName
            val texInfo = live2d_load_png_texture(fullPath)
            texInfo.useContents {
                if (textureId != 0u) {
                    live2d_bind_texture(modelPtr, i, textureId)
                    if (LAppDefine.DebugLogEnable) {
                        LAppPal.printLogLn("[APP]bind texture[%d]=%d (%s)", i, textureId.toInt(), texFileName)
                    }
                }
            }
        }
    }

    /**
     * Update model parameters (motion, physics, etc.).
     */
    fun update() {
        if (!loaded) return
        val deltaTime = LAppPal.getDeltaTime()
        live2d_update_model(modelPtr, deltaTime)
    }

    /**
     * Draw the model with a projection/view matrix.
     * The C wrapper handles _modelMatrix multiplication internally.
     */
    fun draw(projection: FloatArray) {
        if (!loaded) return
        projection.usePinned { pinned ->
            live2d_draw_model(modelPtr, pinned.addressOf(0))
        }
    }

    /**
     * Set model width on the internal C++ model matrix.
     */
    fun setModelWidth(width: Float) {
        if (!loaded) return
        live2d_set_model_width(modelPtr, width)
    }

    /**
     * Hit test against named area.
     */
    fun hitTest(hitAreaName: String, x: Float, y: Float): Boolean {
        if (!loaded) return false
        return live2d_hit_test(modelPtr, hitAreaName, x, y) != 0
    }

    /**
     * Start a motion by group and index.
     */
    fun startMotion(group: String, no: Int, priority: Int) {
        if (!loaded) return
        live2d_start_motion(modelPtr, group, no, priority)
    }

    /**
     * Start a random motion from a group.
     */
    fun startRandomMotion(group: String, priority: Int) {
        if (!loaded) return
        live2d_start_random_motion(modelPtr, group, priority)
    }

    /**
     * Set expression by ID.
     */
    fun setExpression(expressionId: String) {
        if (!loaded) return
        live2d_set_expression(modelPtr, expressionId)
    }

    /**
     * Set a random expression.
     */
    fun setRandomExpression() {
        if (!loaded) return
        live2d_set_random_expression(modelPtr)
    }

    /**
     * Notify model of drag.
     */
    fun setDragging(x: Float, y: Float) {
        if (!loaded) return
        live2d_on_drag(modelPtr, x, y)
    }

    /**
     * Handle render target resize.
     */
    fun setRenderTargetSize(width: Int, height: Int) {
        if (!loaded) return
        live2d_set_render_target_size(modelPtr, width, height)
    }

    /**
     * Get the model canvas width.
     */
    fun getCanvasWidth(): Float {
        if (!loaded) return 1.0f
        return live2d_get_canvas_width(modelPtr)
    }

    /**
     * Get the model canvas height.
     */
    fun getCanvasHeight(): Float {
        if (!loaded) return 1.0f
        return live2d_get_canvas_height(modelPtr)
    }

    /**
     * Get the model aspect ratio (width / height).
     */
    fun getAspectRatio(): Float {
        if (!loaded) return 1.0f
        val h = getCanvasHeight()
        if (h == 0.0f) return 1.0f
        return getCanvasWidth() / h
    }

    /**
     * Get the model opacity.
     */
    fun getOpacity(): Float {
        if (!loaded) return 1.0f
        return live2d_get_opacity(modelPtr)
    }

    /**
     * Release native resources.
     */
    fun dispose() {
        if (loaded && modelPtr != 0L) {
            live2d_dispose_model(modelPtr)
            modelPtr = 0L
        }
        loaded = false
    }

    companion object {
        /**
         * Set matrix to identity.
         */
        fun setIdentity(m: FloatArray) {
            m[0] = 1f; m[1] = 0f; m[2] = 0f; m[3] = 0f
            m[4] = 0f; m[5] = 1f; m[6] = 0f; m[7] = 0f
            m[8] = 0f; m[9] = 0f; m[10] = 1f; m[11] = 0f
            m[12] = 0f; m[13] = 0f; m[14] = 0f; m[15] = 1f
        }

        /**
         * Multiply two 4x4 matrices (column-major).
         */
        fun multiplyMatrix4x4(a: FloatArray, b: FloatArray): FloatArray {
            val result = FloatArray(16)
            for (col in 0 until 4) {
                for (row in 0 until 4) {
                    var sum = 0f
                    for (k in 0 until 4) {
                        sum += a[k * 4 + row] * b[col * 4 + k]
                    }
                    result[col * 4 + row] = sum
                }
            }
            return result
        }
    }
}
