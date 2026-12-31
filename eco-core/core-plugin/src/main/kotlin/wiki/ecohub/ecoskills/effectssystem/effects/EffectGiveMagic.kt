package wiki.ecohub.ecoskills.effectssystem.effects

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoskills.magic.service.MagicAmountService
import wiki.ecohub.ecoskills.magic.service.MagicService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class EffectGiveMagic(
    private val types: MagicService,
    private val amounts: MagicAmountService
) : Effect<NoCompileData>("give_magic") {
    override val description = "Gives the player a flat amount of magic of the given type."

    override val categories = setOf("player")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the magic type!",
            description = "The magic type to give.",
            type = ArgType.STRING
        )
        require(
            name = "amount",
            message = "You must specify the amount to add / subtract!",
            description = "The amount of magic to add. Use a negative value to subtract.",
            type = ArgType.EXPRESSION,
            example = "10 + %level%"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player
        val type = types.getMagicType(config.getString("type").lowercase())

        if (player == null || type == null) {
            return false
        }

        amounts.give(player, type, config.getIntFromExpression("amount", data))

        return true
    }
}
