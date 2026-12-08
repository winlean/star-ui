plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

layout.buildDirectory.set(rootProject.layout.buildDirectory.dir("star-ui/${project.name}"))

kotlin {
    ohosArm64()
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
    }
}

compose.resources {
    publicResClass = true
    packageOfResClass = "com.zxhhyj.ui.resources"
    generateResClass = auto
}
