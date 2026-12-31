package wiki.ecohub.ecoskills.api.event

import wiki.ecohub.ecoskills.api.skill.Skill
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList

/** A player reached [level] in a skill. Fired once for every level crossed. */
open class PlayerSkillLevelUpEvent(
    who: Player,
    skill: Skill,
    /** The level reached. */
    val level: Int
) : PlayerSkillEvent(who, skill) {
    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list. */
    companion object {
        /** The handlers listening for this event. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
