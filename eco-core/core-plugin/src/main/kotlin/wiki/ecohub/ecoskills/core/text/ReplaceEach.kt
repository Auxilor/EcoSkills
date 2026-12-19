package wiki.ecohub.ecoskills.core.text

/** This text with each pair's first value replaced by its second, in order. */
fun String.replaceEach(vararg replacements: Pair<String, String>): String =
    replacements.fold(this) { text, (placeholder, value) -> text.replace(oldValue = placeholder, newValue = value) }
