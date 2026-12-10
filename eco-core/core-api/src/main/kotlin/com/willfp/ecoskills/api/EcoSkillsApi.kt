package com.willfp.ecoskills.api

import com.willfp.ecoskills.api.effect.EffectsManager
import com.willfp.ecoskills.api.leaderboard.SkillLeaderboardsManager
import com.willfp.ecoskills.api.magic.MagicTypesManager
import com.willfp.ecoskills.api.menu.SkillMenusManager
import com.willfp.ecoskills.api.modifiers.StatModifiersManager
import com.willfp.ecoskills.api.progress.SkillProgressManager
import com.willfp.ecoskills.api.progress.SkillResetsManager
import com.willfp.ecoskills.api.skill.SkillsManager
import com.willfp.ecoskills.api.stat.StatsManager
import org.bukkit.Bukkit

/** The EcoSkills API, registered with Bukkit's services manager while EcoSkills is enabled. */
interface EcoSkillsApi {
    /** Every skill. */
    val skills: SkillsManager

    /** Players' levels and XP in skills: `/ecoskills give` and `set` for a skill. */
    val progress: SkillProgressManager

    /** Resetting skills, stats and effects together: `/ecoskills reset` and `recount`. */
    val resets: SkillResetsManager

    /** Every stat, and players' stat levels: `/ecoskills give` and `set` for a stat. */
    val stats: StatsManager

    /** Online players' stat modifiers, as the `add_stat` and `multiply_stat` effects add. */
    val statModifiers: StatModifiersManager

    /** Every effect, and players' effect levels. */
    val effects: EffectsManager

    /** Every magic type, and online players' magic: `/ecoskills give` and `set` for a magic type. */
    val magicTypes: MagicTypesManager

    /** The skill level leaderboards: `/skills top`. */
    val leaderboards: SkillLeaderboardsManager

    /** Opening the menus: `/skills` and `/stats`. */
    val menus: SkillMenusManager

    /** Looks up the registered API. */
    companion object {
        /**
         * Gets the API from Bukkit's services manager.
         *
         * @return The API.
         * @throws IllegalStateException When EcoSkills is not enabled.
         */
        @JvmStatic
        fun get(): EcoSkillsApi =
            Bukkit.getServicesManager().load(EcoSkillsApi::class.java) ?: error("EcoSkills is not enabled")
    }
}
