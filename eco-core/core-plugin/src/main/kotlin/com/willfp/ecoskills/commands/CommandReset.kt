package com.willfp.ecoskills.commands

import com.willfp.ecoskills.api.resetSkills
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.core.command.knownPlayer
import wiki.ecohub.data.playerbase.forEachSavedPlayerOwned
import wiki.ecohub.game.entity.player.runOwnedIfOnline

internal fun CommandBuilder<CommandSender>.resetCommand() = subcommand(
    name = "reset",
    permission = "ecoskills.command.reset"
) {
    executes {
        if (args.firstOrNull().equals("all", ignoreCase = true)) {
            resetAllPlayers()
        } else {
            val player = knownPlayer(0, missingKey = "invalid-player")

            player.runOwnedIfOnline(plugin) {
                @Suppress("DEPRECATION")
                player.resetSkills()

                reply("reset-player")
            }
        }
    }

    completes {
        if (args.size == 1) {
            listOf("all") + playerNames()
        } else {
            emptyList()
        }
    }
}

private fun CommandContext<CommandSender>.resetAllPlayers() {
    reply("resetting-all-players")

    forEachSavedPlayerOwned(
        plugin,
        "Failed to reset skills for every player",
        then = { reply("reset-all-players") }
    ) { player ->
        @Suppress("DEPRECATION")
        player.resetSkills()
    }
}
