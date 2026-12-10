package com.willfp.ecoskills.api.event

import com.willfp.ecoskills.api.skill.Skill

/** An event about one skill. */
interface SkillEvent {
    /** The skill. */
    val skill: Skill
}
