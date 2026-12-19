package wiki.ecohub.ecoskills.skills.ui

import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.modify

/** config.yml's `gui` and `level-gui` sections, read when used. */
class SkillMenuSettings(private val plugin: EcoPlugin) {
    private val config get() = plugin.configYml

    fun iconName(): String = config.getFormattedString("gui.skill-icon.name")

    fun iconLore(): List<String> = config.getStrings("gui.skill-icon.lore")

    fun iconLineWrap(): Int = config.getInt("gui.skill-icon.line-wrap")

    fun unknownIcon(): ItemStack = Items.lookup(config.getString("gui.unknown-skill-icon.item")).getItem().clone()
        .modify {
            setDisplayName(config.getFormattedString("gui.unknown-skill-icon.name"))
            addLoreLines(config.getFormattedStrings("gui.unknown-skill-icon.lore"))
        }

    /** `level-gui.progression-slots.pattern`. */
    fun levelPattern(): List<String> = config.getStrings("level-gui.progression-slots.pattern")

    fun levelItem(state: String): String = config.getString("level-gui.progression-slots.$state.item")

    fun levelName(state: String): String = config.getString("level-gui.progression-slots.$state.name")

    fun levelLore(state: String): List<String> = config.getStrings("level-gui.progression-slots.$state.lore")

    /** `level-gui.progression-slots.item-amount`, an expression in `%level%`. */
    fun levelItemAmount(): String = config.getString("level-gui.progression-slots.item-amount")

    /** The level menu title, before `%skill%` is filled in. */
    fun levelTitle(): String = config.getString("level-gui.title")
}
