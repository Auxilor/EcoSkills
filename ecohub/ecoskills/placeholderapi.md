---
title: "PlaceholderAPI"
sidebar_position: 5
---

EcoSkills exposes its skill, stat, and effect data through PlaceholderAPI so you can show it anywhere placeholders are supported. Install PlaceholderAPI, then use any of the placeholders below. Swap `<id>` for a skill, stat, effect or magic type ID, and `<N>` for any position.

| Placeholder                                          | Description                                                                       |
| ---------------------------------------------------- | -------------------------------------------------------------------------------- |
| `%ecoskills_average_skill_level%`                    | The player's average skill level                                                 |
| `%ecoskills_total_skill_level%`                      | The player's total skill level: all skill levels added together                  |
| `%ecoskills_<id>%`                                   | The level the player has for a given effect, stat, or skill                       |
| `%ecoskills_<id>_numeral%`                           | The level the player has for a given effect, stat, or skill, as a Roman numeral   |
| `%ecoskills_<effect>_name%`                          | The formatted name (icon and color) of an effect                                  |
| `%ecoskills_<effect>_description%`                   | The description shown to the player for an effect                                 |
| `%ecoskills_<stat>_name%`                            | The formatted name (icon and color) of a stat                                     |
| `%ecoskills_<stat>_base%`                            | The base level the player has for a stat, before modifiers                        |
| `%ecoskills_<stat>_bonus%`                           | The bonus levels the player has for a stat, from modifiers                        |
| `%ecoskills_<stat>_description%`                     | The description shown to the player for a stat                                    |
| `%ecoskills_<skill>_percentage_progress%`            | The percentage progress to the next skill level                                   |
| `%ecoskills_<skill>_current_xp%`                     | The current skill XP                                                              |
| `%ecoskills_<skill>_required_xp%`                    | The skill XP required for the next level                                          |
| `%ecoskills_<magic>%` | The player's amount of a magic type. Add `_numeral` for a Roman numeral |
| `%ecoskills_<magic>_name%` | The name of a magic type |
| `%ecoskills_<magic>_limit%` | The most of a magic type the player can hold |

## Leaderboard placeholders

These only exist while `leaderboard.enabled` is on in [Plugin Config](plugin-config). An empty position shows `top.empty-position` from your language file.

| Placeholder | Description |
| --- | --- |
| `%ecoskills_top_<N>_<name/level/amount>%` | The player at position N of the overall leaderboard, and their total level |
| `%ecoskills_top_<skill>_<N>_<name/level/amount>%` | The player at position N for one skill, and their level |
| `%ecoskills_leaderboard_rank%` | The player's exact position on the overall leaderboard |
| `%ecoskills_leaderboard_rank_display%` | The player's overall standing, as `#3` or a top percentage, set in eco's `leaderboards:` config |
| `%ecoskills_leaderboard_tracked%` | How many players the overall leaderboard ranks |
| `%ecoskills_leaderboard_top_<N>_name%` / `_value%` | The name and total level at position N of the overall leaderboard |
| `%ecoskills_<skill>_leaderboard_rank%` | The player's exact position for one skill |
| `%ecoskills_<skill>_leaderboard_rank_display%` | The player's standing for one skill, as `#3` or a top percentage |
| `%ecoskills_<skill>_leaderboard_tracked%` | How many players are ranked for one skill |
| `%ecoskills_<skill>_leaderboard_top_<N>_name%` / `_value%` | The name and level at position N for one skill |

<hr/>

## Where to go next

- **Use these in config:** drop placeholders into lore and messages in [Plugin Config](plugin-config).
- **Make a skill:** define the skills and stats these placeholders read in [How to make a Skill](how-to-make-a-skill).