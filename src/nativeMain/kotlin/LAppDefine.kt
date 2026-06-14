@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

import kotlinx.cinterop.*

/**
 * Application constants (matching LAppDefine in C++/Java versions).
 */
object LAppDefine {
    // View
    const val ViewScale = 1.0f
    const val ViewMaxScale = 2.0f
    const val ViewMinScale = 0.8f

    const val ViewLogicalLeft = -1.0f
    const val ViewLogicalRight = 1.0f
    const val ViewLogicalBottom = -1.0f
    const val ViewLogicalTop = 1.0f

    const val ViewLogicalMaxLeft = -2.0f
    const val ViewLogicalMaxRight = 2.0f
    const val ViewLogicalMaxBottom = -2.0f
    const val ViewLogicalMaxTop = 2.0f

    // Resource paths (relative to working directory)
    const val ResourcesPath = "Resources/"
    const val BackImageName = "back_class_normal.png"
    const val GearImageName = "icon_gear.png"
    const val PowerImageName = "close.png"

    // Shader paths
    const val ShaderPath = "SampleShaders/"
    const val VertShaderName = "VertSprite.vert"
    const val FragShaderName = "FragSprite.frag"

    // Motion groups
    const val MotionGroupIdle = "Idle"
    const val MotionGroupTapBody = "TapBody"

    // Hit areas
    const val HitAreaNameHead = "Head"
    const val HitAreaNameBody = "Body"

    // Priority
    const val PriorityNone = 0
    const val PriorityIdle = 1
    const val PriorityNormal = 2
    const val PriorityForce = 3

    // Debug
    const val DebugLogEnable = true
    const val DebugTouchLogEnable = false

    // Render target
    const val RenderTargetWidth = 1900
    const val RenderTargetHeight = 1000
}
