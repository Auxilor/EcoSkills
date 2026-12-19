package wiki.ecohub.ecoskills.skills.ui

import wiki.ecohub.ecoskills.api.event.PlayerSkillLevelUpEvent
import wiki.ecohub.ecoskills.core.lifecycle.SoundQueue
import wiki.ecohub.ecoskills.skills.service.SkillService
import net.kyori.adventure.title.Title
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.asAudience
import wiki.ecohub.ui.text.toComponent
import java.time.Duration

/** The sound, message and title shown when a player levels up a skill, from config.yml's `skills.level-up`. */
class LevelUpDisplay(
    private val plugin: EcoPlugin,
    private val skills: SkillService,
    private val text: SkillText,
    val sounds: SoundQueue
) : Listener {
    @EventHandler
    fun onLevelUp(event: PlayerSkillLevelUpEvent) {
        val player = event.player
        val skill = skills.loaded(event.skill) ?: return
        val config = plugin.configYml

        sounds.queue(player.uniqueId)

        if (config.getBool("skills.level-up.message.enabled")) {
            text.render(config.getStrings("skills.level-up.message.message"), player, skill, event.level)
                .forEach { player.sendMessage(it) }
        }

        if (config.getBool("skills.level-up.title.enabled")) {
            val (title, subtitle) = text.render(
                listOf(
                    config.getString("skills.level-up.title.title"),
                    config.getString("skills.level-up.title.subtitle")
                ),
                player,
                skill,
                event.level
            )

            player.asAudience().showTitle(
                Title.title(
                    title.toComponent(),
                    subtitle.toComponent(),
                    Title.Times.times(
                        seconds(config.getDouble("skills.level-up.title.fade-in")),
                        seconds(config.getDouble("skills.level-up.title.stay")),
                        seconds(config.getDouble("skills.level-up.title.fade-out"))
                    )
                )
            )
        }
    }

    private fun seconds(seconds: Double): Duration = Duration.ofMillis((seconds * MILLIS).toLong())

    private companion object {
        const val MILLIS = 1000
    }
}
