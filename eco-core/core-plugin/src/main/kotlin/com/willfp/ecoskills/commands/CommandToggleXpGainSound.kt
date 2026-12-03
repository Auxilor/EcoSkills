package com.willfp.ecoskills.commands

import com.willfp.ecoskills.skills.display.xpGainSoundToggle
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.toggleSubcommand

internal fun CommandBuilder<CommandSender>.toggleXpGainSoundCommand() {
    toggleSubcommand(
        name = "togglexpgainsound",
        permission = "ecoskills.command.togglexpgainsound",
        toggle = xpGainSoundToggle,
        enabledKey = "enabled-xp-gain-sound",
        disabledKey = "disabled-xp-gain-sound"
    )
}
