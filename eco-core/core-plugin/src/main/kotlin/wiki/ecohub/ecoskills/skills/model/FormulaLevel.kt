package wiki.ecohub.ecoskills.skills.model

/**
 * The `%level%` an `xp-formula` is worked out with to reach [level]: one below it, except that
 * reaching levels 1 and 2 both use 1. Every server's formula is written against this offset.
 */
fun formulaLevelFor(level: Int): Int = if (level - 1 == 0) 1 else level - 1
