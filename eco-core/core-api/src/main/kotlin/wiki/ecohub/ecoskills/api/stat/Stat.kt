package wiki.ecohub.ecoskills.api.stat

/** A stat, loaded from a file in the `stats` folder. */
interface Stat {
    /** The ID, taken from the file name. */
    val id: String

    /** The display name, formatted. */
    val name: String
}
