package wiki.ecohub.ecoskills.core.lifecycle

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.scheduler.EcoTask
import java.util.concurrent.CopyOnWriteArrayList

/**
 * Owns every repeating task in the plugin. Reload semantics live here and
 * nowhere else: components declare a [Tickable], they never schedule.
 */
class LifecycleManager(
    private val plugin: EcoPlugin,
    private val tickables: List<Tickable>
) {
    private val tasks = CopyOnWriteArrayList<EcoTask>()

    fun start() {
        for (tickable in tickables) {
            val interval = tickable.tickInterval.coerceAtLeast(1L)
            tasks += plugin.scheduler.global().runTimer(Runnable { tickable.tick() }, interval, interval)
        }
    }

    fun stop() {
        tasks.forEach { it.cancel() }
        tasks.clear()
    }

    fun restart() {
        stop()
        start()
    }
}
