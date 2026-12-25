import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication

plugins {
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
}

// 发布版本：-PreleaseVersion 优先；CNB 的 v* tag 流水线自动取标签值；本地构建回退 0.0.0。
val starUiVersion = providers.gradleProperty("releaseVersion").orNull
    ?: providers.environmentVariable("GITHUB_REF_NAME").orNull
        ?.takeIf { providers.environmentVariable("GITHUB_REF_TYPE").orNull == "tag" && it.startsWith("v") }
        ?.removePrefix("v")
    ?: providers.environmentVariable("CNB_BRANCH").orNull
        ?.takeIf { providers.environmentVariable("CNB_IS_TAG").orNull == "true" && it.startsWith("v") }
        ?.removePrefix("v")
    ?: "0.0.0"

val stagingRepository = providers.gradleProperty("stagingRepository").orNull?.let { rootProject.file(it) }

val publishRepoUrl = providers.gradleProperty("publishRepoUrl").orNull
    ?: "https://maven.cnb.cool/zxhhyj.com/maven/-/packages/"
val publishPassword = providers.gradleProperty("publishPassword").orNull
    ?: providers.environmentVariable("CNB_TOKEN").orNull

val repoCatalog = rootDir.resolve("../gradle/repositories.txt").readLines()
    .map { it.substringBefore('#').trim() }
    .filter { it.contains('=') }
    .associate { it.substringBefore('=').trim() to it.substringAfter('=').trim() }
val useChinaMirrors = providers.environmentVariable("GITHUB_ACTIONS").orNull != "true"
allprojects {
    group = "com.zxhhyj"
    version = starUiVersion
    repositories {
        mavenLocal()
        val keys = if (useChinaMirrors) {
            listOf("cpf-public", "cpf-inner", "aliyun-public", "aliyun-google", "google")
        } else {
            listOf("cpf-public", "cpf-inner", "google-maven-central", "google", "maven-central")
        }
        keys.forEach { maven(repoCatalog.getValue(it)) }
    }
}

subprojects {
    plugins.withId("maven-publish") {
        extensions.configure<PublishingExtension> {
            publications.withType(MavenPublication::class.java).configureEach {
                pom {
                    description.set(
                        when (project.name) {
                            "tokens" -> "Star UI design tokens for OpenHarmony (ohosArm64)."
                            "compose" -> "Star UI Compose Multiplatform components and theme for OpenHarmony (ohosArm64)."
                            else -> "Star UI OpenHarmony module."
                        }
                    )
                    url.set("https://github.com/winlean/star-ui")
                    inceptionYear.set("2025")
                    licenses {
                        license {
                            name.set("MIT License")
                            url.set("https://opensource.org/licenses/MIT")
                        }
                    }
                    developers {
                        developer {
                            id.set("zxhhyj")
                            name.set("zxhhyj")
                        }
                    }
                    scm {
                        url.set("https://github.com/winlean/star-ui")
                        connection.set("scm:git:https://github.com/winlean/star-ui.git")
                        developerConnection.set("scm:git:ssh://git@github.com/winlean/star-ui.git")
                    }
                }
            }
            repositories {
                if (stagingRepository != null) {
                    maven {
                        name = "staging"
                        url = stagingRepository.toURI()
                    }
                }
                maven {
                    name = "cnb"
                    url = uri(publishRepoUrl)
                    if (publishPassword != null && publishRepoUrl.startsWith("http")) {
                        credentials {
                            username = "cnb"
                            password = publishPassword
                        }
                    }
                }
            }
        }
    }
}

// KMP 在 afterEvaluate 里创建并命名 publication；这里统一映射为
// star-ui-<module>-ohos（根）与 star-ui-<module>-ohos-arm64（ohosArm64 目标）。
gradle.projectsEvaluated {
    listOf("tokens", "compose").forEach { moduleName ->
        val module = project(":$moduleName")
        val publishing = module.extensions.findByType(PublishingExtension::class.java) ?: return@forEach
        publishing.publications.withType(MavenPublication::class.java).forEach { publication ->
            val current = publication.artifactId
            val suffix = when {
                current == moduleName -> ""
                current.startsWith("$moduleName-") -> current.removePrefix(moduleName)
                else -> ""
            }
            val targetSuffix = when (suffix) {
                "-ohosarm64", "-ohos-arm64" -> "-arm64"
                else -> suffix
            }
            val renamed = "star-ui-$moduleName-ohos$targetSuffix"
            publication.artifactId = renamed
            publication.pom.name.set(renamed)
        }
    }
}

tasks.register("publishOhosToCnb") {
    group = "publishing"
    description = "Publishes star-ui OpenHarmony artifacts to the CNB Maven registry."
    dependsOn(
        ":tokens:publishAllPublicationsToCnbRepository",
        ":compose:publishAllPublicationsToCnbRepository",
    )
}

if (stagingRepository != null) {
    tasks.register("stageOhos") {
        group = "publishing"
        description = "Stages star-ui OpenHarmony artifacts to -PstagingRepository."
        dependsOn(
            ":tokens:publishAllPublicationsToStagingRepository",
            ":compose:publishAllPublicationsToStagingRepository",
        )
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
