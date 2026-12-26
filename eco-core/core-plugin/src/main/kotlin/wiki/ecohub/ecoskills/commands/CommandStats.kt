package wiki.ecohub.ecoskills.commands

import wiki.ecohub.core.command.playerCommand
import wiki.ecohub.core.plugin.EcoPlugin

internal fun EcoPlugin.statsCommand(services: CommandServices) =
    playerCommand(name = "stats", permission = "ecoskills.command.stats") {
        aliases("attributes", "stat")

        executes {
            services.navigation.openStats(sender)
        }
    }
