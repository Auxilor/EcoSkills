package wiki.ecohub.ecoskills.core.levelling

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.text.formatEco
import java.time.Duration

/** The config.yml and lang.yml values every slice shows text with, read when used. */
class DisplaySettings(private val plugin: EcoPlugin) {
    /** How long menu items and descriptions are cached. */
    val cacheTtl: Duration
        get() = Duration.ofMillis(plugin.configYml.getInt("gui.cache-ttl").toLong())

    /** Shown in place of a leaderboard position when there is none. */
    val emptyPosition: String
        get() = plugin.langYml.getString("top.empty-position").formatEco()

    /** `leaderboard.enabled`. */
    val leaderboardsEnabled: Boolean
        get() = plugin.configYml.getBool("leaderboard.enabled")
}
