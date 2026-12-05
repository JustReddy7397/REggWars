package dev.joepdulk.whaleggwars.plugin.language

import dev.joepdulk.whaleggwars.plugin.api.module.Module
import dev.joepdulk.whaleggwars.plugin.plugin
import java.io.File

class LanguageModule : Module() {

    val languageFolder: File = plugin.dataFolder.resolve("languages")
    


    override fun getModuleName() = "Language"

    override fun onEnable() {

    }

    override fun onDisable() {
    }
}