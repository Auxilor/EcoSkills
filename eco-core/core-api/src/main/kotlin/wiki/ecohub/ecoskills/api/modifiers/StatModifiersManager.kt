package wiki.ecohub.ecoskills.api.modifiers

import wiki.ecohub.ecoskills.api.stat.Stat
import org.bukkit.entity.Player
import java.util.UUID

/** Online players' stat modifiers. Modifiers are kept until removed or the player quits. */
interface StatModifiersManager {
    /** Adds [modifier], replacing any with the same UUID. */
    fun addModifier(player: Player, modifier: StatModifier)

    /** @return The modifier removed, or null if there was none. */
    fun removeModifier(player: Player, uuid: UUID): StatModifier?

    /** [player]'s modifier with [uuid], or null when there is none. */
    fun getModifier(player: Player, uuid: UUID): StatModifier?

    /** Every modifier [player] has. */
    fun getModifiers(player: Player): List<StatModifier>

    /** Every modifier [player] has on [stat]. */
    fun getModifiers(player: Player, stat: Stat): List<StatModifier>
}
