package wiki.ecohub.ecoskills.effects.service

import wiki.ecohub.ecoskills.core.persistence.LevelStore
import org.bukkit.OfflinePlayer

/** Players' saved effect levels. */
class EffectLevelService(private val store: LevelStore) {
    fun level(player: OfflinePlayer, effect: Effect): Int = store.level(player, effect.levelKey)

    fun setLevel(player: OfflinePlayer, effect: Effect, level: Int) {
        require(level >= 0) { "Level must be positive" }

        store.setLevel(player, effect.levelKey, level)
    }

    fun reset(player: OfflinePlayer, effect: Effect) {
        setLevel(player, effect, 0)
    }
}
