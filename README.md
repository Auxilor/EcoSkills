<div align="center">

# EcoSkills

**Skills, stats, abilities and magic for RPG-style progression.**

[![Version](https://img.shields.io/github/v/tag/Auxilor/EcoSkills?sort=semver&style=for-the-badge&label=version&color=2ea44f)](https://ecohub.wiki/resources/ecoskills)
[![Build](https://img.shields.io/github/actions/workflow/status/Auxilor/EcoSkills/build.yml?branch=master&style=for-the-badge&label=build)](https://github.com/Auxilor/EcoSkills/actions/workflows/build.yml)
[![Servers](https://img.shields.io/bstats/servers/13052?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoSkills/13052)
[![Players](https://img.shields.io/bstats/players/13052?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoSkills/13052)
[![Discord](https://img.shields.io/discord/452518336627081236?style=for-the-badge&label=discord&color=5865F2)](https://discord.gg/ZcwpSsE)

![Minecraft 1.21+](https://img.shields.io/badge/Minecraft-1.21+-62B47A?style=flat-square)
![Spigot, Paper and Folia](https://img.shields.io/badge/Spigot%20%7C%20Paper%20%7C%20Folia-supported-F7CF0D?style=flat-square)
[![License](https://img.shields.io/badge/license-GPLv3-lightgrey?style=flat-square)](LICENSE.md)

[Buy](#buy) · [Documentation](https://ecohub.wiki/wiki/ecoskills) · [Features](#features) · [Build](#build) · [Discord](https://ecohub.wiki/discord) · [Donate](https://ecohub.wiki/donate)

</div>

---

## Features

- **Skills.** Players level up by mining, fishing, fighting or any other eco trigger.
- **Stats and effects.** Stats that grow with skills, and abilities unlocked and levelled through them.
- **Magic.** Regenerating resources such as Mana, which other eco plugins can spend.
- **Leaderboards and displays.** Action bar, experience bar, damage indicators and placeholders.
- **Your own content.** Change every GUI and value, or make your own skills, stats, effects and magic types.
- **Cross-server.** Works on BungeeCord and Velocity networks with a shared database.

## Buy

| | |
| --- | --- |
| **EcoSkills** | [EcoHub](https://ecohub.wiki/resources/ecoskills), [SpigotMC](https://www.spigotmc.org/resources/95541/), [BuiltByBit](https://builtbybit.com/resources/23942/), [VoxelShop](https://polymart.org/resource/1351) or [McModels](https://mcmodels.net/products/16911/ecoskills/) |
| **Requires** | [eco](https://ecohub.wiki/resources/eco) 2027.01 or newer |
| **Minecraft** | 1.21 or newer |
| **Server** | Paper (recommended), Spigot or Folia |

Put EcoSkills and eco in `plugins/` and restart.

> [!IMPORTANT]
> **Coming from a version before 2027.01?** Back up your server and database, then update eco and all of your eco plugins
> together. Old and new versions do not work with each other. The [eco README](https://github.com/Auxilor/eco#download) has the
> details.

## Documentation

The [wiki](https://ecohub.wiki/wiki/ecoskills) covers everything. Good places to start:

- [How to Make a Skill](ecohub/ecoskills/how-to-make-a-skill.md)
- [How to Make a Stat](ecohub/ecoskills/how-to-make-a-stat.md)
- [How to Make an Effect](ecohub/ecoskills/how-to-make-an-effect.md)
- [How to Configure Magic](ecohub/ecoskills/how-to-configure-magic.md)
- [PlaceholderAPI](ecohub/ecoskills/placeholderapi.md)
- [Commands and Permissions](ecohub/ecoskills/commands-and-permissions.md)
- [Plugin Config](ecohub/ecoskills/plugin-config.md)

## Build

You need Java 25 or newer to run Gradle.

```bash
git clone https://github.com/Auxilor/EcoSkills
cd EcoSkills
./gradlew build
```

### API

`build.gradle.kts`

```kotlin
repositories {
    maven("https://ecohub.wiki/maven/api/")
}

dependencies {
    compileOnly("wiki.ecohub:EcoSkills:2027.01")
}
```

Questions are welcome in the [Discord](https://ecohub.wiki/discord).

## License

EcoSkills is licensed under the [GNU GPLv3](LICENSE.md).

---

<div align="center">

### Our hosting partner

<a href="https://bearded.wtf/eco"><img src="https://ecohub.wiki/api/public/media/beardedhost-wide" alt="BeardedHost"></a>

</div>
