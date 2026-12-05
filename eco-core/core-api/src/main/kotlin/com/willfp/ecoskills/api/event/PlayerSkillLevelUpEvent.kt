package com.willfp.ecoskills.api.event

import com.willfp.ecoskills.api.skill.Skill
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList

/** A player reached [level] in a skill. Fired once for every level crossed. */
open class PlayerSkillLevelUpEvent(
    who: Player,
    skill: Skill,
    val level: Int
) : PlayerSkillEvent(who, skill) {
    override fun getHandlers(): HandlerList = handlerList

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
