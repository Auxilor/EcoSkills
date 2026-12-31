package wiki.ecohub.ecoskills.magic.service

import wiki.ecohub.ecoskills.api.magic.MagicType as MagicTypeApi

/** One loaded magic type config. */
class MagicType(
    override val id: String,
    override val name: String,
    /** How much regenerates each second, as an expression. */
    val regenRate: String,
    /** The most a player can hold, as an expression. */
    val limit: String,
    /** If players join with this magic full, and lose it when they quit. */
    val joinOnFull: Boolean
) : MagicTypeApi {
    override fun equals(other: Any?): Boolean = other is MagicType && other.id == id

    override fun hashCode(): Int = id.hashCode()
}
