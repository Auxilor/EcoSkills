package wiki.ecohub.ecoskills.effects.service

import wiki.ecohub.ecoskills.api.effect.Effect as EffectApi
import wiki.ecohub.ecoskills.api.effect.EffectsManager
import org.bukkit.OfflinePlayer

/** The effects and players' effect levels, for the API. An effect that is no longer loaded reads as level 0. */
class EffectLevelsService(
    private val effects: EffectService,
    private val levels: EffectLevelService
) : EffectsManager {
    override fun getEffects(): List<Effect> = effects.getEffects()

    override fun getEffect(id: String): Effect? = effects.getEffect(id)

    override fun getLevel(player: OfflinePlayer, effect: EffectApi): Int =
        effects.loaded(effect)?.let { levels.level(player, it) } ?: 0

    override fun setLevel(player: OfflinePlayer, effect: EffectApi, level: Int) {
        effects.loaded(effect)?.let { levels.setLevel(player, it, level) }
    }
}
