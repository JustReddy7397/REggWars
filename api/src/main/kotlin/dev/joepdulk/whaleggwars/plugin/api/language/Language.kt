package dev.joepdulk.whaleggwars.plugin.api.language

import dev.joepdulk.whaleggwars.plugin.api.entity.GamePlayer
import org.bukkit.command.CommandSender

interface Language {

    val id: String

    fun sendMessage(player: GamePlayer, message: Message)

    fun sendMessage(player: GamePlayer, message: Message, vararg replaceables: Replacable)

    fun sendMessage(sender: CommandSender, message: Message)

    fun sendMessage(sender: CommandSender, message: Message, vararg replaceables: Replacable)

    fun sendTitle(player: GamePlayer, title: Message, subtitle: Message)

    fun sendTitle(player: GamePlayer, title: Message, subtitle: Message, vararg replaceables: Replacable)

    fun sendActionBar(player: GamePlayer, message: Message)

    fun sendActionBar(player: GamePlayer, message: Message, vararg replaceables: Replacable)

    fun getString(message: Message): String

    fun getStringList(message: Message): List<String>


}