package wiki.ecohub.ecoskills.skills.service

import wiki.ecohub.ecoskills.api.leaderboard.SkillLeaderboardsManager
import wiki.ecohub.ecoskills.api.skill.Skill as SkillApi
import org.bukkit.OfflinePlayer
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboard

/**
 * Each skill's level leaderboard and the total skill level leaderboard. Swapped whole on reload and
 * read from every region on Folia.
 */
class LeaderboardService(private val enabled: () -> Boolean) : SkillLeaderboardsManager {
    @Volatile
    private var boards = emptyMap<String, Leaderboard>()

    @Volatile
    private var total: Leaderboard? = null

    fun replace(boards: Map<String, Leaderboard>, total: Leaderboard?) {
        this.boards = boards
        this.total = total
    }

    override fun isEnabled(): Boolean = enabled()

    /** [skill]'s leaderboard; null while leaderboards are disabled. */
    fun boardOf(skill: SkillApi): Leaderboard? = boards[skill.id]

    /** The total skill level leaderboard; null while leaderboards are disabled. */
    fun totalBoard(): Leaderboard? = total

    fun positionOf(player: OfflinePlayer, skill: SkillApi): Int? = boardOf(skill)?.getPosition(player.uniqueId)

    override fun getPosition(player: OfflinePlayer, skill: SkillApi): Int? = positionOf(player, skill)

    override fun getTop(skill: SkillApi, position: Int): OfflinePlayer? = boardOf(skill)?.getTop(position)?.player

    override fun getTotalPosition(player: OfflinePlayer): Int? = total?.getPosition(player.uniqueId)

    override fun getTotalTop(position: Int): OfflinePlayer? = total?.getTop(position)?.player
}
