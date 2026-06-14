plugins {
    kotlin("multiplatform") version "2.0.21"
}

repositories {
    maven { url = uri("https://mirrors.cloud.tencent.com/nexus/repository/maven-public/") }
    mavenCentral()
}

val precompiledDir = file("precompiled").absolutePath
val sampleShaderPath = file("assets/shaders/sample").absolutePath
val frameworkShaderPath = file("assets/shaders/framework").absolutePath
val resourcesPath = file("assets/Resources").absolutePath

val isMacOS = System.getProperty("os.name").lowercase().contains("mac")
val isWindows = System.getProperty("os.name").lowercase().contains("windows")
val platformDir = if (isWindows) "win" else "mac"

// Generate platform-specific .def files from templates
fun generateDef(templateName: String, outputName: String) {
    val template = file("src/nativeMain/cinterop/$templateName").readText()
    val output = template
        .replace("\${PRECOMPILED}", "precompiled/$platformDir")
        .replace("\${GL_HEADER}", if (isWindows) "GL/kn_gl_mingw.h" else "GL/kn_gl.h")
        .replace("\${CSM_TARGET}", if (isWindows) "-DCSM_TARGET_WIN_GL" else "-DCSM_TARGET_MAC_GL")
        .replace("\${PLATFORM_FLAGS}", if (isWindows) {
            "-lopengl32 -lgdi32 -luser32 -lkernel32 -lshell32"
        } else {
            "-framework OpenGL -framework Cocoa -framework IOKit -framework CoreVideo"
        })
    file("src/nativeMain/cinterop/$outputName").writeText(output)
}

generateDef("glfw.def.template", "glfw.def")
generateDef("opengl.def.template", "opengl.def")
generateDef("cubism_core.def.template", "cubism_core.def")
generateDef("live2d.def.template", "live2d.def")

kotlin {
    if (isMacOS) {
        macosArm64("nativeMac") {
            compilations.getByName("main") {
                cinterops {
                    val glfw by creating { definitionFile = file("src/nativeMain/cinterop/glfw.def") }
                    val opengl by creating { definitionFile = file("src/nativeMain/cinterop/opengl.def") }
                    val cubism_core by creating { definitionFile = file("src/nativeMain/cinterop/cubism_core.def") }
                    val live2d by creating { definitionFile = file("src/nativeMain/cinterop/live2d.def") }
                }
            }
            binaries {
                executable {
                    entryPoint = "main"
                    baseName = "Live2DCubismDemo"
                    runTask?.workingDir = file("build/bin/nativeMac/debugExecutable")
                    linkerOpts += listOf(
                        "-L$precompiledDir/mac/lib",
                        "-llive2d_wrapper", "-lFramework", "-lGLEW", "-lglfw3",
                        "-lLive2DCubismCore", "-lc++",
                        "-framework", "OpenGL", "-framework", "Cocoa",
                        "-framework", "IOKit", "-framework", "CoreVideo",
                    )
                }
            }
        }
    }

    if (isWindows) {
        mingwX64("nativeWin") {
            compilations.getByName("main") {
                cinterops {
                    val glfw by creating { definitionFile = file("src/nativeMain/cinterop/glfw.def") }
                    val opengl by creating { definitionFile = file("src/nativeMain/cinterop/opengl.def") }
                    val cubism_core by creating { definitionFile = file("src/nativeMain/cinterop/cubism_core.def") }
                    val live2d by creating { definitionFile = file("src/nativeMain/cinterop/live2d.def") }
                }
            }
            binaries {
                executable {
                    entryPoint = "main"
                    baseName = "Live2DCubismDemo"
                    runTask?.workingDir = file("build/bin/nativeWin/debugExecutable")
                    linkerOpts += listOf(
                        "-L$precompiledDir/win/lib",
                        "-llive2d_wrapper", "-lFramework", "-lGLEW", "-lglfw3",
                        "-lLive2DCubismCore",
                        "-lopengl32", "-lgdi32", "-luser32", "-lkernel32", "-lshell32",
                        "-static-libgcc", "-static-libstdc++",
                        "-Wl,--allow-multiple-definition",
                    )
                }
            }
        }
    }

    @OptIn(org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi::class)
    applyDefaultHierarchyTemplate()

    sourceSets {
        val nativeMain by getting {
            kotlin.srcDir("src/nativeMain/kotlin")
        }
    }
}

afterEvaluate {
    tasks.forEach { task ->
        if (task.name.startsWith("linkDebugExecutable") && task.name.endsWith("NativeWin")) {
            task.doLast {
                val dest = file("build/bin/nativeWin/debugExecutable")
                copyResources(dest)
                copyFile("$precompiledDir/win/lib/Live2DCubismCore.dll", dest)
                val mingwBin = File("C:\\mingw64\\bin")
                listOf("libgcc_s_seh-1.dll", "libstdc++-6.dll", "libmcfgthread-2.dll").forEach { dll ->
                    val src = File(mingwBin, dll)
                    if (src.exists()) src.copyTo(File(dest, dll), overwrite = true)
                }
            }
        }
        if (task.name.startsWith("linkDebugExecutable") && task.name.endsWith("NativeMac")) {
            task.doLast {
                val dest = file("build/bin/nativeMac/debugExecutable")
                copyResources(dest)
            }
        }
    }
}

fun copyResources(dest: File) {
    ant.withGroovyBuilder {
        "copy"("todir" to "$dest/Resources") { "fileset"("dir" to resourcesPath) }
        "copy"("todir" to "$dest/SampleShaders") { "fileset"("dir" to sampleShaderPath) }
        "copy"("todir" to "$dest/FrameworkShaders") { "fileset"("dir" to frameworkShaderPath) }
    }
    logger.lifecycle("Resources copied to $dest")
}

fun copyFile(src: String, destDir: File) {
    val f = File(src)
    if (f.exists()) f.copyTo(File(destDir, f.name), overwrite = true)
}
