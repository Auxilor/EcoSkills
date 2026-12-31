package wiki.ecohub.ecoskills.core.levelling

import wiki.ecohub.config.Config

/** `placeholder` and every entry under `placeholders`, in that order. */
fun Config.descriptionPlaceholders(): List<DescriptionPlaceholder> =
    listOf(DescriptionPlaceholder(id = "placeholder", expression = getString("placeholder"))) +
        getSubsection("placeholders").getKeys(false).map { key ->
            DescriptionPlaceholder(id = key, expression = getString("placeholders.$key"))
        }
