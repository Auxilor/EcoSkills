package wiki.ecohub.ecoskills.display

import wiki.ecohub.ecoskills.api.event.PlayerSkillXPGainEvent
import wiki.ecohub.ecoskills.skills.service.ProgressService
import wiki.ecohub.ecoskills.skills.service.SkillService
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.display.experiencebar.ExperienceBarDisplay
import wiki.ecohub.ui.display.experiencebar.LevelExperienceBar
import wiki.ecohub.ui.display.experiencebar.LevelExperienceSource

/** Skill progress and level on the vanilla experience bar, from config.yml's `exp-bar`. */
class SkillExperienceBar(
    private val plugin: EcoPlugin,
    private val skills: SkillService,
    private val progress: ProgressService
) : Listener, LevelExperienceSource {
    private val bar = LevelExperienceBar(plugin, this)

    override val fixedKey: String
        get() = "skill"

    override val isLastRemembered: Boolean
        get() = true

    /** Reads `exp-bar` again. */
    fun reload() {
        bar.reload()
    }

    override fun exists(id: String): Boolean = skills.getSkill(id) != null

    override fun display(player: Player, id: String): ExperienceBarDisplay? {
        val skill = skills.getSkill(id)?.takeUnless { plugin.isDisabledIn(player.world) } ?: return null

        return ExperienceBarDisplay.create(progress.progress(player, skill).toFloat(), progress.level(player, skill))
    }

    /** The bar is shown a tick later, because this runs before the XP is added. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onGain(event: PlayerSkillXPGainEvent) {
        val player = event.player

        if (event.gainedXP > 0.0) {
            plugin.scheduler.onEntity(player).run { bar.onGain(player, event.skill.id) }
        }
    }
}
