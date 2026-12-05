package com.willfp.ecoskills.api.event

import com.willfp.ecoskills.api.skill.Skill
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList

/**
 * A player is about to gain XP in a skill, with their XP multiplier already applied. Listeners may
 * change [gainedXP] or cancel the gain.
 */
open class PlayerSkillXPGainEvent(
    who: Player,
    skill: Skill,
    var gainedXP: Double
) : PlayerSkillEvent(who, skill), Cancellable {
    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun getHandlers(): HandlerList = handlerList

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
