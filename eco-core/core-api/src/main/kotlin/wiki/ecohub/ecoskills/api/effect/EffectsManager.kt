package wiki.ecohub.ecoskills.api.effect

import org.bukkit.OfflinePlayer

/** Every effect, and players' levels in them. An effect that is no longer loaded reads as level 0. */
interface EffectsManager {
    /** Every effect, sorted by ID. */
    fun getEffects(): List<Effect>

    /** The effect with [id], or null when there is none. */
    fun getEffect(id: String): Effect?

    /** [player]'s level in [effect]. */
    fun getLevel(player: OfflinePlayer, effect: Effect): Int

    /** Sets [player]'s level in [effect]. Does nothing for an effect that is no longer loaded. */
    fun setLevel(player: OfflinePlayer, effect: Effect, level: Int)
}
