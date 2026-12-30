package bureau

import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.Path

public class OfficePlanner {
    public fun plan(
        root: Path,
        entries: List<OfficeEntry> = OfficeTemplate.entries(),
        dryRun: Boolean = false,
    ): OfficePlan {
        val rootAbs = root.toAbsolutePath().normalize()
        require(!Files.exists(rootAbs, LinkOption.NOFOLLOW_LINKS) || Files.isDirectory(rootAbs)) {
            "Office root exists and is not a directory: $rootAbs"
        }

        val seen = mutableSetOf<String>()
        val prepared =
            entries.map { entry ->
                val resolved = OfficePathGuard.resolveInside(rootAbs, entry.relativePath)
                val normalizedPath = rootAbs.relativize(resolved).toString()
                require(seen.add(normalizedPath)) { "Duplicate office entry: ${entry.relativePath}" }
                entry to resolved
            }

        val initialActions = prepared.map { (entry, resolved) -> classify(entry, resolved) }
        val conflictPaths =
            prepared.mapIndexedNotNull { index, (_, resolved) ->
                if (initialActions[index].status == OfficeActionStatus.CONFLICT) resolved else null
            }
        val actions =
            prepared.mapIndexed { index, (entry, resolved) ->
                val action = initialActions[index]
                if (action.status == OfficeActionStatus.CONFLICT) {
                    action
                } else {
                    val blocking =
                        conflictPaths.firstOrNull { conflictPath ->
                            conflictPath != resolved && resolved.startsWith(conflictPath)
                        }
                    if (blocking != null) {
                        OfficeAction(
                            entry,
                            OfficeActionStatus.CONFLICT,
                            "parent path is in conflict: ${rootAbs.relativize(blocking)}",
                        )
                    } else {
                        action
                    }
                }
            }
        return OfficePlan(rootAbs, actions, dryRun)
    }

    private fun classify(
        entry: OfficeEntry,
        resolved: Path,
    ): OfficeAction {
        if (!Files.exists(resolved, LinkOption.NOFOLLOW_LINKS)) {
            return OfficeAction(entry, OfficeActionStatus.CREATE)
        }
        if (Files.isSymbolicLink(resolved)) {
            return OfficeAction(entry, OfficeActionStatus.CONFLICT, "symbolic link not managed")
        }
        return when (entry.kind) {
            OfficeEntryKind.DIRECTORY ->
                if (Files.isDirectory(resolved)) {
                    OfficeAction(entry, OfficeActionStatus.SKIP)
                } else {
                    OfficeAction(entry, OfficeActionStatus.CONFLICT, "path exists and is not a directory")
                }
            OfficeEntryKind.FILE ->
                when {
                    !Files.isRegularFile(resolved) ->
                        OfficeAction(entry, OfficeActionStatus.CONFLICT, "path exists and is not a regular file")
                    readContent(resolved) == entry.content ->
                        OfficeAction(entry, OfficeActionStatus.SKIP)
                    else ->
                        OfficeAction(entry, OfficeActionStatus.CONFLICT, "existing file differs from template")
                }
        }
    }

    private fun readContent(path: Path): String? =
        try {
            Files.readString(path)
        } catch (_: Exception) {
            null
        }
}
