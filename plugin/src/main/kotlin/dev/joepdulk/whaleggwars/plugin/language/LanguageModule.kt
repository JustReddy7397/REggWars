package dev.joepdulk.whaleggwars.plugin.language

import dev.joepdulk.whaleggwars.plugin.api.language.Language
import dev.joepdulk.whaleggwars.plugin.api.language.Message
import dev.joepdulk.whaleggwars.plugin.api.module.Module
import dev.joepdulk.whaleggwars.plugin.config.Config
import dev.joepdulk.whaleggwars.plugin.plugin
import org.bukkit.configuration.file.FileConfiguration
import org.bukkit.configuration.file.YamlConfiguration
import java.io.File
import java.io.IOException

class LanguageModule : Module() {

    val languageFolder: File = plugin.dataFolder.resolve("languages")

    val languages: MutableMap<String, Language> = mutableMapOf()

    val settingsConfig: Config = plugin.settingsConfig

    override fun getModuleName() = "Language"

    override fun onEnable() {
        if (!languageFolder.exists()) {
            languageFolder.mkdirs()
        }

        val fileConfig = settingsConfig.config

        val englishLanguage = File("${languageFolder.absolutePath}/language_en.yml")

        if (!englishLanguage.exists()) {
            plugin.saveResource("languages/language_en.yml", false)
        }

        val defaultLanguage = File("${languageFolder.absolutePath}/${fileConfig.getString("languages.default")}.yml")

        if (!defaultLanguage.exists()) {
            // TODO - Proper logging
            return
        }

        val config = YamlConfiguration.loadConfiguration(englishLanguage)
        val id = config.getString("settings.id")
        val displayName = config.getString("settings.displayName")


        registerLanguages()
    }

    override fun onReload() {
        onDisable()
        onEnable()
    }

    override fun onDisable() {
        languages.clear()
    }

    private fun registerLanguages() {
        val files = languageFolder.listFiles { file -> file.extension == "yml" && file.name != "language_en.yml" } ?: return
        for (file in files) {
            val config = YamlConfiguration.loadConfiguration(file)
            val id = config.getString("settings.id") ?: continue
            register(file, id, config)
        }
    }

    private fun register(file: File, id: String, config: FileConfiguration) {
        for (message in Message.entries) {
            if (!config.isSet(message.path)) {
                if (message.def.size > 1) {
                    config.set(message.path, listOf(*message.def))
                } else {
                    config.set(message.path, message.def[0])
                }
            }
        }

        try {
            config.save(file)
        } catch (ex: IOException) {
            ex.printStackTrace()
        }

        languages[id] = LanguageImpl(config, id)
    }

    fun get(id: String) : Language? {
        return languages[id]
    }
}