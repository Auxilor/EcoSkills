package wiki.ecohub.ecoskills.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboard
import wiki.ecohub.modules.leaderboards.command.TopListing
import wiki.ecohub.modules.leaderboards.command.topSubcommand

/** `top [page]` shows the total level leaderboard, `top <skill> [page]` one skill's. */
internal fun CommandBuilder<CommandSender>.topCommand(services: CommandServices) {
    topSubcommand(
        permission = "ecoskills.command.top",
        invalidKey = "invalid-skill",
        ids = { services.skills.getSkills().map { it.id } },
        listing = { id -> services.skills.getSkill(id)?.let { levels(services.leaderboards.boardOf(it)) } },
        defaultListing = { levels(services.leaderboards.totalBoard()) },
        enabled = { services.settings.leaderboardsEnabled }
    )
}

private fun levels(leaderboard: Leaderboard?) = TopListing(leaderboard) { entry ->
    mapOf("level" to entry.value.toInt().toString())
}
