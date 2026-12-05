package com.willfp.ecoskills.core.api

import com.willfp.ecoskills.api.EcoSkillsApi
import com.willfp.ecoskills.api.effect.EffectsManager
import com.willfp.ecoskills.api.leaderboard.SkillLeaderboardsManager
import com.willfp.ecoskills.api.magic.MagicTypesManager
import com.willfp.ecoskills.api.menu.SkillMenusManager
import com.willfp.ecoskills.api.modifiers.StatModifiersManager
import com.willfp.ecoskills.api.progress.SkillProgressManager
import com.willfp.ecoskills.api.progress.SkillResetsManager
import com.willfp.ecoskills.api.skill.SkillsManager
import com.willfp.ecoskills.api.stat.StatsManager

/** The API, as registered with the services manager. */
@Suppress("LongParameterList")
class EcoSkillsServices(
    override val skills: SkillsManager,
    override val progress: SkillProgressManager,
    override val resets: SkillResetsManager,
    override val stats: StatsManager,
    override val statModifiers: StatModifiersManager,
    override val effects: EffectsManager,
    override val magicTypes: MagicTypesManager,
    override val leaderboards: SkillLeaderboardsManager,
    override val menus: SkillMenusManager
) : EcoSkillsApi
