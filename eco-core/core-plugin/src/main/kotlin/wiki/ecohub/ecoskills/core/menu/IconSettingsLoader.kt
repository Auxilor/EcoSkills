package wiki.ecohub.ecoskills.core.menu

import wiki.ecohub.config.Config
import wiki.ecohub.game.item.Items
import wiki.ecohub.modules.menus.helper.getSlotLocations

/** A `gui` section's `icon`, `enabled` and `position`. */
fun Config.iconSettings(): IconSettings = IconSettings(
    item = Items.lookup(getString("icon")).getItem(),
    isEnabled = getBoolOrNull("enabled") != false,
    locations = getSlotLocations("position")
)
