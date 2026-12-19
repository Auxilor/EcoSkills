package wiki.ecohub.ecoskills

import wiki.ecohub.ecoskills.api.EcoSkillsApi
import wiki.ecohub.ecoskills.api.skill.Skill as SkillApi
import wiki.ecohub.ecoskills.commands.CommandServices
import wiki.ecohub.ecoskills.commands.ecoSkillsCommand
import wiki.ecohub.ecoskills.commands.skillsCommand
import wiki.ecohub.ecoskills.commands.statsCommand
import wiki.ecohub.ecoskills.core.api.EcoSkillsServices
import wiki.ecohub.ecoskills.core.combat.SkillCrits
import wiki.ecohub.ecoskills.core.error.LoadReport
import wiki.ecohub.ecoskills.core.event.BukkitEventDispatcher
import wiki.ecohub.ecoskills.core.levelling.DisplaySettings
import wiki.ecohub.ecoskills.core.levelling.PlayerHolders
import wiki.ecohub.ecoskills.core.lifecycle.LifecycleManager
import wiki.ecohub.ecoskills.core.lifecycle.SoundQueue
import wiki.ecohub.ecoskills.api.menu.SkillMenusManager
import wiki.ecohub.ecoskills.core.persistence.PlayerToggles
import wiki.ecohub.ecoskills.core.persistence.ProfileLevelStore
import wiki.ecohub.ecoskills.core.persistence.SkillDataKeys
import wiki.ecohub.ecoskills.core.placeholders.PlaceholderRegistrar
import wiki.ecohub.ecoskills.core.registry.CategoryOptions
import wiki.ecohub.ecoskills.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecoskills.display.ActionBarDisplay
import wiki.ecohub.ecoskills.display.DamageIndicators
import wiki.ecohub.ecoskills.display.HealthScaleListener
import wiki.ecohub.ecoskills.effects.integration.EffectLoader
import wiki.ecohub.ecoskills.effects.integration.EffectPlaceholders
import wiki.ecohub.ecoskills.effects.service.Effect
import wiki.ecohub.ecoskills.effects.service.EffectLevelService
import wiki.ecohub.ecoskills.effects.service.EffectService
import wiki.ecohub.ecoskills.libreforge.LibreforgeRegistrations
import wiki.ecohub.ecoskills.magic.integration.MagicJoinListener
import wiki.ecohub.ecoskills.magic.integration.MagicPlaceholders
import wiki.ecohub.ecoskills.magic.integration.MagicRegenTicker
import wiki.ecohub.ecoskills.magic.integration.MagicTypeLoader
import wiki.ecohub.ecoskills.magic.service.MagicAmountService
import wiki.ecohub.ecoskills.magic.service.MagicService
import wiki.ecohub.ecoskills.magic.service.MagicType
import wiki.ecohub.ecoskills.skills.integration.LeaderboardRegistrar
import wiki.ecohub.ecoskills.skills.integration.SkillLevelling
import wiki.ecohub.ecoskills.skills.integration.SkillLoader
import wiki.ecohub.ecoskills.skills.integration.SkillPlaceholders
import wiki.ecohub.ecoskills.skills.service.LeaderboardService
import wiki.ecohub.ecoskills.skills.service.LevelUpService
import wiki.ecohub.ecoskills.skills.service.PlayerResetService
import wiki.ecohub.ecoskills.skills.service.ProgressService
import wiki.ecohub.ecoskills.skills.service.Skill
import wiki.ecohub.ecoskills.skills.service.SkillService
import wiki.ecohub.ecoskills.skills.service.XpBindingService
import wiki.ecohub.ecoskills.skills.ui.GainXpDisplay
import wiki.ecohub.ecoskills.skills.ui.LevelUpDisplay
import wiki.ecohub.ecoskills.skills.ui.SkillLevelMenus
import wiki.ecohub.ecoskills.skills.ui.SkillMenuSettings
import wiki.ecohub.ecoskills.skills.ui.SkillText
import wiki.ecohub.ecoskills.skills.ui.SkillsMenu
import wiki.ecohub.ecoskills.stats.integration.StatLoader
import wiki.ecohub.ecoskills.stats.integration.StatModifierCleanup
import wiki.ecohub.ecoskills.stats.integration.StatPlaceholders
import wiki.ecohub.ecoskills.stats.service.Stat
import wiki.ecohub.ecoskills.stats.service.StatLevelService
import wiki.ecohub.ecoskills.stats.service.StatModifierService
import wiki.ecohub.ecoskills.stats.service.StatService
import wiki.ecohub.ecoskills.stats.ui.StatsMenu
import wiki.ecohub.ecoskills.skills.service.SkillProgressService
import wiki.ecohub.ecoskills.stats.service.StatLevelsService
import wiki.ecohub.ecoskills.stats.service.StatModifiersService
import wiki.ecohub.ecoskills.effects.service.EffectLevelsService
import wiki.ecohub.ecoskills.magic.service.MagicAmountsService
import org.bukkit.entity.Player
import org.bukkit.event.Listener
import org.bukkit.plugin.ServicePriority
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.math.evaluateExpression
import wiki.ecohub.modules.progression.xp.XpMultipliers
import wiki.ecohub.provider.metrics.EcoMetricsChart
import wiki.ecohub.rules.holder.registerSpecificHolderProvider
import wiki.ecohub.ui.placeholder.placeholderContext

