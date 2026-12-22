package wiki.ecohub.ecoskills.stats.ui

import wiki.ecohub.ecoskills.core.levelling.withLevelPlaceholders
import wiki.ecohub.ecoskills.core.menu.ItemCache
import wiki.ecohub.ecoskills.stats.service.Stat
import wiki.ecohub.ecoskills.stats.service.StatLevelService
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.game.item.modify
import wiki.ecohub.modules.menus.helper.SlotLocation
import wiki.ecohub.modules.menus.component.PositionedComponent
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.ui.text.formatEco
import wiki.ecohub.ui.text.lineWrap
import java.util.UUID

/** A stat's icon in the stats menu, from config.yml's `stats-gui.stat-icon`. */
class StatIcon(
    private val stat: Stat,
    levels: StatLevelService,
    config: Config,
    cache: ItemCache<Pair<UUID, String>>
) : PositionedComponent {
    override val isEnabled: Boolean = stat.icon.isEnabled

    override val locations: List<SlotLocation> = stat.icon.locations

    private val slot = slot(provider = { player, _ ->
        cache.get(player.uniqueId to stat.id) {
            val level = levels.level(player, stat)

            stat.icon.baseItem().modify {
                setDisplayName(
                    config.getFormattedString("stats-gui.stat-icon.name")
                        .replace(oldValue = "%stat%", newValue = stat.name)
                        .withLevelPlaceholders(stat, level)
                )
                addLoreLines(
                    render(config.getStrings("stats-gui.stat-icon.lore"), player, level)
                        .lineWrap(config.getInt("stats-gui.stat-icon.line-wrap"))
                )
            }
        }
    })

    override fun getSlotAt(row: Int, column: Int): Slot = slot

    private fun render(strings: List<String>, player: Player, level: Int): List<String> = strings.map { line ->
        line.replace(oldValue = "%description%", newValue = stat.description.atLevel(level))
            .replace(oldValue = "%stat%", newValue = stat.name)
            .withLevelPlaceholders(stat, level)
    }.formatEco(player)
}
