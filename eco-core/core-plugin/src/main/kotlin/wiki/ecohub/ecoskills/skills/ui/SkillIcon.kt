package wiki.ecohub.ecoskills.skills.ui

import wiki.ecohub.ecoskills.core.menu.ItemCache
import wiki.ecohub.ecoskills.skills.service.ProgressService
import wiki.ecohub.ecoskills.skills.service.Skill
import org.bukkit.entity.Player
import wiki.ecohub.game.item.modify
import wiki.ecohub.modules.menus.helper.SlotLocation
import wiki.ecohub.modules.menus.component.PositionedComponent
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.helper.onLeftClick
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.slot.Slot
import wiki.ecohub.ui.text.lineWrap
import java.util.UUID

/** A skill's icon in the skills menu; the unknown skill icon until level 1 if the skill hides until then. */
class SkillIcon(
    private val skill: Skill,
    private val progress: ProgressService,
    settings: SkillMenuSettings,
    text: SkillText,
    cache: ItemCache<Pair<UUID, String>>,
    openLevels: (Player) -> Unit
) : PositionedComponent {
    override val isEnabled: Boolean = skill.display.icon.isEnabled

    override val locations: List<SlotLocation> = skill.display.icon.locations

    private val slot = slot({ player, _ ->
        cache.get(player.uniqueId to skill.id) {
            val level = progress.level(player, skill)

            skill.display.icon.baseItem().modify {
                val name = settings.iconName().replace(oldValue = "%skill%", newValue = skill.name)
                setDisplayName(text.withLevel(name, skill, level))
                addLoreLines(text.render(settings.iconLore(), player, skill).lineWrap(settings.iconLineWrap()))
            }
        }
    }) {
        onLeftClick { player, _, _, _ -> openLevels(player) }
    }

    private val unknownSlot = slot(settings.unknownIcon())

    override fun getSlotAt(row: Int, column: Int, player: Player, menu: Menu): Slot =
        if (progress.level(player, skill) > 0 || !skill.display.isHiddenBeforeLevel1) slot else unknownSlot
}
