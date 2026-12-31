import build.workspace.WorkspaceCatalogCoordinates

plugins {
    id("com.gradle.plugin-publish") version libs.versions.plugin.publish
    // CNV-27 — ergonomic borough facade: gradle-plugin, publishing, quality,
    // lint, kover and hygiene composed from the conventions source tree.
    id("education.cccp.build.borough.plugin")
    id("education.cccp.build.functional-test")
    id("education.cccp.build.cucumber")
}

// CNV-HYG-3 — `bureau-plugin/` is the Gradle build directory while the git
// repository root holds `.github/` and `CHANGELOG.md`, so both guards point one
// level up. `evals` keeps its defaults (zero fixtures -> successful no-op).
hygieneConventions {
    actionsPinned {
        enabled = true
        rootDir = rootProject.projectDir.parentFile
    }
    changelog {
        enabled = true
        file = "../CHANGELOG.md"
    }
    evals {
        enabled = true
    }
}

group = "education.cccp"
version = "0.0.1"

// PINS-BOM-5 — channel-aware workspace-bom platform derived from the `ws` catalogue.
val workspaceBomPlatform: String =
    WorkspaceCatalogCoordinates.workspaceBomNotation(
        providers.gradleProperty("channel").getOrElse("central"),
        ws.versions.workspace.bom
            .get(),
    )

dependencies {
    compileOnly(platform(workspaceBomPlatform))
    testImplementation(platform(workspaceBomPlatform))

    implementation(libs.kotlin.gradle.plugin)
}

gradlePlugin {
    website.set("https://github.com/cccp-education/bureau-gradle")
    vcsUrl.set("https://github.com/cccp-education/bureau-gradle.git")
    plugins {
        register("bureau") {
            id = "education.cccp.bureau"
            displayName = "Bureau Gradle Plugin"
            description = "Learner entry point CLI/Docker for education.cccp ecosystem — create office, create items via OSS tools, consume purchased training"
            implementationClass = "bureau.BureauPlugin"
            tags = listOf("cccp", "bureau", "office", "learner", "education")
        }
    }
}

publishingConventions {
    pomName = gradlePlugin.plugins.getByName("bureau").displayName
    pomDescription = gradlePlugin.plugins.getByName("bureau").description
    developerEmail = "cccp.edu@gmail.com"
}
