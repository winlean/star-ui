plugins {
    `maven-publish`
    alias(libs.plugins.kotlinMultiplatform)
}

layout.buildDirectory.set(rootProject.layout.buildDirectory.dir("star-ui/${project.name}"))

kotlin {
    ohosArm64()
    sourceSets {
        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}
