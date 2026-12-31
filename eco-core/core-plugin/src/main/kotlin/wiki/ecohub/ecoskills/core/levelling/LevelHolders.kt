package wiki.ecohub.ecoskills.core.levelling

import org.bukkit.NamespacedKey
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.effect.EffectList
import wiki.ecohub.rules.holder.Holder
import java.util.concurrent.ConcurrentHashMap

/** The effects holder for each level of a stat or effect, made once per level. */
class LevelHolders(
    private val effects: EffectList,
    private val conditions: ConditionList,
    private val keyOf: (Int) -> NamespacedKey
) {
    private val levels = ConcurrentHashMap<Int, Holder>()

    /** The holder at [level]; level 0 has none. */
    fun atLevel(level: Int): Holder? = if (level == 0) {
        null
    } else {
        levels.computeIfAbsent(level) { LevelHolder(keyOf(it), conditions, effects) }
    }

    private class LevelHolder(
        override val id: NamespacedKey,
        override val conditions: ConditionList,
        override val effects: EffectList
    ) : Holder
}
