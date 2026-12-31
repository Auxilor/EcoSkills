package wiki.ecohub.ecoskills.magic.service

import wiki.ecohub.ecoskills.api.event.PlayerRegenMagicEvent
import wiki.ecohub.ecoskills.core.event.EventDispatcher
import wiki.ecohub.ecoskills.magic.model.clampMagic
import wiki.ecohub.ecoskills.magic.model.shouldRegen
import org.bukkit.entity.Player
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.ceil

/** How much of each magic type each player holds. Held in memory only. */
class MagicAmountService(
    private val events: EventDispatcher,
    private val evaluate: (String, Player) -> Double
) {
    private val amounts = ConcurrentHashMap<UUID, MutableMap<MagicType, Int>>()

    fun amount(player: Player, type: MagicType): Int = amounts[player.uniqueId]?.get(type) ?: 0

    /** Sets [player]'s [type] to [amount], kept within 0 and their limit. */
    fun set(player: Player, type: MagicType, amount: Int) {
        amounts.computeIfAbsent(player.uniqueId) { ConcurrentHashMap() }[type] = clampMagic(amount, limit(player, type))
    }

    fun give(player: Player, type: MagicType, amount: Int) {
        set(player, type, amount(player, type) + amount)
    }

    /** The most of [type] [player] can hold. */
    fun limit(player: Player, type: MagicType): Int = evaluate(type.limit, player).toInt()

    /** One second of [type] regenerating for [player], through [PlayerRegenMagicEvent], which can cancel it. */
    fun regen(player: Player, type: MagicType) {
        val regen = ceil(evaluate(type.regenRate, player)).toInt()

        if (!shouldRegen(regen = regen, current = amount(player, type), limit = limit(player, type))) {
            return
        }

        val event = PlayerRegenMagicEvent(player, type, regen)

        if (events.dispatch(event)) {
            give(player, type, event.amount)
        }
    }

    /** Fills every join-on-full type in [types] for [player]. */
    fun fillJoinOnFull(player: Player, types: List<MagicType>) {
        for (type in types.filter { it.joinOnFull }) {
            set(player, type, limit(player, type))
        }
    }

    /** Forgets [player]'s join-on-full types; the rest stay until the server stops. */
    fun clearJoinOnFull(player: Player) {
        amounts.computeIfPresent(player.uniqueId) { _, values ->
            values.keys.removeIf { it.joinOnFull }
            values.ifEmpty { null }
        }
    }
}
