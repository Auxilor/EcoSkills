package wiki.ecohub.ecoskills.api.modifiers

import wiki.ecohub.ecoskills.api.stat.Stat
import java.util.UUID

/** A change to a player's [stat], kept until removed or the player quits. */
data class StatModifier(
    /** Identifies the modifier, so it can be replaced or removed. */
    val uuid: UUID,

    /** The stat it changes. */
    val stat: Stat,

    /** The amount to add, or the factor to multiply by. */
    val modifier: Double,

    /** How [modifier] is applied. */
    val operation: ModifierOperation
)
