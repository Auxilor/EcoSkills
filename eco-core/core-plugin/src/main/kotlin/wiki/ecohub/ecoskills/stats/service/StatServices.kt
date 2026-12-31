package wiki.ecohub.ecoskills.stats.service

/** The loaded stats, every player's levels in them and what changes those levels for a while. */
class StatServices(
    val loaded: StatService,
    val levels: StatLevelService,
    val modifiers: StatModifierService
)
