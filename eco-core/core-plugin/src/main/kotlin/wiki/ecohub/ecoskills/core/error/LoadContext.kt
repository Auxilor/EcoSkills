package wiki.ecohub.ecoskills.core.error

import wiki.ecohub.config.ConfigViolation
import wiki.ecohub.config.ViolationContext

/**
 * Handed to a loader for one config file. Every rejected value goes through here:
 * skipping without reporting is not permitted, because a typo that silently
 * deletes behaviour is indistinguishable from working config.
 */
class LoadContext(
    /**
     * Exposed so loaders can hand it to libreforge's own compilers.
     *
     * Constructing a fresh one instead would report violations against the wrong
     * file, which is worse than not reporting them at all.
     */
    val violationContext: ViolationContext,
    private val report: LoadReport
) {
    /** Reports a problem with [param] and counts it towards the startup summary. */
    fun violation(param: String, message: String) {
        report.recordViolation()
        if (!report.quiet) {
            violationContext.log(ConfigViolation(param, message))
        }
    }

    /**
     * Reports an unresolvable id, listing what would have worked.
     *
     * @return null, so callers can `return context.unknown(...)`.
     */
    fun <T> unknown(param: String, value: String, known: Collection<String>): T? {
        val alternatives = known.sorted().joinToString(", ")
        violation(param, "'$value' not found - known: [$alternatives]")
        return null
    }
}
