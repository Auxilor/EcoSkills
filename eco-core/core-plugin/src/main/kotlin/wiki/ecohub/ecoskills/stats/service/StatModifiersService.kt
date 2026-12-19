package wiki.ecohub.ecoskills.stats.service

import wiki.ecohub.ecoskills.api.modifiers.StatModifier
import wiki.ecohub.ecoskills.api.modifiers.StatModifiersManager
import wiki.ecohub.ecoskills.api.stat.Stat as StatApi
import org.bukkit.entity.Player
import java.util.UUID

/** Online players' stat modifiers, for the API. */
class StatModifiersService(private val modifiers: StatModifierService) : StatModifiersManager {
    override fun addModifier(player: Player, modifier: StatModifier) {
        modifiers.add(player.uniqueId, modifier)
    }

    override fun removeModifier(player: Player, uuid: UUID): StatModifier? = modifiers.remove(player.uniqueId, uuid)

    override fun getModifier(player: Player, uuid: UUID): StatModifier? = modifiers.get(player.uniqueId, uuid)

    override fun getModifiers(player: Player): List<StatModifier> = modifiers.all(player.uniqueId)

    override fun getModifiers(player: Player, stat: StatApi): List<StatModifier> =
        modifiers.forStat(player.uniqueId, stat)
}
