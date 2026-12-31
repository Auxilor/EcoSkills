package wiki.ecohub.ecoskills.commands

import wiki.ecohub.ecoskills.magic.service.MagicType
import wiki.ecohub.ecoskills.skills.service.Skill
import wiki.ecohub.ecoskills.stats.service.Stat
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.runOwned

private val booleanCompletions = listOf("true", "false")

private const val AMOUNT_ARGS = 3
private const val ACTION_BAR_ARGS = 4

/** The optional fourth argument shows the XP action bar; it defaults to off. */
internal fun CommandBuilder<CommandSender>.giveCommand(services: CommandServices) = subcommand(
    name = "give",
    permission = "ecoskills.command.give"
) {
    executes {
        val player = player(0, missingKey = "invalid-player")
        val obj = argument(1, "invalid-skill-stat-magic", "invalid-skill-stat-magic") { services.skillStatOrMagic(it) }
        val amount = argument(2, "invalid-amount", "invalid-amount") { it.toDoubleOrNull() }

        if (!(amount >= 0)) {
            fail("invalid-amount")
        }

        val showActionBar = args.getOrNull(3)?.toBooleanStrictOrNull() == true

        player.runOwned(plugin) {
            replyChange(services.giveAndGetReplyKey(player, obj, amount, showActionBar), player, amount, obj)
        }
    }

    completes {
        when (args.size) {
            1 -> playerNames()
            2 -> services.skillStatAndMagicIds()
            AMOUNT_ARGS -> amountCompletions
            ACTION_BAR_ARGS -> booleanCompletions
            else -> emptyList()
        }
    }
}

private fun CommandServices.giveAndGetReplyKey(
    player: Player,
    obj: Any,
    amount: Double,
    showActionBar: Boolean
): String = when (obj) {
    is Skill -> {
        if (showActionBar) {
            skills.progress.gainXp(player, obj, amount)
            "gained-skill-xp"
        } else {
            skills.progress.giveXp(player, obj, amount)
            "gave-skill-xp"
        }
    }

    is Stat -> {
        stats.levels.giveBase(player, obj, amount.toInt())
        "gave-stat"
    }

    is MagicType -> {
        magic.amounts.give(player, obj, amount.toInt())
        "gave-magic"
    }

    else -> {
        ""
    }
}
