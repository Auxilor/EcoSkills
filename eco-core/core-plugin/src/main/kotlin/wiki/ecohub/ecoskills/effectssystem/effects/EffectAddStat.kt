package wiki.ecohub.ecoskills.effectssystem.effects

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoskills.api.modifiers.ModifierOperation
import wiki.ecohub.ecoskills.api.modifiers.StatModifier
import wiki.ecohub.ecoskills.stats.service.StatModifierService
import wiki.ecohub.ecoskills.stats.service.StatService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Identifiers
import wiki.ecohub.rules.effect.RunOrder
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

class EffectAddStat(
    private val stats: StatService,
    private val modifiers: StatModifierService
) : Effect<NoCompileData>("add_stat") {
    override val description = "Adds a flat amount to one of the player's stats while the holder is active."

    override val categories = setOf("player")

    override val runOrder = RunOrder.START

    override val arguments = arguments {
        require(
            name = "stat",
            message = "You must specify the stat!",
            description = "The stat to modify.",
            type = ArgType.STRING
        )
        require(
            name = "amount",
            message = "You must specify the amount to add/remove!",
            description = "The amount to add to the stat. Use a negative value to remove.",
            type = ArgType.EXPRESSION,
            example = "5 + %level%"
        )
    }

    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ) {
        val player = dispatcher.get<Player>() ?: return
        val stat = stats.getStat(config.getString("stat")) ?: return

        modifiers.add(
            player.uniqueId,
            StatModifier(
                uuid = identifiers.uuid,
                stat = stat,
                modifier = config.getDoubleFromExpression("amount", player),
                operation = ModifierOperation.ADD
            )
        )
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        dispatcher.get<Player>()?.let { modifiers.remove(player = it.uniqueId, uuid = identifiers.uuid) }
    }
}
