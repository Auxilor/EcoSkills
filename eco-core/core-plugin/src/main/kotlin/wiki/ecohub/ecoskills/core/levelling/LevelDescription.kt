package wiki.ecohub.ecoskills.core.levelling

import wiki.ecohub.core.stdlib.toNiceString
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.math.evaluateExpression
import wiki.ecohub.modules.progression.level.LevelInjectable
import wiki.ecohub.ui.placeholder.placeholderContext
import wiki.ecohub.ui.text.formatEco
import java.time.Duration

/** A description with its placeholders worked out at each level, cached for [cacheTtl]. */
class LevelDescription(
    private val template: String,
    private val placeholders: List<DescriptionPlaceholder>,
    cacheTtl: Duration
) {
    private val cache = EcoCache.builder<Int, String>()
        .expireAfterWrite(cacheTtl)
        .build()

    /** The formatted description at [level]. */
    fun atLevel(level: Int): String = cache[level] ?: render(level).also { cache.put(level, it) }

    private fun render(level: Int): String {
        val context = placeholderContext(injectable = LevelInjectable(level))

        return placeholders.fold(template) { text, placeholder ->
            val value = evaluateExpression(placeholder.expression, context).toNiceString()
            text.replace(oldValue = "%${placeholder.id}%", newValue = value)
        }.formatEco(context)
    }
}
