package com.willfp.ecoskills.gui.menus

import com.willfp.ecoskills.api.getSkillLevel
import com.willfp.ecoskills.gui.components.SkillLevelComponent
import com.willfp.ecoskills.plugin
import com.willfp.ecoskills.skills.Skill
import org.bukkit.entity.Player
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.progression.levelMenu
import wiki.ecohub.ui.text.formatEco

class SkillLevelGUI(
    private val skill: Skill
) {
    private val levelComponent = SkillLevelComponent(skill)

    private val menu: Menu = levelMenu(
        plugin.configYml,
        (skill.config.getStringOrNull("gui.level-title") ?: plugin.configYml.getString("level-gui.title"))
            .replace(oldValue = "%skill%", newValue = skill.name)
            .formatEco(),
        levelComponent,
        pageChangeSoundPath = "level-gui.page-change-sound",
        defaultPage = { levelComponent.getPageOf(it.getSkillLevel(skill)).coerceAtLeast(1) }
    ) { SkillsGUI.open(it) }

    fun open(player: Player) {
        menu.open(player)
    }
}
