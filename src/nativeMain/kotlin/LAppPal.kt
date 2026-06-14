@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

import glfw.*
import kotlinx.cinterop.*

/**
 * Platform abstraction layer.
 */
object LAppPal {
    private var currentFrame = 0.0
    private var lastFrame = 0.0
    private var deltaTime = 0.0

    fun getDeltaTime(): Float = deltaTime.toFloat()

    fun updateTime() {
        currentFrame = glfwGetTime()
        deltaTime = currentFrame - lastFrame
        lastFrame = currentFrame
    }

    fun printLogLn(format: String, vararg args: Any?) {
        // Kotlin/Native doesn't support String.format, use simple replacement
        var message = format
        for (arg in args) {
            message = message.replaceFirst("%s", arg?.toString() ?: "null")
            message = message.replaceFirst("%d", arg?.toString() ?: "0")
            message = message.replaceFirst("%.2f", formatFloat(arg as? Float ?: 0f, 2))
        }
        println("[App] $message")
    }

    /**
     * Simple float formatting (Kotlin/Native has no String.format).
     */
    fun formatFloat(value: Float, decimals: Int): String {
        val multiplier = when (decimals) {
            0 -> 1; 1 -> 10; 2 -> 100; 3 -> 1000; else -> 100
        }
        val rounded = (value * multiplier).toLong()
        val intPart = rounded / multiplier
        val fracPart = (rounded % multiplier).let { if (it < 0) -it else it }
        return "$intPart.${fracPart.toString().padStart(decimals, '0')}"
    }
}
