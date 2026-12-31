package wiki.ecohub.ecoskills.magic.integration

import wiki.ecohub.config.Config
import wiki.ecohub.core.price.PriceFactory
import wiki.ecohub.core.price.Prices
import wiki.ecohub.ecoskills.core.error.LoadContext
import wiki.ecohub.ecoskills.core.registry.ConfigLoader
import wiki.ecohub.ecoskills.effectssystem.arguments.EffectArgumentMagicCost
import wiki.ecohub.ecoskills.magic.service.MagicAmountService
import wiki.ecohub.ecoskills.magic.service.MagicType
import wiki.ecohub.rules.argument.EffectArguments
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Loads `magic_types/<id>.yml`, and registers the type's price and `<id>_cost` effect argument at
 * once: magic types load first so that stats, effects and skills can use both.
 */
class MagicTypeLoader(private val amounts: MagicAmountService) : ConfigLoader<MagicType> {
    private val priceFactories = CopyOnWriteArrayList<PriceFactory>()

    override fun load(id: String, config: Config, context: LoadContext): MagicType {
        val type = MagicType(
            id = id,
            name = config.getFormattedString("name"),
            regenRate = config.getString("regen-rate"),
            limit = config.getString("limit"),
            joinOnFull = config.getBool("join-on-full")
        )

        val priceFactory = PriceFactoryMagic(type, amounts)
        Prices.registerPriceFactory(priceFactory)
        priceFactories += priceFactory
        EffectArguments.register(EffectArgumentMagicCost(type, amounts))

        return type
    }

    /** Unregisters every price this loader registered. */
    fun unregisterAll() {
        priceFactories.forEach(Prices::unregisterPriceFactory)
        priceFactories.clear()
    }
}
