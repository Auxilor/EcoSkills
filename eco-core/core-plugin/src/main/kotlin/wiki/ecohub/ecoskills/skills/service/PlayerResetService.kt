package wiki.ecohub.ecoskills.skills.service

import wiki.ecohub.ecoskills.stats.service.StatServices
import wiki.ecohub.ecoskills.effects.service.EffectServices
import wiki.ecohub.ecoskills.api.progress.SkillResetsManager
import org.bukkit.OfflinePlayer

/** Resets a player's skills, stats and effects, or works their stats and effects out again from their skills. */
class PlayerResetService(
    private val skills: SkillServices,
    private val stats: StatServices,
    private val effects: EffectServices,
    private val levelUps: LevelUpService
) : SkillResetsManager {
    /** Every skill, base stat and effect back to the start. */
    override fun resetAll(player: OfflinePlayer) {
        skills.loaded.getSkills().forEach { skills.progress.reset(player, it) }
        stats.loaded.getStats().forEach { stats.levels.resetBase(player, it) }
        effects.loaded.getEffects().forEach { effects.levels.reset(player, it) }
    }

    /** Base stats and effects back to the start, then every reward [player]'s skill levels give. */
    override fun recount(player: OfflinePlayer) {
        stats.loaded.getStats().forEach { stats.levels.resetBase(player, it) }
        effects.loaded.getEffects().forEach { effects.levels.reset(player, it) }

        for (skill in skills.loaded.getSkills()) {
            for (level in 1..skills.progress.level(player, skill)) {
                levelUps.giveRewards(player, skill, level)
            }
        }
    }
}
