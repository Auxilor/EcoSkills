package com.willfp.ecoskills.gui.menus

import com.willfp.ecoskills.gui.components.PlayerInfoIcon
import com.willfp.ecoskills.plugin
import com.willfp.ecoskills.stats.Stats
import org.bukkit.entity.Player
import wiki.ecohub.modules.menus.addCustomSlots
import wiki.ecohub.modules.menus.component.ConfigButton
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.component.closeButton
import wiki.ecohub.modules.menus.getGUIRows
import wiki.ecohub.modules.menus.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.setMask

object StatsGUI {
    @Volatile
    private lateinit var menu: Menu

    internal fun update() {
        menu = buildMenu()
    }

    private fun buildMenu(): Menu {
        return menu(plugin.configYml.getGUIRows("stats-gui")) {
            setTitle(plugin.langYml.getString("stats-gui.title"))

            setMask(plugin.configYml, "stats-gui")

            addComponent(
                PlayerInfoIcon(
                    plugin.configYml.getSubsection("gui.player-info"),
                    opensStatMenu = false
                )
            )

            for (stat in Stats.values()) {
                addComponent(stat.icon)
            }

            addComponent(closeButton(plugin.configYml.getSubsection("stats-gui.close")))

            addComponent(
                ConfigButton(plugin.configYml.getSubsection("stats-gui.back")) { player, _, _, _ ->
                    SkillsGUI.open(player)
                }
            )

            addCustomSlots(plugin.configYml, "stats-gui")
        }
    }

    fun open(player: Player) {
        menu.open(player)
    }
}
