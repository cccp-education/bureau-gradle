package bureau

import java.nio.file.Files
import java.nio.file.Path

public object OfficeGit {
    public fun init(root: Path): Boolean {
        if (Files.exists(root.resolve(".git"))) {
            return false
        }
        val process =
            ProcessBuilder("git", "init", "--quiet")
                .directory(root.toFile())
                .redirectErrorStream(true)
                .start()
        val output = process.inputStream.bufferedReader().use { it.readText() }
        val exit = process.waitFor()
        if (exit != 0) {
            throw IllegalStateException("git init failed (exit $exit): ${output.trim()}")
        }
        return true
    }
}
