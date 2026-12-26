package wiki.ecohub.ecoskills.stats.integration

import wiki.ecohub.ecoskills.core.error.LoadContext
import wiki.ecohub.ecoskills.core.levelling.DisplaySettings
import wiki.ecohub.ecoskills.core.levelling.LevelDescription
import wiki.ecohub.ecoskills.core.levelling.LevelHolders
import wiki.ecohub.ecoskills.core.levelling.descriptionPlaceholders
import wiki.ecohub.ecoskills.core.menu.iconSettings
import wiki.ecohub.ecoskills.core.persistence.SkillDataKeys
import wiki.ecohub.ecoskills.core.registry.ConfigLoader
import wiki.ecohub.ecoskills.stats.service.Stat
import org.bukkit.OfflinePlayer
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.ui.placeholder.type.PlayerStaticPlaceholder

/** Loads `stats/<id>.yml`; `%level%` in its effects is the player's level with modifiers. */
class StatLoader(
    private val plugin: EcoPlugin,
    private val keys: SkillDataKeys,
    private val settings: DisplaySettings,
    private val levelOf: (OfflinePlayer, Stat) -> Int
) : ConfigLoader<Stat> {
    override fun load(id: String, config: Config, context: LoadContext): Stat {
        lateinit var stat: Stat
        config.injectPlaceholders(PlayerStaticPlaceholder("level") { levelOf(it, stat).toString() })

        stat = Stat(
            id = id,
            name = config.getFormattedString("name"),
            description = LevelDescription(
                template = config.getString("description"),
                placeholders = config.descriptionPlaceholders(),
                cacheTtl = settings.cacheTtl
            ),
            levelKey = keys.level(id),
            holders = LevelHolders(
                Effects.compile(config.getSubsections("effects"), context.violationContext),
                Conditions.compile(config.getSubsections("conditions"), context.violationContext)
            ) { plugin.createNamespacedKey("${id}_$it") },
            icon = config.getSubsection("gui").iconSettings()
        )

        return stat
    }
}
