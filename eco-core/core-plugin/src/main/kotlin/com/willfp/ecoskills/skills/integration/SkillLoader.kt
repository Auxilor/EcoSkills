package com.willfp.ecoskills.skills.integration

import com.willfp.ecoskills.core.error.LoadContext
import com.willfp.ecoskills.core.levelling.DisplaySettings
import com.willfp.ecoskills.core.levelling.LevelDescription
import com.willfp.ecoskills.core.levelling.descriptionPlaceholders
import com.willfp.ecoskills.core.menu.iconSettings
import com.willfp.ecoskills.core.persistence.SkillDataKeys
import com.willfp.ecoskills.core.registry.ConfigLoader
import com.willfp.ecoskills.effects.service.EffectService
import com.willfp.ecoskills.skills.model.RewardWindow
import com.willfp.ecoskills.skills.model.formulaLevelFor
import com.willfp.ecoskills.skills.service.Skill
import com.willfp.ecoskills.skills.service.SkillDisplay
import com.willfp.ecoskills.skills.service.SkillLevelUp
import com.willfp.ecoskills.skills.service.SkillLore
import com.willfp.ecoskills.skills.service.SkillProgression
import com.willfp.ecoskills.skills.service.SkillReward
import com.willfp.ecoskills.stats.service.StatService
import org.bukkit.OfflinePlayer
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.math.evaluateExpression
import wiki.ecohub.modules.progression.placeholder.BrokenLevelWarnings
import wiki.ecohub.modules.progression.curve.LevelCurves
import wiki.ecohub.modules.progression.level.LevelInjectable
import wiki.ecohub.modules.progression.placeholder.getStringsForLevel
import wiki.ecohub.rules.chain.NormalExecutorFactory
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.counter.Counters
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.ui.placeholder.placeholderContext
import wiki.ecohub.ui.placeholder.type.PlayerStaticPlaceholder

/**
 * Loads `skills/<id>.yml`. A skill with neither `xp-formula` nor `xp-requirements` is rejected, and
 * a reward naming no loaded stat or effect is reported and left out.
 *
 * Skills start at level 0 and have no free first level: `xp-requirements[0]` is the cost of reaching
 * level 1. Getting this wrong shifts every level's cost silently.
 */
class SkillLoader(
    private val plugin: EcoPlugin,
    private val keys: SkillDataKeys,
    private val settings: DisplaySettings,
    private val stats: StatService,
    private val effects: EffectService,
    private val levelOf: (OfflinePlayer, Skill) -> Int
) : ConfigLoader<Skill> {
    override fun load(id: String, config: Config, context: LoadContext): Skill? {
        val formula = config.getStringOrNull("xp-formula")
        val requirements = config.getDoublesOrNull("xp-requirements")

        if (formula == null && requirements == null) {
            context.violation(param = "xp-formula", message = "Skill $id has no requirements or xp formula")
            return null
        }

        lateinit var skill: Skill
        config.injectPlaceholders(PlayerStaticPlaceholder("level") { levelOf(it, skill).toString() })

        val placeholders = config.descriptionPlaceholders()

        skill = Skill(
            id = id,
            name = config.getFormattedString("name"),
            description = LevelDescription(config.getString("description"), placeholders, settings.cacheTtl),
            levelKey = keys.level(id),
            progression = progression(id, config, formula, requirements, context),
            levelUp = SkillLevelUp(
                rewards = config.getSubsections("rewards").mapNotNull { reward(it, context) },
                effects = Effects.compileChain(
                    config.getSubsections("level-up-effects"),
                    NormalExecutorFactory.create(),
                    context.violationContext
                )
            ),
            display = SkillDisplay(
                icon = config.getSubsection("gui").iconSettings(),
                isHiddenBeforeLevel1 = config.getBool("hide-before-level-1"),
                levelTitle = config.getStringOrNull("gui.level-title"),
                lore = SkillLore(
                    placeholders = placeholders,
                    guiLore = config.getStrings("gui.lore"),
                    rewardMessages = { config.getStringsForLevel("reward-messages", it) }
                )
            )
        )

        return skill
    }

    private fun progression(
        id: String,
        config: Config,
        formula: String?,
        requirements: List<Double>?,
        context: LoadContext
    ): SkillProgression {
        val parsed = LevelCurves.parse(
            formula,
            requirements,
            config.getIntOrNull("max-level"),
            startLevel = 0,
            freeFirstLevel = false
        ) { expression, level ->
            evaluateExpression(expression, placeholderContext(injectable = LevelInjectable(formulaLevelFor(level))))
        }

        for (problem in parsed.problems) {
            context.violation(param = problem.path, message = problem.message)
        }

        return SkillProgression(
            curve = parsed.curve,
            brokenLevelWarnings = BrokenLevelWarnings(plugin.logger) { level ->
                "Skill $id has an invalid xp requirement for level $level"
            },
            xpGainMethods = config.getSubsections("xp-gain-methods").mapNotNull {
                Counters.compile(it, context.violationContext)
            },
            conditions = Conditions.compile(config.getSubsections("conditions"), context.violationContext),
            xpKey = keys.skillXp(id)
        )
    }

    private fun rewardIds(): List<String> = effects.getEffects().map { it.id } + stats.getStats().map { it.id }

    private fun reward(config: Config, context: LoadContext): SkillReward? {
        val id = config.getString("reward")
        val reward = effects.getEffect(id) ?: stats.getStat(id)
            ?: return context.unknown(param = "rewards.reward", value = id, known = rewardIds())

        return SkillReward(
            reward = reward,
            levels = config.getInt("levels"),
            window = RewardWindow(
                start = config.getIntOrNull("start-level"),
                end = config.getIntOrNull("end-level"),
                every = config.getIntOrNull("every"),
                levelList = config.getIntsOrNull("level-list")
            )
        )
    }
}
