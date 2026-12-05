package com.willfp.ecoskills.commands

import com.willfp.ecoskills.core.levelling.DisplaySettings
import com.willfp.ecoskills.api.menu.SkillMenusManager
import com.willfp.ecoskills.core.persistence.PlayerToggles
import com.willfp.ecoskills.magic.service.MagicAmountService
import com.willfp.ecoskills.magic.service.MagicService
import com.willfp.ecoskills.skills.service.LeaderboardService
import com.willfp.ecoskills.skills.service.PlayerResetService
import com.willfp.ecoskills.skills.service.ProgressService
import com.willfp.ecoskills.skills.service.SkillService
import com.willfp.ecoskills.stats.service.StatLevelService
import com.willfp.ecoskills.stats.service.StatService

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
