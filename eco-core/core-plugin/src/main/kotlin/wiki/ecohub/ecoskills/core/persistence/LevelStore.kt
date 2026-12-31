package wiki.ecohub.ecoskills.core.persistence

import org.bukkit.OfflinePlayer
import wiki.ecohub.data.PersistentDataKey
import java.util.UUID

/** Reads and writes players' saved levels and skill XP. */
interface LevelStore {
    fun level(player: OfflinePlayer, key: PersistentDataKey<Int>): Int

    fun setLevel(player: OfflinePlayer, key: PersistentDataKey<Int>, level: Int)

    fun xpOf(player: OfflinePlayer, key: PersistentDataKey<Double>): Double

    fun setXp(player: OfflinePlayer, key: PersistentDataKey<Double>, xp: Double)

    /** Every level saved under [keys] for [players], in one bulk read; a player on a key's default is absent. */
    fun levels(players: Set<UUID>, keys: Collection<PersistentDataKey<Int>>): Map<PersistentDataKey<*>, Map<UUID, Any>>
}
