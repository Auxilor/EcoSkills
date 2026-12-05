package com.willfp.ecoskills.stats.service

import com.willfp.ecoskills.api.stat.StatsManager
import com.willfp.ecoskills.core.registry.ConfigDrivenRegistry

/** The loaded stats. */
class StatService(private val registry: ConfigDrivenRegistry<Stat>) : StatsManager {
    override fun getStats(): List<Stat> = registry.all()

    override fun getStat(id: String): Stat? = registry.find(id)
}
