package wiki.ecohub.ecoskills.api.progress

import org.bukkit.OfflinePlayer

/** Resetting a player's skills, stats and effects together. */
interface SkillResetsManager {
    /** Every skill, base stat and effect back to the start, as `/ecoskills reset` does. */
    fun resetAll(player: OfflinePlayer)

    /**
     * Base stats and effects worked out again from the rewards of the player's skill levels, as
     * `/ecoskills recount` does.
     */
    fun recount(player: OfflinePlayer)
}
