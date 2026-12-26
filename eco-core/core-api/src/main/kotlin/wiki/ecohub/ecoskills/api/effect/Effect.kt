package wiki.ecohub.ecoskills.api.effect

/** An effect, loaded from a file in the `effects` folder. */
interface Effect {
    /** The ID, taken from the file name. */
    val id: String

    /** The display name, formatted. */
    val name: String
}
