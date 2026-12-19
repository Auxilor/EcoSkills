package wiki.ecohub.ecoskills.skills.service

import wiki.ecohub.ecoskills.api.progress.SkillResetsManager
import wiki.ecohub.ecoskills.effects.service.EffectLevelService
import wiki.ecohub.ecoskills.effects.service.EffectService
import wiki.ecohub.ecoskills.stats.service.StatLevelService
import wiki.ecohub.ecoskills.stats.service.StatService
import org.bukkit.OfflinePlayer

/** Resets a player's skills, stats and effects, or works their stats and effects out again from their skills. */
@Suppress("LongParameterList")
class PlayerResetService(
    private val skills: SkillService,
    private val stats: StatService,
    private val effects: EffectService,
    private val progress: ProgressService,
    private val statLevels: StatLevelService,
    private val effectLevels: EffectLevelService,
    private val levelUps: LevelUpService
) : SkillResetsManager {
    /** Every skill, base stat and effect back to the start. */
    override fun resetAll(player: OfflinePlayer) {
        skills.getSkills().forEach { progress.reset(player, it) }
        stats.getStats().forEach { statLevels.resetBase(player, it) }
        effects.getEffects().forEach { effectLevels.reset(player, it) }
    }

    /** Base stats and effects back to the start, then every reward [player]'s skill levels give. */
    override fun recount(player: OfflinePlayer) {
        stats.getStats().forEach { statLevels.resetBase(player, it) }
        effects.getEffects().forEach { effectLevels.reset(player, it) }

        for (skill in skills.getSkills()) {
            for (level in 1..progress.level(player, skill)) {
                levelUps.giveRewards(player, skill, level)
            }
        }
    }
}
