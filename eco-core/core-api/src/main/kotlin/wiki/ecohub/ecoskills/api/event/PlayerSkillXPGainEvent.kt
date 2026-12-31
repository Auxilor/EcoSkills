package wiki.ecohub.ecoskills.api.event

import wiki.ecohub.ecoskills.api.skill.Skill
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList

/**
 * A player is about to gain XP in a skill, with their XP multiplier already applied. Listeners may
 * change [gainedXP] or cancel the gain.
 */
open class PlayerSkillXPGainEvent(
    who: Player,
    skill: Skill,
    /** The XP to give. */
    var gainedXP: Double
) : PlayerSkillEvent(who, skill), Cancellable {
    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list. */
    companion object {
        /** The handlers listening for this event. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
