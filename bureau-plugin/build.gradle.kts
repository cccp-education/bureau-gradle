plugins {
    id("com.gradle.plugin-publish") version libs.versions.plugin.publish
    id("education.cccp.build.gradle-plugin") version "0.0.27"
    id("education.cccp.build.publishing") version "0.0.27"
    id("education.cccp.build.lint") version "0.0.27"
    id("education.cccp.build.functional-test") version "0.0.27"
    id("education.cccp.build.cucumber") version "0.0.27"
}

group = "education.cccp"
version = "0.0.1"

dependencies {
    implementation(libs.kotlin.gradle.plugin)
}

// No `.feature` files yet (BUREAU-2+): keep `check` green. `configureEach` is
// safe: the `cucumber` convention registers the task in `afterEvaluate`.
tasks.withType<Test>().matching { it.name == "cucumberTest" }.configureEach {
    failOnNoDiscoveredTests = false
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
