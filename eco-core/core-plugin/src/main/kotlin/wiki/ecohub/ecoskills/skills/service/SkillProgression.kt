package wiki.ecohub.ecoskills.skills.service

import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.modules.progression.placeholder.BrokenLevelWarnings
import wiki.ecohub.modules.progression.curve.LevelCurve
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.counter.Counter

/** How a skill levels: its XP curve, what gives XP and when, and where levels and XP are saved. */
class SkillProgression(
    val curve: LevelCurve,
    val brokenLevelWarnings: BrokenLevelWarnings,
    val xpGainMethods: List<Counter>,
    val conditions: ConditionList,
    val levelKey: PersistentDataKey<Int>,
    val xpKey: PersistentDataKey<Double>
)
