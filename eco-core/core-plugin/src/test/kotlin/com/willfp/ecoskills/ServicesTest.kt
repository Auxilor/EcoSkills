package com.willfp.ecoskills

import com.willfp.ecoskills.core.api.EcoSkillsServices
import com.willfp.ecoskills.effects.service.Effect
import com.willfp.ecoskills.effects.service.EffectLevelService
import com.willfp.ecoskills.effects.service.EffectService
import com.willfp.ecoskills.magic.service.MagicService
import com.willfp.ecoskills.magic.service.MagicType
import com.willfp.ecoskills.skills.model.RewardWindow
import com.willfp.ecoskills.skills.service.LeaderboardService
import com.willfp.ecoskills.skills.service.LevelUpService
import com.willfp.ecoskills.skills.service.PlayerResetService
import com.willfp.ecoskills.skills.service.ProgressService
import com.willfp.ecoskills.skills.service.Skill
import com.willfp.ecoskills.skills.service.SkillLevel
import com.willfp.ecoskills.skills.service.SkillReward
import com.willfp.ecoskills.skills.service.SkillService
import com.willfp.ecoskills.skills.service.XpBindingService
import com.willfp.ecoskills.stats.service.Stat
import com.willfp.ecoskills.stats.service.StatLevelService
import com.willfp.ecoskills.stats.service.StatModifierService
import com.willfp.ecoskills.stats.service.StatService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.OfflinePlayer
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import wiki.ecohub.modules.leaderboards.Leaderboard
import wiki.ecohub.rules.counter.Counter
import java.util.UUID

class ServicesTest {
    @Test
    fun `api lists loaded content`() {
        val mining = skill()
        val strength = stat()
        val tools = effect()
        val mana = MagicType(id = "mana", name = "Mana", regenRate = "1", limit = "10", joinOnFull = false)

        val api = EcoSkillsServices(
            skills = SkillService(registryOf(mining)),
            stats = StatService(registryOf(strength)),
            effects = EffectService(registryOf(tools)),
            magicTypes = MagicService(registryOf(mana) { it.id })
        )

        assertEquals(listOf(mining), api.skills.getSkills())
        assertSame(strength, api.stats.getStat("strength"))
        assertSame(tools, api.effects.getEffect("versatile_tools"))
        assertSame(mana, api.magicTypes.getMagicType("mana"))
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
        val leaderboards = LeaderboardService()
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
        skills = SkillService(registryOf(mining)),
        stats = StatService(registryOf(strength)),
        effects = EffectService(registryOf(tools)),
        progress = progress,
        statLevels = StatLevelService(store, StatModifierService()),
        effectLevels = EffectLevelService(store),
        levelUps = LevelUpService(store) { mockk() }
    )
}
