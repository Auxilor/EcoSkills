package wiki.ecohub.ecoskills.api.event

import wiki.ecohub.ecoskills.api.skill.Skill

/** An event about one skill. */
interface SkillEvent {
    /** The skill. */
    val skill: Skill
}
