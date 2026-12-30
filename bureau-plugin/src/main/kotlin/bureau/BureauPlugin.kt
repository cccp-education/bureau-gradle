package bureau

import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Bureau Gradle Plugin — learner entry point for the education.ccp ecosystem.
 *
 * Surnom borough: Saint-Denis (93, France).
 *
 * Three roles:
 *  - createOffice   — scaffold the learner office/ structure (AsciiDoc pivot, git repo)
 *  - pullMaterial    — pull versionned training material (MaterialUpdateContract, git pull)
 *  - bureauInfo      — list available OSS tools (capsule, slider, document, plantuml, bakery, ...)
 *
 * Diagnostics (verifyBoroughs, inferMetadata, validateApiSchema, info, BoroughDef)
 * are secondary tasks inherited from the pilot plugin extraction.
 *
 * This is the OSS edition. The private edition (workspace-gradle)
 * implements FormationRuntimePort (LocalAdapter + CloudAdapter) for edster.cloud.
 */
public class BureauPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val extension = project.extensions.create("bureau", BureauExtension::class.java)
        extension.officeDir.convention(
            project.providers.gradleProperty("bureauOfficeDir").orElse("office"),
        )
        extension.dryRun.convention(
            project.providers
                .gradleProperty("bureauDryRun")
                .map { value -> value.toBooleanStrictOrNull() ?: false }
                .orElse(false),
        )
        extension.initGit.convention(
            project.providers
                .gradleProperty("bureauInitGit")
                .map { value -> value.toBooleanStrictOrNull() ?: true }
                .orElse(true),
        )

        project.tasks.register("createOffice", CreateOfficeTask::class.java) { task ->
            task.description = "Scaffolds the learner office/ directory: articles, formations, specs, assets, metadata.json and git repo"
            task.group = "bureau"
            task.officeDir.set(extension.officeDir)
            task.projectDirPath.set(project.layout.projectDirectory.asFile.absolutePath)
            task.dryRun.set(extension.dryRun)
            task.initGit.set(extension.initGit)
        }
    }
}
