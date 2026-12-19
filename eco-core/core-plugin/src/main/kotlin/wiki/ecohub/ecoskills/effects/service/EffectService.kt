package wiki.ecohub.ecoskills.effects.service

import wiki.ecohub.ecoskills.api.effect.Effect as EffectApi
import wiki.ecohub.ecoskills.core.registry.ConfigDrivenRegistry

/** The loaded effects. */
class EffectService(private val registry: ConfigDrivenRegistry<Effect>) {
    fun getEffects(): List<Effect> = registry.all()

    fun getEffect(id: String): Effect? = registry.find(id)

    /** The loaded effect [effect] is, or null if it is not loaded. */
    fun loaded(effect: EffectApi): Effect? = effect as? Effect ?: getEffect(effect.id)
}
