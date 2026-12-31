package wiki.ecohub.ecoskills.effectssystem.conditions

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoskills.magic.service.MagicAmountService
import wiki.ecohub.ecoskills.magic.service.MagicService
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

class ConditionAboveMagic(
    private val types: MagicService,
    private val amounts: MagicAmountService
) : Condition<NoCompileData>("above_magic") {
    override val description = "Passes when the player's magic of the given type is at or above the minimum amount."

    override val categories = setOf("player")

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the magic type!",
            description = "The magic type to check.",
            type = ArgType.STRING
        )
        require(
            name = "amount",
            message = "You must specify the amount!",
            description = "The minimum amount of magic required.",
            type = ArgType.EXPRESSION,
            example = "50 + %level%"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>()
        val type = types.getMagicType(config.getString("type").lowercase())

        if (player == null || type == null) {
            return false
        }

        return amounts.amount(player, type) >= config.getIntFromExpression("amount", player)
    }
}
