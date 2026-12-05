package com.willfp.ecoskills.api.skill

interface SkillsManager {
    /** Every skill, sorted by ID. */
    fun getSkills(): List<Skill>

    fun getSkill(id: String): Skill?
}
