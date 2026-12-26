package wiki.ecohub.ecoskills.skills.model

/**
 * Which skill levels a reward is given at: from [start] to [end], on every [every]th of those
 * levels, and only at [levelList] when set. Unset bounds do not limit.
 */
data class RewardWindow(
    val start: Int?,
    val end: Int?,
    val every: Int?,
    val levelList: List<Int>?
) {
    fun includes(level: Int): Boolean =
        (start == null || level >= start) &&
            (end == null || level <= end) &&
            matchesEvery(level) &&
            (levelList == null || level in levelList)

    /** How many of levels 1 to [level] the reward is given at. */
    fun timesGivenBy(level: Int): Int = (1..level).count { includes(it) }

    private fun matchesEvery(level: Int): Boolean {
        val step = every ?: return true
        val position = if (end != null) ((start ?: 1)..end).indexOf(level) + 1 else level - (start ?: 0)

        return position % step == 0
    }
}
