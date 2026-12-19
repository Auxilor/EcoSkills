package wiki.ecohub.ecoskills.skills.service

import wiki.ecohub.ecoskills.core.levelling.Levelled
import wiki.ecohub.ecoskills.skills.model.RewardWindow

/** [levels] more of a stat or effect, at each skill level in [window]. */
class SkillReward(
    val reward: Levelled,
    val levels: Int,
    val window: RewardWindow
)
