package wiki.ecohub.ecoskills.effects.service

import wiki.ecohub.ecoskills.api.effect.Effect as EffectApi
import wiki.ecohub.ecoskills.core.levelling.LevelDescription
import wiki.ecohub.ecoskills.core.levelling.LevelHolders
import wiki.ecohub.ecoskills.core.levelling.Levelled
import wiki.ecohub.data.PersistentDataKey

/** One loaded effect config: libreforge effects that grow with the level skills reward. */
class Effect(
    override val id: String,
    override val name: String,
    override val description: LevelDescription,
    override val levelKey: PersistentDataKey<Int>,
    val holders: LevelHolders
) : EffectApi, Levelled {
    override fun equals(other: Any?): Boolean = other is Effect && other.id == id

    override fun hashCode(): Int = id.hashCode()
}
