package wiki.ecohub.ecoskills.core.levelling

import wiki.ecohub.core.registry.KRegistrable
import wiki.ecohub.data.PersistentDataKey

/** A skill, stat or effect: something with a saved level per player and a description for each level. */
interface Levelled : KRegistrable {
    /** The display name, formatted. */
    val name: String

    /** Where each player's level is saved. */
    val levelKey: PersistentDataKey<Int>

    val description: LevelDescription
}
