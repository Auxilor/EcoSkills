package wiki.ecohub.ecoskills

import wiki.ecohub.ecoskills.core.event.EventDispatcher
import wiki.ecohub.ecoskills.core.persistence.LevelStore
import wiki.ecohub.ecoskills.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecoskills.effects.service.Effect
import wiki.ecohub.ecoskills.skills.service.Skill
import wiki.ecohub.ecoskills.skills.service.SkillLevelUp
import wiki.ecohub.ecoskills.skills.service.SkillProgression
import wiki.ecohub.ecoskills.skills.service.SkillReward
import wiki.ecohub.ecoskills.stats.service.Stat
import io.mockk.every
import io.mockk.mockk
import org.bukkit.OfflinePlayer
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import wiki.ecohub.core.registry.KRegistrable
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.modules.progression.placeholder.BrokenLevelWarnings
import wiki.ecohub.modules.progression.curve.LevelCurve
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.logging.Logger

fun skill(
    id: String = "mining",
    requirements: List<Double> = listOf(10.0, 20.0, 30.0),
    rewards: List<SkillReward> = emptyList()
): Skill = Skill(
    id = id,
    name = id.replaceFirstChar { it.uppercase() },
    description = mockk(),
    progression = SkillProgression(
        curve = LevelCurve.Requirements(requirements, startLevel = 0, freeFirstLevel = false),
        brokenLevelWarnings = BrokenLevelWarnings(Logger.getAnonymousLogger()) { "broken $it" },
        xpGainMethods = emptyList(),
        conditions = mockk(),
        levelKey = mockk(),
        xpKey = mockk()
    ),
    levelUp = SkillLevelUp(rewards, null),
    display = mockk()
)

fun stat(id: String = "strength"): Stat = Stat(
    id = id,
    name = id.replaceFirstChar { it.uppercase() },
    description = mockk(),
    levelKey = mockk(),
    holders = mockk(),
    icon = mockk()
)

fun effect(id: String = "versatile_tools"): Effect = Effect(
    id = id,
    name = id,
    description = mockk(),
    levelKey = mockk(),
    holders = mockk()
)

/** One player's levels and XP, in memory. */
class FakeStore : LevelStore {
    val levels = ConcurrentHashMap<PersistentDataKey<Int>, Int>()
    val xp = ConcurrentHashMap<PersistentDataKey<Double>, Double>()

    override fun level(player: OfflinePlayer, key: PersistentDataKey<Int>): Int = levels[key] ?: 0

    override fun setLevel(player: OfflinePlayer, key: PersistentDataKey<Int>, level: Int) {
        levels[key] = level
    }

    override fun xpOf(player: OfflinePlayer, key: PersistentDataKey<Double>): Double = xp[key] ?: 0.0

    override fun setXp(player: OfflinePlayer, key: PersistentDataKey<Double>, xp: Double) {
        this.xp[key] = xp
    }

    override fun levels(
        players: Set<UUID>,
        keys: Collection<PersistentDataKey<Int>>
    ): Map<PersistentDataKey<*>, Map<UUID, Any>> = emptyMap()
}

/** Records every event and cancels those [cancel] picks. */
class RecordingEvents(private val cancel: (Event) -> Boolean = { false }) : EventDispatcher {
    val fired = CopyOnWriteArrayList<Event>()

    override fun dispatch(event: Event): Boolean {
        fired += event

        if (cancel(event) && event is Cancellable) {
            event.isCancelled = true
        }

        return event !is Cancellable || !event.isCancelled
    }
}

/** A registry mock holding [values], found by ID. */
fun <T : Any> registryOf(vararg values: T, idOf: (T) -> String): ConfigDrivenRegistry<T> = mockk {
    every { all() } returns values.toList()
    every { find(any()) } answers { values.firstOrNull { value -> idOf(value) == firstArg<String?>() } }
    every { ids() } returns values.map(idOf)
}

fun <T : KRegistrable> registryOf(vararg values: T): ConfigDrivenRegistry<T> = registryOf(*values) { it.id }
