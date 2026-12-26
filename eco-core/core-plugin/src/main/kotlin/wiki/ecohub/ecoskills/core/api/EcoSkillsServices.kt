package wiki.ecohub.ecoskills.core.api

import wiki.ecohub.ecoskills.skills.service.SkillServices
import wiki.ecohub.ecoskills.stats.service.StatServices
import wiki.ecohub.ecoskills.effects.service.EffectServices
import wiki.ecohub.ecoskills.magic.service.MagicServices
import wiki.ecohub.ecoskills.skills.service.SkillProgressService
import wiki.ecohub.ecoskills.stats.service.StatLevelsService
import wiki.ecohub.ecoskills.stats.service.StatModifiersService
import wiki.ecohub.ecoskills.effects.service.EffectLevelsService
import wiki.ecohub.ecoskills.magic.service.MagicAmountsService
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
class EcoSkillsServices(
    skills: SkillServices,
    stats: StatServices,
    effects: EffectServices,
    magic: MagicServices,
    override val resets: SkillResetsManager,
    override val menus: SkillMenusManager
) : EcoSkillsApi {
    override val skills: SkillsManager = skills.loaded
    override val progress: SkillProgressManager = SkillProgressService(skills.loaded, skills.progress)
    override val leaderboards: SkillLeaderboardsManager = skills.leaderboards
    override val stats: StatsManager = StatLevelsService(stats.loaded, stats.levels)
    override val statModifiers: StatModifiersManager = StatModifiersService(stats.modifiers)
    override val effects: EffectsManager = EffectLevelsService(effects.loaded, effects.levels)
    override val magicTypes: MagicTypesManager = MagicAmountsService(magic.types, magic.amounts)
}
