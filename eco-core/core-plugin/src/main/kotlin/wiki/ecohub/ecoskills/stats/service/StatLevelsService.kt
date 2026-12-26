package wiki.ecohub.ecoskills.stats.service

import wiki.ecohub.ecoskills.api.stat.Stat as StatApi
import wiki.ecohub.ecoskills.api.stat.StatsManager
import org.bukkit.OfflinePlayer

/** The stats and players' stat levels, for the API. A stat that is no longer loaded reads as level 0. */
class StatLevelsService(
    private val stats: StatService,
    private val levels: StatLevelService
) : StatsManager {
    override fun getStats(): List<Stat> = stats.getStats()

    override fun getStat(id: String): Stat? = stats.getStat(id)

    override fun getLevel(player: OfflinePlayer, stat: StatApi): Int =
        stats.loaded(stat)?.let { levels.level(player, it) } ?: 0

    override fun getBaseLevel(player: OfflinePlayer, stat: StatApi): Int =
        stats.loaded(stat)?.let { levels.base(player, it) } ?: 0

    override fun setBaseLevel(player: OfflinePlayer, stat: StatApi, level: Int) {
        stats.loaded(stat)?.let { levels.setBase(player, it, level) }
    }

    override fun giveBaseLevel(player: OfflinePlayer, stat: StatApi, amount: Int) {
        stats.loaded(stat)?.let { levels.giveBase(player, it, amount) }
    }

    override fun getBonusLevel(player: OfflinePlayer, stat: StatApi): Int =
        stats.loaded(stat)?.let { levels.bonus(player, it) } ?: 0
}
