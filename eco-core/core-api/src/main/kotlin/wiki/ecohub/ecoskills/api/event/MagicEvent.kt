package wiki.ecohub.ecoskills.api.event

import wiki.ecohub.ecoskills.api.magic.MagicType

/** An event about one magic type. */
interface MagicEvent {
    /** The magic type. */
    val magicType: MagicType
}
