package wiki.ecohub.ecoskills.stats.service

import wiki.ecohub.ecoskills.api.modifiers.StatModifier
import wiki.ecohub.ecoskills.api.stat.Stat as StatApi
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** Each online player's stat modifiers, kept until removed or the player quits. */
class StatModifierService {
    private val modifiers = ConcurrentHashMap<UUID, MutableMap<UUID, StatModifier>>()

    /** Adds [modifier], replacing any with the same UUID. */
    fun add(player: UUID, modifier: StatModifier) {
        modifiers.computeIfAbsent(player) { ConcurrentHashMap() }[modifier.uuid] = modifier
    }

    fun remove(player: UUID, uuid: UUID): StatModifier? = modifiers[player]?.remove(uuid)

    fun get(player: UUID, uuid: UUID): StatModifier? = modifiers[player]?.get(uuid)

    fun all(player: UUID): List<StatModifier> = modifiers[player]?.values.orEmpty().toList()

    fun forStat(player: UUID, stat: StatApi): List<StatModifier> = all(player).filter { it.stat.id == stat.id }

    /** Forgets every modifier [player] has. */
    fun clear(player: UUID) {
        modifiers.remove(player)
    }
}
