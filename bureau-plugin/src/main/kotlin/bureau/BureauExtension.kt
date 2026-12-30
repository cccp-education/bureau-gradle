package bureau

import org.gradle.api.provider.Property

/**
 * Configuration for the Bureau plugin.
 */
public interface BureauExtension {
    public val officeDir: Property<String>
    public val dryRun: Property<Boolean>
    public val initGit: Property<Boolean>
}
