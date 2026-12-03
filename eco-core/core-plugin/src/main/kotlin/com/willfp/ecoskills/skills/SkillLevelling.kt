package com.willfp.ecoskills.skills

import com.willfp.ecoskills.api.event.PlayerSkillLevelUpEvent
import com.willfp.ecoskills.api.event.PlayerSkillXPGainEvent
import com.willfp.ecoskills.api.getSkillLevel
import com.willfp.ecoskills.api.giveSkillXP
import com.willfp.ecoskills.plugin
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.LevelledKind
import wiki.ecohub.modules.progression.XpMultipliers

/**
 * EcoSkills' skills as a levelled kind: `has_skill_level`, `level_up_skill`, `gain_skill_xp`,
 * `give_skill_xp` and `skill_xp_multiplier`. `give_skill_xp` bypasses XP multipliers and cannot
 * be cancelled; `give_skill_xp_naturally` is the one that can.
 */
internal object SkillLevelling : LevelledKind<Skill>(
    name = "skill",
    plural = "skills",
    levelUpEvent = PlayerSkillLevelUpEvent::class.java,
    xpGainEvent = PlayerSkillXPGainEvent::class.java
) {
    override fun get(id: String): Skill? = Skills.getByID(id)

    override fun all(): Collection<Skill> = Skills.values()

    override fun levelOf(player: Player, levelled: Skill): Int = player.getSkillLevel(levelled)

    override fun giveXp(player: Player, levelled: Skill, amount: Double) = player.giveSkillXP(levelled, amount)
}

/** This player's skill XP multiplier from permissions. */
val Player.skillXPMultiplier: Double
    get() = XpMultipliers.multiplierOf(this, plugin)
