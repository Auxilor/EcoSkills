package wiki.ecohub.ecoskills.api.skill

/** Every loaded skill. */
interface SkillsManager {
    /** Every skill, sorted by ID. */
    fun getSkills(): List<Skill>

    /** The skill with [id], or null when there is none. */
    fun getSkill(id: String): Skill?
}
