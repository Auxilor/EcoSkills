package wiki.ecohub.ecoskills.commands

import wiki.ecohub.ecoskills.skills.service.SkillServices
import wiki.ecohub.ecoskills.stats.service.StatServices
import wiki.ecohub.ecoskills.magic.service.MagicServices
import wiki.ecohub.ecoskills.api.menu.SkillMenusManager
import wiki.ecohub.ecoskills.core.persistence.PlayerToggles
import wiki.ecohub.ecoskills.skills.service.PlayerResetService

/** What the commands read and change. */
class CommandServices(
    val skills: SkillServices,
    val stats: StatServices,
    val magic: MagicServices,
    val resets: PlayerResetService,
    val toggles: PlayerToggles,
    val navigation: SkillMenusManager
)
