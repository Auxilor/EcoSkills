package wiki.ecohub.ecoskills.commands

import wiki.ecohub.ecoskills.core.levelling.DisplaySettings
import wiki.ecohub.ecoskills.api.menu.SkillMenusManager
import wiki.ecohub.ecoskills.core.persistence.PlayerToggles
import wiki.ecohub.ecoskills.magic.service.MagicAmountService
import wiki.ecohub.ecoskills.magic.service.MagicService
import wiki.ecohub.ecoskills.skills.service.LeaderboardService
import wiki.ecohub.ecoskills.skills.service.PlayerResetService
import wiki.ecohub.ecoskills.skills.service.ProgressService
import wiki.ecohub.ecoskills.skills.service.SkillService
import wiki.ecohub.ecoskills.stats.service.StatLevelService
import wiki.ecohub.ecoskills.stats.service.StatService

/** What the commands read and change. */
@Suppress("LongParameterList")
class CommandServices(
    val skills: SkillService,
    val stats: StatService,
    val magicTypes: MagicService,
    val progress: ProgressService,
    val statLevels: StatLevelService,
    val magic: MagicAmountService,
    val resets: PlayerResetService,
    val leaderboards: LeaderboardService,
    val toggles: PlayerToggles,
    val navigation: SkillMenusManager,
    val settings: DisplaySettings
)
