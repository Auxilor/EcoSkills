package wiki.ecohub.ecoskills.skills.service

import wiki.ecohub.ecoskills.api.skill.Skill as SkillApi
import wiki.ecohub.ecoskills.core.levelling.LevelDescription
import wiki.ecohub.ecoskills.core.levelling.Levelled
import wiki.ecohub.data.PersistentDataKey

/** One loaded skill config. */
class Skill(
    override val id: String,
    override val name: String,
    override val description: LevelDescription,
    val progression: SkillProgression,
    val levelUp: SkillLevelUp,
    val display: SkillDisplay
) : SkillApi, Levelled {
    override val levelKey: PersistentDataKey<Int>
        get() = progression.levelKey

    override val maxLevel: Int
        get() = progression.curve.maxLevel

    override fun equals(other: Any?): Boolean = other is Skill && other.id == id

    override fun hashCode(): Int = id.hashCode()
}
