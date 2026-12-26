package wiki.ecohub.ecoskills.api.leaderboard

import wiki.ecohub.ecoskills.api.skill.Skill
import org.bukkit.OfflinePlayer

/** Each skill's level leaderboard and the total skill level leaderboard, refreshed on a schedule by eco. */
interface SkillLeaderboardsManager {
    /** `leaderboard.enabled`; while off, positions and top players are null. */
    fun isEnabled(): Boolean

    /** [player]'s place on [skill]'s leaderboard, from 1; null when unranked. */
    fun getPosition(player: OfflinePlayer, skill: Skill): Int?

    /** Who holds [position] on [skill]'s leaderboard, from 1; null when nobody does. */
    fun getTop(skill: Skill, position: Int): OfflinePlayer?

    /** [player]'s place on the total skill level leaderboard, from 1; null when unranked. */
    fun getTotalPosition(player: OfflinePlayer): Int?

    /** Who holds [position] on the total skill level leaderboard, from 1; null when nobody does. */
    fun getTotalTop(position: Int): OfflinePlayer?
}
