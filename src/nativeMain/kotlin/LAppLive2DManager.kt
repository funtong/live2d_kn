@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

import live2d.*
import kotlinx.cinterop.*
import platform.posix.*

/**
 * Manages Live2D models: loading, switching, hit testing, rendering dispatch.
 */
class LAppLive2DManager private constructor() {

    /** List of loaded models */
    private val models = mutableListOf<LAppModel>()

    /** List of available model directory names */
    private val modelDirs = mutableListOf<String>()

    /** Current scene index */
    private var sceneIndex = 0

    init {
        setUpModel()
        changeScene(0)
    }

    /**
     * Scan Resources/ directory for model folders.
     */
    private fun setUpModel() {
        val resourcesPath = LAppDefine.ResourcesPath
        val dir = opendir(resourcesPath)
        if (dir == null) {
            LAppPal.printLogLn("Resources directory not found: %s", resourcesPath)
            return
        }

        val dirs = mutableListOf<String>()
        var entry = readdir(dir)
        while (entry != null) {
            val name = entry.pointed.d_name.toKString()
            if (name.startsWith(".")) {
                entry = readdir(dir)
                continue
            }

            val modelJsonPath = "$resourcesPath$name/$name.model3.json"
            val testFile = fopen(modelJsonPath, "r")
            if (testFile != null) {
                fclose(testFile)
                dirs.add(name)
                if (LAppDefine.DebugLogEnable) {
                    LAppPal.printLogLn("[APP]found model: %s", name)
                }
            }
            entry = readdir(dir)
        }
        closedir(dir)

        dirs.sort()
        modelDirs.addAll(dirs)
    }

    /**
     * Release all loaded models.
     */
    fun releaseAllModels() {
        for (model in models) {
            model.dispose()
        }
        models.clear()
    }

    /**
     * Handle drag event - forward to all models.
     */
    fun onDrag(x: Float, y: Float) {
        for (model in models) {
            model.setDragging(x, y)
        }
    }

    /**
     * Handle tap event - perform hit testing on all models.
     */
    fun onTap(x: Float, y: Float) {
        if (LAppDefine.DebugLogEnable) {
            LAppPal.printLogLn("[APP]tap point: {x:%.2f y:%.2f}", x, y)
        }

        for (model in models) {
            if (model.hitTest(LAppDefine.HitAreaNameHead, x, y)) {
                if (LAppDefine.DebugLogEnable) {
                    LAppPal.printLogLn("[APP]hit area: [%s]", LAppDefine.HitAreaNameHead)
                }
                model.setRandomExpression()
            } else if (model.hitTest(LAppDefine.HitAreaNameBody, x, y)) {
                if (LAppDefine.DebugLogEnable) {
                    LAppPal.printLogLn("[APP]hit area: [%s]", LAppDefine.HitAreaNameBody)
                }
                model.startRandomMotion(LAppDefine.MotionGroupTapBody, LAppDefine.PriorityNormal)
            }
        }
    }

    /**
     * Update all models and draw them.
     * Called by LAppView.render() after drawing UI sprites.
     */
    fun onUpdate() {
        val width = LAppDelegate.getInstance().windowWidth
        val height = LAppDelegate.getInstance().windowHeight

        // Begin offscreen processing
        live2d_begin_frame()

        for (model in models) {
            if (!model.loaded) {
                LAppPal.printLogLn("Failed to model is not loaded.")
                continue
            }

            // Compute projection matrix (aspect ratio correction)
            val projection = FloatArray(16)
            LAppModel.setIdentity(projection)

            if (model.getCanvasWidth() > 1.0f && width < height) {
                // Wide model in tall window
                model.setModelWidth(2.0f)
                projection[0] = 1.0f
                projection[5] = width.toFloat() / height.toFloat()
            } else {
                projection[0] = height.toFloat() / width.toFloat()
                projection[5] = 1.0f
            }

            model.update()
            model.draw(projection)
        }

        // End offscreen processing
        live2d_end_frame()
        live2d_release_stale_render_textures()
    }

    /**
     * Switch to the next scene (next model).
     */
    fun nextScene() {
        val no = (sceneIndex + 1) % modelDirs.size
        changeScene(no)
    }

    /**
     * Change to a specific scene by index.
     */
    fun changeScene(index: Int) {
        sceneIndex = index
        if (LAppDefine.DebugLogEnable) {
            LAppPal.printLogLn("[APP]model index: %d", sceneIndex)
        }

        if (index >= modelDirs.size) return

        val modelName = modelDirs[index]
        val modelPath = LAppDefine.ResourcesPath + modelName + "/"
        val modelJsonName = "$modelName.model3.json"

        releaseAllModels()
        val model = LAppModel()
        model.loadAssets(modelPath, modelJsonName)
        models.add(model)
    }

    /**
     * Get the number of available models.
     */
    fun getModelDirSize(): Int = modelDirs.size

    companion object {
        private var instance: LAppLive2DManager? = null

        fun getInstance(): LAppLive2DManager {
            if (instance == null) {
                instance = LAppLive2DManager()
            }
            return instance!!
        }

        fun releaseInstance() {
            if (instance != null) {
                instance!!.releaseAllModels()
                instance = null
            }
        }
    }
}
