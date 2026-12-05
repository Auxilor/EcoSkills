package com.willfp.ecoskills.effects.integration

import com.willfp.ecoskills.core.levelling.DisplaySettings
import com.willfp.ecoskills.core.levelling.levelledPlaceholders
import com.willfp.ecoskills.core.placeholders.PlaceholderSource
import com.willfp.ecoskills.effects.service.EffectLevelService
import com.willfp.ecoskills.effects.service.EffectService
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
