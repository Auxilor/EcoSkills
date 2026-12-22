package wiki.ecohub.ecoskills.skills.service

/** The loaded skills, every player's progress in them and their leaderboards. */
class SkillServices(
    val loaded: SkillService,
    val progress: ProgressService,
    val leaderboards: LeaderboardService
)
