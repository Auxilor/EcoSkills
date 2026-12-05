package com.willfp.ecoskills.api.effect

interface EffectsManager {
    /** Every effect, sorted by ID. */
    fun getEffects(): List<Effect>

    fun getEffect(id: String): Effect?
}
