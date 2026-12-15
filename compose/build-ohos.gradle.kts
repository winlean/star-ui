plugins {
    `maven-publish`
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

layout.buildDirectory.set(rootProject.layout.buildDirectory.dir("star-ui/${project.name}"))

kotlin {
    ohosArm64()
    sourceSets {
        // 鸿蒙没有 Shapes 制品，使用同版本的本地源码。 / No OHOS artifact: compile the matching Shapes 1.2.1 sources locally.
        commonMain { kotlin.srcDir("src/ohosShapes/kotlin") }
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
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.zxhhyj.ui.resources"
    generateResClass = auto
}
