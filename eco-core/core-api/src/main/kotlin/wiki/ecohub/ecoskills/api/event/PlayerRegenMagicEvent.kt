package wiki.ecohub.ecoskills.api.event

import wiki.ecohub.ecoskills.api.magic.MagicType
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/** A player is about to regenerate [amount] of a magic type. Listeners may change [amount]. */
class PlayerRegenMagicEvent(
    who: Player,
    override val magicType: MagicType,
    /** The amount to regenerate. */
    var amount: Int
) : PlayerEvent(who), MagicEvent, Cancellable {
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
