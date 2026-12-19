package wiki.ecohub.ecoskills.core.api

import wiki.ecohub.ecoskills.api.EcoSkillsApi
import wiki.ecohub.ecoskills.api.effect.EffectsManager
import wiki.ecohub.ecoskills.api.leaderboard.SkillLeaderboardsManager
import wiki.ecohub.ecoskills.api.magic.MagicTypesManager
import wiki.ecohub.ecoskills.api.menu.SkillMenusManager
import wiki.ecohub.ecoskills.api.modifiers.StatModifiersManager
import wiki.ecohub.ecoskills.api.progress.SkillProgressManager
import wiki.ecohub.ecoskills.api.progress.SkillResetsManager
import wiki.ecohub.ecoskills.api.skill.SkillsManager
import wiki.ecohub.ecoskills.api.stat.StatsManager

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
