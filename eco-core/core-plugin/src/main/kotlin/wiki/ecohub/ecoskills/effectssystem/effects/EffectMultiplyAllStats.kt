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
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class EffectMultiplyAllStats(
    private val stats: StatService,
    private val modifiers: StatModifierService
) : Effect<NoCompileData>("multiply_all_stats") {
    override val description =
        "Multiplies all of the player's stats by " +
            "the given multiplier while the holder is active."

    override val categories = setOf("player")

    override val runOrder = RunOrder.START

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the multiplier!",
            description = "The multiplier to apply to every stat.",
            type = ArgType.EXPRESSION,
            example = "1 + %level% * 0.1"
        )
    }

    override val shouldReload = false

    private val active = ConcurrentHashMap<UUID, MutableSet<UUID>>()

    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ) {
        val player = dispatcher.get<Player>() ?: return
        val uuids = active.computeIfAbsent(identifiers.uuid) { ConcurrentHashMap.newKeySet() }

        for (stat in stats.getStats()) {
            val uuid = UUID.nameUUIDFromBytes("${identifiers.uuid}_${stat.id}".toByteArray())
            uuids.add(uuid)

            modifiers.add(
                player.uniqueId,
                StatModifier(
                    uuid = uuid,
                    stat = stat,
                    modifier = config.getDoubleFromExpression("multiplier", player),
                    operation = ModifierOperation.MULTIPLY
                )
            )
        }
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        val player = dispatcher.get<Player>() ?: return

        for (uuid in active.remove(identifiers.uuid) ?: return) {
            modifiers.remove(player.uniqueId, uuid)
        }
    }
}
