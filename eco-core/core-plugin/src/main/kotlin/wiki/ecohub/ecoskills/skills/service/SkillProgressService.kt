package wiki.ecohub.ecoskills.skills.service

import wiki.ecohub.ecoskills.api.progress.SkillProgressManager
import wiki.ecohub.ecoskills.api.skill.Skill as SkillApi
import org.bukkit.OfflinePlayer

/** Players' levels and XP in skills, for the API. A skill that is no longer loaded reads as level 0. */
class SkillProgressService(
    private val skills: SkillService,
    private val progress: ProgressService
) : SkillProgressManager {
    override fun getLevel(player: OfflinePlayer, skill: SkillApi): Int =
        skills.loaded(skill)?.let { progress.level(player, it) } ?: 0

    override fun setLevel(player: OfflinePlayer, skill: SkillApi, level: Int) {
        skills.loaded(skill)?.let { progress.set(player, it, SkillLevel(level, 0.0)) }
    }

    override fun getXp(player: OfflinePlayer, skill: SkillApi): Double =
        skills.loaded(skill)?.let { progress.xpOf(player, it) } ?: 0.0

    override fun getRequiredXp(player: OfflinePlayer, skill: SkillApi): Double =
        skills.loaded(skill)?.let { progress.requiredXp(player, it) } ?: Double.POSITIVE_INFINITY

    override fun getProgress(player: OfflinePlayer, skill: SkillApi): Double =
        skills.loaded(skill)?.let { progress.progress(player, it) } ?: 0.0

    override fun getTotalLevel(player: OfflinePlayer): Int = progress.totalLevel(player, skills.getSkills())

    override fun gainXp(player: OfflinePlayer, skill: SkillApi, xp: Double) {
        skills.loaded(skill)?.let { progress.gainXp(player, it, xp) }
    }

    override fun giveXp(player: OfflinePlayer, skill: SkillApi, xp: Double) {
        skills.loaded(skill)?.let { progress.giveXp(player, it, xp) }
    }

    override fun reset(player: OfflinePlayer, skill: SkillApi) {
        skills.loaded(skill)?.let { progress.reset(player, it) }
    }
}
