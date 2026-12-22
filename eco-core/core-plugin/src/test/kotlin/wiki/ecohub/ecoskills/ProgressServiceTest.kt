package wiki.ecohub.ecoskills

import wiki.ecohub.ecoskills.skills.service.LevelUpService
import wiki.ecohub.ecoskills.skills.service.ProgressService
import wiki.ecohub.ecoskills.skills.service.Skill
import wiki.ecohub.ecoskills.skills.service.SkillLevel
import wiki.ecohub.ecoskills.skills.service.SkillLevelUpEvent
import wiki.ecohub.ecoskills.skills.service.SkillReward
import wiki.ecohub.ecoskills.skills.service.SkillXpGainEvent
import wiki.ecohub.ecoskills.skills.model.RewardWindow
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.concurrent.CopyOnWriteArrayList

class ProgressServiceTest {
    private val player = mockk<Player>(relaxed = true)
    private val store = FakeStore()
    private val levelUps = CopyOnWriteArrayList<Pair<Skill, Int>>()

    @BeforeEach
    fun mainThread() {
        mockkStatic(Bukkit::class)
        every { Bukkit.getServer() } returns mockk { every { isPrimaryThread } returns true }
    }

    @AfterEach
    fun release() {
        unmockkStatic(Bukkit::class)
    }

    private fun progress(events: RecordingEvents = RecordingEvents(), multiplier: Double = 1.0) = ProgressService(
        store = store,
        events = events,
        multiplierOf = { multiplier },
        onLevelUp = { _, skill, level -> levelUps += skill to level }
    )

    @Test
    fun `gained xp is multiplied`() {
        val events = RecordingEvents()
        val mining = skill()

        progress(events, multiplier = 2.0).gainXp(player, mining, 3.0)

        assertEquals(6.0, events.fired.filterIsInstance<SkillXpGainEvent>().single().gainedXP)
        assertEquals(6.0, store.xp[mining.progression.xpKey])
    }

    @Test
    fun `cancelled xp is not given`() {
        val mining = skill()

        progress(RecordingEvents { it is SkillXpGainEvent }).gainXp(player, mining, 3.0)

        assertEquals(null, store.xp[mining.progression.xpKey])
    }

    @Test
    fun `offline players skip the event`() {
        val events = RecordingEvents()
        val mining = skill()

        progress(events, multiplier = 2.0).gainXp(mockk<OfflinePlayer>(), mining, 3.0)

        assertTrue(events.fired.isEmpty())
        assertEquals(3.0, store.xp[mining.progression.xpKey])
    }

    @Test
    fun `each level crossed fires`() {
        val events = RecordingEvents()
        val mining = skill()

        progress(events).giveXp(player, mining, 35.0)

        assertEquals(listOf(1, 2), events.fired.filterIsInstance<SkillLevelUpEvent>().map { it.level })
        assertEquals(listOf(mining to 1, mining to 2), levelUps)
        assertEquals(SkillLevel(2, 5.0), progress().get(player, mining))
    }

    @Test
    fun `bad xp amounts are ignored`() {
        val mining = skill()

        progress().giveXp(player, mining, -1.0)
        progress().giveXp(player, mining, Double.POSITIVE_INFINITY)

        assertEquals(SkillLevel(0, 0.0), progress().get(player, mining))
    }

    @Test
    fun `negative gains are refused`() {
        assertThrows(IllegalArgumentException::class.java) { progress().gainXp(player, skill(), -1.0) }
    }

    @Test
    fun `progress is a share of next xp`() {
        val mining = skill()
        progress().set(player, mining, SkillLevel(1, 5.0))

        assertEquals(0.25, progress().progress(player, mining))
        assertEquals(20.0, progress().requiredXp(player, mining))
    }

    @Test
    fun `reset goes back to level 0`() {
        val mining = skill()
        progress().set(player, mining, SkillLevel(2, 5.0))

        progress().reset(player, mining)

        assertEquals(SkillLevel(0, 0.0), progress().get(player, mining))
    }

    @Test
    fun `rewards follow their window`() {
        val strength = stat()
        val window = RewardWindow(start = 2, end = null, every = null, levelList = null)
        val mining = skill(rewards = listOf(SkillReward(strength, 2, window)))
        val service = LevelUpService(store) { mockk() }

        service.giveRewards(player, mining, 1)
        assertEquals(null, store.levels[strength.levelKey])

        service.giveRewards(player, mining, 2)
        service.giveRewards(player, mining, 3)
        assertEquals(4, store.levels[strength.levelKey])
    }
}
