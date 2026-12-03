package com.willfp.ecoskills.api.event

import com.willfp.ecoskills.skills.Skill
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList
import wiki.ecohub.modules.progression.LevelUpEvent

class PlayerSkillLevelUpEvent(
    who: Player,
    skill: Skill,
    val level: Int
) : PlayerSkillEvent(who, skill), LevelUpEvent<Skill> {
    override val levelled: Skill
        get() = skill

    override val newLevel: Int
        get() = level

    override fun getHandlers(): HandlerList {
        return handlerList
    }

    companion object {
        private val handlerList = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList {
            return handlerList
        }
    }
}
