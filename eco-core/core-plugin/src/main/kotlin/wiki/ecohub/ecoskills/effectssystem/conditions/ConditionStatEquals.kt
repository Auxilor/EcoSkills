package wiki.ecohub.ecoskills.effectssystem.conditions

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoskills.stats.service.StatLevelService
import wiki.ecohub.ecoskills.stats.service.StatService
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

class ConditionStatEquals(
    private val stats: StatService,
    private val levels: StatLevelService
) : Condition<NoCompileData>("stat_equals") {
    override val description = "Passes when the player's level in the given stat is exactly equal to the given value."

    override val categories = setOf("player")

    override val arguments = arguments {
        require(
            name = "stat",
            message = "You must specify the stat!",
            description = "The stat to check the level of.",
            type = ArgType.STRING
        )
        require(
            name = "level",
            message = "You must specify the level!",
            description = "The stat level to compare against.",
            type = ArgType.EXPRESSION,
            example = "5 + %level%"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>()
        val stat = stats.getStat(config.getString("stat").lowercase())

        if (player == null || stat == null) {
            return false
        }

        return levels.level(player, stat) == config.getIntFromExpression("level", player)
    }
}
