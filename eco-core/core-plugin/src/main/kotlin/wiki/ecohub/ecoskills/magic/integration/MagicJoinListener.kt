package wiki.ecohub.ecoskills.magic.integration

import wiki.ecohub.ecoskills.magic.service.MagicAmountService
import wiki.ecohub.ecoskills.magic.service.MagicService
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerQuitEvent
import wiki.ecohub.core.plugin.EcoPlugin

/** Fills join-on-full magic types shortly after a player joins, and forgets them on quit. */
class MagicJoinListener(
    private val plugin: EcoPlugin,
    private val types: MagicService,
    private val amounts: MagicAmountService
) : Listener {
    @EventHandler
    fun onJoin(event: PlayerJoinEvent) {
        plugin.scheduler.onEntity(event.player).runLater(JOIN_DELAY) {
            amounts.fillJoinOnFull(event.player, types.getMagicTypes())
        }
    }

    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        amounts.clearJoinOnFull(event.player)
    }

    private companion object {
        const val JOIN_DELAY = 2L
    }
}
