package wiki.ecohub.ecoskills.skills.ui

import wiki.ecohub.ecoskills.core.levelling.DisplaySettings
import wiki.ecohub.ecoskills.core.menu.ItemCache
import wiki.ecohub.ecoskills.api.menu.SkillMenusManager
import wiki.ecohub.ecoskills.display.PlayerInfoIcon
import wiki.ecohub.ecoskills.skills.service.ProgressService
import wiki.ecohub.ecoskills.skills.service.Skill
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.menus.helper.addCustomSlots
import wiki.ecohub.modules.menus.component.addComponent
import wiki.ecohub.modules.menus.component.closeButton
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.helper.setMask
import java.util.UUID

/** The menu `/skills` opens: an icon for each skill, rebuilt on reload. */
class SkillsMenu(
    private val plugin: EcoPlugin,
    private val progress: ProgressService,
    private val settings: SkillMenuSettings,
    private val display: DisplaySettings,
    private val text: SkillText,
    private val navigation: SkillMenusManager
) {
    @Volatile
    private var menu: Menu? = null

    fun rebuild(skills: List<Skill>) {
        val config = plugin.configYml
        val icons = ItemCache<Pair<UUID, String>>(display.cacheTtl)

        menu = menu(config.getGUIRows("gui")) {
            setTitle(plugin.langYml.getFormattedString("menu.title"))
            setMask(config, "gui")
            addComponent(
                PlayerInfoIcon(
                    config.getSubsection("gui.player-info"),
                    ItemCache(display.cacheTtl),
                    navigation::openStats
                )
            )

            for (skill in skills) {
                addComponent(SkillIcon(skill, progress, settings, text, icons) { navigation.openLevels(it, skill) })
            }

            addComponent(closeButton(config.getSubsection("gui.close")))
            addCustomSlots(config, "gui")
        }
    }

    fun open(player: Player) {
        menu?.open(player)
    }
}
