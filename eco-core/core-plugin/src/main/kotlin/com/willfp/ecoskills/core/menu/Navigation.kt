package com.willfp.ecoskills.core.menu

import com.willfp.ecoskills.api.skill.Skill
import org.bukkit.entity.Player

/** Opens the plugin's menus, so menus can link to each other without depending on each other. */
interface Navigation {
    /** The skills menu, as `/skills` opens. */
    fun openSkills(player: Player)

    /** The stats menu, as `/stats` opens. */
    fun openStats(player: Player)

    /** [skill]'s level menu, as `/skills <skill>` opens. */
    fun openLevels(player: Player, skill: Skill)
}
