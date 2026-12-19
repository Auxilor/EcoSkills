package wiki.ecohub.ecoskills.stats.service

import wiki.ecohub.ecoskills.core.persistence.LevelStore
import wiki.ecohub.ecoskills.stats.model.stackModifiers
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player

/** Players' stat levels: the saved base level, and that level with an online player's modifiers. */
class StatLevelService(
    private val store: LevelStore,
    private val modifiers: StatModifierService
) {
    fun base(player: OfflinePlayer, stat: Stat): Int = store.level(player, stat.levelKey)

    fun setBase(player: OfflinePlayer, stat: Stat, level: Int) {
        require(level >= 0) { "Level must be positive" }

        store.setLevel(player, stat.levelKey, level)
    }

    fun giveBase(player: OfflinePlayer, stat: Stat, amount: Int) {
        setBase(player, stat, base(player, stat) + amount)
    }

    fun resetBase(player: OfflinePlayer, stat: Stat) {
        setBase(player, stat, 0)
    }

    /** The level that counts: an online player's base level with their modifiers, else the base level. */
    fun level(player: OfflinePlayer, stat: Stat): Int = if (player is Player) {
        stackModifiers(base(player, stat), modifiers.forStat(player.uniqueId, stat))
    } else {
        base(player, stat)
    }

    /** How much an online player's modifiers change their level by. */
    fun bonus(player: OfflinePlayer, stat: Stat): Int =
        if (player is Player) level(player, stat) - base(player, stat) else 0
}
