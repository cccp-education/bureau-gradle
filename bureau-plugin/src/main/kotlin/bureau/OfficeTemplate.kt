package bureau

public object OfficeTemplate {
    public const val DEFAULT_VERSION: String = "1.0"
    public const val FORMAT_VERSION: Int = 1

    private val directories: List<String> =
        listOf(
            "articles",
            "formations",
            "specs",
            "assets",
        )

    public fun metadataJson(
        version: String = DEFAULT_VERSION,
        generatedAt: String? = null,
    ): String {
        val timestampLine =
            if (generatedAt != null) {
                ",\n  \"generatedAt\": \"${escapeJson(generatedAt)}\""
            } else {
                ""
            }
        return """
            {
              "source": "bureau-gradle",
              "type": "OFFICE",
              "format": $FORMAT_VERSION,
              "version": "${escapeJson(version)}"$timestampLine,
              "model": "",
              "dependencies": []
            }
            """.trimIndent() + "\n"
    }

    public fun entries(
        version: String = DEFAULT_VERSION,
        generatedAt: String? = null,
    ): List<OfficeEntry> {
        val directoryEntries =
            directories.map { path ->
                OfficeEntry(path, OfficeEntryKind.DIRECTORY)
            }
        val keepEntries =
            directories.map { path ->
                OfficeEntry("$path/.gitkeep", OfficeEntryKind.FILE)
            }
        val fileEntries =
            listOf(
                OfficeEntry(
                    relativePath = "README.adoc",
                    kind = OfficeEntryKind.FILE,
                    content = officeReadme(),
                ),
                OfficeEntry(
                    relativePath = "metadata.json",
                    kind = OfficeEntryKind.FILE,
                    content = metadataJson(version, generatedAt),
                ),
            )
        return directoryEntries + fileEntries + keepEntries
    }

    private fun officeReadme(): String =
        """
        = office/

        Learner office (cercle 2, data pure, AsciiDoc pivot).

        * `articles/` — written articles.
        * `formations/` — training material (versioned).
        * `specs/` — specifications and plans.
        * `assets/` — images and media.
        * `metadata.json` — EPIC K pivot metadata.

        No secret belongs in this repository.
        """.trimIndent() + "\n"

    private fun escapeJson(value: String): String =
        value
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
}
