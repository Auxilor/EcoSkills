package wiki.ecohub.ecoskills.commands

import org.bukkit.entity.Player
import wiki.ecohub.core.command.command
import wiki.ecohub.core.plugin.EcoPlugin

/** Any sender can run `top`; the menus and the toggles need a player. */
internal fun EcoPlugin.skillsCommand(services: CommandServices) =
    command(name = "skills", permission = "ecoskills.command.skills") {
        aliases("skill")
        toggleActionBarCommand(services)
        toggleXpGainSoundCommand(services)
        topCommand(services)

        executes {
            val player = sender as? Player ?: fail("not-player")
            val skill = args.firstOrNull()?.let { services.skills.loaded.getSkill(it) ?: fail("invalid-skill") }

            if (skill == null) {
                services.navigation.openSkills(player)
            } else {
                services.navigation.openLevels(player, skill)
            }
        }

        completes {
            if (args.size == 1) services.skills.loaded.getSkills().map { it.id } else emptyList()
        }
    }
