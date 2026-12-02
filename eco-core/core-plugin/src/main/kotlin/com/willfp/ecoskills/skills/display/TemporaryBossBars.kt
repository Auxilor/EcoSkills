package com.willfp.ecoskills.skills.display

import com.willfp.ecoskills.plugin
import org.bukkit.Bukkit
import org.bukkit.NamespacedKey
import org.bukkit.boss.BarColor
import org.bukkit.boss.BarStyle
import org.bukkit.entity.Player
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.core.platform.runGlobal
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

// Maps BossBar's to their expiry time
private val bossBars = ConcurrentHashMap<NamespacedKey, Long>()

fun Player.sendTemporaryBossBar(
    message: String,
    identifier: String, // The identifier for the boss bar (e.g. The skill name)
    duration: Int, // In milliseconds
    barColor: BarColor,
    barStyle: BarStyle,
    progress: Double // Progress between 0 and 1
) {
    val key = namespacedKeyOf(
        "ecoskills",
        UUID.nameUUIDFromBytes("${this.uniqueId}_$identifier".toByteArray()).toString()
    )

    // Keyed boss bars live in a server-wide registry, which the global region owns on Folia.
    Bukkit.getServer().runGlobal(plugin) {
        val bossBar = Bukkit.getBossBar(key) ?: Bukkit.createBossBar(
            key,
            message,
            barColor,
            barStyle
        )

        bossBar.setTitle(message)
        bossBar.progress = progress
        bossBar.addPlayer(this)

        bossBars[key] = System.currentTimeMillis() + duration
    }
}

object TemporaryBossBarHandler {
    internal fun startTicking() {
        plugin.scheduler.global().runTimer(5, 5) {
            val iterator = bossBars.iterator()

            while (iterator.hasNext()) {
                val (key, expiry) = iterator.next()

                if (System.currentTimeMillis() > expiry) {
                    val bossBar = Bukkit.getBossBar(key) ?: continue
                    bossBar.removeAll()
                    Bukkit.removeBossBar(key)
                    iterator.remove()
                }
            }
        }
    }
}
