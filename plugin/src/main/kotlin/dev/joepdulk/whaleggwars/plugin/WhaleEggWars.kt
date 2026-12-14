package dev.joepdulk.whaleggwars.plugin

import dev.joepdulk.whaleggwars.plugin.api.ApiProvider
import dev.joepdulk.whaleggwars.plugin.api.EggWarsProvider
import dev.joepdulk.whaleggwars.plugin.config.Config
import dev.joepdulk.whaleggwars.plugin.modules.ModuleManager
import dev.joepdulk.whaleggwars.plugin.modules.ShopModule
import dev.joepdulk.whaleggwars.plugin.storage.Storage
import org.bukkit.plugin.java.JavaPlugin

lateinit var plugin: WhaleEggWars
    private set

class WhaleEggWars : JavaPlugin() {

    lateinit var settingsConfig: Config
        private set

    lateinit var moduleManager: ModuleManager
        private set

    lateinit var storage: Storage
        private set

    override fun onEnable() {
        plugin = this
        EggWarsProvider.setAPI(ApiProvider())
        settingsConfig = Config( "settings.yml")
        moduleManager = ModuleManager()

        moduleManager.start()

    }

    override fun onDisable() {
        moduleManager.stop()
    }

    fun onReload() {
        moduleManager.stop()
        moduleManager.start()
    }

}