package com.willfp.ecoskills.effects.service

import com.willfp.ecoskills.api.effect.EffectsManager
import com.willfp.ecoskills.core.registry.ConfigDrivenRegistry

/** The loaded effects. */
class EffectService(private val registry: ConfigDrivenRegistry<Effect>) : EffectsManager {
    override fun getEffects(): List<Effect> = registry.all()

    override fun getEffect(id: String): Effect? = registry.find(id)
}
