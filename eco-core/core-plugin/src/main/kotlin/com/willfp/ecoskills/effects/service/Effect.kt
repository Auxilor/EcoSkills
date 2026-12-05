package com.willfp.ecoskills.effects.service

import com.willfp.ecoskills.api.effect.Effect as EffectApi
import com.willfp.ecoskills.core.levelling.LevelDescription
import com.willfp.ecoskills.core.levelling.LevelHolders
import com.willfp.ecoskills.core.levelling.Levelled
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
