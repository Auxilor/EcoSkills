package wiki.ecohub.ecoskills.api.modifiers

/** How a [StatModifier] changes a stat. */
enum class ModifierOperation {
    /** Add the modifier to the stat. */
    ADD,

    /** Multiply the stat by the modifier, after every [ADD]. */
    MULTIPLY
}
