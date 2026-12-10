package dev.joepdulk.whaleggwars.plugin.api.entity

interface CachedPlayer {

    fun uniqueId() : String

    fun cachedName() : String

}