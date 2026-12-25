pluginManagement {
    repositories {
        val repoCatalog = rootDir.resolve("../gradle/repositories.txt").readLines()
            .map { it.substringBefore('#').trim() }
            .filter { it.contains('=') }
            .associate { it.substringBefore('=').trim() to it.substringAfter('=').trim() }
        val useChinaMirrors = providers.environmentVariable("GITHUB_ACTIONS").orNull != "true"
        if (useChinaMirrors) {
            listOf("cpf-public", "aliyun-plugins", "aliyun-public", "aliyun-google", "google", "jetbrains-cache")
                .forEach { maven(repoCatalog.getValue(it)) }
        } else {
            listOf("cpf-public", "google-maven-central", "google", "jetbrains-cache")
                .forEach { maven(repoCatalog.getValue(it)) }
            mavenCentral()
            gradlePluginPortal()
        }
    }
}

dependencyResolutionManagement {
    val upstreamCatalog = file("../gradle/libs.versions.toml")
    val upstreamVersions = upstreamCatalog.readText().substringAfter("[versions]").substringBefore("[libraries]")
    val forks = mapOf(
        "kotlin" to "-0.2.0-01",
        "composeMultiplatform" to "-0.2.0-04",
        "kotlinxCoroutines" to "-0.1.0-07",
    )
    versionCatalogs {
        create("libs") {
            from(files(upstreamCatalog))
            forks.forEach { (key, suffix) ->
                val match = Regex("(?m)^$key\\s*=\\s*\"([^\"]+)\"").find(upstreamVersions)
                    ?: error("Version not found: $key")
                version(key, match.groupValues[1] + suffix)
            }
        }
    }
    repositoriesMode.set(RepositoriesMode.PREFER_PROJECT)
    repositories {
        mavenLocal()
        val repoCatalog = rootDir.resolve("../gradle/repositories.txt").readLines()
            .map { it.substringBefore('#').trim() }
            .filter { it.contains('=') }
            .associate { it.substringBefore('=').trim() to it.substringAfter('=').trim() }
        val useChinaMirrors = providers.environmentVariable("GITHUB_ACTIONS").orNull != "true"
        val keys = if (useChinaMirrors) {
            listOf("cpf-public", "cpf-inner", "aliyun-public", "aliyun-google", "google")
        } else {
            listOf("cpf-public", "cpf-inner", "google-maven-central", "google", "maven-central")
        }
        keys.forEach { maven(repoCatalog.getValue(it)) }
    }
}

rootProject.name = "star-ui-ohos"

listOf("tokens", "compose").forEach { module ->
    include(":$module")
    project(":$module").apply {
        projectDir = file("../$module")
        buildFileName = "build-ohos.gradle.kts"
    }
}
