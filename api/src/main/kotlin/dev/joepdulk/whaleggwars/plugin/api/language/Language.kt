package dev.joepdulk.whaleggwars.plugin.api.language

import dev.joepdulk.whaleggwars.plugin.api.entity.IGamePlayer

interface Language {

    fun sendMessage(player: IGamePlayer, message: String)

    fun sendMessage(player: IGamePlayer, message: String, vararg replaceables: Replacable)

}