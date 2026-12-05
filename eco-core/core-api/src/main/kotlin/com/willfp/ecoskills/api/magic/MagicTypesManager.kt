package com.willfp.ecoskills.api.magic

interface MagicTypesManager {
    /** Every magic type, sorted by ID. */
    fun getMagicTypes(): List<MagicType>

    fun getMagicType(id: String): MagicType?
}
