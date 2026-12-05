package com.willfp.ecoskills.magic.service

import com.willfp.ecoskills.api.magic.MagicType as MagicTypeApi
import com.willfp.ecoskills.api.magic.MagicTypesManager
import com.willfp.ecoskills.core.registry.ConfigDrivenRegistry

/** The loaded magic types. */
class MagicService(private val registry: ConfigDrivenRegistry<MagicType>) : MagicTypesManager {
    override fun getMagicTypes(): List<MagicType> = registry.all()

    override fun getMagicType(id: String): MagicType? = registry.find(id)

    /** The loaded magic type [type] is, or null if it is not loaded. */
    fun loaded(type: MagicTypeApi): MagicType? = type as? MagicType ?: getMagicType(type.id)
}
