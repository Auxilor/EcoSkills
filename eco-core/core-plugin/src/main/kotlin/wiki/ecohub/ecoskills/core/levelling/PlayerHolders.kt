package wiki.ecohub.ecoskills.core.levelling

import org.bukkit.World
import org.bukkit.entity.Player
import wiki.ecohub.rules.holder.Holder
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.SimpleProvidedHolder

/** The effects holders a player gets: one for each effect and stat they have a level in. */
class PlayerHolders(
    private val disabledIn: (World) -> Boolean,
    private val sources: List<(Player) -> List<Holder>>
) {
    fun holders(player: Player): List<ProvidedHolder> = if (disabledIn(player.world)) {
        emptyList()
    } else {
        sources.flatMap { it(player) }.map { SimpleProvidedHolder(it) }
    }
}
