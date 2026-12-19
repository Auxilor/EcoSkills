package wiki.ecohub.ecoskills.api.menu

import wiki.ecohub.ecoskills.api.skill.Skill
import org.bukkit.entity.Player

/** Opens the skill and stat menus for players. */
interface SkillMenusManager {
    /** The skills menu, as `/skills` opens. */
    fun openSkills(player: Player)

    /** The stats menu, as `/stats` opens. */
    fun openStats(player: Player)

    /** [skill]'s level menu, as `/skills <skill>` opens. */
    fun openLevels(player: Player, skill: Skill)
}
