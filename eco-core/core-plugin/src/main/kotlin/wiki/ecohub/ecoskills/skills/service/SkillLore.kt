package wiki.ecohub.ecoskills.skills.service

import wiki.ecohub.ecoskills.core.levelling.DescriptionPlaceholder

/** The lines a skill config adds to its lore: `gui.lore` and the `reward-messages` for each level. */
class SkillLore(
    /** The placeholders reward messages are worked out with. */
    val placeholders: List<DescriptionPlaceholder>,
    val guiLore: List<String>,
    /** The reward messages for reaching a level. */
    val rewardMessages: (Int) -> List<String>
)
