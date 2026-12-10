package com.willfp.ecoskills.api.event

import com.willfp.ecoskills.api.magic.MagicType

/** An event about one magic type. */
interface MagicEvent {
    /** The magic type. */
    val magicType: MagicType
}
