package com.willfp.ecoskills.api.modifiers

import com.willfp.ecoskills.api.stat.Stat
import java.util.UUID

/** A change to a player's [stat], kept until removed or the player quits. */
data class StatModifier(
    val uuid: UUID,
    val stat: Stat,
    val modifier: Double,
    val operation: ModifierOperation
)
