package com.willfp.ecoskills.commands

import com.willfp.ecoskills.api.getSkillLevel
import com.willfp.ecoskills.effects.Effects
import com.willfp.ecoskills.effects.effects
import com.willfp.ecoskills.skills.Skills
import com.willfp.ecoskills.stats.Stats
import com.willfp.ecoskills.stats.stats
import org.bukkit.OfflinePlayer
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.core.command.knownPlayer
import wiki.ecohub.data.playerbase.forEachSavedPlayerOwned
import wiki.ecohub.game.entity.player.runOwnedIfOnline

internal fun CommandBuilder<CommandSender>.recountCommand() = subcommand(
    name = "recount",
    permission = "ecoskills.command.recount"
) {
    executes {
        if (args.firstOrNull().equals("all", ignoreCase = true)) {
            recountAllPlayers()
        } else {
            val player = knownPlayer(0, missingKey = "invalid-player")

            player.runOwnedIfOnline(plugin) {
                recount(player)

                reply("recounted-player")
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

private fun CommandContext<CommandSender>.recountAllPlayers() {
    reply("recounting-all-players")

    forEachSavedPlayerOwned(
        plugin,
        "Failed to recount every player",
        then = { reply("recounted-all-players") },
        action = ::recount
    )
}

private fun recount(player: OfflinePlayer) {
    Stats.values().forEach { player.stats.reset(it) }
    Effects.values().forEach { player.effects.reset(it) }
    Skills.values().forEach { skill ->
        for (i in 1..player.getSkillLevel(skill)) {
            skill.giveRewards(player, i)
        }
    }
}
