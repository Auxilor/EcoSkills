package wiki.ecohub.ecoskills.magic.integration

import wiki.ecohub.ecoskills.magic.service.MagicAmountService
import wiki.ecohub.ecoskills.magic.service.MagicType
import org.bukkit.entity.Player
import wiki.ecohub.core.price.Price
import wiki.ecohub.core.price.PriceFactory
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderContextSupplier
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.ceil

/** Prices paid in a magic type, named by its ID. */
@LookupKey(
    "<magic>",
    description = "[Magic](https://hub.auxilor.io/wiki/ecoskills/how-to-configure-magic), such as `mana`."
)
class PriceFactoryMagic(
    private val type: MagicType,
    private val amounts: MagicAmountService
) : PriceFactory {
    override fun getNames() = listOf(type.id)

    override fun create(baseContext: PlaceholderContext, function: PlaceholderContextSupplier<Double>): Price =
        PriceMagic(baseContext) { function.get(it) }

    private inner class PriceMagic(
        private val baseContext: PlaceholderContext,
        private val function: (PlaceholderContext) -> Double
    ) : Price {
        private val multipliers = ConcurrentHashMap<UUID, Double>()

        override fun canAfford(player: Player, multiplier: Double): Boolean =
            amounts.amount(player, type) >= getRoundedValue(player, multiplier)

        override fun pay(player: Player, multiplier: Double) {
            amounts.give(player, type, -getRoundedValue(player, multiplier))
        }

        override fun giveTo(player: Player, multiplier: Double) {
            amounts.give(player, type, getRoundedValue(player, multiplier))
        }

        private fun getRoundedValue(player: Player, multiplier: Double): Int =
            ceil(getValue(player, multiplier)).toInt()

        override fun getValue(player: Player, multiplier: Double): Double =
            function(baseContext.copyWithPlayer(player)) * getMultiplier(player) * multiplier

        override fun getMultiplier(player: Player): Double = multipliers[player.uniqueId] ?: 1.0

        override fun setMultiplier(player: Player, multiplier: Double) {
            multipliers[player.uniqueId] = multiplier
        }

        override fun getIdentifier(): String = "ecoskills:${type.id}"
    }
}
