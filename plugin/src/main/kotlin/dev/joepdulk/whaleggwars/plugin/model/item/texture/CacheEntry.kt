package dev.joepdulk.whaleggwars.plugin.model.item.texture

data class CacheEntry(val data: TextureData, val expirationTime: Long) {

    fun isExpired(): Boolean {
        return System.currentTimeMillis() > expirationTime
    }

}