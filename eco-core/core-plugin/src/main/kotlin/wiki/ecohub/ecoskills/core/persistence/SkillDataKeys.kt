package wiki.ecohub.ecoskills.core.persistence

import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType

/** Every persistent data key the plugin writes, created in one place. */
class SkillDataKeys(private val plugin: EcoPlugin) {
    /** If a player sees the persistent skills action bar. */
    val actionBarEnabled: PersistentDataKey<Boolean> = PersistentDataKey(
        namespacedKeyOf(namespace = "ecoskills", key = "actionbar_enabled"),
        PersistentDataKeyType.BOOLEAN,
        true
    )

    /** If a player hears the XP gain sound. */
    val xpGainSoundEnabled: PersistentDataKey<Boolean> = PersistentDataKey(
        namespacedKeyOf(namespace = "ecoskills", key = "gain_sound_enabled"),
        PersistentDataKeyType.BOOLEAN,
        true
    )

    /** The saved level of the skill, stat or effect with [id]. */
    fun level(id: String): PersistentDataKey<Int> = PersistentDataKey(
        plugin.createNamespacedKey(id),
        PersistentDataKeyType.INT,
        0
    )

    /** The XP towards the next level of the skill with [id]. */
    fun skillXp(id: String): PersistentDataKey<Double> = PersistentDataKey(
        plugin.createNamespacedKey("${id}_xp"),
        PersistentDataKeyType.DOUBLE,
        0.0
    )
}
