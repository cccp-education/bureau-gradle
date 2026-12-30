package bureau

import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CreateOfficeTest {
    @Test
    fun `createOffice scaffolds full structure and initializes git`(
        @TempDir projectDir: Path,
    ) {
        val office = projectDir.resolve("office")
        val root = OfficePathGuard.resolveOfficeRoot(projectDir, "office")

        val result = OfficeScaffolder.scaffold(root)

        assertEquals(office.toAbsolutePath().normalize(), result.root)
        assertTrue(result.dryRun.not())
        assertTrue(result.gitInitialized)
        assertFalse(result.gitSkipped)
        assertTrue(Files.isDirectory(office.resolve("articles")))
        assertTrue(Files.isDirectory(office.resolve("formations")))
        assertTrue(Files.isDirectory(office.resolve("specs")))
        assertTrue(Files.isDirectory(office.resolve("assets")))
        assertTrue(Files.isRegularFile(office.resolve("README.adoc")))
        assertTrue(Files.isRegularFile(office.resolve("metadata.json")))
        assertTrue(Files.isDirectory(office.resolve(".git")))
        assertContains(result.created, "metadata.json")
    }

    @Test
    fun `createOffice is idempotent and non destructive`(
        @TempDir projectDir: Path,
    ) {
        val root = OfficePathGuard.resolveOfficeRoot(projectDir, "office")
        val first = OfficeScaffolder.scaffold(root)
        val metadataBefore = Files.readString(root.resolve("metadata.json"))

        val second = OfficeScaffolder.scaffold(root)

        assertEquals(emptyList(), second.created)
        assertContains(second.skipped, "articles")
        assertContains(second.skipped, "metadata.json")
        assertEquals(emptyList(), second.conflicts)
        assertFalse(second.gitInitialized)
        assertTrue(second.gitSkipped)
        assertEquals(metadataBefore, Files.readString(root.resolve("metadata.json")))
        assertEquals(first.createdCount, first.created.size)
    }

    @Test
    fun `createOffice dry run plans without touching the filesystem`(
        @TempDir projectDir: Path,
    ) {
        val office = projectDir.resolve("office")

        val result = OfficeScaffolder.scaffold(office, dryRun = true)

        assertTrue(result.dryRun)
        assertFalse(Files.exists(office))
        assertFalse(result.gitInitialized)
        assertContains(result.created, "metadata.json")
        assertContains(result.created, "articles")
    }

    @Test
    fun `createOffice refuses office paths outside project root and entry traversal`(
        @TempDir projectDir: Path,
    ) {
        assertFailsWith<IllegalArgumentException> {
            OfficePathGuard.resolveOfficeRoot(projectDir, "../outside")
        }
        assertFailsWith<IllegalArgumentException> {
            OfficePathGuard.resolveOfficeRoot(projectDir, "  ")
        }
        val office = projectDir.resolve("office")
        assertFailsWith<IllegalArgumentException> {
            OfficePathGuard.resolveInside(office, "../escape.txt")
        }
        assertFailsWith<IllegalArgumentException> {
            OfficePathGuard.resolveInside(office, "/absolute.txt")
        }
    }

    @Test
    fun `createOffice reports conflict without overwriting existing content`(
        @TempDir projectDir: Path,
    ) {
        val root = OfficePathGuard.resolveOfficeRoot(projectDir, "office")
        Files.createDirectories(root)
        val custom = "{\"custom\": true}\n"
        Files.writeString(root.resolve("metadata.json"), custom)

        val result = OfficeScaffolder.scaffold(root, initGit = false)

        assertContains(result.conflicts, "metadata.json")
        assertEquals(custom, Files.readString(root.resolve("metadata.json")))
    }

    @Test
    fun `metadata json is deterministic and follows the EPIC K pivot`(
        @TempDir projectDir: Path,
    ) {
        val root = OfficePathGuard.resolveOfficeRoot(projectDir, "office")
        val result = OfficeScaffolder.scaffold(root, initGit = false)
        assertTrue(result.dryRun.not())

        val metadata = Files.readString(root.resolve("metadata.json"))
        assertEquals(OfficeTemplate.metadataJson(), metadata)
        assertEquals(metadata, OfficeTemplate.metadataJson())
        assertContains(metadata, "\"source\": \"bureau-gradle\"")
        assertContains(metadata, "\"type\": \"OFFICE\"")
        assertContains(metadata, "\"format\": 1")
        assertContains(metadata, "\"version\": \"1.0\"")
        assertContains(metadata, "\"dependencies\": []")
        assertFalse(metadata.contains("generatedAt"))
        assertContains(
            OfficeTemplate.metadataJson(generatedAt = "2026-12-31T00:00:00Z"),
            "\"generatedAt\": \"2026-12-31T00:00:00Z\"",
        )
    }
}
