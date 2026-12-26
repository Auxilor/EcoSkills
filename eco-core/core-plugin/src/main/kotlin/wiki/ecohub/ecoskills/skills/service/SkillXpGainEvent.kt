package wiki.ecohub.ecoskills.skills.service

import wiki.ecohub.ecoskills.api.event.PlayerSkillXPGainEvent
import org.bukkit.entity.Player
import wiki.ecohub.modules.progression.level.XpGainEvent

/** [PlayerSkillXPGainEvent] as the progression module's XP gain event, for the skill levelled kind. */
class SkillXpGainEvent(
    player: Player,
    override val levelled: Skill,
    gainedXp: Double
) : PlayerSkillXPGainEvent(player, levelled, gainedXp), XpGainEvent<Skill> {
    override var xp: Double
        get() = gainedXP
        set(value) {
            gainedXP = value
        }
}
