package com.willfp.ecoskills.skills.display

import com.willfp.eco.core.experience.ExperienceBarDisplay
import com.willfp.eco.core.experience.LevelExperienceBar
import com.willfp.eco.core.experience.LevelExperienceSource
import com.willfp.ecoskills.api.event.PlayerSkillXPGainEvent
import com.willfp.ecoskills.api.getSkillLevel
import com.willfp.ecoskills.api.getSkillProgress
import com.willfp.ecoskills.plugin
import com.willfp.ecoskills.skills.Skills
import com.willfp.ecoskills.skills.isInDisabledWorld
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener

object SkillExperienceBar : Listener {
    private val bar = LevelExperienceBar(plugin, SkillExperienceSource)

    internal fun reload() = bar.reload()

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun handle(event: PlayerSkillXPGainEvent) {
        if (event.gainedXP <= 0.0) {
            return
        }

        val player = event.player

        plugin.scheduler.on(player).run { bar.onGain(player, event.skill.id) }
    }
}

private object SkillExperienceSource : LevelExperienceSource {
    override val fixedKey = "skill"

    override val remembersLast = true

    override fun exists(id: String) = Skills.getByID(id) != null

    override fun display(player: Player, id: String): ExperienceBarDisplay? {
        val skill = Skills.getByID(id)?.takeUnless { player.isInDisabledWorld } ?: return null

        return ExperienceBarDisplay(player.getSkillProgress(skill).toFloat(), player.getSkillLevel(skill))
    }
}
