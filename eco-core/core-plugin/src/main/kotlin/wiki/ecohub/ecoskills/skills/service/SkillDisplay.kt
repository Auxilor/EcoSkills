package wiki.ecohub.ecoskills.skills.service

import wiki.ecohub.ecoskills.core.menu.IconSettings

/** How a skill shows in menus and messages. */
class SkillDisplay(
    val icon: IconSettings,
    val isHiddenBeforeLevel1: Boolean,
    /** The title of this skill's level menu, or null for config.yml's. */
    val levelTitle: String?,
    val lore: SkillLore
)
