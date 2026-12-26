package wiki.ecohub.ecoskills

import org.bukkit.entity.Player
import wiki.ecohub.ecoskills.api.modifiers.StatModifier
import wiki.ecohub.ecoskills.skills.service.SkillServices
import wiki.ecohub.ecoskills.stats.service.StatServices
import wiki.ecohub.ecoskills.effects.service.EffectServices
import wiki.ecohub.ecoskills.magic.service.MagicServices
import wiki.ecohub.ecoskills.core.api.EcoSkillsServices
import wiki.ecohub.ecoskills.effects.service.Effect
import wiki.ecohub.ecoskills.effects.service.EffectLevelService
import wiki.ecohub.ecoskills.effects.service.EffectService
import wiki.ecohub.ecoskills.magic.service.MagicService
import wiki.ecohub.ecoskills.magic.service.MagicType
import wiki.ecohub.ecoskills.skills.model.RewardWindow
import wiki.ecohub.ecoskills.skills.service.LeaderboardService
import wiki.ecohub.ecoskills.skills.service.LevelUpService
import wiki.ecohub.ecoskills.skills.service.PlayerResetService
import wiki.ecohub.ecoskills.skills.service.ProgressService
import wiki.ecohub.ecoskills.skills.service.Skill
import wiki.ecohub.ecoskills.skills.service.SkillLevel
import wiki.ecohub.ecoskills.skills.service.SkillReward
import wiki.ecohub.ecoskills.skills.service.SkillService
import wiki.ecohub.ecoskills.skills.service.XpBindingService
import wiki.ecohub.ecoskills.stats.service.Stat
import wiki.ecohub.ecoskills.stats.service.StatLevelService
import wiki.ecohub.ecoskills.stats.service.StatModifierService
import wiki.ecohub.ecoskills.stats.service.StatService
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboard
import wiki.ecohub.rules.counter.Counter
import java.util.UUID

class ServicesTest {
    @BeforeEach
    fun mainThread() {
        mockkStatic(Bukkit::class)
        every { Bukkit.getServer() } returns mockk { every { isPrimaryThread } returns true }
    }

    @AfterEach
    fun release() {
        unmockkStatic(Bukkit::class)
    }

    @Test
    fun `api lists loaded content`() {
        val mining = skill()
        val strength = stat()
        val tools = effect()
        val mana = MagicType(id = "mana", name = "Mana", regenRate = "1", limit = "10", joinOnFull = false)

        val player = mockk<Player> { every { uniqueId } returns UUID.randomUUID() }
        val modifier = mockk<StatModifier> { every { uuid } returns UUID.randomUUID() }
        val modifiers = StatModifierService().apply { add(player.uniqueId, modifier) }

        val api = EcoSkillsServices(
            skills = SkillServices(SkillService(registryOf(mining)), mockk(), mockk()),
            stats = StatServices(StatService(registryOf(strength)), mockk(), modifiers),
            effects = EffectServices(EffectService(registryOf(tools)), mockk()),
            magic = MagicServices(MagicService(registryOf(mana) { it.id }), mockk()),
            resets = mockk(),
            menus = mockk()
        )

        assertEquals(listOf(mining), api.skills.getSkills())
        assertEquals(listOf(strength), api.stats.getStats())
        assertEquals(listOf(tools), api.effects.getEffects())
        assertEquals(listOf(mana), api.magicTypes.getMagicTypes())
        assertSame(strength, api.stats.getStat("strength"))
        assertSame(tools, api.effects.getEffect("versatile_tools"))
        assertSame(mana, api.magicTypes.getMagicType("mana"))
        assertEquals(listOf(modifier), api.statModifiers.getModifiers(player))
        assertNull(api.skills.getSkill("farming"))
    }

    @Test
    fun `recount gives rewards again`() {
        val strength = stat()
        val tools = effect()
        val mining = skill(
            rewards = listOf(
                SkillReward(strength, 1, RewardWindow(null, null, null, null)),
                SkillReward(tools, 1, RewardWindow(null, null, 2, null))
            )
        )
        val store = FakeStore()
        val progress = ProgressService(store, RecordingEvents(), { 1.0 }) { _, _, _ -> }
        val player = mockk<OfflinePlayer>()
        progress.set(player, mining, SkillLevel(5, 0.0))
        store.levels[strength.levelKey] = 99
        store.levels[tools.levelKey] = 99

        resets(store, progress, mining, strength, tools).recount(player)

        assertEquals(5, store.levels[strength.levelKey])
        assertEquals(2, store.levels[tools.levelKey])
    }

    @Test
    fun `reset clears every level`() {
        val strength = stat()
        val tools = effect()
        val mining = skill()
        val store = FakeStore()
        val progress = ProgressService(store, RecordingEvents(), { 1.0 }) { _, _, _ -> }
        val player = mockk<OfflinePlayer>()
        progress.set(player, mining, SkillLevel(5, 3.0))
        store.levels[strength.levelKey] = 4
        store.levels[tools.levelKey] = 4

        resets(store, progress, mining, strength, tools).resetAll(player)

        assertEquals(SkillLevel(0, 0.0), progress.get(player, mining))
        assertEquals(0, store.levels[strength.levelKey])
        assertEquals(0, store.levels[tools.levelKey])
    }

    @Test
    fun `binding unbinds the old xp`() {
        val first = mockk<Counter>(relaxed = true)
        val bindings = XpBindingService { mockk() }
        val mining = skill()
        val withCounter = mockk<Skill> {
            every { progression.xpGainMethods } returns listOf(first)
        }

        bindings.bind(listOf(withCounter))
        bindings.bind(listOf(mining))

        verify(exactly = 1) { first.bind(any()) }
        verify(exactly = 1) { first.unbind() }
    }

    @Test
    fun `positions come from the board`() {
        val mining = skill()
        val uuid = UUID.randomUUID()
        val board = mockk<Leaderboard> { every { getPosition(uuid) } returns 3 }
        val leaderboards = LeaderboardService { true }
        val player = mockk<OfflinePlayer> { every { uniqueId } returns uuid }

        assertNull(leaderboards.positionOf(player, mining))

        leaderboards.replace(mapOf("mining" to board), null)

        assertEquals(3, leaderboards.positionOf(player, mining))
    }

    private fun resets(
        store: FakeStore,
        progress: ProgressService,
        mining: Skill,
        strength: Stat,
        tools: Effect
    ) = PlayerResetService(
        skills = SkillServices(SkillService(registryOf(mining)), progress, mockk()),
        stats = StatServices(
            loaded = StatService(registryOf(strength)),
            levels = StatLevelService(store, StatModifierService()),
            modifiers = mockk()
        ),
        effects = EffectServices(EffectService(registryOf(tools)), EffectLevelService(store)),
        levelUps = LevelUpService(store) { mockk() }
    )
}
