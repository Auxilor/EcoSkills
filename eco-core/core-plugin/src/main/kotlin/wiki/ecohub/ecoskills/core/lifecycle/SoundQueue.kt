package wiki.ecohub.ecoskills.core.lifecycle

import org.bukkit.Bukkit
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.game.sound.AbstractPlayableSound
import wiki.ecohub.game.sound.PlayableSound
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * Plays a sound at most once a tick to each queued player, however many times they were queued in
 * that tick.
 */
class SoundQueue(
    private val plugin: EcoPlugin,
    private val soundPath: String
) : Tickable {
    override val tickInterval = 1L

    private val queued = ConcurrentHashMap.newKeySet<UUID>()

    @Volatile
    private var sound: AbstractPlayableSound<*>? = null

    /** Reads the sound from config.yml again. */
    fun reload() {
        sound = PlayableSound.create(plugin.configYml.getSubsection(soundPath))
    }

    fun queue(player: UUID) {
        queued += player
    }

    override fun tick() {
        val iterator = queued.iterator()

        while (iterator.hasNext()) {
            val player = Bukkit.getPlayer(iterator.next())
            iterator.remove()
            player?.runOwned(plugin) { sound?.playTo(player) }
        }
    }
}
