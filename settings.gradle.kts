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
        if (!useChinaMirrors) {
            gradlePluginPortal()
            mavenCentral()
        }
        val keys = if (useChinaMirrors) {
            listOf("aliyun-plugins", "aliyun-public", "aliyun-google", "compose-dev", "jetbrains-cache", "google", "zxhhyj")
        } else {
            listOf("compose-dev", "jetbrains-cache", "google", "zxhhyj")
        }
        keys.forEach { maven(repoCatalog.getValue(it)) }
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
        }
        val keys = if (useChinaMirrors) {
            listOf("maven-central", "maven-central-apache", "zxhhyj", "compose-dev", "jetbrains-cache", "google")
        } else {
            listOf("maven-central", "google", "compose-dev", "jetbrains-cache", "zxhhyj")
        }
        keys.forEach { maven(repoCatalog.getValue(it)) }
    }
}

rootProject.name = "star-ui"

include(":tokens", ":compose")
