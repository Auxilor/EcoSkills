package wiki.ecohub.ecoskills.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.core.command.knownPlayer
import wiki.ecohub.data.playerbase.forEachSavedPlayerOwned
import wiki.ecohub.game.entity.player.runOwnedIfOnline

internal fun CommandBuilder<CommandSender>.recountCommand(services: CommandServices) = subcommand(
    name = "recount",
    permission = "ecoskills.command.recount"
) {
    executes {
        if (args.firstOrNull().equals("all", ignoreCase = true)) {
            recountAllPlayers(services)
        } else {
            val player = knownPlayer(0, missingKey = "invalid-player")

            player.runOwnedIfOnline(plugin) {
                services.resets.recount(player)
                reply("recounted-player")
            }
        }
    }

    completes {
        if (args.size == 1) listOf("all") + playerNames() else emptyList()
    }
}

private fun CommandContext<CommandSender>.recountAllPlayers(services: CommandServices) {
    reply("recounting-all-players")

    forEachSavedPlayerOwned(
        plugin,
        "Failed to recount every player",
        then = { reply("recounted-all-players") },
        action = services.resets::recount
    )
}
