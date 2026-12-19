package wiki.ecohub.ecoskills.skills.integration

import wiki.ecohub.ecoskills.core.levelling.DisplaySettings
import wiki.ecohub.ecoskills.core.persistence.LevelStore
import wiki.ecohub.ecoskills.skills.model.SavedLevels
import wiki.ecohub.ecoskills.skills.model.totalLevels
import wiki.ecohub.ecoskills.skills.service.LeaderboardService
import wiki.ecohub.ecoskills.skills.service.Skill
import wiki.ecohub.ecoskills.skills.service.SkillService
import wiki.ecohub.core.Eco
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboard
import wiki.ecohub.modules.leaderboards.leaderboard.LeaderboardEntry
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboards
import wiki.ecohub.modules.leaderboards.placeholder.registerCategoryTopPlaceholders
import wiki.ecohub.modules.leaderboards.placeholder.registerStandardPlaceholders
import wiki.ecohub.ui.placeholder.type.DynamicPlaceholder
import java.util.regex.Pattern

/**
 * Registers each skill's level leaderboard and the total skill level leaderboard, after
 * unregistering the old ones. With `leaderboard.enabled` off, no leaderboard and none of its
 * placeholders exist.
 *
 * Each skill is ranked by its level key directly: eco reads every ranked key in one batched query and
 * keeps the values up to date as they are written. Players on the start level have made no progress
 * and are left unranked. A total across every skill is not one key, so the total is a custom
 * provider, refreshed by the reconcile sweep rather than as levels are written.
 */
class LeaderboardRegistrar(
    private val plugin: EcoPlugin,
    private val skills: SkillService,
    private val store: LevelStore,
    private val leaderboards: LeaderboardService,
    private val settings: DisplaySettings
) {
    fun register() {
        Leaderboards.unregisterAll(plugin)

        if (!settings.leaderboardsEnabled) {
            leaderboards.replace(emptyMap(), null)
            return
        }

        leaderboards.replace(skills.getSkills().associate { it.id to skillLeaderboard(it) }, totalLeaderboard())
    }

    /** `%ecoskills_top_<skill>_<n>_<level|amount>%`, which resolve the skill when read. */
    fun registerTopPlaceholders() {
        registerCategoryTopPlaceholders(plugin, settings.emptyPosition, listOf("level", "amount")) { id ->
            skills.getSkill(id)?.let(leaderboards::boardOf)
        }
    }

    private fun skillLeaderboard(skill: Skill): Leaderboard =
        Leaderboards.ofKey(plugin, "skill_${skill.id}", skill.levelKey).apply {
            registerStandardPlaceholders(
                plugin = plugin,
                prefix = "${skill.id}_leaderboard",
                emptyText = settings.emptyPosition
            ) { it.toInt().toString() }
        }

    private fun totalLeaderboard(): Leaderboard = Leaderboards.register(plugin, "total_skill_level") { players ->
        val loaded = skills.getSkills()
        val stored = store.levels(players, loaded.map { it.levelKey })

        totalLevels(players, loaded.map { skill ->
            SavedLevels(skill.levelKey.defaultValue.toDouble(), stored[skill.levelKey].orEmpty())
        })
    }.apply {
        val emptyText = settings.emptyPosition
        registerStandardPlaceholders(plugin, "leaderboard", emptyText) { it.toInt().toString() }
        registerTotalTopPlaceholder(this, emptyText)
    }

    private fun registerTotalTopPlaceholder(leaderboard: Leaderboard, emptyText: String) {
        DynamicPlaceholder(plugin, TOP_PATTERN, "top_<N>_<name|level|amount>") { args ->
            val matcher = TOP_PATTERN.matcher(args)
            val entry = matcher.takeIf { it.matches() }
                ?.group(1)
                ?.toIntOrNull()
                ?.let { leaderboard.getTop(it) }

            when {
                entry == null -> emptyText
                matcher.group(2) == "name" -> entry.displayName()
                else -> entry.value.toInt().toString()
            }
        }.register()
    }

    private fun LeaderboardEntry.displayName(): String =
        if (Eco.get().getEcoPlugin().configYml.getBool("leaderboards.use-display-names")) {
            PlayerUtils.getSavedDisplayName(player)
        } else {
            PlayerUtils.getSavedName(player)
        }

    private companion object {
        val TOP_PATTERN: Pattern = Pattern.compile("top_(\\d+)_(name|level|amount)")
    }
}
