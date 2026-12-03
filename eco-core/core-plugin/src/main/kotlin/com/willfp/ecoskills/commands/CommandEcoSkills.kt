package com.willfp.ecoskills.commands

import com.willfp.ecoskills.EcoSkillsPlugin
import com.willfp.ecoskills.skills.Skills
import com.willfp.ecoskills.stats.Stats
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand

internal fun EcoSkillsPlugin.ecoSkillsCommand() = command(
    name = "ecoskills",
    permission = "ecoskills.command.ecoskills"
) {
    reloadSubcommand(
        "ecoskills.command.reload",
        "stats" to { Stats.values().size },
        "skills" to { Skills.values().size }
    )
    giveCommand()
    resetCommand()
    recountCommand()
    setCommand()
}
