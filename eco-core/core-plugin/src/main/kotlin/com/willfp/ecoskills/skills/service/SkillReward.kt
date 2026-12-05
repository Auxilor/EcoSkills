package com.willfp.ecoskills.skills.service

import com.willfp.ecoskills.core.levelling.Levelled
import com.willfp.ecoskills.skills.model.RewardWindow

/** [levels] more of a stat or effect, at each skill level in [window]. */
class SkillReward(
    val reward: Levelled,
    val levels: Int,
    val window: RewardWindow
)
