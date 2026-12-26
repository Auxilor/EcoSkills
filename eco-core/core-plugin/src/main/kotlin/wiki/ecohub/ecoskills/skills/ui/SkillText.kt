package wiki.ecohub.ecoskills.skills.ui

import wiki.ecohub.ecoskills.core.levelling.DisplaySettings
import wiki.ecohub.ecoskills.core.levelling.Levelled
import wiki.ecohub.ecoskills.core.levelling.withLevelPlaceholders
import wiki.ecohub.ecoskills.core.text.replaceEach
import wiki.ecohub.ecoskills.skills.service.LeaderboardService
import wiki.ecohub.ecoskills.skills.service.ProgressService
import wiki.ecohub.ecoskills.skills.service.Skill
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.math.evaluateExpression
import wiki.ecohub.modules.progression.level.LevelInjectable
import wiki.ecohub.modules.progression.placeholder.formatXpToReach
import wiki.ecohub.ui.placeholder.placeholderContext
import wiki.ecohub.ui.text.formatEco

/** Skill text as players see it in menus and messages, with every skill placeholder filled in. */
class SkillText(
    private val plugin: EcoPlugin,
    private val progress: ProgressService,
    private val leaderboards: LeaderboardService,
    private val settings: DisplaySettings
) {
    /** The XP [player] needs for their next level in [skill], formatted. */
    fun requiredXp(player: Player, skill: Skill): String =
        skill.progression.curve.formatXpToReach(progress.level(player, skill) + 1, plugin)

    fun percentageProgress(player: Player, skill: Skill): String =
        (progress.progress(player, skill) * PERCENT).toNiceString()

    /**
     * [strings] with [skill]'s placeholders shown to [player] at [level]. `%rewards%` and
     * `%gui_lore%` lines become the reward messages and `gui.lore`, keeping their indent.
     */
    fun render(
        strings: List<String>,
        player: Player,
        skill: Skill,
        level: Int = progress.level(player, skill)
    ): List<String> {
        fun String.fill() = fillSkill(this, player, skill, level)

        return strings.asSequence()
            .map { it.fill() }
            .flatMap { line ->
                val margin = " ".repeat(line.length - line.trimStart().length)

                when {
                    line.contains("%rewards%") -> rewardMessages(skill, level, player).map { margin + it }
                    line.contains("%gui_lore%") -> skill.display.lore.guiLore.map { margin + it }
                    else -> listOf(line)
                }
            }
            .map { it.fill() }
            .toList()
            .formatEco(placeholderContext(player = player))
    }

    /** [text] with [skill]'s own placeholders at [level]: `%ecoskills_<skill>%` and `%level%`. */
    fun withLevel(text: String, skill: Skill, level: Int): String = text.withLevelPlaceholders(skill, level)

    private fun fillSkill(text: String, player: Player, skill: Skill, level: Int): String = text
        .replaceEach(
            "%percentage_progress%" to percentageProgress(player, skill),
            "%current_xp%" to progress.xpOf(player, skill).toNiceString(),
            "%required_xp%" to requiredXp(player, skill),
            "%description%" to skill.description.atLevel(level),
            "%skill%" to skill.name,
            "%rank%" to (leaderboards.positionOf(player, skill)?.toString() ?: settings.emptyPosition)
        )
        .withLevelPlaceholders(skill, level)
        .withRewardPlaceholders(skill, level)

    // Each reward's placeholders show the levels the skill has given of it by [level]; rewards of the
    // same stat or effect are added together first, so the shown level is their sum.
    private fun String.withRewardPlaceholders(skill: Skill, level: Int): String {
        val levels = mutableMapOf<Levelled, Int>()

        for (reward in skill.levelUp.rewards) {
            levels.merge(reward.reward, reward.window.timesGivenBy(level) * reward.levels, Int::plus)
        }

        return levels.entries.fold(this) { text, (reward, rewardLevel) ->
            text.withLevelPlaceholders(reward, rewardLevel)
        }
    }

    private fun rewardMessages(skill: Skill, level: Int, player: Player): List<String> {
        val context = placeholderContext(injectable = LevelInjectable(level), player = player)

        return skill.display.lore.placeholders.fold(skill.display.lore.rewardMessages(level)) { messages, placeholder ->
            val value = evaluateExpression(placeholder.expression, context).toNiceString()
            messages.map { it.replace(oldValue = "%${placeholder.id}%", newValue = value) }
        }
    }

    private companion object {
        const val PERCENT = 100.0
    }
}
