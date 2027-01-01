package wiki.ecohub.ecoskills.display

import wiki.ecohub.ecoskills.core.combat.SkillCrits
import org.bukkit.GameMode
import org.bukkit.Location
import org.bukkit.entity.Allay
import org.bukkit.entity.Entity
import org.bukkit.entity.Player
import org.bukkit.entity.Projectile
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityDamageByEntityEvent
import org.bukkit.event.entity.EntityDamageEvent
import org.bukkit.event.entity.EntityRegainHealthEvent
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.game.entity.Entities
import wiki.ecohub.game.entity.damageType
import wiki.ecohub.game.entity.lookup.EmptyTestableEntity
import wiki.ecohub.game.entity.lookup.TestableEntity
import wiki.ecohub.math.randDouble
import wiki.ecohub.provider.hologram.HologramSet
import wiki.ecohub.ui.text.formatEco
import java.util.UUID

/** Holograms showing damage dealt and health regained, from config.yml's `damage-indicators`. */
class DamageIndicators(
    private val plugin: EcoPlugin,
    private val crits: SkillCrits
) : Listener {
    private val EntityDamageByEntityEvent.playerSource: Player?
        get() = damager as? Player ?: (damager as? Projectile)?.shooter as? Player

    private val holograms = HologramSet<UUID>()

    @Volatile
    private var disabledEntities = emptyList<TestableEntity>()

    /**
     * Reads `damage-indicators.disabled-for-entities` again, and removes the holograms still shown:
     * a reload cancels the tasks that would have removed them.
     */
    fun reload() {
        clear()

        disabledEntities = plugin.configYml.getStrings("damage-indicators.disabled-for-entities")
            .map { Entities.lookup(it) }
            .filterNot { it is EmptyTestableEntity }
    }

    /** Removes every hologram still shown. */
    fun clear() {
        holograms.clear()
    }

    /**
     * The hologram is built a tick later, so every MONITOR handler (crit and strength multipliers)
     * has run before the damage and crit are read.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onEntityDamageByEntity(event: EntityDamageByEntityEvent) {
        val source = event.playerSource ?: return
        val victim = event.entity

        if (!isShown(victim, event.damage) || victim == source) {
            return
        }

        val location = victim.indicatorLocation()

        plugin.scheduler.atLocation(location).runLater(1) {
            show(location, damageText(if (crits.isCrit(event)) "crit" else "normal", event))
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onEntityDamage(event: EntityDamageEvent) {
        if (event is EntityDamageByEntityEvent && event.playerSource != null) {
            return
        }

        if (isShown(event.entity, event.damage)) {
            show(event.entity.indicatorLocation(), damageText("normal", event))
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    fun onHeal(event: EntityRegainHealthEvent) {
        val entity = event.entity

        if (!plugin.configYml.getBool("damage-indicators.healing.enabled") || !showsHealing(entity)) {
            return
        }

        show(
            entity.indicatorLocation(),
            plugin.configYml.getString("damage-indicators.healing.format")
                .replace(oldValue = "%damage%", newValue = event.amount.toNiceString())
                .formatEco()
        )
    }

    private fun showsHealing(entity: Entity): Boolean =
        entity !is Allay && !(entity is Player && entity.gameMode == GameMode.SPECTATOR)

    private fun isShown(victim: Entity, damage: Double): Boolean =
        plugin.configYml.getBool("damage-indicators.enabled") &&
            damage != 0.0 &&
            !(victim is Player && victim.isBlocking) &&
            disabledEntities.none { it.matches(victim) }

    private fun damageText(format: String, event: EntityDamageEvent): String {
        val damage = if (plugin.configYml.getBool("damage-indicators.final-damage")) event.finalDamage else event.damage

        return (typeFormat(event) ?: plugin.configYml.getString("damage-indicators.format.$format"))
            .replace(oldValue = "%damage%", newValue = damage.toNiceString())
            .formatEco()
    }

    private fun typeFormat(event: EntityDamageEvent): String? {
        val type = event.damageType ?: return null

        return plugin.configYml.getSubsections("damage-indicators.format.types")
            .firstOrNull { it.getString("type").equals(type, ignoreCase = true) }
            ?.getStringOrNull("format")
    }

    private fun show(location: Location, text: String) {
        val id = UUID.randomUUID()

        holograms.show(id, location, listOf(text))
        plugin.scheduler.global().runLater(HOLOGRAM_TICKS) { holograms.remove(id) }
    }

    private fun Entity.indicatorLocation(): Location {
        val x = plugin.configYml.getDouble("damage-indicators.max-x-offset")
        val y = plugin.configYml.getDouble("damage-indicators.max-y-offset")
        val z = plugin.configYml.getDouble("damage-indicators.max-z-offset")

        return location.clone()
            .add(0.0, height, 0.0)
            .add(randDouble(min = -x, max = x), randDouble(min = -y, max = y), randDouble(min = -z, max = z))
    }

    private companion object {
        const val HOLOGRAM_TICKS = 30L
    }
}
