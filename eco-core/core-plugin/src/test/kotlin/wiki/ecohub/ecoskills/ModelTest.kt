package wiki.ecohub.ecoskills

import wiki.ecohub.ecoskills.api.modifiers.ModifierOperation
import wiki.ecohub.ecoskills.api.modifiers.StatModifier
import wiki.ecohub.ecoskills.magic.model.clampMagic
import wiki.ecohub.ecoskills.magic.model.shouldRegen
import wiki.ecohub.ecoskills.skills.model.RewardWindow
import wiki.ecohub.ecoskills.skills.model.SavedLevels
import wiki.ecohub.ecoskills.skills.model.formulaLevelFor
import wiki.ecohub.ecoskills.skills.model.totalLevels
import wiki.ecohub.ecoskills.stats.model.formatBonus
import wiki.ecohub.ecoskills.stats.model.stackModifiers
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.UUID

class ModelTest {
    @Test
    fun `open window includes all`() {
        val window = RewardWindow(null, null, null, null)

        assertTrue((1..50).all(window::includes))
        assertEquals(7, window.timesGivenBy(7))
    }

    @Test
    fun `start and end bound the window`() {
        val window = RewardWindow(start = 3, end = 5, every = null, levelList = null)

        assertEquals(listOf(3, 4, 5), (1..10).filter(window::includes))
    }

    @Test
    fun `every counts from the start`() {
        val window = RewardWindow(start = 2, end = null, every = 3, levelList = null)

        assertEquals(listOf(2, 5, 8, 11), (1..12).filter(window::includes))
    }

    @Test
    fun `every with end counts position`() {
        val window = RewardWindow(start = 2, end = 10, every = 3, levelList = null)

        assertEquals(listOf(4, 7, 10), (1..12).filter(window::includes))
    }

    @Test
    fun `every with no start is from 1`() {
        val window = RewardWindow(start = null, end = 6, every = 2, levelList = null)

        assertEquals(listOf(2, 4, 6), (1..12).filter(window::includes))
    }

    @Test
    fun `a level list limits the window`() {
        val window = RewardWindow(start = null, end = null, every = null, levelList = listOf(1, 5, 9))

        assertEquals(listOf(1, 5, 9), (1..12).filter(window::includes))
        assertEquals(2, window.timesGivenBy(8))
    }

    @Test
    fun `formula level is one below`() {
        assertEquals(listOf(1, 1, 2, 9), listOf(1, 2, 3, 10).map(::formulaLevelFor))
    }

    @Test
    fun `totals skip players at start`() {
        val a = UUID.randomUUID()
        val b = UUID.randomUUID()
        val c = UUID.randomUUID()

        val totals = totalLevels(
            setOf(a, b, c),
            listOf(
                SavedLevels(0.0, mapOf(a to 3, b to 1)),
                SavedLevels(0.0, mapOf(a to 2))
            )
        )

        assertEquals(mapOf(a to 5.0, b to 1.0), totals)
    }

    @Test
    fun `modifiers add then multiply`() {
        val stat = stat()
        val modifiers = listOf(
            StatModifier(UUID.randomUUID(), stat, 2.0, ModifierOperation.MULTIPLY),
            StatModifier(UUID.randomUUID(), stat, 3.0, ModifierOperation.ADD),
            StatModifier(UUID.randomUUID(), stat, 1.25, ModifierOperation.MULTIPLY)
        )

        assertEquals(32, stackModifiers(10, modifiers))
        assertEquals(10, stackModifiers(10, emptyList()))
    }

    @Test
    fun `bonuses show their sign`() {
        assertEquals(listOf("+3", "-2", ""), listOf(3, -2, 0).map(::formatBonus))
    }

    @Test
    fun `full magic does not regen`() {
        assertTrue(shouldRegen(regen = 5, current = 10, limit = 20))
        assertFalse(shouldRegen(regen = 5, current = 20, limit = 20))
        assertTrue(shouldRegen(regen = -5, current = 20, limit = 20))
    }

    @Test
    fun `magic is clamped to the limit`() {
        val clamped = listOf(-3 to 20, 7 to 20, 25 to 20, 5 to -1).map { (amount, limit) ->
            clampMagic(amount = amount, limit = limit)
        }

        assertEquals(listOf(0, 7, 20, 0), clamped)
    }
}
