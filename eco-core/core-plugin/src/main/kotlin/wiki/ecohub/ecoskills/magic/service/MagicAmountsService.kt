package wiki.ecohub.ecoskills.magic.service

import wiki.ecohub.ecoskills.api.magic.MagicTypesManager
import wiki.ecohub.ecoskills.api.magic.MagicType as MagicTypeApi
import org.bukkit.entity.Player

/** The magic types and online players' magic, for the API. A magic type that is no longer loaded reads as empty. */
class MagicAmountsService(
    private val types: MagicService,
    private val amounts: MagicAmountService
) : MagicTypesManager {
    override fun getMagicTypes(): List<MagicType> = types.getMagicTypes()

    override fun getMagicType(id: String): MagicType? = types.getMagicType(id)

    override fun getAmount(player: Player, type: MagicTypeApi): Int =
        types.loaded(type)?.let { amounts.amount(player, it) } ?: 0

    override fun setAmount(player: Player, type: MagicTypeApi, amount: Int) {
        types.loaded(type)?.let { amounts.set(player, it, amount) }
    }

    override fun giveAmount(player: Player, type: MagicTypeApi, amount: Int) {
        types.loaded(type)?.let { amounts.give(player, it, amount) }
    }

    override fun getLimit(player: Player, type: MagicTypeApi): Int =
        types.loaded(type)?.let { amounts.limit(player, it) } ?: 0
}
