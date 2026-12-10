package dev.joepdulk.whaleggwars.plugin.api.game

import org.bukkit.Location

interface Region {

    var isCleared: Boolean
    val protect: Boolean
    val lowY: Double

    fun isInRegion(location: Location) : Boolean

    fun isProtected(): Boolean

    fun clear()
}