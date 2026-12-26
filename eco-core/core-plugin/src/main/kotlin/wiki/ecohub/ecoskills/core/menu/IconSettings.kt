package wiki.ecohub.ecoskills.core.menu

import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.menus.helper.SlotLocation

/** Where a skill or stat's icon goes in its menu, and the item it is built from. */
class IconSettings(
    private val item: ItemStack,
    val isEnabled: Boolean,
    val locations: List<SlotLocation>
) {
    /** A copy of the base item, safe to change. */
    fun baseItem(): ItemStack = item.clone()
}
