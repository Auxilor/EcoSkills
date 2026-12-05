package com.willfp.ecoskills.api.modifiers

import com.willfp.ecoskills.api.stat.Stat
import org.bukkit.entity.Player
import java.util.UUID

/** Online players' stat modifiers. Modifiers are kept until removed or the player quits. */
interface StatModifiersManager {
    /** Adds [modifier], replacing any with the same UUID. */
    fun addModifier(player: Player, modifier: StatModifier)

    /** @return The modifier removed, or null if there was none. */
    fun removeModifier(player: Player, uuid: UUID): StatModifier?

    fun getModifier(player: Player, uuid: UUID): StatModifier?

    fun getModifiers(player: Player): List<StatModifier>

    fun getModifiers(player: Player, stat: Stat): List<StatModifier>
}
