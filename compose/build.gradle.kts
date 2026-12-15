import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    `maven-publish`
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

    applyDefaultHierarchyTemplate()
    sourceSets {
        commonMain.dependencies {
            api(project(":tokens"))
            api("io.github.kyant0:shapes:1.2.1")
            api(compose.runtime)
            api(compose.foundation)
            api(compose.animation)
            api(compose.ui)
            api(compose.components.resources)
            implementation(libs.kotlinx.coroutines.core)
        }
        // 此模块也由其他版本目录的宿主直接构建。 / Hosts with separate version catalogs also build this module directly.
        val backdropMain = create("backdropMain") {
            dependsOn(commonMain.get())
            dependencies { implementation("io.github.kyant0:backdrop:2.0.1") }
        }
        androidMain { dependsOn(backdropMain) }
        jvmMain { dependsOn(backdropMain) }
        wasmJsMain { dependsOn(backdropMain) }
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
