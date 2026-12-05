package dev.joepdulk.whaleggwars.plugin.language

import dev.joepdulk.whaleggwars.plugin.api.entity.IGamePlayer
import dev.joepdulk.whaleggwars.plugin.api.language.Language
import dev.joepdulk.whaleggwars.plugin.api.language.Replacable
import org.bukkit.configuration.file.FileConfiguration
import java.io.File

class LanguageImpl(val file: File, val config: FileConfiguration, val id: String) : Language {

    override fun sendMessage(player: IGamePlayer, message: String) {
        sendMessage(player, message, *emptyArray())
    }

    override fun sendMessage(
        player: IGamePlayer,
        message: String,
        vararg replaceables: Replacable
    ) {
        val optionalBukkitPlayer = player.getPlayer()
        if (optionalBukkitPlayer.isEmpty) {
            return
        }
        val bukkitPlayer = optionalBukkitPlayer.get()

        val objPath = config.get(message)

        if (objPath is List<*>) {
            for (line in objPath) {
                if (line !is String) {
                    continue
                }


                val processedLine = replaceables.fold(line) { acc, replaceable ->
                    if (replaceable.key.isEmpty() && replaceable.value.isEmpty()) {
                        return@fold acc
                    }
                    acc.replace(replaceable.key, replaceable.value)
                }

                // TODO - TextBuilder class
                bukkitPlayer.sendMessage(processedLine)
            }
            return
        }



    }
}