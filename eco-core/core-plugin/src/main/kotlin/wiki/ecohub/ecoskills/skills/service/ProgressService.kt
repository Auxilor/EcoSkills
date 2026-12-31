package wiki.ecohub.ecoskills.skills.service

import wiki.ecohub.core.platform.isTickThread
import wiki.ecohub.ecoskills.api.event.PlayerSkillResetEvent
import wiki.ecohub.ecoskills.core.event.EventDispatcher
import wiki.ecohub.ecoskills.core.persistence.LevelStore
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.curve.LevelProgression
import wiki.ecohub.modules.progression.curve.StopReason

/** Players' levels and XP in skills: gaining XP, levelling up, setting and resetting. */
class ProgressService(
    private val store: LevelStore,
    private val events: EventDispatcher,
    private val multiplierOf: (Player) -> Double,
    private val onLevelUp: (OfflinePlayer, Skill, Int) -> Unit
) {
    fun level(player: OfflinePlayer, skill: Skill): Int = store.level(player, skill.levelKey)

    fun xpOf(player: OfflinePlayer, skill: Skill): Double = store.xpOf(player, skill.progression.xpKey)

    fun get(player: OfflinePlayer, skill: Skill): SkillLevel = SkillLevel(level(player, skill), xpOf(player, skill))

    fun set(player: OfflinePlayer, skill: Skill, level: SkillLevel) {
        require(level.level >= 0) { "Level must be positive" }
        require(level.xp >= 0) { "XP must be positive" }

        store.setLevel(player, skill.levelKey, level.level)
        store.setXp(player, skill.progression.xpKey, level.xp)
    }

    /** The XP needed to reach the level after [player]'s current one. */
    fun requiredXp(player: OfflinePlayer, skill: Skill): Double =
        skill.progression.curve.xpToReach(level(player, skill) + 1)

    /** Progress to the next level, from 0 to 1. */
    fun progress(player: OfflinePlayer, skill: Skill): Double {
        val level = level(player, skill)

        return LevelProgression.progressFraction(
            currentXp = xpOf(player, skill),
            required = skill.progression.curve.xpToReach(level + 1),
            atMaxLevel = level >= skill.maxLevel
        )
    }

    /** The sum of [player]'s levels in [skills]. */
    fun totalLevel(player: OfflinePlayer, skills: List<Skill>): Int = skills.sumOf { level(player, it) }

    /**
     * Gives XP with [player]'s XP multiplier, firing the XP gain event first; the event can change
     * the amount or cancel it. An offline player gets [xp] as it is.
     */
    fun gainXp(player: OfflinePlayer, skill: Skill, xp: Double) {
        require(xp >= 0) { "XP must be positive" }

        if (player is Player) {
            val event = SkillXpGainEvent(player, skill, xp * multiplierOf(player))

            if (events.dispatch(event)) {
                giveXp(player, skill, event.gainedXP)
            }
        } else {
            giveXp(player, skill, xp)
        }
    }

    /** Gives exactly [xp], with no multiplier and no XP gain event, levelling up as far as it reaches. */
    fun giveXp(player: OfflinePlayer, skill: Skill, xp: Double) {
        if (!xp.isFinite() || xp < 0.0) {
            return
        }

        val current = get(player, skill)
        val change = LevelProgression.progress(
            curve = skill.progression.curve,
            currentLevel = current.level,
            currentXp = current.xp,
            amount = xp
        )

        if (change.stopReason == StopReason.INVALID_REQUIREMENT) {
            skill.progression.brokenLevelWarnings.warnOnce(current.level + 1)
        }

        set(player, skill, SkillLevel(change.newLevel, change.newXp))

        for (level in change.levelsGained ?: return) {
            if (player is Player) {
                events.dispatch(SkillLevelUpEvent(player, skill, level))
            }

            onLevelUp(player, skill, level)
        }
    }

    /** Level and XP back to the start, then fires [PlayerSkillResetEvent]. */
    fun reset(player: OfflinePlayer, skill: Skill) {
        set(player, skill, SkillLevel(START_LEVEL, 0.0))
        events.dispatch(PlayerSkillResetEvent(player, skill, isAsync = !Bukkit.getServer().isTickThread()))
    }

    private companion object {
        const val START_LEVEL = 0
    }
}
