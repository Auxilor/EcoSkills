package wiki.ecohub.ecoskills.effectssystem

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ecoskills.core.combat.SkillCrits
import wiki.ecohub.ecoskills.effectssystem.conditions.ConditionAboveMagic
import wiki.ecohub.ecoskills.effectssystem.conditions.ConditionBelowMagic
import wiki.ecohub.ecoskills.effectssystem.conditions.ConditionStatAbove
import wiki.ecohub.ecoskills.effectssystem.conditions.ConditionStatBelow
import wiki.ecohub.ecoskills.effectssystem.conditions.ConditionStatEquals
import wiki.ecohub.ecoskills.effectssystem.effects.EffectAddStat
import wiki.ecohub.ecoskills.effectssystem.effects.EffectAddStatTemporarily
import wiki.ecohub.ecoskills.effectssystem.effects.EffectGiveMagic
import wiki.ecohub.ecoskills.effectssystem.effects.EffectGiveSkillXpNaturally
import wiki.ecohub.ecoskills.effectssystem.effects.EffectMagicRegenMultiplier
import wiki.ecohub.ecoskills.effectssystem.effects.EffectMakeSkillCrit
import wiki.ecohub.ecoskills.effectssystem.effects.EffectMultiplyAllStats
import wiki.ecohub.ecoskills.effectssystem.effects.EffectMultiplyMagic
import wiki.ecohub.ecoskills.effectssystem.effects.EffectMultiplyStat
import wiki.ecohub.ecoskills.effectssystem.effects.EffectMultiplyStatTemporarily
import wiki.ecohub.ecoskills.effectssystem.filters.FilterMagicType
import wiki.ecohub.ecoskills.effectssystem.filters.FilterSkill
import wiki.ecohub.ecoskills.effectssystem.filters.FilterSkillCrit
import wiki.ecohub.ecoskills.effectssystem.triggers.TriggerRegenMagic
import wiki.ecohub.ecoskills.magic.service.MagicServices
import wiki.ecohub.ecoskills.skills.integration.SkillLevelling
import wiki.ecohub.ecoskills.skills.service.SkillServices
import wiki.ecohub.ecoskills.stats.service.StatServices
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.trigger.Triggers

/**
 * Every effects system node EcoSkills adds, except each magic type's `<type>_cost` argument, which its
 * loader registers.
 */
class EffectsSystemRegistrations(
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
