package wiki.ecohub.ecoskills.display

import wiki.ecohub.game.entity.getAttributeValue
import wiki.ecohub.ui.placeholder.InjectablePlaceholder
import wiki.ecohub.ui.placeholder.PlaceholderInjectable
import wiki.ecohub.ui.placeholder.type.PlayerStaticPlaceholder

/** `%health%` and `%max_health%`, for the action bars. */
object PlayerHealthInjectable : PlaceholderInjectable {
    private val injections = listOf(
        PlayerStaticPlaceholder("health") { it.health.toInt().toString() },
        PlayerStaticPlaceholder("max_health") { player ->
            player.getAttributeValue("minecraft:max_health")?.let { "${it.toInt()}" } ?: "20"
        }
    )

    override fun getPlaceholderInjections(): List<InjectablePlaceholder> = injections

    override fun addInjectablePlaceholder(placeholders: Iterable<InjectablePlaceholder>) = Unit

    override fun clearInjectedPlaceholders() = Unit
}
