package wiki.ecohub.ecoskills

import wiki.ecohub.ecoskills.skills.service.SkillServices
import wiki.ecohub.ecoskills.stats.service.StatServices
import wiki.ecohub.ecoskills.effects.service.EffectServices
import wiki.ecohub.ecoskills.api.event.PlayerRegenMagicEvent
import wiki.ecohub.ecoskills.api.event.PlayerSkillResetEvent
import wiki.ecohub.ecoskills.api.modifiers.ModifierOperation
import wiki.ecohub.ecoskills.api.modifiers.StatModifier
import wiki.ecohub.ecoskills.api.skill.Skill as SkillApi
import wiki.ecohub.ecoskills.effects.service.EffectLevelService
import wiki.ecohub.ecoskills.effects.service.EffectLevelsService
import wiki.ecohub.ecoskills.effects.service.EffectService
import wiki.ecohub.ecoskills.magic.service.MagicAmountService
import wiki.ecohub.ecoskills.magic.service.MagicAmountsService
import wiki.ecohub.ecoskills.magic.service.MagicService
import wiki.ecohub.ecoskills.magic.service.MagicType
import wiki.ecohub.ecoskills.skills.service.LeaderboardService
import wiki.ecohub.ecoskills.skills.service.LevelUpService
import wiki.ecohub.ecoskills.skills.service.PlayerResetService
import wiki.ecohub.ecoskills.skills.service.ProgressService
import wiki.ecohub.ecoskills.skills.service.SkillProgressService
import wiki.ecohub.ecoskills.skills.service.SkillService
import wiki.ecohub.ecoskills.stats.service.StatLevelService
import wiki.ecohub.ecoskills.stats.service.StatLevelsService
import wiki.ecohub.ecoskills.stats.service.StatModifierService
import wiki.ecohub.ecoskills.stats.service.StatModifiersService
import wiki.ecohub.ecoskills.stats.service.StatService
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboard
import wiki.ecohub.modules.leaderboards.leaderboard.LeaderboardEntry
import java.util.UUID

class ApiTest {
    private val uuid = UUID.randomUUID()
    private val player = mockk<Player>(relaxed = true) { every { uniqueId } returns uuid }
    private val store = FakeStore()
    private val mining = skill()
    private val strength = stat()
    private val tools = effect()
    private val unloaded = mockk<SkillApi> { every { id } returns "farming" }

    @BeforeEach
    fun mainThread() {
        mockkStatic(Bukkit::class)
        every { Bukkit.getServer() } returns mockk { every { isPrimaryThread } returns true }
    }

    @AfterEach
    fun release() {
        unmockkStatic(Bukkit::class)
    }

    private fun progressOf(events: RecordingEvents) = ProgressService(store, events, { 1.0 }) { _, _, _ -> }

    private fun progressApi(events: RecordingEvents = RecordingEvents()): SkillProgressService =
        SkillProgressService(SkillService(registryOf(mining)), progressOf(events))

    private fun resets(): PlayerResetService {
        val skills = SkillService(registryOf(mining))
        val progress = progressOf(RecordingEvents())

        return PlayerResetService(
            skills = SkillServices(skills, progress, mockk()),
            stats = StatServices(
                loaded = StatService(registryOf(strength)),
                levels = StatLevelService(store, StatModifierService()),
                modifiers = mockk()
            ),
            effects = EffectServices(EffectService(registryOf(tools)), EffectLevelService(store)),
            levelUps = LevelUpService(store) { mockk() }
        )
    }

    @Test
    fun `api sets levels with no xp`() {
        val api = progressApi()
        api.giveXp(player, mining, 5.0)

        api.setLevel(player, mining, 2)

        assertEquals(2, api.getLevel(player, mining))
        assertEquals(0.0, api.getXp(player, mining))
        assertEquals(30.0, api.getRequiredXp(player, mining))
    }

    @Test
    fun `unloaded skills read as empty`() {
        val api = progressApi()

        api.giveXp(player, unloaded, 50.0)

        assertEquals(0, api.getLevel(player, unloaded))
        assertEquals(Double.POSITIVE_INFINITY, api.getRequiredXp(player, unloaded))
    }

