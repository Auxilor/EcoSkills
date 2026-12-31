package wiki.ecohub.ecoskills.effectssystem.triggers

import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import wiki.ecohub.ecoskills.api.event.PlayerRegenMagicEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

object TriggerRegenMagic : Trigger("regen_magic") {
    override val description = "Fires when the player regenerates magic over time."

    override val categories = setOf("player")

    override val parameterDescriptions = mapOf(
        TriggerParameter.VALUE to "The amount of magic regenerated."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.LOCATION,
        TriggerParameter.EVENT,
        TriggerParameter.VALUE
    )

    /** Late enough that the `magic_regen_multiplier` effect has changed the amount. */
    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    fun handle(event: PlayerRegenMagicEvent) {
        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                location = player.location,
                event = event,
                value = event.amount.toDouble()
            )
        )
    }
}
