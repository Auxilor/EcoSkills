package wiki.ecohub.ecoskills.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.core.command.knownPlayer
import wiki.ecohub.data.playerbase.forEachSavedPlayerOwned
import wiki.ecohub.game.entity.player.runOwnedIfOnline

internal fun CommandBuilder<CommandSender>.resetCommand(services: CommandServices) = subcommand(
    name = "reset",
    permission = "ecoskills.command.reset"
) {
    executes {
        if (args.firstOrNull().equals("all", ignoreCase = true)) {
            resetAllPlayers(services)
        } else {
            val player = knownPlayer(0, missingKey = "invalid-player")

            player.runOwnedIfOnline(plugin) {
                services.resets.resetAll(player)
                reply("reset-player")
            }
        }
    }

    completes {
        if (args.size == 1) listOf("all") + playerNames() else emptyList()
    }
}

private fun CommandContext<CommandSender>.resetAllPlayers(services: CommandServices) {
    reply("resetting-all-players")

    forEachSavedPlayerOwned(
        plugin,
        "Failed to reset skills for every player",
        then = { reply("reset-all-players") },
        action = services.resets::resetAll
    )
}