/** Composition root: wiring only. */
class EcoSkillsPlugin : EcoPlugin() {
    private val report = LoadReport().apply { quiet = true }
    private val keys = SkillDataKeys(this)
    private val settings = DisplaySettings(this)
    private val store = ProfileLevelStore()
    private val toggles = PlayerToggles(keys)

    private val magic = MagicAmountService(BukkitEventDispatcher) { expression, player ->
        evaluateExpression(expression, placeholderContext(player = player))
    }
    private val magicTypeLoader = MagicTypeLoader(magic)
    private val magicTypeRegistry = ConfigDrivenRegistry<MagicType>(
        id = "magic_type",
        directory = "magic_types",
        displayName = "magic types",
        loader = magicTypeLoader,
        report = report,
        options = CategoryOptions(supportsSharing = false, onBeforeReload = ::unregisterMagicPrices)
    )
    private val magicTypes = MagicService(magicTypeRegistry)

    private val statModifiers = StatModifierService()
    private val statLevels = StatLevelService(store, statModifiers)
    private val statRegistry = ConfigDrivenRegistry<Stat>(
        id = "stat",
        directory = "stats",
        displayName = "stats",
        loader = StatLoader(this, keys, settings, statLevels::level),
        report = report,
        options = CategoryOptions(supportsSharing = false)
    )
    private val stats = StatService(statRegistry)

    private val effectLevels = EffectLevelService(store)
    private val effectRegistry = ConfigDrivenRegistry<Effect>(
        id = "effect",
        directory = "effects",
        displayName = "effects",
        loader = EffectLoader(this, keys, settings, effectLevels::level),
        report = report,
        options = CategoryOptions(supportsSharing = false)
    )
    private val effects = EffectService(effectRegistry)

    private val levelUps: LevelUpService = LevelUpService(store, ::levelUpTrigger)
    private val progress: ProgressService = ProgressService(
        store = store,
        events = BukkitEventDispatcher,
        multiplierOf = { XpMultipliers.multiplierOf(it, this) },
        onLevelUp = levelUps::handle
    )
    private val skillRegistry = ConfigDrivenRegistry<Skill>(
        id = "skill",
        directory = "skills",
        displayName = "skills",
        loader = SkillLoader(this, keys, settings, stats, effects, progress::level),
        report = report,
        options = CategoryOptions(onBeforeReload = ::unbindXp)
    )
    private val skills = SkillService(skillRegistry)
    private val levelling: SkillLevelling = SkillLevelling(skills, progress)
    private val xpBindings = XpBindingService { levelling.accumulatorFor(this, it) }
    private val leaderboards = LeaderboardService { settings.leaderboardsEnabled }
    private val resets = PlayerResetService(skills, stats, effects, progress, statLevels, effectLevels, levelUps)
    private val crits = SkillCrits()

    private val text = SkillText(this, progress, leaderboards, settings)
    private val menuSettings = SkillMenuSettings(this)
    private val navigation = MenuNavigation()
    private val skillsMenu = SkillsMenu(this, progress, menuSettings, settings, text, navigation)
    private val levelMenus = SkillLevelMenus(this, progress, menuSettings, settings, text, navigation::openSkills)
    private val statsMenu = StatsMenu(this, statLevels, settings, navigation::openSkills)

    private val actionBar = ActionBarDisplay(this, toggles)
    private val damageIndicators = DamageIndicators(this, crits)
    private val gainXpDisplay = GainXpDisplay(
        plugin = this,
        skills = skills,
        progress = progress,
        text = text,
        toggles = toggles,
        sounds = SoundQueue(this, "skills.gain-xp.sound")
    )
    private val levelUpDisplay = LevelUpDisplay(this, skills, text, SoundQueue(this, "skills.level-up.sound"))
    private val lifecycle = LifecycleManager(
        this,
        listOf(MagicRegenTicker(this, magicTypes, magic), gainXpDisplay.sounds, levelUpDisplay.sounds)
    )

    private val placeholderRegistrar = PlaceholderRegistrar(this)
    private val leaderboardRegistrar = LeaderboardRegistrar(this, skills, store, leaderboards, settings)
    private val commandServices = CommandServices(
        skills = skills,
        stats = stats,
        magicTypes = magicTypes,
        progress = progress,
        statLevels = statLevels,
        magic = magic,
        resets = resets,
        leaderboards = leaderboards,
        toggles = toggles,
        navigation = navigation,
        settings = settings
    )

