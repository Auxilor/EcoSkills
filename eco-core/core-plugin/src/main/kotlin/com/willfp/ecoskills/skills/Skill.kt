package com.willfp.ecoskills.skills

import com.willfp.ecoskills.Levellable
import com.willfp.ecoskills.api.gainSkillXP
import com.willfp.ecoskills.api.getFormattedRequiredXP
import com.willfp.ecoskills.api.getSkillLevel
import com.willfp.ecoskills.api.getSkillProgress
import com.willfp.ecoskills.api.getSkillXP
import com.willfp.ecoskills.effects.Effects
import com.willfp.ecoskills.gui.components.SkillIcon
import com.willfp.ecoskills.gui.menus.SkillLevelGUI
import com.willfp.ecoskills.plugin
import com.willfp.ecoskills.stats.Stats
import com.willfp.ecoskills.util.InvalidConfigurationException
import com.willfp.ecoskills.util.loadDescriptionPlaceholders
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import wiki.ecohub.game.entity.player.profile
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.math.evaluateExpression
import wiki.ecohub.modules.leaderboards.Leaderboard
import wiki.ecohub.modules.leaderboards.Leaderboards
import wiki.ecohub.modules.leaderboards.registerStandardPlaceholders
import wiki.ecohub.modules.progression.LevelCurve
import wiki.ecohub.modules.progression.LevelCurves
import wiki.ecohub.modules.progression.LevelInjectable
import wiki.ecohub.modules.progression.LevelUpDispatcher
import wiki.ecohub.rules.chain.NormalExecutorFactory
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.counter.Counters
import wiki.ecohub.rules.holder.EmptyProvidedHolder
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.ui.placeholder.placeholderContext
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder
import wiki.ecohub.ui.text.formatEco
import java.util.concurrent.ConcurrentHashMap
import wiki.ecohub.rules.effect.Effects as RuleEffects

