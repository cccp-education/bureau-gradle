package bureau

import java.io.IOException
import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.Path

public object OfficePathGuard {
    public fun resolveOfficeRoot(
        projectDir: Path,
        configured: String,
    ): Path {
        require(configured.isNotBlank()) { "Office directory must not be blank" }
        val candidate = Path.of(configured)
        val projectAbs = projectDir.toAbsolutePath().normalize()
        val resolved =
            if (candidate.isAbsolute) {
                candidate.normalize()
            } else {
                projectAbs.resolve(candidate).normalize()
            }
        require(resolved.startsWith(projectAbs)) {
            "Office directory escapes project root: $configured"
        }
        if (Files.exists(projectAbs)) {
            val projectReal = projectAbs.toRealPath()
            var ancestor: Path? = resolved
            while (ancestor != null && !Files.exists(ancestor, LinkOption.NOFOLLOW_LINKS)) {
                ancestor = ancestor.parent
            }
            val existing = ancestor
            if (existing != null) {
                val ancestorReal =
                    try {
                        existing.toRealPath()
                    } catch (_: IOException) {
                        existing
                    }
                require(ancestorReal.startsWith(projectReal)) {
                    "Office directory escapes project root through a symlink: $configured"
                }
            }
        }
        return resolved
    }

    public fun resolveInside(
        root: Path,
        relativePath: String,
    ): Path {
        require(relativePath.isNotBlank()) { "Office path must not be blank" }
        val candidate = Path.of(relativePath)
        require(!candidate.isAbsolute) { "Office path must be relative: $relativePath" }
        require(candidate.none { segment -> segment.toString() == ".." }) {
            "Office path must not contain traversal: $relativePath"
        }

        val rootAbs = root.toAbsolutePath().normalize()
        val resolved = rootAbs.resolve(candidate).normalize()
        require(resolved.startsWith(rootAbs)) {
            "Office path escapes office root: $relativePath"
        }

        if (Files.exists(rootAbs)) {
            val rootReal = rootAbs.toRealPath()
            var ancestor: Path? = resolved
            while (ancestor != null && !Files.exists(ancestor, LinkOption.NOFOLLOW_LINKS)) {
                ancestor = ancestor.parent
            }
            val existing = ancestor
            if (existing != null) {
                val ancestorReal =
                    try {
                        existing.toRealPath()
                    } catch (_: IOException) {
                        existing
                    }
                require(ancestorReal.startsWith(rootReal)) {
                    "Office path escapes office root through a symlink: $relativePath"
                }
            }
        }

        return resolved
    }
}
