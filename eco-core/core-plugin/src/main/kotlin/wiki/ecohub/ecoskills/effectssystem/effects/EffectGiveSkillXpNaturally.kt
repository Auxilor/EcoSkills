package wiki.ecohub.ecoskills.effectssystem.effects

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getDoubleFromExpression
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoskills.skills.service.ProgressService
import wiki.ecohub.ecoskills.skills.service.SkillService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class EffectGiveSkillXpNaturally(
    private val skills: SkillService,
    private val progress: ProgressService
) : Effect<NoCompileData>("give_skill_xp_naturally") {
    override val description =
        "Gives the player xp for the given skill " +
            "as if it was gained naturally, applying xp multipliers."

    override val categories = setOf("economy", "player")

    override val parameters = setOf(
        TriggerParameter.PLAYER
    )

    override val arguments = arguments {
        require(
            name = "amount",
            message = "You must specify the amount of xp to give!",
            description = "The base amount of xp to give before multipliers are applied.",
            type = ArgType.EXPRESSION,
            example = "10 + %level%"
        )
        require(
            name = "skill",
            message = "You must specify the skill to give xp for!",
            description = "The skill to give xp for.",
            type = ArgType.STRING
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val player = data.player
        val skill = skills.getSkill(config.getString("skill"))

        if (player == null || skill == null) {
            return false
        }

        progress.gainXp(player, skill, config.getDoubleFromExpression("amount", data))

        return true
    }
}
