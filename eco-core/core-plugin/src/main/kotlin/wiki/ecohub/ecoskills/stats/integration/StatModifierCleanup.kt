package wiki.ecohub.ecoskills.stats.integration

import wiki.ecohub.ecoskills.stats.service.StatModifierService
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerQuitEvent

/** Forgets a player's stat modifiers when they quit. */
class StatModifierCleanup(private val modifiers: StatModifierService) : Listener {
    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        modifiers.clear(event.player.uniqueId)
    }
}
