package wiki.ecohub.ecoskills.api.skill

/** A skill, loaded from a file in the `skills` folder. */
interface Skill {
    /** The ID, taken from the file name. */
    val id: String

    /** The display name, formatted. */
    val name: String

    /** The highest level. */
    val maxLevel: Int
}
