package com.willfp.ecoskills.skills.service

import com.willfp.ecoskills.api.skill.Skill as SkillApi
import com.willfp.ecoskills.api.skill.SkillsManager
import com.willfp.ecoskills.core.registry.ConfigDrivenRegistry

/** The loaded skills. */
class SkillService(private val registry: ConfigDrivenRegistry<Skill>) : SkillsManager {
    override fun getSkills(): List<Skill> = registry.all()

    override fun getSkill(id: String): Skill? = registry.find(id)

    /** The loaded skill [skill] is, or null if it is not loaded. */
    fun loaded(skill: SkillApi): Skill? = skill as? Skill ?: getSkill(skill.id)
}
