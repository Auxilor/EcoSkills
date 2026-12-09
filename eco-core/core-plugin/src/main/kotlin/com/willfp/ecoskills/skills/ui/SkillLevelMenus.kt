package com.willfp.ecoskills.skills.ui

import com.willfp.ecoskills.core.levelling.DisplaySettings
import com.willfp.ecoskills.core.menu.ItemCache
import com.willfp.ecoskills.skills.service.ProgressService
import com.willfp.ecoskills.skills.service.Skill
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.progression.menu.levelMenu
import wiki.ecohub.ui.text.formatEco
import java.util.UUID

/** Each skill's level menu, rebuilt on reload. */
class SkillLevelMenus(
    private val plugin: EcoPlugin,
    private val progress: ProgressService,
    private val settings: SkillMenuSettings,
    private val display: DisplaySettings,
    private val text: SkillText,
    private val back: (Player) -> Unit
) {
    @Volatile
    private var menus = emptyMap<String, Menu>()

    fun rebuild(skills: List<Skill>) {
        val cache = ItemCache<Triple<UUID, String, Int>>(display.cacheTtl)

        menus = skills.associate { it.id to build(it, cache) }
    }

    fun open(player: Player, skill: Skill) {
        menus[skill.id]?.open(player)
    }

    private fun build(skill: Skill, cache: ItemCache<Triple<UUID, String, Int>>): Menu {
        val component = SkillLevelComponent(skill, progress, settings, text, cache)

        return levelMenu(
            plugin.configYml,
            (skill.display.levelTitle ?: settings.levelTitle())
                .replace(oldValue = "%skill%", newValue = skill.name)
                .formatEco(),
            component,
            pageChangeSoundPath = "level-gui.page-change-sound",
            defaultPage = { component.getPageOf(progress.level(it, skill)).coerceAtLeast(1) },
            back = back
        )
    }
}
