package dev.joepdulk.whaleggwars.plugin

import org.bukkit.plugin.java.JavaPlugin

lateinit var plugin: WhaleEggWars

class WhaleEggWars : JavaPlugin() {

    override fun onEnable() {
        plugin = this
    }

    override fun onDisable() {

    }

}