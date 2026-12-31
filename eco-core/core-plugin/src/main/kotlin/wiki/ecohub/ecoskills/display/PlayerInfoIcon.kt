package wiki.ecohub.ecoskills.display

import wiki.ecohub.ecoskills.core.menu.ItemCache
import org.bukkit.entity.Player
import org.bukkit.inventory.meta.SkullMeta
import wiki.ecohub.config.Config
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.game.item.builder.SkullBuilder
import wiki.ecohub.modules.menus.helper.SlotLocation
import wiki.ecohub.modules.menus.component.PositionedComponent
import wiki.ecohub.modules.menus.helper.getSlotLocations
import wiki.ecohub.modules.menus.helper.onLeftClick
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.ui.placeholder.placeholderContext
import wiki.ecohub.ui.text.formatEco
import java.util.UUID

/**
 * The player's own head, from config.yml's `gui.player-info`. With [openStats], it adds the
 * `view-more` lines and opens the stats menu when clicked.
 */
class PlayerInfoIcon(
    config: Config,
    cache: ItemCache<UUID>,
    openStats: ((Player) -> Unit)?
) : PositionedComponent {
    override val isEnabled: Boolean = config.getBoolOrNull("enabled") != false

    override val locations: List<SlotLocation> = config.getSlotLocations()

    private val slot: Slot? = if (isEnabled) {
        slot({ player, _ -> cache.get(player.uniqueId) { head(config, player, openStats != null) } }) {
            if (openStats != null) {
                onLeftClick { player, _, _, _ -> openStats(player) }
            }
        }
    } else {
        null
    }

    override fun getSlotAt(row: Int, column: Int): Slot? = slot

    private fun head(config: Config, player: Player, viewMore: Boolean) = SkullBuilder()
        .setDisplayName(
            config.getString("name")
                .replace(oldValue = "%player%", newValue = PlayerUtils.getSavedDisplayName(player))
                .formatEco(player, true)
        )
        .addLoreLines(config.getFormattedStrings("lore", placeholderContext(player = player)))
        .apply {
            if (viewMore) {
                addLoreLines(config.getFormattedStrings("view-more", placeholderContext(player = player)))
            }
        }
        .build()
        .apply { itemMeta = owning(itemMeta as SkullMeta, player) }

    private fun owning(meta: SkullMeta, player: Player): SkullMeta {
        meta.owningPlayer = player
        return meta
    }
}
