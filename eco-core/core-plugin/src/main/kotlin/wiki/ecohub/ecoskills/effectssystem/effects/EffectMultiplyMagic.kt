package wiki.ecohub.ecoskills.effectssystem.effects

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoskills.magic.service.MagicAmountService
import wiki.ecohub.ecoskills.magic.service.MagicService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class EffectMultiplyMagic(
    private val types: MagicService,
    private val amounts: MagicAmountService
) : Effect<NoCompileData>("multiply_magic") {
    override val description = "Multiplies the player's current magic of the given type by the multiplier."

    override val categories = setOf("player")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "type",
            message = "You must specify the magic type!",
            description = "The magic type to multiply.",
            type = ArgType.STRING
        )
        require(
            name = "multiplier",
            message = "You must specify the multiplier!",
            description = "The multiplier to apply to the player's current magic.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% * 0.1"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player
        val type = types.getMagicType(config.getString("type").lowercase())

        if (player == null || type == null) {
            return false
        }
        val multiplier = config.getDoubleFromExpression("multiplier", data)

        amounts.set(player, type, (amounts.amount(player, type) * multiplier).toInt())

        return true
    }
}
