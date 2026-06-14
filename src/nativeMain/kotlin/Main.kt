@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

import kotlinx.cinterop.*

fun main() {
    println("Live2D OpenGL Demo (Kotlin/Native)")

    val delegate = LAppDelegate.getInstance()
    if (!delegate.initialize()) {
        println("ERROR: LAppDelegate initialization failed")
        return
    }

    delegate.run()
}
