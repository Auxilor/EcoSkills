package com.willfp.ecoskills.skills

import com.willfp.ecoskills.api.gainSkillXP
import com.willfp.ecoskills.plugin
import org.bukkit.GameMode
import org.bukkit.entity.Player
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.modules.progression.XpMultipliers
import wiki.ecohub.provider.protection.ExternalAFKService
import wiki.ecohub.rules.counter.Accumulator
import wiki.ecohub.rules.holder.EmptyProvidedHolder

class SkillXPAccumulator(
    private val skill: Skill
) : Accumulator {
    override fun accept(player: Player, count: Double) {
        if (player.isInDisabledWorld) {
            return
        }

        if (plugin.configYml.getBool("skills.prevent-levelling-while-afk") && ExternalAFKService.isAfk(player)) {
            return
        }

        if (player.gameMode in setOf(GameMode.CREATIVE, GameMode.SPECTATOR)) {
            return
        }

        if (!skill.conditions.areMet(player.toDispatcher(), EmptyProvidedHolder)) {
            return
        }

        player.gainSkillXP(skill, count)
    }
}

/** This player's skill XP multiplier from permissions. */
val Player.skillXPMultiplier: Double
    get() = XpMultipliers.multiplierOf(this, plugin)
