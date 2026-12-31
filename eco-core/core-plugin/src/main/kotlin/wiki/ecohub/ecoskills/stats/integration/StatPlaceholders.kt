package wiki.ecohub.ecoskills.stats.integration

import wiki.ecohub.ecoskills.core.levelling.DisplaySettings
import wiki.ecohub.ecoskills.core.levelling.levelledPlaceholders
import wiki.ecohub.ecoskills.core.placeholders.PlaceholderSource
import wiki.ecohub.ecoskills.stats.model.formatBonus
import wiki.ecohub.ecoskills.stats.service.StatLevelService
import wiki.ecohub.ecoskills.stats.service.StatService
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder

/** `%ecoskills_<stat>%` and its variants, `_base` and `_bonus`. */
class StatPlaceholders(
    private val stats: StatService,
    private val levels: StatLevelService,
    private val settings: DisplaySettings
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> = stats.getStats().flatMap { stat ->
        levelledPlaceholders(plugin, stat, { levels.level(it, stat) }) { settings.emptyPosition } + listOf(
            PlayerPlaceholder(plugin, "${stat.id}_base") { levels.base(it, stat).toNiceString() },
            PlayerPlaceholder(plugin, "${stat.id}_bonus") { formatBonus(levels.bonus(it, stat)) }
        )
    }
}
