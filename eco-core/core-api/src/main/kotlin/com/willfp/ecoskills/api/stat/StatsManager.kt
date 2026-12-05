package com.willfp.ecoskills.api.stat

interface StatsManager {
    /** Every stat, sorted by ID. */
    fun getStats(): List<Stat>

    fun getStat(id: String): Stat?
}
