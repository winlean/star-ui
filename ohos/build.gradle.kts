plugins {
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
}

val repoCatalog = rootDir.resolve("../gradle/repositories.txt").readLines()
    .map { it.substringBefore('#').trim() }
    .filter { it.contains('=') }
    .associate { it.substringBefore('=').trim() to it.substringAfter('=').trim() }
allprojects {
    repositories {
        mavenLocal()
        listOf("cpf-public", "cpf-inner", "aliyun-public", "aliyun-google", "google")
            .forEach { maven(repoCatalog.getValue(it)) }
    }
}

if (providers.gradleProperty("rendererBackend").get() == "skia") {
    val skikoVersion = providers.gradleProperty("ohosSkikoVersion").get()
    allprojects {
        configurations.configureEach {
            resolutionStrategy.dependencySubstitution {
                substitute(module("org.jetbrains.skiko:skiko-ohosarm64-api"))
                    .using(module("org.jetbrains.skiko:skiko-ohosarm64:$skikoVersion"))
            }
        }
    }
}
