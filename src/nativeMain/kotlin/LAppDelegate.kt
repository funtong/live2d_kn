@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

import live2d.*
import glfw.*
import kotlinx.cinterop.*

/**
 * Application delegate: window creation, OpenGL init, main loop.
 * All GLFW/GL calls go through the C wrapper to avoid cinterop type issues.
 */
class LAppDelegate private constructor() {
    private var window: COpaquePointer? = null
    private var captured = false
    private var mouseX = 0.0f
    private var mouseY = 0.0f
    private var isEnd = false
    var windowWidth = LAppDefine.RenderTargetWidth
        private set
    var windowHeight = LAppDefine.RenderTargetHeight
        private set

    companion object {
        private var instance: LAppDelegate? = null
        fun getInstance(): LAppDelegate {
            if (instance == null) instance = LAppDelegate()
            return instance!!
        }
    }

    fun initialize(): Boolean {
        if (LAppDefine.DebugLogEnable) LAppPal.printLogLn("START")

        if (live2d_glfw_init() == 0) {
            LAppPal.printLogLn("Can't initialize GLFW")
            return false
        }

        glfwWindowHint(GLFW_DECORATED, GLFW_FALSE)
        glfwWindowHint(GLFW_TRANSPARENT_FRAMEBUFFER, GLFW_TRUE)

        window = live2d_glfw_create_window(windowWidth, windowHeight, "Live2D Demo (Kotlin/Native)")
        if (window == null) {
            LAppPal.printLogLn("Can't create GLFW window")
            live2d_glfw_terminate()
            return false
        }

        live2d_glfw_make_context_current(window)
        live2d_glfw_swap_interval(1)

        // OpenGL setup via C wrapper (includes glewInit)
        live2d_gl_setup()

        // Mouse callbacks
        live2d_glfw_set_mouse_button_callback(window, staticCFunction { _: COpaquePointer?, button: Int, action: Int, _: Int ->
            LAppDelegate.getInstance().onMouseButton(button, action)
        })
        live2d_glfw_set_cursor_pos_callback(window, staticCFunction { _: COpaquePointer?, x: Double, y: Double ->
            LAppDelegate.getInstance().onMouseCursor(x, y)
        })

        memScoped {
            val pW = alloc<IntVar>()
            val pH = alloc<IntVar>()
            live2d_glfw_get_window_size(window, pW.ptr, pH.ptr)
            windowWidth = pW.value
            windowHeight = pH.value
        }

        live2d_init(windowWidth, windowHeight)
        LAppLive2DManager.getInstance()

        // Initialize UI sprites (background, gear, power)
        LAppView.getInstance().initializeSprites()

        LAppPal.updateTime()
        return true
    }

    fun run() {
        while (live2d_glfw_window_should_close(window) == 0 && !isEnd) {
            memScoped {
                val pW = alloc<IntVar>()
                val pH = alloc<IntVar>()
                live2d_glfw_get_framebuffer_size(window, pW.ptr, pH.ptr)
                val w = pW.value
                val h = pH.value
                if ((windowWidth != w || windowHeight != h) && w > 0 && h > 0) {
                    windowWidth = w
                    windowHeight = h
                    LAppView.getInstance().resizeSprites()
                }
            }

            LAppPal.updateTime()

            // Clear screen
            live2d_gl_clear(0.0f, 0.0f, 0.0f, 0.0f)

            // Render sprites + model via LAppView
            LAppView.getInstance().render()

            live2d_glfw_swap_buffers(window)
            live2d_glfw_poll_events()
        }
        release()
    }

    fun appEnd() { isEnd = true }

    private fun release() {
        live2d_glfw_destroy_window(window)
        live2d_glfw_terminate()
        LAppLive2DManager.releaseInstance()
        live2d_dispose()
    }

    private fun onMouseButton(button: Int, action: Int) {
        if (button != 0) return
        if (action == 1) {
            captured = true
            // Pass raw pixel coordinates for sprite hit testing
            LAppView.getInstance().onTouchesEnded(mouseX, mouseY)
        } else if (action == 0) {
            captured = false
            // Reset drag when mouse released
            LAppLive2DManager.getInstance().onDrag(0.0f, 0.0f)
        }
    }

    private fun onMouseCursor(x: Double, y: Double) {
        mouseX = x.toFloat()
        mouseY = y.toFloat()

        // Convert screen coordinates to view coordinates (centered, Y-up, normalized)
        val width = windowWidth.toFloat()
        val height = windowHeight.toFloat()
        val viewX = (mouseX - width * 0.5f) / (height * 0.5f)
        val viewY = (height * 0.5f - mouseY) / (height * 0.5f)

        // Always forward cursor position for head tracking (Look system)
        LAppLive2DManager.getInstance().onDrag(viewX, viewY)
    }
}
