package bureau

import org.gradle.api.DefaultTask
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.UntrackedTask
import org.gradle.api.tasks.options.Option
import java.nio.file.Path

@UntrackedTask(because = "Scaffolds the learner office directory inside the project")
public abstract class CreateOfficeTask : DefaultTask() {
    @get:Input
    @get:Option(option = "office-dir", description = "Target office directory (relative to the project or inside it)")
    public abstract val officeDir: Property<String>

    @get:Internal
    public abstract val projectDirPath: Property<String>

    @get:Input
    @get:Option(option = "dry-run", description = "Compute the office plan without writing anything")
    public abstract val dryRun: Property<Boolean>

    @get:Input
    @get:Option(option = "init-git", description = "Initialize a git repository in the office directory")
    public abstract val initGit: Property<Boolean>

    @TaskAction
    public fun createOffice() {
        val root =
            OfficePathGuard.resolveOfficeRoot(
                Path.of(projectDirPath.get()),
                officeDir.get(),
            )
        val result =
            OfficeScaffolder.scaffold(
                root = root,
                dryRun = dryRun.get(),
                initGit = initGit.get(),
            )
        val mode = if (result.dryRun) " (dry-run)" else ""
        logger.lifecycle("Office scaffold$mode at ${result.root}")
        logger.lifecycle("  created : ${result.createdCount}")
        logger.lifecycle("  skipped : ${result.skippedCount}")
        if (result.gitInitialized) {
            logger.lifecycle("  git     : initialized")
        } else if (result.gitSkipped) {
            logger.lifecycle("  git     : already initialized (kept)")
        }
        if (result.conflicts.isNotEmpty()) {
            logger.warn("  conflicts (not overwritten): ${result.conflicts.joinToString()}")
        }
        if (result.dryRun && result.created.isNotEmpty()) {
            logger.lifecycle("  would create : ${result.created.joinToString()}")
        }
    }
}
