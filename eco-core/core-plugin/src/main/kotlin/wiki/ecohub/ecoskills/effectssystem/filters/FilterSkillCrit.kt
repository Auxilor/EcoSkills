package wiki.ecohub.ecoskills.effectssystem.filters

import org.bukkit.event.entity.EntityDamageByEntityEvent
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoskills.core.combat.SkillCrits
import wiki.ecohub.rules.filter.Filter
import wiki.ecohub.rules.trigger.TriggerData

class FilterSkillCrit(private val crits: SkillCrits) : Filter<NoCompileData, Boolean>("skill_crit") {
    override val description = "Matches when whether the triggering attack was a skill crit equals the given value."

    override val categories = setOf("combat")

    override val valueType = ArgType.BOOLEAN

    override val additionalInfo = listOf(
        "Passes automatically when the trigger event is not a damage event."
    )

    override fun getValue(config: Config, data: TriggerData?, key: String): Boolean = config.getBool(key)

    override fun isMet(data: TriggerData, value: Boolean, compileData: NoCompileData): Boolean {
        val event = data.event as? EntityDamageByEntityEvent ?: return true

        return crits.isCrit(event) == value
    }
}
