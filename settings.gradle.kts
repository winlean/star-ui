// Star UI —— 设计令牌与多端实现。
// 仓库地址统一维护在 gradle/repositories.txt，这里只列 key，顺序即查找优先级。
//
pluginManagement {
    repositories {
        val repoCatalog = rootDir.resolve("gradle/repositories.txt").readLines()
            .map { it.substringBefore('#').trim() }
            .filter { it.contains('=') }
            .associate { it.substringBefore('=').trim() to it.substringAfter('=').trim() }
        val useChinaMirrors = providers.environmentVariable("GITHUB_ACTIONS").orNull != "true"
        if (useChinaMirrors) {
            listOf("aliyun-plugins", "aliyun-public", "aliyun-google", "compose-dev", "jetbrains-cache", "google", "winlean-level-raw", "winlean-level", "zxhhyj")
                .forEach { maven(repoCatalog.getValue(it)) }
        } else {
            google {
                mavenContent {
                    includeGroupAndSubgroups("androidx")
                    includeGroupAndSubgroups("com.android")
                    includeGroupAndSubgroups("com.google")
                }
            }
            listOf("google-maven-central", "compose-dev", "jetbrains-cache", "winlean-level-raw", "winlean-level", "zxhhyj")
                .forEach { maven(repoCatalog.getValue(it)) }
            mavenCentral()
            gradlePluginPortal()
        }
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_PROJECT)
    repositories {
        val repoCatalog = rootDir.resolve("gradle/repositories.txt").readLines()
            .map { it.substringBefore('#').trim() }
            .filter { it.contains('=') }
            .associate { it.substringBefore('=').trim() to it.substringAfter('=').trim() }
        val useChinaMirrors = providers.environmentVariable("GITHUB_ACTIONS").orNull != "true"
        if (useChinaMirrors) {
            // Mirror only desktop artifacts; Aliyun's Native/Wasm KLIB coverage is incomplete.
            maven(repoCatalog.getValue("aliyun-public")) {
                content {
                    includeModuleByRegex("org\\.jetbrains\\.(compose\\..*|androidx\\..*)", ".*-desktop")
                    includeModuleByRegex("org\\.jetbrains\\.compose\\.desktop", "desktop.*")
                    includeModuleByRegex("org\\.jetbrains\\.skiko", "skiko-awt.*")
                    includeModule("org.jetbrains.kotlinx", "atomicfu-jvm")
                    includeModule("org.jetbrains.runtime", "jbr-api")
                }
            }
            maven(repoCatalog.getValue("aliyun-google")) {
                content {
                    includeModuleByRegex("androidx\\..*", ".*-desktop")
                    includeModule("androidx.compose.runtime", "runtime-annotation-jvm")
                }
            }
            listOf("maven-central", "maven-central-apache", "winlean-level-raw", "winlean-level", "zxhhyj", "compose-dev", "jetbrains-cache", "google")
                .forEach { maven(repoCatalog.getValue(it)) }
        } else {
            google {
                mavenContent {
                    includeGroupAndSubgroups("androidx")
                    includeGroupAndSubgroups("com.android")
                    includeGroupAndSubgroups("com.google")
                }
            }
            listOf("google-maven-central", "maven-central", "compose-dev", "jetbrains-cache", "winlean-level-raw", "winlean-level", "zxhhyj")
                .forEach { maven(repoCatalog.getValue(it)) }
        }
    }
}

rootProject.name = "star-ui"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":tokens", ":compose")