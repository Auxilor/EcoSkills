package wiki.ecohub.ecoskills.magic.model

/** If a player on [current] of [limit] magic regenerates [regen]: anything but gaining past a full bar. */
fun shouldRegen(regen: Int, current: Int, limit: Int): Boolean = regen < 0 || current < limit

/** [amount] kept within 0 and [limit]. */
fun clampMagic(amount: Int, limit: Int): Int = amount.coerceIn(minimumValue = 0, maximumValue = limit.coerceAtLeast(0))
