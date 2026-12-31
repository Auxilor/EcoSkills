package wiki.ecohub.ecoskills

import wiki.ecohub.ecoskills.api.modifiers.ModifierOperation
import wiki.ecohub.ecoskills.api.modifiers.StatModifier
import wiki.ecohub.ecoskills.stats.service.StatLevelService
import wiki.ecohub.ecoskills.stats.service.StatModifierService
import io.mockk.every
import io.mockk.mockk
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.util.UUID

class StatServicesTest {
    private val uuid = UUID.randomUUID()
    private val player = mockk<Player> { every { uniqueId } returns uuid }
    private val strength = stat()
    private val store = FakeStore().apply { levels[strength.levelKey] = 10 }
    private val modifiers = StatModifierService()
    private val levels = StatLevelService(store, modifiers)

    @Test
    fun `online level has modifiers`() {
        modifiers.add(uuid, StatModifier(UUID.randomUUID(), strength, 5.0, ModifierOperation.ADD))

        assertEquals(15, levels.level(player, strength))
        assertEquals(5, levels.bonus(player, strength))
        assertEquals(10, levels.base(player, strength))
    }

    @Test
    fun `offline level is the base`() {
        modifiers.add(uuid, StatModifier(UUID.randomUUID(), strength, 5.0, ModifierOperation.ADD))
        val offline = mockk<OfflinePlayer>()

        assertEquals(10, levels.level(offline, strength))
        assertEquals(0, levels.bonus(offline, strength))
    }

    @Test
    fun `same uuid replaces modifier`() {
        val id = UUID.randomUUID()
        modifiers.add(uuid, StatModifier(id, strength, 5.0, ModifierOperation.ADD))
        modifiers.add(uuid, StatModifier(id, strength, 1.0, ModifierOperation.ADD))

        assertEquals(11, levels.level(player, strength))
    }

    @Test
    fun `modifiers keep to their stat`() {
        val speed = stat("speed")
        modifiers.add(uuid, StatModifier(UUID.randomUUID(), speed, 5.0, ModifierOperation.ADD))

        assertEquals(10, levels.level(player, strength))
    }

    @Test
    fun `clearing forgets modifiers`() {
        val id = UUID.randomUUID()
        modifiers.add(uuid, StatModifier(id, strength, 5.0, ModifierOperation.ADD))

        modifiers.clear(uuid)

        assertNull(modifiers.get(player = uuid, uuid = id))
        assertEquals(10, levels.level(player, strength))
    }

    @Test
    fun `giving base levels adds`() {
        levels.giveBase(player, strength, 3)

        assertEquals(13, store.levels[strength.levelKey])
    }
}
