package com.willfp.ecoskills.api.effect

import org.bukkit.OfflinePlayer

/** Every effect, and players' levels in them. An effect that is no longer loaded reads as level 0. */
interface EffectsManager {
    /** Every effect, sorted by ID. */
    fun getEffects(): List<Effect>

    fun getEffect(id: String): Effect?

    fun getLevel(player: OfflinePlayer, effect: Effect): Int

    fun setLevel(player: OfflinePlayer, effect: Effect, level: Int)
}
