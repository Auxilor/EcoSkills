package wiki.ecohub.ecoskills.api.event

import wiki.ecohub.ecoskills.api.skill.Skill
import org.bukkit.OfflinePlayer
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Fired after a player's level and XP in a skill go back to the start. Asynchronous when fired off a
 * server thread, as Bukkit requires.
 */
class PlayerSkillResetEvent(
    /** The player. */
    val player: OfflinePlayer,
    override val skill: Skill,
    /** Whether the event is fired off a server thread. */
    isAsync: Boolean
) : Event(isAsync), SkillEvent {
    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list. */
    companion object {
        /** The handlers listening for this event. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
