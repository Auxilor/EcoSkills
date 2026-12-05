package com.willfp.ecoskills.stats.service

import com.willfp.ecoskills.api.stat.Stat as StatApi
import com.willfp.ecoskills.core.levelling.LevelDescription
import com.willfp.ecoskills.core.levelling.LevelHolders
import com.willfp.ecoskills.core.levelling.Levelled
import com.willfp.ecoskills.core.menu.IconSettings
import wiki.ecohub.data.PersistentDataKey

/** One loaded stat config. */
class Stat(
    override val id: String,
    override val name: String,
    override val description: LevelDescription,
    override val levelKey: PersistentDataKey<Int>,
    val holders: LevelHolders,
    val icon: IconSettings
) : StatApi, Levelled {
    override fun equals(other: Any?): Boolean = other is Stat && other.id == id

    override fun hashCode(): Int = id.hashCode()
}
