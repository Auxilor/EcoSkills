package com.willfp.ecoskills.magic.integration

import com.willfp.ecoskills.core.placeholders.PlaceholderSource
import com.willfp.ecoskills.magic.service.MagicAmountService
import com.willfp.ecoskills.magic.service.MagicService
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.math.toNumeral
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerlessPlaceholder

/** `%ecoskills_<type>%`, `_numeral`, `_name` and `_limit`. */
class MagicPlaceholders(
    private val types: MagicService,
    private val amounts: MagicAmountService
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> = types.getMagicTypes().flatMap { type ->
        listOf(
            PlayerlessPlaceholder(plugin, "${type.id}_name") { type.name },
            PlayerPlaceholder(plugin, type.id) { amounts.amount(it, type).toNiceString() },
            PlayerPlaceholder(plugin, "${type.id}_numeral") { amounts.amount(it, type).toNumeral() },
            PlayerPlaceholder(plugin, "${type.id}_limit") { amounts.limit(it, type).toNiceString() }
        )
    }
}
