package dev.joepdulk.whaleggwars.plugin.api.events

import org.bukkit.Bukkit
import org.bukkit.event.Event
import org.bukkit.event.HandlerList


abstract class EggWarsEvent(isAsync: Boolean = false) : Event(isAsync) {

    override fun getHandlers(): HandlerList {
        return handlerList
    }

    fun call() {
        Bukkit.getPluginManager().callEvent(this)
    }

    companion object {
        val handlerList: HandlerList = HandlerList()
    }
}