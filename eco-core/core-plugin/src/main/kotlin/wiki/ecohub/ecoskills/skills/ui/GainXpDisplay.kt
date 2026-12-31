package wiki.ecohub.ecoskills.skills.ui

import wiki.ecohub.ecoskills.api.event.PlayerSkillXPGainEvent
import wiki.ecohub.ecoskills.core.lifecycle.SoundQueue
import wiki.ecohub.ecoskills.core.persistence.PlayerToggles
import wiki.ecohub.ecoskills.display.PlayerHealthInjectable
import wiki.ecohub.ecoskills.skills.service.ProgressService
import wiki.ecohub.ecoskills.skills.service.Skill
import wiki.ecohub.ecoskills.skills.service.SkillService
import net.kyori.adventure.bossbar.BossBar
import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.game.entity.player.asAudience
import wiki.ecohub.ui.display.bossbar.PlayerBossBars
import wiki.ecohub.ui.display.bossbar.getBossBarColor
import wiki.ecohub.ui.display.bossbar.getBossBarOverlay
import wiki.ecohub.ui.placeholder.placeholderContext
import wiki.ecohub.ui.text.formatEco
import wiki.ecohub.ui.text.toComponent
import java.time.Duration
import java.util.UUID

/** The sound, action bar and boss bar shown when a player gains skill XP, from config.yml's `skills.gain-xp`. */
class GainXpDisplay(
    private val plugin: EcoPlugin,
    private val skills: SkillService,
    private val progress: ProgressService,
    private val text: SkillText,
    private val toggles: PlayerToggles,
    val sounds: SoundQueue
) : Listener {
    private val gained = EcoCache.builder<Pair<UUID, String>, Double>()
        .expireAfterWrite(Duration.ofSeconds(GAIN_WINDOW_SECONDS))
        .build()

    /** The bars are shown a tick later, because levelling up runs before the XP is added. */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onGain(event: PlayerSkillXPGainEvent) {
        val player = event.player
        val skill = skills.loaded(event.skill) ?: return
        val key = player.uniqueId to skill.id

        gained.put(key, gained.get(key) { 0.0 } + event.gainedXP)

        if (toggles.xpGainSound.isEnabled(player)) {
            sounds.queue(player.uniqueId)
        }

        plugin.scheduler.onEntity(player).run {
            showActionBar(player, skill)
            showBossBar(player, skill)
        }
    }

    private fun showBossBar(player: Player, skill: Skill) {
        val config = plugin.configYml

        if (!config.getBool("skills.gain-xp.boss-bar.enabled")) {
            return
        }

        val message = format(config.getString("skills.gain-xp.boss-bar.format"), player, skill)
        val color = config.getBossBarColor("skills.gain-xp.boss-bar.color")
        val overlay = config.getBossBarOverlay("skills.gain-xp.boss-bar.style")

        PlayerBossBars.showTemporarily(
            player,
            "ecoskills:xp_${skill.id}",
            config.getInt("skills.gain-xp.boss-bar.duration").toLong(),
            create = { BossBar.bossBar(Component.empty(), 0f, color, overlay) }
        ) { bar ->
            bar.name(message.toComponent())
                .progress(progress.progress(player, skill).coerceIn(0.0..1.0).toFloat())
                .color(color)
                .overlay(overlay)
        }
    }

    private fun showActionBar(player: Player, skill: Skill) {
        if (plugin.configYml.getBool("skills.gain-xp.action-bar.enabled")) {
            val message = format(plugin.configYml.getString("skills.gain-xp.action-bar.message"), player, skill)
            player.asAudience().sendActionBar(message.toComponent())
        }
    }

    private fun format(message: String, player: Player, skill: Skill): String {
        val shownName = if (progress.level(player, skill) > 0 || !skill.display.isHiddenBeforeLevel1) {
            skill.name
        } else {
            plugin.langYml.getString("learning-skill")
        }

        return message.replace(oldValue = "%skill%", newValue = shownName)
            .replace(oldValue = "%percentage_progress%", newValue = text.percentageProgress(player, skill))
            .replace(oldValue = "%current_xp%", newValue = progress.xpOf(player, skill).toNiceString())
            .replace(oldValue = "%required_xp%", newValue = text.requiredXp(player, skill))
            .replace(oldValue = "%gained_xp%", newValue = gainedXp(player, skill).toNiceString())
            .formatEco(placeholderContext(player, injectable = PlayerHealthInjectable))
    }

    private fun gainedXp(player: Player, skill: Skill): Double = gained.get(player.uniqueId to skill.id) { 0.0 }

    private companion object {
        const val GAIN_WINDOW_SECONDS = 3L
    }
}
