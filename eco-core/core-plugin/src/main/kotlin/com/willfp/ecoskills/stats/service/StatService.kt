package com.willfp.ecoskills.stats.service

import com.willfp.ecoskills.api.stat.Stat as StatApi
import com.willfp.ecoskills.core.registry.ConfigDrivenRegistry

/** The loaded stats. */
class StatService(private val registry: ConfigDrivenRegistry<Stat>) {
    fun getStats(): List<Stat> = registry.all()

    fun getStat(id: String): Stat? = registry.find(id)

    /** The loaded stat [stat] is, or null if it is not loaded. */
    fun loaded(stat: StatApi): Stat? = stat as? Stat ?: getStat(stat.id)
}
