package wiki.ecohub.ecoskills.skills.ui

import wiki.ecohub.ecoskills.core.menu.ItemCache
import wiki.ecohub.ecoskills.skills.service.ProgressService
import wiki.ecohub.ecoskills.skills.service.Skill
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.math.evaluateExpression
import wiki.ecohub.modules.menus.component.LevelComponent
import wiki.ecohub.modules.menus.component.LevelState
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.progression.level.LevelInjectable
import wiki.ecohub.ui.placeholder.placeholderContext
import wiki.ecohub.ui.text.lineWrap
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.roundToInt

/** The levels of one skill in its level menu, each shown as unlocked, in progress or locked. */
class SkillLevelComponent(
    private val skill: Skill,
    private val progress: ProgressService,
    private val settings: SkillMenuSettings,
    private val text: SkillText,
    private val cache: ItemCache<Triple<UUID, String, Int>>
) : LevelComponent() {
    override val pattern: List<String> = settings.levelPattern()

    override val maxLevel: Int = skill.maxLevel

    private val items = ConcurrentHashMap<LevelState, MutableMap<Int, ItemStack>>()

    override fun getLevelItem(player: Player, menu: Menu, level: Int, levelState: LevelState): ItemStack {
        fun item() = cache.get(Triple(player.uniqueId, skill.id, level)) { build(player, level, levelState.key) }

        return if (levelState != LevelState.IN_PROGRESS) {
            items.computeIfAbsent(levelState) { ConcurrentHashMap() }.computeIfAbsent(level) { item() }
        } else {
            item()
        }
    }

    override fun getLevelState(player: Player, level: Int): LevelState =
        LevelState.from(level, progress.level(player, skill))

    private fun named(text: String): String = text.replace(oldValue = "%skill%", newValue = skill.name)

    private fun build(player: Player, level: Int, state: String): ItemStack =
        ItemStackBuilder(Items.lookup(settings.levelItem(state)))
            .setDisplayName(text.withLevel(named(settings.levelName(state)), skill, level))
            .addLoreLines(
                text.render(settings.levelLore(state), player, skill, level).lineWrap(settings.iconLineWrap())
            )
            .setAmount(
                evaluateExpression(
                    settings.levelItemAmount(),
                    placeholderContext(injectable = LevelInjectable(level))
                ).roundToInt()
            )
            .build()
}
