package wiki.ecohub.ecoskills.effectssystem.effects

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.config.section.getIntFromExpression
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoskills.api.modifiers.ModifierOperation
import wiki.ecohub.ecoskills.api.modifiers.StatModifier
import wiki.ecohub.ecoskills.stats.service.StatModifierService
import wiki.ecohub.ecoskills.stats.service.StatService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.RunOrder
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter
import java.util.UUID

class EffectMultiplyStatTemporarily(
    private val plugin: EcoPlugin,
    private val stats: StatService,
    private val modifiers: StatModifierService
) : Effect<NoCompileData>("multiply_stat_temporarily") {
    override val description =
        "Temporarily multiplies one of the player's stats " +
            "by the given multiplier for a fixed duration."

    override val categories = setOf("player")

    override val runOrder = RunOrder.START

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "stat",
            message = "You must specify the stat!",
            description = "The stat to multiply.",
            type = ArgType.STRING
        )
        require(
            name = "multiplier",
            message = "You must specify the multiplier!",
            description = "The multiplier to apply to the stat.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% * 0.1"
        )
        require(
            name = "duration",
            message = "You must specify the duration for the boost!",
            description = "The duration in ticks that the boost lasts for.",
            type = ArgType.EXPRESSION,
            example = "20 * %level%"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player
        val stat = stats.getStat(config.getString("stat"))

        if (player == null || stat == null) {
            return false
        }
        val uuid = UUID.randomUUID()

        modifiers.add(
            player.uniqueId,
            StatModifier(uuid, stat, config.getDoubleFromExpression("multiplier", data), ModifierOperation.MULTIPLY)
        )

        plugin.scheduler.global().runLater(config.getIntFromExpression("duration", data).toLong()) {
            modifiers.remove(player.uniqueId, uuid)
        }

        return true
    }
}
