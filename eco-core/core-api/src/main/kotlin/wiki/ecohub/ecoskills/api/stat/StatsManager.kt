package wiki.ecohub.ecoskills.api.stat

import org.bukkit.OfflinePlayer

/** Every stat, and players' levels in them. A stat that is no longer loaded reads as level 0. */
interface StatsManager {
    /** Every stat, sorted by ID. */
    fun getStats(): List<Stat>

    /** The stat with [id], or null when there is none. */
    fun getStat(id: String): Stat?

    /** The level that counts: an online player's base level with their modifiers, else the base level. */
    fun getLevel(player: OfflinePlayer, stat: Stat): Int

    /** The saved level, from skill rewards and commands. */
    fun getBaseLevel(player: OfflinePlayer, stat: Stat): Int

    /** Sets the saved level. */
    fun setBaseLevel(player: OfflinePlayer, stat: Stat, level: Int)

    /** Adds [amount] to the saved level; [amount] may be negative. */
    fun giveBaseLevel(player: OfflinePlayer, stat: Stat, amount: Int)

    /** How much an online player's modifiers change their level by; 0 for an offline player. */
    fun getBonusLevel(player: OfflinePlayer, stat: Stat): Int
}
