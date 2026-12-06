package dev.joepdulk.whaleggwars.plugin.language

import dev.joepdulk.whaleggwars.plugin.api.entity.IGamePlayer
import dev.joepdulk.whaleggwars.plugin.api.language.Language
import dev.joepdulk.whaleggwars.plugin.api.language.Message
import dev.joepdulk.whaleggwars.plugin.api.language.Replacable
import dev.joepdulk.whaleggwars.plugin.utilities.TextBuilder
import net.kyori.adventure.title.Title
import org.bukkit.command.CommandSender
import org.bukkit.configuration.file.FileConfiguration
import java.io.File
import java.time.Duration

class LanguageImpl(val config: FileConfiguration, val id: String) : Language {

    override fun sendMessage(player: IGamePlayer, message: Message) {
        sendMessage(player, message, *emptyArray())
    }

    override fun sendMessage(
        player: IGamePlayer,
        message: Message,
        vararg replaceables: Replacable
    ) {

        val bukkitPlayer = player.getPlayer().orElse(null) ?: return

        val objPath = config.get(message.path)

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

                bukkitPlayer.sendMessage(TextBuilder.text(processedLine).build())
            }
            return
        }

        val message = getString(message)

        val processedMessage = replaceables.fold(message) { acc, replaceable ->
            if (replaceable.key.isEmpty() && replaceable.value.isEmpty()) {
                return@fold acc
            }
            acc.replace(replaceable.key, replaceable.value)
        }

        bukkitPlayer.sendMessage(TextBuilder.text(processedMessage).build())

    }

    override fun sendMessage(
        sender: CommandSender,
        message: Message
    ) {
        sendMessage(sender, message, *emptyArray())
    }

    override fun sendMessage(
        sender: CommandSender,
        message: Message,
        vararg replaceables: Replacable
    ) {
        val objPath = config.get(message.path)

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

                sender.sendMessage(TextBuilder.text(processedLine).build())
            }
            return
        }

        val message = getString(message)

        val processedMessage = replaceables.fold(message) { acc, replaceable ->
            if (replaceable.key.isEmpty() && replaceable.value.isEmpty()) {
                return@fold acc
            }
            acc.replace(replaceable.key, replaceable.value)
        }

        sender.sendMessage(TextBuilder.text(processedMessage).build())

    }

    override fun sendTitle(
        player: IGamePlayer,
        title: Message,
        subtitle: Message
    ) {
        sendTitle(player, title, subtitle, *emptyArray())
    }

    override fun sendTitle(
        player: IGamePlayer,
        title: Message,
        subtitle: Message,
        vararg replaceables: Replacable
    ) {

        val bukkitPlayer = player.getPlayer().orElse(null) ?: return


        val stringTitle = getString(title)
        val stringSubtitle = getString(subtitle)

        val titleProcessedLine = replaceables.fold(stringTitle) { acc, replaceable ->
            if (replaceable.key.isEmpty() && replaceable.value.isEmpty()) {
                return@fold acc
            }
            acc.replace(replaceable.key, replaceable.value)
        }
        val subtitleProcessedLine = replaceables.fold(stringSubtitle) { acc, replaceable ->
            if (replaceable.key.isEmpty() && replaceable.value.isEmpty()) {
                return@fold acc
            }
            acc.replace(replaceable.key, replaceable.value)
        }

        TextBuilder.sendTitle(
            bukkitPlayer, titleProcessedLine, subtitleProcessedLine,
            Title.Times.times(Duration.ofSeconds(1), Duration.ofSeconds(3), Duration.ofSeconds(1))
        )
    }

    override fun sendActionBar(
        player: IGamePlayer,
        message: Message
    ) {
        sendActionBar(player, message, *emptyArray())
    }

    override fun sendActionBar(
        player: IGamePlayer,
        message: Message,
        vararg replaceables: Replacable
    ) {
        val bukkitPlayer = player.getPlayer().orElse(null) ?: return
        val stringMessage = getString(message)

        val processedMessage = replaceables.fold(stringMessage) { acc, replaceable ->
            if (replaceable.key.isEmpty() && replaceable.value.isEmpty()) {
                return@fold acc
            }
            acc.replace(replaceable.key, replaceable.value)
        }

        TextBuilder.text(processedMessage).sendActionBar(bukkitPlayer)
    }

    override fun getString(message: Message): String {
        return config.getString(message.path) ?: ""
    }

    override fun getStringList(message: Message): List<String> {
        return config.getStringList(message.path)
    }


}