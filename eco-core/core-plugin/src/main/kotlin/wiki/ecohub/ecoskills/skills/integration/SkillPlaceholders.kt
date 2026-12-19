package wiki.ecohub.ecoskills.skills.integration

import wiki.ecohub.ecoskills.core.levelling.DisplaySettings
import wiki.ecohub.ecoskills.core.levelling.levelledPlaceholders
import wiki.ecohub.ecoskills.core.placeholders.PlaceholderSource
import wiki.ecohub.ecoskills.skills.service.LeaderboardService
import wiki.ecohub.ecoskills.skills.service.ProgressService
import wiki.ecohub.ecoskills.skills.service.SkillService
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.modules.progression.placeholder.formatXpToReach
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder

/**
 * `%ecoskills_<skill>%` and its variants, `_current_xp`, `_required_xp` and `_percentage_progress`,
 * and `%ecoskills_total_skill_level%` and `%ecoskills_average_skill_level%`.
 */
class SkillPlaceholders(
    private val skills: SkillService,
    private val progress: ProgressService,
    private val leaderboards: LeaderboardService,
    private val settings: DisplaySettings
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> = totals(plugin) +
        skills.getSkills().flatMap { skill ->
            levelledPlaceholders(plugin, skill, { progress.level(it, skill) }) { player ->
                leaderboards.positionOf(player, skill)?.toString() ?: settings.emptyPosition
            } + listOf(
                PlayerPlaceholder(plugin, "${skill.id}_current_xp") { progress.xpOf(it, skill).toNiceString() },
                PlayerPlaceholder(plugin, "${skill.id}_required_xp") { player ->
                    skill.progression.curve.formatXpToReach(progress.level(player, skill) + 1, plugin)
                },
                PlayerPlaceholder(plugin, "${skill.id}_percentage_progress") { player ->
                    (progress.progress(player, skill) * PERCENT).toNiceString()
                }
            )
        }

    private fun totals(plugin: EcoPlugin): List<Placeholder> = listOf(
        PlayerPlaceholder(plugin, "total_skill_level") { player ->
            progress.totalLevel(player, skills.getSkills()).toNiceString()
        },
        PlayerPlaceholder(plugin, "average_skill_level") { player ->
            val all = skills.getSkills()
            (progress.totalLevel(player, all).toDouble() / all.size).toNiceString()
        }
    )

    private companion object {
        const val PERCENT = 100.0
    }
}
