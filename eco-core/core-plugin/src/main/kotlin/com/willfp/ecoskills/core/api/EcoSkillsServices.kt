package com.willfp.ecoskills.core.api

import com.willfp.ecoskills.api.EcoSkillsApi
import com.willfp.ecoskills.api.effect.EffectsManager
import com.willfp.ecoskills.api.magic.MagicTypesManager
import com.willfp.ecoskills.api.skill.SkillsManager
import com.willfp.ecoskills.api.stat.StatsManager

/** The API, as registered with the services manager. */
class EcoSkillsServices(
    override val skills: SkillsManager,
    override val stats: StatsManager,
    override val effects: EffectsManager,
    override val magicTypes: MagicTypesManager
) : EcoSkillsApi
