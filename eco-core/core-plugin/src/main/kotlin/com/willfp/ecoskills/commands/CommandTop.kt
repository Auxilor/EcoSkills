package com.willfp.ecoskills.commands

import com.willfp.ecoskills.plugin
import com.willfp.ecoskills.skills.Skills
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.modules.leaderboards.Leaderboard
import wiki.ecohub.modules.leaderboards.TopListing
import wiki.ecohub.modules.leaderboards.topSubcommand

/**
 * `top [page]` shows the total level leaderboard, `top <skill> [page]` one skill's.
 */
internal fun CommandBuilder<CommandSender>.topCommand() {
    topSubcommand(
        permission = "ecoskills.command.top",
        invalidKey = "invalid-skill",
        ids = { Skills.values().map { it.id } },
        listing = { id -> Skills.getByID(id)?.let { levels(it.leaderboard) } },
        defaultListing = { levels(Skills.leaderboard) },
        enabled = { plugin.configYml.getBool("leaderboard.enabled") }
    )
}

private fun levels(leaderboard: Leaderboard?) = TopListing(leaderboard) { entry ->
    mapOf("level" to entry.value.toInt().toString())
}
