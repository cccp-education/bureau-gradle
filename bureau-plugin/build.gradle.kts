plugins {
    id("com.gradle.plugin-publish") version libs.versions.plugin.publish
    id("education.cccp.build.gradle-plugin")
    id("education.cccp.build.publishing")
    id("education.cccp.build.lint")
    id("education.cccp.build.functional-test")
    id("education.cccp.build.cucumber")
    id("education.cccp.build.quality")
    // CNV-HYG-3 — engineering hygiene convention resolved from the conventions
    // source tree (see `settings.gradle.kts` source substitution).
    id("education.cccp.build.hygiene")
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

dependencies {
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
