package com.willfp.ecoskills.skills.service

import com.willfp.ecoskills.api.skill.Skill as SkillApi
import com.willfp.ecoskills.core.levelling.LevelDescription
import com.willfp.ecoskills.core.levelling.Levelled
import wiki.ecohub.data.PersistentDataKey

/** One loaded skill config. */
@Suppress("LongParameterList")
class Skill(
    override val id: String,
    override val name: String,
    override val description: LevelDescription,
    override val levelKey: PersistentDataKey<Int>,
    val progression: SkillProgression,
    val levelUp: SkillLevelUp,
    val display: SkillDisplay
) : SkillApi, Levelled {
    override val maxLevel: Int
        get() = progression.curve.maxLevel

    override fun equals(other: Any?): Boolean = other is Skill && other.id == id

    override fun hashCode(): Int = id.hashCode()
}
