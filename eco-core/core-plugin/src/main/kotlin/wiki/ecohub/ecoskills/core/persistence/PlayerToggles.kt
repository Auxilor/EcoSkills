package wiki.ecohub.ecoskills.core.persistence

import wiki.ecohub.game.entity.player.PlayerToggle

/** The on and off settings players change with commands. */
class PlayerToggles(keys: SkillDataKeys) {
    /** If a player sees the persistent skills action bar. */
    val actionBar = PlayerToggle(keys.actionBarEnabled)

    /** If a player hears the XP gain sound. */
    val xpGainSound = PlayerToggle(keys.xpGainSoundEnabled)
}
