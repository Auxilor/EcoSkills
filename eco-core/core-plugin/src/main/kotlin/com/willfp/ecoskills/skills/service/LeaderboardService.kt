package com.willfp.ecoskills.skills.service

import org.bukkit.OfflinePlayer
import wiki.ecohub.modules.leaderboards.Leaderboard

/**
 * Each skill's level leaderboard and the total skill level leaderboard. Swapped whole on reload and
 * read from every region on Folia.
 */
class LeaderboardService {
    @Volatile
    private var boards = emptyMap<String, Leaderboard>()

    @Volatile
    private var total: Leaderboard? = null

    fun replace(boards: Map<String, Leaderboard>, total: Leaderboard?) {
        this.boards = boards
        this.total = total
    }

    /** [skill]'s leaderboard; null while leaderboards are disabled. */
    fun boardOf(skill: Skill): Leaderboard? = boards[skill.id]

    /** The total skill level leaderboard; null while leaderboards are disabled. */
    fun totalBoard(): Leaderboard? = total

    fun positionOf(player: OfflinePlayer, skill: Skill): Int? = boardOf(skill)?.getPosition(player.uniqueId)
}
