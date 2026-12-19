package wiki.ecohub.ecoskills.core.registry

import wiki.ecohub.ecoskills.core.error.LoadContext
import wiki.ecohub.ecoskills.core.error.LoadReport
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.category.RegistrableCategory
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.registry.KRegistrable

/**
 * A folder of config files loaded into model objects.
 *
 * One generic implementation, instantiated per domain at the composition root,
 * rather than a hand-written singleton per domain. The [entry] wrapper keeps
 * eco's registry contract out of the model layer.
 */
class ConfigDrivenRegistry<T : Any>(
    id: String,
    directory: String,
    private val displayName: String,
    private val loader: ConfigLoader<T>,
    private val report: LoadReport,
    private val options: CategoryOptions = CategoryOptions()
) : RegistrableCategory<ConfigDrivenRegistry.Entry<T>>(id, directory) {

    /** Adapts a model object to eco's registry, which requires an id-bearing type. */
    class Entry<T : Any>(override val id: String, val value: T) : KRegistrable

    override val supportsSharing: Boolean
        get() = options.supportsSharing

    override fun beforeReload(plugin: EcoPlugin) {
        options.onBeforeReload()
    }

    override fun clear(plugin: EcoPlugin) {
        registry.clear()
    }

    override fun acceptConfig(plugin: EcoPlugin, id: String, config: Config) {
        val context = LoadContext(ViolationContext(plugin, "$directory/$id.yml"), report)
        val loaded = loader.load(id, config, context) ?: return
        registry.register(Entry(id, loaded))
    }

    override fun afterReload(plugin: EcoPlugin) {
        report.recordLoaded(displayName, values().size)
    }

    /** Sorted by id: eco's registry has no order, and menus built from it must not shuffle. */
    fun all(): List<T> = values().sortedBy { it.id }.map { it.value }

    fun ids(): Collection<String> = values().map { it.id }.sorted()

    fun find(id: String?): T? = getByID(id)?.value
}
