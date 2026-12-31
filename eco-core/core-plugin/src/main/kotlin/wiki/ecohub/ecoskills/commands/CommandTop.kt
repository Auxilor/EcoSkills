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
        ids = { services.skills.loaded.getSkills().map { it.id } },
        listing = { id ->
            services.skills.loaded.getSkill(id)?.let { levels(services.skills.leaderboards.boardOf(it)) }
        },
        defaultListing = { levels(services.skills.leaderboards.totalBoard()) },
        enabled = services.skills.leaderboards::isEnabled
    )
}

private fun levels(leaderboard: Leaderboard?) = TopListing(leaderboard) { entry ->
    mapOf("level" to entry.value.toInt().toString())
}
