package wiki.ecohub.ecoskills.core.persistence

import org.bukkit.OfflinePlayer
import wiki.ecohub.core.Eco
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.game.entity.player.profile
import java.util.UUID

/** The [LevelStore] on players' eco profiles. */
class ProfileLevelStore : LevelStore {
    override fun level(player: OfflinePlayer, key: PersistentDataKey<Int>): Int = player.profile.read(key)

    override fun setLevel(player: OfflinePlayer, key: PersistentDataKey<Int>, level: Int) {
        player.profile.write(key, level)
    }

    override fun xpOf(player: OfflinePlayer, key: PersistentDataKey<Double>): Double = player.profile.read(key)

    override fun setXp(player: OfflinePlayer, key: PersistentDataKey<Double>, xp: Double) {
        player.profile.write(key, xp)
    }

    override fun levels(
        players: Set<UUID>,
        keys: Collection<PersistentDataKey<Int>>
    ): Map<PersistentDataKey<*>, Map<UUID, Any>> = Eco.get().readAllProfileValuesForKeys(players, keys)
}
