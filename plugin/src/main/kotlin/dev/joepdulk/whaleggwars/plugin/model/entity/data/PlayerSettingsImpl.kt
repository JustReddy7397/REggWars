package dev.joepdulk.whaleggwars.plugin.model.entity.data

import dev.joepdulk.whaleggwars.plugin.WhaleEggWars
import dev.joepdulk.whaleggwars.plugin.api.entity.data.PlayerSettings
import dev.joepdulk.whaleggwars.plugin.api.language.Language
import dev.joepdulk.whaleggwars.plugin.language.LanguageModule
import dev.joepdulk.whaleggwars.plugin.plugin

class PlayerSettingsImpl : PlayerSettings {

    override var language: Language? = plugin.moduleManager.getModule(LanguageModule::class.java)!!
        .get("english")

}