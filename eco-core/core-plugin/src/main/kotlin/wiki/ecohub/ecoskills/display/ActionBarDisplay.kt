package wiki.ecohub.ecoskills.display

import wiki.ecohub.ecoskills.core.persistence.PlayerToggles
import net.kyori.adventure.text.Component
import org.bukkit.GameMode
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.display.actionbar.PersistentActionBar
import wiki.ecohub.ui.display.actionbar.PersistentActionBars
import wiki.ecohub.ui.placeholder.placeholderContext
import wiki.ecohub.ui.text.containsIgnoreCase
import wiki.ecohub.ui.text.toComponent

/** The persistent skills action bar, from config.yml's `persistent-action-bar`. */
class ActionBarDisplay(
    private val plugin: EcoPlugin,
    private val toggles: PlayerToggles
) {
    @Volatile
    private var actionBar: PersistentActionBar? = null

    @Volatile
    private var disabledWorlds = emptyList<String>()

    /** Registers the action bar if it is enabled, and unregisters it if not. */
    fun reload() {
        val config = plugin.configYml
        disabledWorlds = config.getStrings("persistent-action-bar.disabled-in-worlds")

        if (!config.getBool("persistent-action-bar.enabled")) {
            actionBar?.unregister()
            actionBar = null
            return
        }

        actionBar = PersistentActionBars.register(
            plugin,
            "persistent",
            config.getIntOrNull("persistent-action-bar.priority") ?: DEFAULT_PRIORITY
        ) { render(it) }
    }

    private fun render(player: Player): Component? {
        val config = plugin.configYml

        if (isHidden(player)) {
            return null
        }

        if (config.getBool("persistent-action-bar.scale-health") && isUnscaled(player)) {
            player.isHealthScaled = true
            player.healthScale = SCALE
        }

        return config.getFormattedString(
            "persistent-action-bar.format",
            placeholderContext(player = player, injectable = PlayerHealthInjectable)
        ).toComponent()
    }

    private fun isHidden(player: Player): Boolean =
        !toggles.actionBar.isEnabled(player) ||
            lacksPermission(player) ||
            disabledWorlds.containsIgnoreCase(player.world.name) ||
            player.gameMode in HIDDEN_GAME_MODES

    private fun lacksPermission(player: Player): Boolean =
        plugin.configYml.getBool("persistent-action-bar.require-permission") &&
            !player.hasPermission("ecoskills.enable-persistent-action-bar")

    private fun isUnscaled(player: Player): Boolean = !player.isHealthScaled || player.healthScale != SCALE

    private companion object {
        const val DEFAULT_PRIORITY = 50
        const val SCALE = 20.0
        val HIDDEN_GAME_MODES = setOf(GameMode.CREATIVE, GameMode.SPECTATOR)
    }
}
