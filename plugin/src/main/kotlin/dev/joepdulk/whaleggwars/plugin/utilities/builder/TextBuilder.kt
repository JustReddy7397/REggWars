package dev.joepdulk.whaleggwars.plugin.utilities.builder

import net.kyori.adventure.audience.Audience
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.TextComponent
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import net.kyori.adventure.title.Title
import org.bukkit.Bukkit

class TextBuilder : Cloneable {

    private val miniMessage: MiniMessage = MiniMessage.miniMessage()
    private val miniMessageNoTags: MiniMessage = MiniMessage.builder().tags(TagResolver.empty()).build()
    private val builder: TextComponent.Builder = Component.empty().toBuilder()

    fun append(text: String): TextBuilder {
        return append(text, null)
    }

    fun append(text: String, tagResolver: TagResolver?): TextBuilder {
        if (tagResolver == null) {
            builder.append(miniMessage.deserialize(text))
        } else {
            builder.append(miniMessage.deserialize(text, tagResolver))
        }
        return this
    }

    fun appendUnparsed(text: String, tagResolver: TagResolver?): TextBuilder {
        if (tagResolver == null) {
            builder.append(miniMessageNoTags.deserialize(text))
        } else {
            builder.append(miniMessageNoTags.deserialize(text, tagResolver))
        }
        return this
    }

    fun appendIf(condition: Boolean, text: String): TextBuilder? {
        if (condition) {
            return append(text)
        }
        return this
    }

    fun appendIf(condition: Boolean, text: Component): TextBuilder {
        if (condition) {
            builder.append(text)
        }
        return this
    }

    fun append(component: Component): TextBuilder {
        builder.append(component)
        return this
    }

    fun append(component: Component, hasStyling: Boolean): TextBuilder {
        if (!hasStyling) {
            append(component)
        }

        builder.append(component)
        return this
    }


    fun append(builder: TextBuilder): TextBuilder {
        builder.append(builder.build())
        return this
    }

    fun newLine(): TextBuilder {
        return append(Component.newline())
    }

    fun newLineIf(condition: Boolean): TextBuilder {
        if (condition) {
            newLine()
        }
        return this
    }

    fun sendMessage(audience: Audience) {
        audience.sendMessage(build())
    }

    fun broadcastMessage() {
        broadcastMessage(null)
    }

    fun broadcastMessage(permission: String?) {
        if (permission == null) {
            Bukkit.broadcast(build())
        } else {
            Bukkit.broadcast(build(), permission)
        }
    }

    fun sendActionBar(audience: Audience) {
        audience.sendActionBar(build())
    }

    fun build(): TextComponent {
        return builder.build()
    }

    fun buildGson(): String {
        return GsonComponentSerializer.gson().serialize(build())
    }

    fun buildPlain(): String {
        return PlainTextComponentSerializer.plainText().serialize(build())
    }

    fun buildLegacy(): String {
        return LegacyComponentSerializer.builder().hexColors().build().serialize(build())
    }

    public override fun clone(): TextBuilder {
        val clone = TextBuilder()
        clone.builder.append(build())
        return clone
    }

    fun isEmpty(): Boolean {
        val content = build().content()
        return content.isEmpty()
    }

    fun parseGson(gson: String): Component {
        return GsonComponentSerializer.gson().deserialize(gson)
    }

    companion object {
        fun text(): TextBuilder {
            return TextBuilder()
        }

        fun text(text: String): TextBuilder {
            return text().append(text)
        }

        fun sendTitle(audience: Audience, title: String, subtitle: String) {
            sendTitle(audience, title, subtitle, null)
        }

        fun sendTitle(audience: Audience, title: String, subtitle: String, times: Title.Times?) {
            val titleObject: Title = Title.title(
                if (title.isEmpty()) text().build() else text(title).build(),
                if (subtitle.isEmpty()) {
                    text().build()
                } else {
                    text(subtitle).build()
                },
                times
            )

            audience.showTitle(titleObject)
        }
    }

}