package com.willfp.ecoskills.stats.model

import com.willfp.ecoskills.api.modifiers.ModifierOperation
import com.willfp.ecoskills.api.modifiers.StatModifier

/**
 * [base] plus every [ModifierOperation.ADD] modifier, then times every [ModifierOperation.MULTIPLY]
 * one, rounded down.
 */
fun stackModifiers(base: Int, modifiers: Collection<StatModifier>): Int {
    val added = modifiers.filter { it.operation == ModifierOperation.ADD }
        .fold(base.toDouble()) { level, modifier -> level + modifier.modifier }

    return modifiers.filter { it.operation == ModifierOperation.MULTIPLY }
        .fold(added) { level, modifier -> level * modifier.modifier }
        .toInt()
}

/** How a bonus shows in `%ecoskills_<stat>_bonus%`: `+n`, `-n`, or nothing for no bonus. */
fun formatBonus(bonus: Int): String = when {
    bonus > 0 -> "+$bonus"
    bonus < 0 -> "$bonus"
    else -> ""
}
