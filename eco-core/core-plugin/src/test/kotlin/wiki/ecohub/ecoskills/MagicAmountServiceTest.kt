package wiki.ecohub.ecoskills

import wiki.ecohub.ecoskills.api.event.PlayerRegenMagicEvent
import wiki.ecohub.ecoskills.magic.service.MagicAmountService
import wiki.ecohub.ecoskills.magic.service.MagicType
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.UUID

class MagicAmountServiceTest {
    private val uuid = UUID.randomUUID()
    private val player = mockk<Player>(relaxed = true) { every { uniqueId } returns uuid }
    private val mana = MagicType(id = "mana", name = "Mana", regenRate = "2.5", limit = "20", joinOnFull = false)
    private val rage = MagicType(id = "rage", name = "Rage", regenRate = "1", limit = "10", joinOnFull = true)

    @BeforeEach
    fun mainThread() {
        mockkStatic(Bukkit::class)
        every { Bukkit.getServer() } returns mockk { every { isPrimaryThread } returns true }
    }

    @AfterEach
    fun release() {
        unmockkStatic(Bukkit::class)
    }

    private fun amounts(events: RecordingEvents = RecordingEvents()) =
        MagicAmountService(events) { expression, _ -> expression.toDouble() }

    @Test
    fun `amounts stay within the limit`() {
        val amounts = amounts()

        amounts.set(player, mana, 50)
        assertEquals(20, amounts.amount(player, mana))

        amounts.give(player, mana, -30)
        assertEquals(0, amounts.amount(player, mana))
    }

    @Test
    fun `regen rounds up and fires`() {
        val events = RecordingEvents()
        val amounts = amounts(events)

        amounts.regen(player, mana)

        assertEquals(3, events.fired.filterIsInstance<PlayerRegenMagicEvent>().single().amount)
        assertEquals(3, amounts.amount(player, mana))
    }

    @Test
    fun `a full bar does not regen`() {
        val events = RecordingEvents()
        val amounts = amounts(events)
        amounts.set(player, mana, 20)

        amounts.regen(player, mana)

        assertTrue(events.fired.isEmpty())
    }

    @Test
    fun `join on full types fill`() {
        val amounts = amounts()
        amounts.set(player, mana, 5)

        amounts.fillJoinOnFull(player, listOf(mana, rage))
        assertEquals(10, amounts.amount(player, rage))
        assertEquals(5, amounts.amount(player, mana))

        amounts.clearJoinOnFull(player)
        assertEquals(0, amounts.amount(player, rage))
        assertEquals(5, amounts.amount(player, mana))
    }
}
