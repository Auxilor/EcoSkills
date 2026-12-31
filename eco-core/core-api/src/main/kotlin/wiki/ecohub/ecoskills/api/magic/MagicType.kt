package wiki.ecohub.ecoskills.api.magic

/** A magic type, loaded from a file in the `magic_types` folder. */
interface MagicType {
    /** The ID, taken from the file name. */
    val id: String

    /** The display name, formatted. */
    val name: String
}
