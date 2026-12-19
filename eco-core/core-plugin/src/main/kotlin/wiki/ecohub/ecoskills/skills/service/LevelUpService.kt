package wiki.ecohub.ecoskills.skills.service

import wiki.ecohub.ecoskills.core.persistence.LevelStore
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.modules.progression.level.LevelUpDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData

/** What reaching a skill level gives: the skill's rewards, then its `level-up-effects`. */
class LevelUpService(
    private val store: LevelStore,
    private val levelUpTrigger: () -> Trigger
) {
    fun handle(player: OfflinePlayer, skill: Skill, level: Int) {
        giveRewards(player, skill, level)

        if (player is Player) {
            LevelUpDispatcher.dispatch(
                player.toDispatcher(),
                levelUpTrigger(),
                skill.levelUp.effects,
                level,
                TriggerData(player = player),
                type = "level"
            )
        }
    }

    /** The stat and effect levels [skill] gives at [level], added to what the player has. */
    fun giveRewards(player: OfflinePlayer, skill: Skill, level: Int) {
        for (reward in skill.levelUp.rewards) {
            if (reward.window.includes(level)) {
                val key = reward.reward.levelKey
                store.setLevel(player, key, store.level(player, key) + reward.levels)
            }
        }
    }
}
