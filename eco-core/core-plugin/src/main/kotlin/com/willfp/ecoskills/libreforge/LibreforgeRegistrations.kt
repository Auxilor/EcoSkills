package com.willfp.ecoskills.libreforge

import com.willfp.ecoskills.core.combat.SkillCrits
import com.willfp.ecoskills.libreforge.conditions.ConditionAboveMagic
import com.willfp.ecoskills.libreforge.conditions.ConditionBelowMagic
import com.willfp.ecoskills.libreforge.conditions.ConditionStatAbove
import com.willfp.ecoskills.libreforge.conditions.ConditionStatBelow
import com.willfp.ecoskills.libreforge.conditions.ConditionStatEquals
import com.willfp.ecoskills.libreforge.effects.EffectAddStat
import com.willfp.ecoskills.libreforge.effects.EffectAddStatTemporarily
import com.willfp.ecoskills.libreforge.effects.EffectGiveMagic
import com.willfp.ecoskills.libreforge.effects.EffectGiveSkillXpNaturally
import com.willfp.ecoskills.libreforge.effects.EffectMagicRegenMultiplier
import com.willfp.ecoskills.libreforge.effects.EffectMakeSkillCrit
import com.willfp.ecoskills.libreforge.effects.EffectMultiplyAllStats
import com.willfp.ecoskills.libreforge.effects.EffectMultiplyMagic
import com.willfp.ecoskills.libreforge.effects.EffectMultiplyStat
import com.willfp.ecoskills.libreforge.effects.EffectMultiplyStatTemporarily
import com.willfp.ecoskills.libreforge.filters.FilterMagicType
import com.willfp.ecoskills.libreforge.filters.FilterSkill
import com.willfp.ecoskills.libreforge.filters.FilterSkillCrit
import com.willfp.ecoskills.libreforge.triggers.TriggerRegenMagic
import com.willfp.ecoskills.magic.service.MagicAmountService
import com.willfp.ecoskills.magic.service.MagicService
import com.willfp.ecoskills.skills.integration.SkillLevelling
import com.willfp.ecoskills.skills.service.ProgressService
import com.willfp.ecoskills.skills.service.SkillService
import com.willfp.ecoskills.stats.service.StatLevelService
import com.willfp.ecoskills.stats.service.StatModifierService
import com.willfp.ecoskills.stats.service.StatService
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