    @Test
    fun `reset fires the event`() {
        val events = RecordingEvents()
        val api = progressApi(events)
        api.setLevel(player, mining, 2)

        api.reset(player, mining)

        assertSame(mining, events.fired.filterIsInstance<PlayerSkillResetEvent>().single().skill)
        assertEquals(0, api.getLevel(player, mining))
    }

    @Test
    fun `api totals levels`() {
        val api = progressApi()
        api.setLevel(player, mining, 4)

        assertEquals(4, api.getTotalLevel(player))
    }

    @Test
    fun `api gains xp with the event`() {
        val events = RecordingEvents()
        val api = progressApi(events)

        api.gainXp(player, mining, 5.0)

        assertEquals(1, events.fired.size)
        assertEquals(0.5, api.getProgress(player, mining))
    }

    @Test
    fun `api stat levels add modifiers`() {
        val modifiers = StatModifierService()
        val levels = StatLevelsService(StatService(registryOf(strength)), StatLevelService(store, modifiers))
        val modifiersApi = StatModifiersService(modifiers)
        val modifier = StatModifier(UUID.randomUUID(), strength, 2.0, ModifierOperation.ADD)

        levels.setBaseLevel(player, strength, 1)
        levels.giveBaseLevel(player, strength, 2)
        modifiersApi.addModifier(player, modifier)

        assertEquals(5, levels.getLevel(player, strength))
        assertEquals(2, levels.getBonusLevel(player, strength))
        assertEquals(3, levels.getBaseLevel(player, strength))
        assertEquals(listOf(modifier), modifiersApi.getModifiers(player, strength))
        assertEquals(listOf(modifier), modifiersApi.getModifiers(player))
        assertSame(modifier, modifiersApi.getModifier(player, modifier.uuid))
        assertSame(modifier, modifiersApi.removeModifier(player, modifier.uuid))
        assertEquals(3, levels.getLevel(player, strength))
    }

    @Test
    fun `api sets effect levels`() {
        val api = EffectLevelsService(EffectService(registryOf(tools)), EffectLevelService(store))

        api.setLevel(player, tools, 3)

        assertEquals(3, api.getLevel(player, tools))
    }

    @Test
    fun `api magic stays in the limit`() {
        val mana = MagicType(id = "mana", name = "Mana", regenRate = "1", limit = "10", joinOnFull = false)
        val amounts = MagicAmountService(RecordingEvents()) { expression, _ -> expression.toDouble() }
        val api = MagicAmountsService(MagicService(registryOf(mana) { it.id }), amounts)

        api.giveAmount(player, mana, 15)

        assertEquals(10, api.getAmount(player, mana))

        api.setAmount(player, mana, 4)

        assertEquals(4, api.getAmount(player, mana))
        assertEquals(10, api.getLimit(player, mana))
    }

    @Test
    fun `cancelled regen gives nothing`() {
        val mana = MagicType(id = "mana", name = "Mana", regenRate = "4", limit = "10", joinOnFull = false)
        val events = RecordingEvents { it is PlayerRegenMagicEvent }
        val amounts = MagicAmountService(events) { expression, _ -> expression.toDouble() }

        amounts.regen(player, mana)

        assertTrue(events.fired.single() is PlayerRegenMagicEvent)
        assertEquals(0, amounts.amount(player, mana))
    }

    @Test
    fun `api reads the total board`() {
        val top = mockk<OfflinePlayer>()
        val entry = mockk<LeaderboardEntry> { every { player } returns top }
        val total = mockk<Leaderboard> {
            every { getPosition(uuid) } returns 1
            every { getTop(1) } returns entry
        }
        val leaderboards = LeaderboardService { true }

        assertTrue(leaderboards.isEnabled())
        assertNull(leaderboards.getTotalPosition(player))
        assertNull(leaderboards.getPosition(player, mining))

        leaderboards.replace(emptyMap(), total)

        assertEquals(1, leaderboards.getTotalPosition(player))
        assertSame(top, leaderboards.getTotalTop(1))
        assertNull(leaderboards.getTop(mining, 1))
    }

    @Test
    fun `reset all clears everything`() {
        val api = progressApi()
        api.setLevel(player, mining, 3)
        store.levels[strength.levelKey] = 5

        resets().resetAll(player)

        assertEquals(0, api.getLevel(player, mining))
        assertEquals(0, store.levels[strength.levelKey])
    }
}
