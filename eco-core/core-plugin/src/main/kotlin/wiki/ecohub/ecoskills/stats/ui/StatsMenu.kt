package wiki.ecohub.ecoskills.stats.ui

import wiki.ecohub.ecoskills.core.levelling.DisplaySettings
import wiki.ecohub.ecoskills.core.menu.ItemCache
import wiki.ecohub.ecoskills.display.PlayerInfoIcon
import wiki.ecohub.ecoskills.stats.service.Stat
import wiki.ecohub.ecoskills.stats.service.StatLevelService
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.menus.helper.addCustomSlots
import wiki.ecohub.modules.menus.component.ConfigButton
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.component.closeButton
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.helper.setMask
import java.util.UUID

/** The menu `/stats` opens: an icon for each stat, rebuilt on reload. */
class StatsMenu(
    private val plugin: EcoPlugin,
    private val levels: StatLevelService,
    private val display: DisplaySettings,
    private val back: (Player) -> Unit
) {
    @Volatile
    private var menu: Menu? = null

    fun rebuild(stats: List<Stat>) {
        val config = plugin.configYml
        val icons = ItemCache<Pair<UUID, String>>(display.cacheTtl)

        menu = menu(config.getGUIRows("stats-gui")) {
            setTitle(plugin.langYml.getString("stats-gui.title"))
            setMask(config, "stats-gui")
            addComponent(PlayerInfoIcon(config.getSubsection("gui.player-info"), ItemCache(display.cacheTtl), null))

            for (stat in stats) {
                addComponent(StatIcon(stat, levels, config, icons))
            }

            addComponent(closeButton(config.getSubsection("stats-gui.close")))
            addComponent(ConfigButton(config.getSubsection("stats-gui.back")) { player, _, _, _ -> back(player) })
            addCustomSlots(config, "stats-gui")
        }
    }

    fun open(player: Player) {
        menu?.open(player)
    }
}
