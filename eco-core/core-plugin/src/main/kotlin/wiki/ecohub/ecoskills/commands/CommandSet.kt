package wiki.ecohub.ecoskills.commands

import wiki.ecohub.ecoskills.magic.service.MagicType
import wiki.ecohub.ecoskills.skills.service.Skill
import wiki.ecohub.ecoskills.skills.service.SkillLevel
import wiki.ecohub.ecoskills.stats.service.Stat
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.runOwned

private const val AMOUNT_ARGS = 3

internal fun CommandBuilder<CommandSender>.setCommand(services: CommandServices) = subcommand(
    name = "set",
    permission = "ecoskills.command.set"
) {
    executes {
        val player = player(0, missingKey = "invalid-player")
        val obj = argument(1, "invalid-skill-stat-magic", "invalid-skill-stat-magic") { services.skillStatOrMagic(it) }
        val amount = argument(2, "invalid-amount", "invalid-amount") { it.toIntOrNull() }

        if (amount < 0) {
            fail("invalid-amount")
        }

        player.runOwned(plugin) {
            replyChange(services.setAndGetReplyKey(player, obj, amount), player, amount, obj)
        }
    }

    completes {
        when (args.size) {
            1 -> playerNames()
            2 -> services.skillStatAndMagicIds()
            AMOUNT_ARGS -> amountCompletions
            else -> emptyList()
        }
    }
}

private fun CommandServices.setAndGetReplyKey(player: Player, obj: Any, amount: Int): String = when (obj) {
    is Skill -> {
        skills.progress.set(player, obj, SkillLevel(amount, 0.0))
        "set-skill-level"
    }

    is Stat -> {
        stats.levels.setBase(player, obj, amount)
        "set-stat"
    }

    is MagicType -> {
        magic.amounts.set(player, obj, amount)
        "set-magic"
    }

    else -> {
        ""
    }
}