class Skill(
    id: String,
    config: Config
) : Levellable(id, config) {
    private val xpKey = PersistentDataKey(
        plugin.createNamespacedKey("${id}_xp"),
        PersistentDataKeyType.DOUBLE,
        0.0
    )

    private val xpGainMethods = config.getSubsections("xp-gain-methods").mapNotNull {
        Counters.compile(it, ViolationContext(plugin, "Skill $id xp-gain-methods"))
    }

    val conditions = Conditions.compile(
        config.getSubsections("conditions"),
        ViolationContext(plugin, "Skill $id conditions")
    )

    private val xpFormula = config.getStringOrNull("xp-formula")

    private val requirements = config.getDoublesOrNull("xp-requirements")

    private val parsedCurve = LevelCurves.parse(
        xpFormula,
        requirements,
        config.getIntOrNull("max-level"),
        // EcoSkills starts at level 0 and has no free first level: requirements[0] is the
        // cost of reaching level 1. Getting this wrong shifts every level's cost silently.
        startLevel = 0,
        freeFirstLevel = false
    ) { expression, level ->
        // Copied verbatim from the current Skill.getXPRequired, including the level-0 special
        // case. Every server's xp-formula is written against this exact offset; normalising
        // it to match the other plugins would rescale their whole curve.
        val formulaLevel = if (level - 1 == 0) 1 else level - 1
        evaluateExpression(expression, placeholderContext(injectable = LevelInjectable(formulaLevel)))
    }

    val curve: LevelCurve = parsedCurve.curve

    // maxLevel keeps its Int.MAX_VALUE default deliberately when neither xp-formula nor
    // xp-requirements is configured - LevelProgression's requirement guard is what bounds the
    // loop, not this value, and leaving the huge default in place is what proves it.
    val maxLevel: Int
        get() = curve.maxLevel

    private val warnedBrokenLevels = ConcurrentHashMap.newKeySet<Int>()

    internal fun warnBrokenCurveOnce(level: Int) {
        if (warnedBrokenLevels.add(level)) {
            plugin.logger.warning("Skill $id has an invalid xp requirement for level $level")
        }
    }

    private val rewards = config.getSubsections("rewards").mapNotNull {
        val reward = Effects.getByID(it.getString("reward"))
            ?: Stats.getByID(it.getString("reward")) ?: return@mapNotNull null

        LevelUpReward(
            reward,
            it.getInt("levels"),
            it.getIntOrNull("start-level"),
            it.getIntOrNull("end-level"),
            it.getIntOrNull("every"),
            it.getIntsOrNull("level-list")
        )
    }

    private val levelUpEffects = RuleEffects.compileChain(
        config.getSubsections("level-up-effects"),
        NormalExecutorFactory.create(),
        ViolationContext(plugin, "Skill $id level-up-effects")
    )

    val levelGUI = SkillLevelGUI(this)

    val icon = SkillIcon(this, config.getSubsection("gui"))

    val isHiddenBeforeLevel1 = config.getBool("hide-before-level-1")

    /**
     * The leaderboard ranking players by this skill's level, or null before the first reload
     * has registered it.
     */
    @Volatile
    var leaderboard: Leaderboard? = null
        private set

    init {
        if (xpFormula == null && requirements == null) {
            throw InvalidConfigurationException("Skill $id has no requirements or xp formula")
        }

        for (problem in parsedCurve.problems) {
            plugin.logger.warning("Skill $id: ${problem.path} - ${problem.message}")
        }

        PlayerPlaceholder(plugin, "${id}_current_xp") {
            getSavedXP(it).toNiceString()
        }.register()

        PlayerPlaceholder(plugin, "${id}_required_xp") {
            getFormattedXPRequired(it.getSkillLevel(this))
        }.register()

        PlayerPlaceholder(plugin, "${id}_percentage_progress") {
            (it.getSkillProgress(this) * 100).toNiceString()
        }.register()
    }

    /**
     * Register (or re-register) this skill's leaderboard and its placeholders.
     *
     * Called from the plugin's reload handler rather than from the constructor, because
     * libreforge loads config categories *before* [com.willfp.eco.core.EcoPlugin.handleReload]
     * runs, so a leaderboard registered in the constructor would be thrown away by the
     * [Leaderboards.unregisterAll] call at the top of the reload handler.
     */
    internal fun registerLeaderboard() {
        // Nothing at all is registered when disabled -- no leaderboard, and no placeholders. A
        // leaderboard that ranks nobody would still occupy a slot in every refresh sweep.
        if (!plugin.configYml.getBool("leaderboard.enabled")) {
            leaderboard = null
            return
        }

        // Ranked by the level key directly: eco reads every ranked key on the server in one
        // batched query and updates the values in memory as they are written, neither of which it
        // can do through an opaque provider. Players at or below the key's default -- the start
        // level -- have made no progress and are left unranked.
        val leaderboard = Leaderboards.ofKey(plugin, "skill_$id", key)

        this.leaderboard = leaderboard

        leaderboard.registerStandardPlaceholders(
            plugin,
            "${id}_leaderboard",
            plugin.langYml.getString("top.empty-position").formatEco()
        ) { it.toInt().toString() }
    }

    override fun onRegister() {
        val accumulator = SkillLevelling.xpAccumulator(
            plugin,
            afkConfigKey = "skills.prevent-levelling-while-afk",
            ignoreCreative = true,
            canGain = { player -> conditions.areMet(player.toDispatcher(), EmptyProvidedHolder) }
        ) { player, xp -> player.gainSkillXP(this, xp) }

        for (counter in xpGainMethods) {
            counter.bind(accumulator)
        }
    }

    override fun onRemove() {
        for (counter in xpGainMethods) {
            counter.unbind()
        }
    }

    /**
     * Get the XP required to reach the next level, if currently at [level].
     */
    fun getXPRequired(level: Int): Double = curve.xpToReach(level + 1)

    fun getFormattedXPRequired(level: Int): String {
        val required = getXPRequired(level)
        return if (required.isInfinite()) {
            plugin.langYml.getFormattedString("infinity")
        } else {
            required.toNiceString()
        }
    }

    /**
     * Add skill placeholders into [strings], to be shown to a [player].
     */
    fun addPlaceholdersInto(
        strings: List<String>,
        player: Player,
        level: Int = player.getSkillLevel(this)
    ): List<String> {
        val skill = this // I just hate the @ notation kotlin uses
        fun String.addPlaceholders() = this
            .replace("%percentage_progress%", (player.getSkillProgress(skill) * 100).toNiceString())
            .replace("%current_xp%", player.getSkillXP(skill).toNiceString())
            .replace("%required_xp%", player.getFormattedRequiredXP(skill))
            .replace("%description%", skill.getDescription(level))
            .replace("%skill%", skill.name)
            .replace(
                "%rank%",
                skill.leaderboard?.getPosition(player.uniqueId)?.toString()
                    ?: plugin.langYml.getString("top.empty-position").formatEco()
            )
            .let { addPlaceholdersInto(it, level) }
            .injectRewardPlaceholders(level)

        // Replace placeholders in the strings with their actual values.
        val withPlaceholders = strings.map { it.addPlaceholders() }

        // Replace multi-line placeholders.
        val processed = withPlaceholders.flatMap { s ->
            val margin = s.length - s.trimStart().length

            if (s.contains("%rewards%")) {
                getRewardMessages(level, player)
                    .addMargin(margin)
            } else if (s.contains("%gui_lore%")) {
                config.getStrings("gui.lore")
                    .addMargin(margin)
            } else {
                listOf(s)
            }
        }.map { it.addPlaceholders() }

        return processed.formatEco(
            placeholderContext(
                player = player
            )
        )
    }

    // Total hack, but that's how I did it before and I *really* don't want to change it.
    private fun String.injectRewardPlaceholders(level: Int): String {
        var processed = this

        // Fixes visual bug with repeated rewards
        val levels = mutableMapOf<Levellable, Int>()
        for (reward in rewards) {
            levels.merge(reward.reward, reward.getCumulativeLevels(level), Int::plus)
        }

        for ((reward, lvl) in levels) {
            processed = reward.addPlaceholdersInto(processed, lvl)
        }

        return processed
    }

    private fun List<String>.addMargin(margin: Int): List<String> {
        return this.map { s -> " ".repeat(margin) + s }
    }

    /**
     * Get the reward messages for a certain [level].
     */
    private fun getRewardMessages(
        level: Int,
        player: Player
    ): List<String> {
        val context = placeholderContext(
            injectable = LevelInjectable(level),
            player = player
        )

        // Determine the highest level of messages from the config that is not greater than the provided level.
        val highestConfiguredLevel = config.getSubsection("reward-messages")
            .getKeys(false)
            .mapNotNull { it.toIntOrNull() } // Convert strings to Int, ignoring any that cannot be converted
            .filter { it <= level } // Only consider levels not greater than the provided level
            .maxOrNull() ?: 1 // Get the maximum level, default to 1 if no suitable level was found

        val messages = config.getStrings("reward-messages.$highestConfiguredLevel").toMutableList()

        for (placeholder in loadDescriptionPlaceholders(config)) {
            val id = placeholder.id
            val value = evaluateExpression(placeholder.expr, context)

            messages.replaceAll { s -> s.replace("%$id%", value.toNiceString()) }
        }

        return messages
    }

    fun giveRewards(player: OfflinePlayer, level: Int) {
        for (reward in rewards) {
            reward.giveTo(player, level)
        }
    }

    internal fun handleLevelUp(player: OfflinePlayer, level: Int) {
        giveRewards(player, level)

        if (player is Player) {
            // The placeholder set is identical to the four this block added by hand -
            // LevelUpDispatcher provides the union of what every call site had, precisely so
            // that migrating to it cannot drop %previous_level_numeral% out of an existing
            // level-up-effects config.
            LevelUpDispatcher.dispatch(
                player.toDispatcher(),
                SkillLevelling.levelUpTrigger,
                levelUpEffects,
                level,
                TriggerData(
                    player = player
                ),
                type = "level"
            )
        }
    }

    internal fun getSavedXP(player: OfflinePlayer): Double = player.profile.read(xpKey)
    internal fun setSavedXP(player: OfflinePlayer, xp: Double) = player.profile.write(xpKey, xp)

    override fun equals(other: Any?): Boolean {
        return other is Skill && other.id == id
    }

    override fun hashCode(): Int {
        return id.hashCode()
    }
}

internal val OfflinePlayer.skills: SkillLevelMap
    get() = SkillLevelMap(this)

val Player.isInDisabledWorld: Boolean
    get() = plugin.isDisabledIn(world)
