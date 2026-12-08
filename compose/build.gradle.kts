import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.Base64

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKotlinMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    android {
        namespace = "com.zxhhyj.ui"
        compileSdk = libs.versions.androidCompileSdk.get().toInt()
        minSdk = libs.versions.androidMinSdk.get().toInt()

        // Compose vector resources must be packaged in Android assets.
        androidResources {
            enable = true
        }

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
        withHostTest {}
    }

    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }

    sourceSets {
        commonMain.dependencies {
            api(project(":tokens"))
            api(compose.runtime)
            api(compose.foundation)
            api(compose.animation)
            api(compose.ui)
            api(compose.components.resources)
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
        jvmTest.dependencies {
            runtimeOnly(compose.desktop.currentOs)
        }
    }
}

tasks.named<Test>("jvmTest") {
    systemProperty("skiko.data.path", layout.buildDirectory.dir("test-skiko").get().asFile.absolutePath)
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.zxhhyj.ui.resources"
    generateResClass = auto
}

val wasmStartupFontSource = layout.projectDirectory.file("src/commonMain/composeResources/font/harmonyos_sans_sc_variable.ttf")
val wasmStartupFontScript = layout.buildDirectory.file("generated/wasm-startup-font/star-ui-font-startup.js")

tasks.register("generateWasmStartupFont") {
    inputs.file(wasmStartupFontSource).withPathSensitivity(PathSensitivity.NONE)
    outputs.file(wasmStartupFontScript)

    doLast {
        val font = wasmStartupFontSource.asFile
        val script = wasmStartupFontScript.get().asFile
        script.parentFile.mkdirs()
        script.bufferedWriter(Charsets.UTF_8).use { output ->
            output.appendLine(";globalThis.__starUiStartupFont = (() => {")
            output.appendLine("    const chunks = [")
            font.inputStream().use { input ->
                // Bounded base64 chunks avoid a single 27 MB string crossing the Wasm boundary.
                while (true) {
                    val chunk = input.readNBytes(48 * 1024)
                    if (chunk.isEmpty()) break
                    output.appendLine("        \"${Base64.getEncoder().encodeToString(chunk)}\",")
                }
            }
            output.appendLine("    ];")
            output.appendLine("    return () => {")
            output.appendLine("        const bytes = new Uint8Array(${font.length()});")
            output.appendLine("        let offset = 0;")
            output.appendLine("        for (const chunk of chunks) {")
            output.appendLine("            const decoded = atob(chunk);")
            output.appendLine("            for (let i = 0; i < decoded.length; i++) bytes[offset++] = decoded.charCodeAt(i);")
            output.appendLine("        }")
            output.appendLine("        if (offset !== bytes.length) throw new Error('Invalid Star UI startup font size');")
            output.appendLine("        return bytes;")
            output.appendLine("    };")
            output.appendLine("})();")
        }
    }
}
