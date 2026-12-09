package com.willfp.ecoskills.skills.service

import com.willfp.ecoskills.api.event.PlayerSkillLevelUpEvent
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.level.LevelUpEvent

/** [PlayerSkillLevelUpEvent] as the progression module's level-up event, for the skill levelled kind. */
class SkillLevelUpEvent(
    player: Player,
    override val levelled: Skill,
    level: Int
) : PlayerSkillLevelUpEvent(player, levelled, level), LevelUpEvent<Skill> {
    override val newLevel: Int
        get() = level
}
