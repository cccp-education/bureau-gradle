package bureau

import java.nio.file.Path

public enum class OfficeEntryKind {
    DIRECTORY,
    FILE,
}

public data class OfficeEntry(
    val relativePath: String,
    val kind: OfficeEntryKind,
    val content: String = "",
)

public enum class OfficeActionStatus {
    CREATE,
    SKIP,
    CONFLICT,
}

public data class OfficeAction(
    val entry: OfficeEntry,
    val status: OfficeActionStatus,
    val reason: String = "",
)

public data class OfficePlan(
    val root: Path,
    val actions: List<OfficeAction>,
    val dryRun: Boolean,
) {
    public val createActions: List<OfficeAction> = actions.filter { it.status == OfficeActionStatus.CREATE }
    public val skipActions: List<OfficeAction> = actions.filter { it.status == OfficeActionStatus.SKIP }
    public val conflictActions: List<OfficeAction> = actions.filter { it.status == OfficeActionStatus.CONFLICT }
}

public data class OfficeResult(
    val root: Path,
    val created: List<String>,
    val skipped: List<String>,
    val conflicts: List<String>,
    val dryRun: Boolean,
    val gitInitialized: Boolean = false,
    val gitSkipped: Boolean = false,
) {
    public val createdCount: Int = created.size
    public val skippedCount: Int = skipped.size
    public val conflictCount: Int = conflicts.size
}
