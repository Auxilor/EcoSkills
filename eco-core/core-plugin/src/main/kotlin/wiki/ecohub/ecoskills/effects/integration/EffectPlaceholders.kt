package wiki.ecohub.ecoskills.effects.integration

import wiki.ecohub.ecoskills.core.levelling.DisplaySettings
import wiki.ecohub.ecoskills.core.levelling.levelledPlaceholders
import wiki.ecohub.ecoskills.core.placeholders.PlaceholderSource
import wiki.ecohub.ecoskills.effects.service.EffectLevelService
import wiki.ecohub.ecoskills.effects.service.EffectService
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.Placeholder

/** `%ecoskills_<effect>%` and its variants. */
class EffectPlaceholders(
    private val effects: EffectService,
    private val levels: EffectLevelService,
    private val settings: DisplaySettings
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> = effects.getEffects().flatMap { effect ->
        levelledPlaceholders(plugin, effect, { levels.level(it, effect) }) { settings.emptyPosition }
    }
}
