package wiki.ecohub.ecoskills.core.menu

import org.bukkit.inventory.ItemStack
import wiki.ecohub.data.cache.EcoCache
import java.time.Duration

/** Menu items, cached for [ttl] so a menu refreshing every tick does not rebuild them. */
class ItemCache<K : Any>(ttl: Duration) {
    private val cache = EcoCache.builder<K, ItemStack>()
        .expireAfterWrite(ttl)
        .build()

    fun get(key: K, build: () -> ItemStack): ItemStack = cache.get(key) { build() }
}
