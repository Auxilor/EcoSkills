package wiki.ecohub.ecoskills.commands

import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand
import wiki.ecohub.core.plugin.EcoPlugin

internal fun EcoPlugin.ecoSkillsCommand(services: CommandServices) = command(
    name = "ecoskills",
    permission = "ecoskills.command.ecoskills"
) {
    reloadSubcommand(
        "ecoskills.command.reload",
        "stats" to { services.stats.loaded.getStats().size },
        "skills" to { services.skills.loaded.getSkills().size }
    )
    giveCommand(services)
    resetCommand(services)
    recountCommand(services)
    setCommand(services)
}
