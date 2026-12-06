package dev.joepdulk.whaleggwars.plugin.api.language

import dev.joepdulk.whaleggwars.plugin.api.entity.IGamePlayer
import org.bukkit.command.CommandSender

interface Language {

    fun sendMessage(player: IGamePlayer, message: Message)

    fun sendMessage(player: IGamePlayer, message: Message, vararg replaceables: Replacable)

    fun sendMessage(sender: CommandSender, message: Message)

    fun sendMessage(sender: CommandSender, message: Message, vararg replaceables: Replacable)

    fun sendTitle(player: IGamePlayer, title: Message, subtitle: Message)

    fun sendTitle(player: IGamePlayer, title: Message, subtitle: Message, vararg replaceables: Replacable)

    fun sendActionBar(player: IGamePlayer, message: Message)

    fun sendActionBar(player: IGamePlayer, message: Message, vararg replaceables: Replacable)

    fun getString(message: Message): String

    fun getStringList(message: Message): List<String>


}