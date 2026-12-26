package wiki.ecohub.ecoskills.commands

import wiki.ecohub.ecoskills.magic.service.MagicType
import wiki.ecohub.ecoskills.skills.service.Skill
import wiki.ecohub.ecoskills.stats.service.Stat
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.ui.text.StringUtils
import wiki.ecohub.ui.text.formatEco

internal val amountCompletions = listOf("1", "2", "5", "10", "100")

/** The skill, stat or magic type with [id], in that order. */
internal fun CommandServices.skillStatOrMagic(id: String): Any? =
    skills.loaded.getSkill(id) ?: stats.loaded.getStat(id) ?: magic.types.getMagicType(id)

internal fun CommandServices.skillStatAndMagicIds(): List<String> =
    listOf(
        skills.loaded.getSkills().map { it.id },
        stats.loaded.getStats().map { it.id },
        magic.types.getMagicTypes().map { it.id }
    ).flatten().distinct()

private fun nameOf(obj: Any): String = when (obj) {
    is Skill -> obj.name
    is Stat -> obj.name
    is MagicType -> obj.name
    else -> "unknown"
}

/** Sends the lang message [key] with [player], [amount] and [obj] filled in, then formatted. */
internal fun CommandContext<*>.replyChange(key: String, player: Player, amount: Any, obj: Any) {
    sender.sendMessage(
        plugin.langYml.getMessage(key, StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)
            .replace(oldValue = "%player%", newValue = player.name)
            .replace(oldValue = "%amount%", newValue = amount.toString())
            .replace(oldValue = "%obj%", newValue = nameOf(obj))
            .formatEco()
    )
}
