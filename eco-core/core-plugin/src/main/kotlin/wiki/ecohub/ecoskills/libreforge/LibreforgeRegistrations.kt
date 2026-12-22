package wiki.ecohub.ecoskills.libreforge

import wiki.ecohub.ecoskills.skills.service.SkillServices
import wiki.ecohub.ecoskills.stats.service.StatServices
import wiki.ecohub.ecoskills.magic.service.MagicServices
import wiki.ecohub.ecoskills.core.combat.SkillCrits
import wiki.ecohub.ecoskills.libreforge.conditions.ConditionAboveMagic
import wiki.ecohub.ecoskills.libreforge.conditions.ConditionBelowMagic
import wiki.ecohub.ecoskills.libreforge.conditions.ConditionStatAbove
import wiki.ecohub.ecoskills.libreforge.conditions.ConditionStatBelow
import wiki.ecohub.ecoskills.libreforge.conditions.ConditionStatEquals
import wiki.ecohub.ecoskills.libreforge.effects.EffectAddStat
import wiki.ecohub.ecoskills.libreforge.effects.EffectAddStatTemporarily
import wiki.ecohub.ecoskills.libreforge.effects.EffectGiveMagic
import wiki.ecohub.ecoskills.libreforge.effects.EffectGiveSkillXpNaturally
import wiki.ecohub.ecoskills.libreforge.effects.EffectMagicRegenMultiplier
import wiki.ecohub.ecoskills.libreforge.effects.EffectMakeSkillCrit
import wiki.ecohub.ecoskills.libreforge.effects.EffectMultiplyAllStats
import wiki.ecohub.ecoskills.libreforge.effects.EffectMultiplyMagic
import wiki.ecohub.ecoskills.libreforge.effects.EffectMultiplyStat
import wiki.ecohub.ecoskills.libreforge.effects.EffectMultiplyStatTemporarily
import wiki.ecohub.ecoskills.libreforge.filters.FilterMagicType
import wiki.ecohub.ecoskills.libreforge.filters.FilterSkill
import wiki.ecohub.ecoskills.libreforge.filters.FilterSkillCrit
import wiki.ecohub.ecoskills.libreforge.triggers.TriggerRegenMagic
import wiki.ecohub.ecoskills.skills.integration.SkillLevelling
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.trigger.Triggers

/**
 * Every libreforge node EcoSkills adds, except each magic type's `<type>_cost` argument, which its
 * loader registers.
 */
class LibreforgeRegistrations(
    private val plugin: EcoPlugin,
    private val skills: SkillServices,
    private val levelling: SkillLevelling,
    private val stats: StatServices,
    private val magic: MagicServices,
    private val crits: SkillCrits
) {
    fun register() {
        Effects.register(EffectAddStat(stats.loaded, stats.modifiers))
        Effects.register(EffectMultiplyStat(stats.loaded, stats.modifiers))
        Effects.register(EffectMultiplyAllStats(stats.loaded, stats.modifiers))
        Effects.register(EffectMakeSkillCrit(crits))
        Effects.register(EffectGiveMagic(magic.types, magic.amounts))
        Effects.register(EffectMultiplyMagic(magic.types, magic.amounts))
        Effects.register(EffectGiveSkillXpNaturally(skills.loaded, skills.progress))
        Effects.register(EffectAddStatTemporarily(plugin, stats.loaded, stats.modifiers))
        Effects.register(EffectMultiplyStatTemporarily(plugin, stats.loaded, stats.modifiers))
        Effects.register(EffectMagicRegenMultiplier(magic.types))
        Conditions.register(ConditionStatAbove(stats.loaded, stats.levels))
        Conditions.register(ConditionStatBelow(stats.loaded, stats.levels))
        Conditions.register(ConditionStatEquals(stats.loaded, stats.levels))
        Conditions.register(ConditionBelowMagic(magic.types, magic.amounts))
        Conditions.register(ConditionAboveMagic(magic.types, magic.amounts))
        levelling.register(plugin)
        Triggers.register(TriggerRegenMagic)
        Filters.register(FilterSkill)
        Filters.register(FilterSkillCrit(crits))
        Filters.register(FilterMagicType)
    }
}
