package wiki.ecohub.ecoskills.core.combat

import org.bukkit.event.entity.EntityDamageByEntityEvent
import java.util.Collections
import java.util.WeakHashMap

/** Which attacks are skill crits, and by how much, for as long as the attack's event lives. */
class SkillCrits {
    private val multipliers = Collections.synchronizedMap(WeakHashMap<EntityDamageByEntityEvent, Double>())

    fun isCrit(event: EntityDamageByEntityEvent): Boolean = multipliers.containsKey(event)

    /** Makes [event] a skill crit, multiplying any crit multiplier it already has. */
    fun multiply(event: EntityDamageByEntityEvent, multiplier: Double) {
        multipliers[event] = (multipliers[event] ?: 1.0) * multiplier
    }
}
