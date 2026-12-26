package wiki.ecohub.ecoskills.skills.service

import wiki.ecohub.rules.chain.Chain

/** What reaching a level of a skill gives: [rewards] and the `level-up-effects` chain. */
class SkillLevelUp(
    val rewards: List<SkillReward>,
    val effects: Chain?
)
