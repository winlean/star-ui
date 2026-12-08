import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidKotlinMultiplatformLibrary)
}

kotlin {
    // Compose 侧要按 Android 变体消费本模块，所以 android target 从一开始就声明。
    android {
        namespace = "com.zxhhyj.starui.tokens"
        compileSdk = libs.versions.androidCompileSdk.get().toInt()
        minSdk = libs.versions.androidMinSdk.get().toInt()

        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    // jvm 仅用于导出任务运行渲染器，不给消费方使用。
    jvm {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    // admin 是 Compose wasmJs 应用，token 也要能编到 wasm。
    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        browser()
    }

    sourceSets {
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}

val generatedWebDir = layout.projectDirectory.dir("../web/src/generated")
val sharedFontResources = layout.projectDirectory.dir("../compose/src/commonMain/composeResources")

tasks.register<JavaExec>("exportWeb") {
    group = "export"
    description = "把设计令牌渲染成 web 制品（CSS / Tailwind theme / TS / JSON）。"

    val compilation = kotlin.jvm().compilations.getByName("main")
    dependsOn(compilation.compileTaskProvider)

    classpath = compilation.output.allOutputs + files(compilation.runtimeDependencyFiles)
    mainClass.set("com.zxhhyj.starui.tokens.export.TokenExportKt")
    args(generatedWebDir.asFile.absolutePath, sharedFontResources.asFile.absolutePath)
}
