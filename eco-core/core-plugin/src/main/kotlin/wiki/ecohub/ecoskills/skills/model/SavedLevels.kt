package wiki.ecohub.ecoskills.skills.model

import java.util.UUID

/** One skill's saved levels, by player, and the level a player with none saved is on. */
class SavedLevels(
    val default: Double,
    val levels: Map<UUID, Any>
)

/**
 * Each of [players]' levels in every skill added up. A player on the start level of every skill has
 * made no progress and is left out.
 */
fun totalLevels(players: Set<UUID>, skills: List<SavedLevels>): Map<UUID, Double> {
    val noProgress = skills.sumOf { it.default }

    return players.associateWith { player ->
        skills.sumOf { (it.levels[player] as? Number)?.toDouble() ?: it.default }
    }.filterValues { it > noProgress }
}
