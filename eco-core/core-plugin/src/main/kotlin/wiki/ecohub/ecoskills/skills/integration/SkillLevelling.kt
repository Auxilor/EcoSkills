package wiki.ecohub.ecoskills.skills.integration

import wiki.ecohub.ecoskills.skills.service.ProgressService
import wiki.ecohub.ecoskills.skills.service.Skill
import wiki.ecohub.ecoskills.skills.service.SkillLevelUpEvent
import wiki.ecohub.ecoskills.skills.service.SkillService
import wiki.ecohub.ecoskills.skills.service.SkillXpGainEvent
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.modules.progression.level.LevelledKind
import wiki.ecohub.rules.counter.Accumulator
import wiki.ecohub.rules.holder.EmptyProvidedHolder

/**
 * Skills as a levelled kind: `has_skill_level`, `level_up_skill`, `gain_skill_xp`, `give_skill_xp`
 * and `skill_xp_multiplier`. `give_skill_xp` bypasses XP multipliers and cannot be cancelled;
 * `give_skill_xp_naturally` is the one that can.
 */
class SkillLevelling(
    private val skills: SkillService,
    private val progress: ProgressService
) : LevelledKind<Skill>(
    name = "skill",
    plural = "skills",
    levelUpEvent = SkillLevelUpEvent::class.java,
    xpGainEvent = SkillXpGainEvent::class.java
) {
    override fun get(id: String): Skill? = skills.getSkill(id)

    override fun all(): Collection<Skill> = skills.getSkills()

    override fun levelOf(player: Player, levelled: Skill): Int = progress.level(player, levelled)

    override fun giveXp(player: Player, levelled: Skill, amount: Double) {
        progress.giveXp(player, levelled, amount)
    }

    /** Gives [skill] the XP from its XP gain methods, for players who meet its conditions. */
    fun accumulatorFor(plugin: EcoPlugin, skill: Skill): Accumulator = xpAccumulator(
        plugin,
        afkConfigKey = "skills.prevent-levelling-while-afk",
        ignoreCreative = true,
        canGain = { player -> skill.progression.conditions.areMet(player.toDispatcher(), EmptyProvidedHolder) }
    ) { player, xp -> progress.gainXp(player, skill, xp) }
}
