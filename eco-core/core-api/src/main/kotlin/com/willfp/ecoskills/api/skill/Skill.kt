package com.willfp.ecoskills.api.skill

interface Skill {
    val id: String

    /** The display name, formatted. */
    val name: String

    /** The highest level. */
    val maxLevel: Int
}
