package wiki.ecohub.ecoskills.magic.service

import wiki.ecohub.ecoskills.api.magic.MagicType as MagicTypeApi
import wiki.ecohub.ecoskills.core.registry.ConfigDrivenRegistry

/** The loaded magic types. */
class MagicService(private val registry: ConfigDrivenRegistry<MagicType>) {
    fun getMagicTypes(): List<MagicType> = registry.all()

    fun getMagicType(id: String): MagicType? = registry.find(id)

    /** The loaded magic type [type] is, or null if it is not loaded. */
    fun loaded(type: MagicTypeApi): MagicType? = type as? MagicType ?: getMagicType(type.id)
}
