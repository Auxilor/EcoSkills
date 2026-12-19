package wiki.ecohub.ecoskills.libreforge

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
import wiki.ecohub.ecoskills.magic.service.MagicAmountService
import wiki.ecohub.ecoskills.magic.service.MagicService
import wiki.ecohub.ecoskills.skills.integration.SkillLevelling
import wiki.ecohub.ecoskills.skills.service.ProgressService
import wiki.ecohub.ecoskills.skills.service.SkillService
import wiki.ecohub.ecoskills.stats.service.StatLevelService
import wiki.ecohub.ecoskills.stats.service.StatModifierService
import wiki.ecohub.ecoskills.stats.service.StatService
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.trigger.Triggers

/**
 * Every libreforge node EcoSkills adds, except each magic type's `<type>_cost` argument, which its
 * loader registers.
 */
@Suppress("LongParameterList")
class LibreforgeRegistrations(
    private val plugin: EcoPlugin,
    private val skills: SkillService,
    private val progress: ProgressService,
    private val levelling: SkillLevelling,
    private val stats: StatService,
    private val statLevels: StatLevelService,
    private val modifiers: StatModifierService,
    private val magicTypes: MagicService,
    private val magic: MagicAmountService,
    private val crits: SkillCrits
) {
    fun register() {
        Effects.register(EffectAddStat(stats, modifiers))
        Effects.register(EffectMultiplyStat(stats, modifiers))
        Effects.register(EffectMultiplyAllStats(stats, modifiers))
        Effects.register(EffectMakeSkillCrit(crits))
        Effects.register(EffectGiveMagic(magicTypes, magic))
        Effects.register(EffectMultiplyMagic(magicTypes, magic))
        Effects.register(EffectGiveSkillXpNaturally(skills, progress))
        Effects.register(EffectAddStatTemporarily(plugin, stats, modifiers))
        Effects.register(EffectMultiplyStatTemporarily(plugin, stats, modifiers))
        Effects.register(EffectMagicRegenMultiplier(magicTypes))
        Conditions.register(ConditionStatAbove(stats, statLevels))
        Conditions.register(ConditionStatBelow(stats, statLevels))
        Conditions.register(ConditionStatEquals(stats, statLevels))
        Conditions.register(ConditionBelowMagic(magicTypes, magic))
        Conditions.register(ConditionAboveMagic(magicTypes, magic))
        levelling.register(plugin)
        Triggers.register(TriggerRegenMagic)
        Filters.register(FilterSkill)
        Filters.register(FilterSkillCrit(crits))
        Filters.register(FilterMagicType)
    }
}
