package com.willfp.ecoskills.commands

import com.willfp.ecoskills.actionbar.persistentActionBarToggle
import com.willfp.ecoskills.actionbar.sendCompatibleActionBarMessage
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.toggleSubcommand
import wiki.ecohub.ui.display.actionbar.PersistentActionBars

internal fun CommandBuilder<CommandSender>.toggleActionBarCommand() {
    toggleSubcommand(
        name = "toggleactionbar",
        permission = "ecoskills.command.toggleactionbar",
        toggle = persistentActionBarToggle,
        enabledKey = "enabled-actionbar",
        disabledKey = "disabled-actionbar"
    ) { enabled ->
        if (enabled) {
            PersistentActionBars.refresh(sender)
        } else {
            sender.sendCompatibleActionBarMessage("")
        }
    }
}
