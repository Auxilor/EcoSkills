package wiki.ecohub.ecoskills.api.event

import wiki.ecohub.ecoskills.api.skill.Skill
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerEvent

/** An event about one online player and one skill. */
abstract class PlayerSkillEvent(
    who: Player,
    override val skill: Skill
) : PlayerEvent(who), SkillEvent
