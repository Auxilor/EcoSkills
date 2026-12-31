package wiki.ecohub.ecoskills.effectssystem.arguments

import org.bukkit.entity.Player
import wiki.ecohub.config.ConfigurableElement
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoskills.magic.service.MagicAmountService
import wiki.ecohub.ecoskills.magic.service.MagicType
import wiki.ecohub.rules.argument.EffectArgument
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.trigger.DispatchedTrigger

/** `<type>_cost`: the effect runs only if the player has this much of the magic type, which it then takes. */
class EffectArgumentMagicCost(
    private val type: MagicType,
    private val amounts: MagicAmountService
) : EffectArgument<NoCompileData>("${type.id}_cost") {
    override fun isMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: NoCompileData): Boolean {
        val player = trigger.dispatcher.get<Player>() ?: return false

        return amounts.amount(player, type) >= element.config.getIntFromExpression("${type.id}_cost", player)
    }

    override fun ifMet(element: ConfigurableElement, trigger: DispatchedTrigger, compileData: NoCompileData) {
        val player = trigger.dispatcher.get<Player>() ?: return

        amounts.give(player, type, -element.config.getIntFromExpression("${type.id}_cost", player))
    }
}
