package bureau

import java.nio.file.Files
import java.nio.file.Path

public class OfficeApplier {
    public fun apply(plan: OfficePlan): OfficeResult {
        if (plan.dryRun) {
            return OfficeResult(
                root = plan.root,
                created = plan.createActions.map { it.entry.relativePath },
                skipped = plan.skipActions.map { it.entry.relativePath },
                conflicts = plan.conflictActions.map { it.entry.relativePath },
                dryRun = true,
            )
        }

        val created = mutableListOf<String>()
        val skipped = mutableListOf<String>()
        val conflicts = mutableListOf<String>()

        for (action in plan.actions) {
            when (action.status) {
                OfficeActionStatus.CREATE -> {
                    create(plan.root, action.entry)
                    created += action.entry.relativePath
                }
                OfficeActionStatus.SKIP -> skipped += action.entry.relativePath
                OfficeActionStatus.CONFLICT -> conflicts += action.entry.relativePath
            }
        }

        return OfficeResult(
            root = plan.root,
            created = created,
            skipped = skipped,
            conflicts = conflicts,
            dryRun = false,
        )
    }

    private fun create(
        root: Path,
        entry: OfficeEntry,
    ) {
        val resolved = OfficePathGuard.resolveInside(root, entry.relativePath)
        when (entry.kind) {
            OfficeEntryKind.DIRECTORY -> Files.createDirectories(resolved)
            OfficeEntryKind.FILE -> {
                resolved.parent?.let { parent -> Files.createDirectories(parent) }
                if (!Files.exists(resolved)) {
                    Files.writeString(resolved, entry.content)
                }
            }
        }
    }
}

public object OfficeScaffolder {
    public fun scaffold(
        root: Path,
        dryRun: Boolean = false,
        initGit: Boolean = true,
        entries: List<OfficeEntry> = OfficeTemplate.entries(),
        gitInitializer: (Path) -> Boolean = { path -> OfficeGit.init(path) },
    ): OfficeResult {
        val plan = OfficePlanner().plan(root, entries, dryRun)
        val applied = OfficeApplier().apply(plan)
        if (dryRun || !initGit) {
            return applied
        }
        val initialized = gitInitializer(applied.root)
        val gitSkipped = !initialized && Files.exists(applied.root.resolve(".git"))
        return applied.copy(gitInitialized = initialized, gitSkipped = gitSkipped)
    }
}
