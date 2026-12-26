package wiki.ecohub.ecoskills.core.levelling

/** `%<id>%` in a description or reward message, replaced by [expression] worked out at the level shown. */
data class DescriptionPlaceholder(
    val id: String,
    val expression: String
)
