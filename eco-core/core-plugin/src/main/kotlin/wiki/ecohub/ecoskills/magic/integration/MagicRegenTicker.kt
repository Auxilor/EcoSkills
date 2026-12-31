package wiki.ecohub.ecoskills.magic.integration

import wiki.ecohub.ecoskills.core.lifecycle.Tickable
import wiki.ecohub.ecoskills.magic.service.MagicAmountService
import wiki.ecohub.ecoskills.magic.service.MagicService
import org.bukkit.Bukkit
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.runOwned

/** Regenerates every online player's magic once a second, on the thread that owns each player. */
class MagicRegenTicker(
    private val plugin: EcoPlugin,
    private val types: MagicService,
    private val amounts: MagicAmountService
) : Tickable {
    override val tickInterval = 20L

    override fun tick() {
        for (player in Bukkit.getOnlinePlayers()) {
            player.runOwned(plugin) {
                if (player.isOnline) {
                    types.getMagicTypes().forEach { amounts.regen(player, it) }
                }
            }
        }
    }
}
