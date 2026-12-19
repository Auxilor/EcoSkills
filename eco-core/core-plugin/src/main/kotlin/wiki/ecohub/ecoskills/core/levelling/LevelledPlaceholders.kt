package wiki.ecohub.ecoskills.core.levelling

import org.bukkit.OfflinePlayer
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.math.toNumeral
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerlessPlaceholder

/**
 * The placeholders every skill, stat and effect has: `%ecoskills_<id>%`, `_numeral`, `_name`,
 * `_description` and `_leaderboard_rank`.
 */
fun levelledPlaceholders(
    plugin: EcoPlugin,
    levelled: Levelled,
    levelOf: (OfflinePlayer) -> Int,
    rankOf: (OfflinePlayer) -> String
): List<Placeholder> = listOf(
    PlayerPlaceholder(plugin, levelled.id) { levelOf(it).toString() },
    PlayerPlaceholder(plugin, "${levelled.id}_numeral") { levelOf(it).toNumeral() },
    PlayerlessPlaceholder(plugin, "${levelled.id}_name") { levelled.name },
    PlayerPlaceholder(plugin, "${levelled.id}_description") { levelled.description.atLevel(levelOf(it)) },
    PlayerPlaceholder(plugin, "${levelled.id}_leaderboard_rank") { rankOf(it) }
)
