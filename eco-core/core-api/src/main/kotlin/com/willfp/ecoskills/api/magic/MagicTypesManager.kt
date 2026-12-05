package com.willfp.ecoskills.api.magic

import org.bukkit.entity.Player

/**
 * Every magic type, and how much of each online players hold. Amounts stay within 0 and the
 * player's limit; a magic type that is no longer loaded reads as empty.
 */
interface MagicTypesManager {
    /** Every magic type, sorted by ID. */
    fun getMagicTypes(): List<MagicType>

    fun getMagicType(id: String): MagicType?

    fun getAmount(player: Player, type: MagicType): Int

    fun setAmount(player: Player, type: MagicType, amount: Int)

    /** Adds [amount], which may be negative. */
    fun giveAmount(player: Player, type: MagicType, amount: Int)

    /** The most of [type] the player can hold. */
    fun getLimit(player: Player, type: MagicType): Int
}
