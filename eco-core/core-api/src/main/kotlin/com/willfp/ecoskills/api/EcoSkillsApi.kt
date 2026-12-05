package com.willfp.ecoskills.api

import com.willfp.ecoskills.api.effect.EffectsManager
import com.willfp.ecoskills.api.magic.MagicTypesManager
import com.willfp.ecoskills.api.skill.SkillsManager
import com.willfp.ecoskills.api.stat.StatsManager
import org.bukkit.Bukkit

interface EcoSkillsApi {
    /** Every skill. */
    val skills: SkillsManager

    /** Every stat. */
    val stats: StatsManager

    /** Every effect. */
    val effects: EffectsManager

    /** Every magic type. */
    val magicTypes: MagicTypesManager

    companion object {
        @JvmStatic
        fun get(): EcoSkillsApi =
            Bukkit.getServicesManager().load(EcoSkillsApi::class.java) ?: error("EcoSkills is not enabled")
    }
}
