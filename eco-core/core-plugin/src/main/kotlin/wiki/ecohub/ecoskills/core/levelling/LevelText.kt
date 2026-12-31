package wiki.ecohub.ecoskills.core.levelling

import wiki.ecohub.math.toNumeral
import wiki.ecohub.modules.progression.placeholder.ProgressionPlaceholders

/**
 * This text with [levelled]'s own placeholders shown at [level]: `%ecoskills_<id>%`,
 * `%ecoskills_<id>_numeral%` and `%ecoskills_<id>_description%`, then `%level%` and its offsets.
 */
fun String.withLevelPlaceholders(levelled: Levelled, level: Int): String = ProgressionPlaceholders.inject(
    text = this.replace(oldValue = "%ecoskills_${levelled.id}_numeral%", newValue = level.toNumeral())
        .replace(oldValue = "%ecoskills_${levelled.id}_description%", newValue = levelled.description.atLevel(level))
        .replace(oldValue = "%ecoskills_${levelled.id}%", newValue = level.toString()),
    type = "level",
    value = level
)
