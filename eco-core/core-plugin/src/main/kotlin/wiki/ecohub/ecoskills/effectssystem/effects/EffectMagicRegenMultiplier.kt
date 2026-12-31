package wiki.ecohub.ecoskills.effectssystem.effects

import org.bukkit.event.EventHandler
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.arguments
import wiki.ecohub.ecoskills.api.event.PlayerRegenMagicEvent
import wiki.ecohub.ecoskills.magic.service.MagicService
import wiki.ecohub.ecoskills.magic.service.MagicType
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.effect.MultiMultiplierEffect
import kotlin.math.roundToInt

class EffectMagicRegenMultiplier(
    private val types: MagicService
) : MultiMultiplierEffect<MagicType>("magic_regen_multiplier") {
    override val description =
        "Multiplies magic regenerated for one or all " +
            "EcoSkills magic types while the holder is active."

    override val categories = setOf("player")

    override val arguments = arguments {
        require(
            name = "multiplier",
            message = "You must specify the multiplier!",
            description = "The regen multiplier. Supports expressions.",
            type = ArgType.EXPRESSION
        )
        optional(
            "types",
            description = "List of magic type names to apply the multiplier to. If omitted, applies to all types.",
            type = ArgType.STRING_LIST
        )
    }

    override val key = "types"

    override fun getElement(key: String): MagicType? = types.getMagicType(key)

    override fun getAllElements(): Collection<MagicType> = types.getMagicTypes()

    @EventHandler(ignoreCancelled = true)
    fun handle(event: PlayerRegenMagicEvent) {
        val type = types.loaded(event.magicType) ?: return

        event.amount = (event.amount * getMultiplier(event.player.toDispatcher(), type)).roundToInt()
    }
}
