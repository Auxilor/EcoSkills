package wiki.ecohub.ecoskills.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.toggleSubcommand
import wiki.ecohub.game.entity.player.asAudience
import wiki.ecohub.ui.display.actionbar.PersistentActionBars
import wiki.ecohub.ui.text.toComponent

internal fun CommandBuilder<CommandSender>.toggleActionBarCommand(services: CommandServices) {
    toggleSubcommand(
        name = "toggleactionbar",
        permission = "ecoskills.command.toggleactionbar",
        toggle = services.toggles.actionBar,
        enabledKey = "enabled-actionbar",
        disabledKey = "disabled-actionbar"
    ) { enabled ->
        if (enabled) {
            PersistentActionBars.refresh(sender)
        } else {
            sender.asAudience().sendActionBar("".toComponent())
        }
    }
}

internal fun CommandBuilder<CommandSender>.toggleXpGainSoundCommand(services: CommandServices) {
    toggleSubcommand(
        name = "togglexpgainsound",
        permission = "ecoskills.command.togglexpgainsound",
        toggle = services.toggles.xpGainSound,
        enabledKey = "enabled-xp-gain-sound",
        disabledKey = "disabled-xp-gain-sound"
    )
}
