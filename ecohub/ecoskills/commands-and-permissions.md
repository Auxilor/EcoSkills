---
title: "Commands and Permissions"
sidebar_position: 6
---

This page lists every EcoSkills command and the permission that gates it, plus the extra permissions you can grant for XP multipliers. Use these to set up who can open the GUIs, manage player data, and earn boosted XP.

| Command | Description | Permission |
| --- | --- | --- |
| `/skills` (alias `/skill`) | Opens the skills GUI | `ecoskills.command.skills` (everyone) |
| `/skills <skill>` | Opens that skill's level GUI | `ecoskills.command.skills` (everyone) |
| `/skills top [skill] [page]` | View the overall leaderboard, or one skill's | `ecoskills.command.top` (everyone) |
| `/skills toggleactionbar` | Turns the XP action bar on or off for yourself | `ecoskills.command.toggleactionbar` |
| `/skills togglexpgainsound` | Turns the XP gain sound on or off for yourself | `ecoskills.command.togglexpgainsound` |
| `/stats` (alias `/stat`) | Opens the stats GUI | `ecoskills.command.stats` (everyone) |
| `/ecoskills` | The base command | `ecoskills.command.ecoskills` (everyone) |
| `/ecoskills reload` | Reloads the plugin | `ecoskills.command.reload` |
| `/ecoskills give <player> <skill/stat/magic> <amount> [true]` | Give a player skill XP, stat levels or magic. Add `true` to show the XP action bar, with XP multipliers applied | `ecoskills.command.give` |
| `/ecoskills set <player> <skill/stat/magic> <level>` | Set a player's skill level, stat level or magic | `ecoskills.command.set` |
| `/ecoskills reset <player\|all>` | Reset a player, or every saved player with `all` | `ecoskills.command.reset` |
| `/ecoskills recount <player>` | Recount a player's stat/effect levels | `ecoskills.command.recount` |

Commands without "(everyone)" are for operators by default. `ecoskills.command.*` grants every command, and `ecoskills.*` every permission.

### Additional permissions

| Permission                           | Description                                                                                            |
| ------------------------------------ | ----------------------------------------------------------------------------------------------------- |
| `ecoskills.xpmultiplier.<%increase>` | Multiply skill XP gain. The math is `1 + (<%increase> / 100)`, e.g. `200` is 3x XP and `50` is 1.5x XP |
| `ecoskills.xpmultiplier.50percent`   | Gives 50% more skill XP (1.5x multiplier)                                                              |
| `ecoskills.xpmultiplier.double`      | Gives double skill XP (2x multiplier)                                                                  |
| `ecoskills.xpmultiplier.triple`      | Gives triple skill XP (3x multiplier)                                                                  |
| `ecoskills.xpmultiplier.quadruple`   | Gives quadruple skill XP (4x multiplier)                                                               |

<hr/>

## Where to go next

- **Configure the GUIs:** customise what `/skills` and `/stats` open in [Plugin Config](plugin-config).
- **Make a skill:** create the skills these commands grant XP for in [How to make a Skill](how-to-make-a-skill).