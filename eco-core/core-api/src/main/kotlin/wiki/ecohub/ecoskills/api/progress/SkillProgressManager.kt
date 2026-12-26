package wiki.ecohub.ecoskills.api.progress

import wiki.ecohub.ecoskills.api.skill.Skill
import org.bukkit.OfflinePlayer

/** Players' levels and XP in skills. A skill that is no longer loaded reads as level 0. */
interface SkillProgressManager {
    /** [player]'s level in [skill]. */
    fun getLevel(player: OfflinePlayer, skill: Skill): Int

    /** Sets the level with no XP towards the next, as `/ecoskills set` does. Gives no rewards. */
    fun setLevel(player: OfflinePlayer, skill: Skill, level: Int)

    /** The XP towards the next level. */
    fun getXp(player: OfflinePlayer, skill: Skill): Double

    /** The XP the next level needs; infinite at the max level. */
    fun getRequiredXp(player: OfflinePlayer, skill: Skill): Double

    /** Progress to the next level, from 0 to 1. */
    fun getProgress(player: OfflinePlayer, skill: Skill): Double

    /** Every skill's level added up. */
    fun getTotalLevel(player: OfflinePlayer): Int

    /**
     * Gives XP as skills give it: with the player's XP multiplier, through the XP gain event, which
     * can change or cancel it. An offline player gets [xp] as it is.
     */
    fun gainXp(player: OfflinePlayer, skill: Skill, xp: Double)

    /** Gives exactly [xp], with no multiplier and no XP gain event. Fires the level up events. */
    fun giveXp(player: OfflinePlayer, skill: Skill, xp: Double)

    /** Level and XP back to the start. Fires the reset event. */
    fun reset(player: OfflinePlayer, skill: Skill)
}
