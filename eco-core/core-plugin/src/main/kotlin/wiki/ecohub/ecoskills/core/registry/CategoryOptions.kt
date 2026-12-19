package wiki.ecohub.ecoskills.core.registry

/**
 * The eco category settings a folder can change from their defaults, kept apart so
 * [ConfigDrivenRegistry] stays within six constructor parameters.
 */
class CategoryOptions(
    /** If the folder's configs can be shared through lrcdb. */
    val supportsSharing: Boolean = true,
    /** Runs before this folder reloads, before its old entries are cleared. */
    val onBeforeReload: () -> Unit = {}
)