    override fun loadConfigCategories(): List<NativeConfigCategory> = listOf(
        magicTypeRegistry,
        statRegistry,
        effectRegistry,
        skillRegistry
    )

    override fun handleEnable() {
        LibreforgeRegistrations(
            plugin = this,
            skills = skills,
            progress = progress,
            levelling = levelling,
            stats = stats,
            statLevels = statLevels,
            modifiers = statModifiers,
            magicTypes = magicTypes,
            magic = magic,
            crits = crits
        ).register()

        val holders = PlayerHolders(
            ::isDisabledIn,
            listOf(
                { player -> effects.getEffects().mapNotNull { it.holders.atLevel(effectLevels.level(player, it)) } },
                { player -> stats.getStats().mapNotNull { it.holders.atLevel(statLevels.level(player, it)) } }
            )
        )
        registerSpecificHolderProvider<Player>(holders::holders)

        leaderboardRegistrar.registerTopPlaceholders()

        server.servicesManager.register(
            EcoSkillsApi::class.java,
            EcoSkillsServices(
                skills = skills,
                progress = SkillProgressService(skills, progress),
                resets = resets,
                stats = StatLevelsService(stats, statLevels),
                statModifiers = StatModifiersService(statModifiers),
                effects = EffectLevelsService(effects, effectLevels),
                magicTypes = MagicAmountsService(magicTypes, magic),
                leaderboards = leaderboards,
                menus = navigation
            ),
            this,
            ServicePriority.Normal
        )
    }

    override fun handleReload() {
        leaderboardRegistrar.register()
        xpBindings.bind(skills.getSkills())
        actionBar.reload()
        damageIndicators.reload()
        gainXpDisplay.sounds.reload()
        levelUpDisplay.sounds.reload()
        skillsMenu.rebuild(skills.getSkills())
        levelMenus.rebuild(skills.getSkills())
        statsMenu.rebuild(stats.getStats())
        placeholderRegistrar.registerAll(
            listOf(
                SkillPlaceholders(skills, progress, leaderboards, settings),
                StatPlaceholders(stats, statLevels, settings),
                EffectPlaceholders(effects, effectLevels, settings),
                MagicPlaceholders(magicTypes, magic)
            )
        )
        lifecycle.restart()

        if (!report.quiet) {
            logger.info(report.summary())
        }
        report.reset()
    }

    override fun handleAfterLoad() {
        report.quiet = false
    }

    override fun handleDisable() {
        lifecycle.stop()
    }

    override fun loadPluginCommands(): List<EcoCommand> = listOf(
        ecoSkillsCommand(commandServices),
        skillsCommand(commandServices),
        statsCommand(commandServices)
    )

    override fun loadListeners(): List<Listener> = listOf(
        levelUpDisplay,
        gainXpDisplay,
        damageIndicators,
        MagicJoinListener(this, magicTypes, magic),
        HealthScaleListener(this),
        StatModifierCleanup(statModifiers)
    )

    override fun getCustomCharts() = listOf(
        EcoMetricsChart.SingleLine("total_skills") { skills.getSkills().size },
        EcoMetricsChart.SingleLine("total_stats") { stats.getStats().size },
        EcoMetricsChart.SingleLine("total_skill_effects") { effects.getEffects().size },
        EcoMetricsChart.SingleLine("total_magic_types") { magicTypes.getMagicTypes().size },
        EcoMetricsChart.SimplePie("leaderboard_enabled") {
            if (configYml.getBool("leaderboard.enabled")) "enabled" else "disabled"
        },
        EcoMetricsChart.SimplePie("use_local_storage") {
            if (configYml.getBool("use-local-storage")) "local" else "shared"
        },
        EcoMetricsChart.SimplePie("damage_indicators_enabled") {
            if (configYml.getBool("damage-indicators.enabled")) "enabled" else "disabled"
        },
        EcoMetricsChart.SimplePie("persistent_action_bar") {
            if (configYml.getBool("persistent-action-bar.enabled")) "enabled" else "disabled"
        }
    )

    private fun unregisterMagicPrices() {
        magicTypeLoader.unregisterAll()
    }

    private fun levelUpTrigger() = levelling.levelUpTrigger

    private fun unbindXp() {
        xpBindings.unbindAll()
    }

    private inner class MenuNavigation : SkillMenusManager {
        override fun openSkills(player: Player) {
            skillsMenu.open(player)
        }

        override fun openStats(player: Player) {
            statsMenu.open(player)
        }

        override fun openLevels(player: Player, skill: SkillApi) {
            skills.loaded(skill)?.let { levelMenus.open(player, it) }
        }
    }
}
