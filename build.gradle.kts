import com.zxhhyj.level.rules.coroutines.NoGlobalScopeRule
import com.zxhhyj.level.rules.coroutines.NoSwallowCancellationRule
import com.zxhhyj.level.rules.coroutines.NonCancellableCleanupRule
import com.zxhhyj.level.rules.safety.NoCatchThrowableRule
import com.zxhhyj.level.rules.safety.NoDivByZeroRule
import com.zxhhyj.level.rules.safety.RequireAndCheckRule
import com.zxhhyj.level.gradle.LevelExtension
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication

plugins {
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.androidKotlinMultiplatformLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.level) apply false
}

subprojects {
    plugins.withId("org.jetbrains.kotlin.multiplatform") {
        apply(plugin = "com.zxhhyj.level")
        dependencies {
            add("levelImplementation", libs.level.rule.noSwallowCancellation)
            add("levelImplementation", libs.level.rule.noGlobalScope)
            add("levelImplementation", libs.level.rule.nonCancellableCleanup)
            add("levelImplementation", libs.level.rule.noCatchThrowable)
            add("levelImplementation", libs.level.rule.noDivByZero)
            add("levelImplementation", libs.level.rule.requireAndCheck)
        }

        extensions.configure<LevelExtension>("level") {
            rules {
                enable(NoSwallowCancellationRule.noSwallowCancellation)
                enable(NoGlobalScopeRule.noGlobalScope)
                enable(NonCancellableCleanupRule.nonCancellableCleanup)
                enable(NoCatchThrowableRule.noCatchThrowable)
                enable(NoDivByZeroRule.noDivByZero)
                enable(RequireAndCheckRule.requireAndCheck)
            }
        }
    }
}

// 发布版本：优先 -PreleaseVersion；CNB 的 v* tag 流水线自动取标签值；本地构建回退 0.0.0。
// Release version: -PreleaseVersion first, then the CNB v* tag, then 0.0.0 for local builds.
val starUiVersion = providers.gradleProperty("releaseVersion").orNull
    ?: providers.environmentVariable("GITHUB_REF_NAME").orNull
        ?.takeIf { providers.environmentVariable("GITHUB_REF_TYPE").orNull == "tag" && it.startsWith("v") }
        ?.removePrefix("v")
    ?: providers.environmentVariable("CNB_BRANCH").orNull
        ?.takeIf { providers.environmentVariable("CNB_IS_TAG").orNull == "true" && it.startsWith("v") }
        ?.removePrefix("v")
    ?: "0.0.0"

// 只有这两个模块对外发布；web/ 与 site/ 走 npm，不在此列。
// Only these two modules are published; web/ and site/ ship through npm.
val publishableModules = setOf("tokens", "compose")
val stagingRepository = providers.gradleProperty("stagingRepository").orNull?.let { rootProject.file(it) }

allprojects {
    group = "com.zxhhyj"
    version = starUiVersion
}

configure(subprojects.filter { it.name in publishableModules }) {
    plugins.withId("maven-publish") {
        extensions.configure<PublishingExtension> {
            publications.withType(MavenPublication::class.java).configureEach {
                pom {
                    description.set(
                        when (project.name) {
                            "tokens" -> "Star UI design tokens for Compose Multiplatform, Android, JVM and Web."
                            "compose" -> "Star UI Compose Multiplatform components and theme."
                            else -> "Star UI module."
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
                    url = uri(
                        providers.gradleProperty("publishRepoUrl").orNull
                            ?: "https://maven.cnb.cool/zxhhyj.com/maven/-/packages/"
                    )
                    val secret = providers.gradleProperty("publishPassword").orNull
                        ?: providers.environmentVariable("CNB_TOKEN").orNull
                    if (secret != null) {
                        credentials {
                            username = providers.gradleProperty("publishUsername").orNull ?: "cnb"
                            password = secret
                        }
                    }
                }
            }
        }
    }
}

// KMP 在 afterEvaluate 里才写入各目标的默认 artifactId（compose-android 这类过于通用的名字），
// 所以等所有项目评估完再统一加上 star-ui- 前缀，保证根模块与各平台目标坐标一致。
// KMP assigns default target artifactIds during afterEvaluate; rename after all projects are
// evaluated so root and platform publications keep one consistent star-ui-* coordinate scheme.
gradle.projectsEvaluated {
    publishableModules.forEach { moduleName ->
        val module = project(":$moduleName")
        val publishing = module.extensions.findByType(PublishingExtension::class.java) ?: return@forEach
        publishing.publications.withType(MavenPublication::class.java).configureEach {
            val current = artifactId
            val published = if (current.startsWith("star-ui-")) {
                current
            } else {
                when {
                    current == moduleName || current.startsWith("$moduleName-") -> "star-ui-$current"
                    else -> current
                }
            }
            if (published != current) artifactId = published
            pom.name.set(published)
        }
    }
}

tasks.register("publishAllToCnb") {
    group = "publishing"
    description = "Publishes tokens and compose to the CNB Maven registry."
    dependsOn(
        ":tokens:publishAllPublicationsToCnbRepository",
        ":compose:publishAllPublicationsToCnbRepository",
    )
}

if (stagingRepository != null) {
    tasks.register("stageReleaseArtifacts") {
        group = "publishing"
        description = "Stages tokens and compose publications to -PstagingRepository."
        dependsOn(
            ":tokens:publishAllPublicationsToStagingRepository",
            ":compose:publishAllPublicationsToStagingRepository",
        )
    }
}