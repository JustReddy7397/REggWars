package dev.joepdulk.whaleggwars.plugin.utilities.builder

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.TextReplacementConfig
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.TextDecoration
import java.util.function.Consumer
import kotlin.math.min


class LoreBuilder : Cloneable {

    var lines: MutableList<String> = mutableListOf()
    var components: MutableList<Component> = mutableListOf()

    var persistItalic: Boolean = false

    constructor() {
        lines = mutableListOf()
        components = mutableListOf()
    }

    constructor(loreBuilder: LoreBuilder) {
        lines = loreBuilder.lines.toMutableList()
        components = loreBuilder.components.toMutableList()
        persistItalic = loreBuilder.persistItalic
    }

    constructor(vararg lines: String) {
        this.lines = lines.toMutableList()
        this.components = mutableListOf()
    }

    constructor(vararg components: Component) {
        this.components = components.toMutableList()
        this.lines = mutableListOf()
    }

    fun line(index: Int, text: String): LoreBuilder {
        lines.add(index.coerceAtMost(lines.size), text)
        return this
    }

    fun formattedLine(text: String, vararg args: Any): LoreBuilder {
        lines.add(String.format(text, *args))
        return this
    }

    fun replaceLine(index: Int, text: String): LoreBuilder {
        lines[Math.clamp((lines.size - 1).toLong(), 0, index)] = text
        return this
    }

    fun line(text: String): LoreBuilder {
        return line(lines.size, text)
    }

    fun lineIf(condition: Boolean, text: String): LoreBuilder {
        if (condition) {
            line(text)
        }
        return this
    }

    fun lineIf(condition: Boolean, index: Int, text: String): LoreBuilder {
        if (condition) {
            line(index, text)
        }
        return this
    }

    fun formattedLineIf(condition: Boolean, text: String, vararg args: Any): LoreBuilder {
        if (condition) {
            formattedLine(text, *args)
        }
        return this
    }

    fun lines(lines: MutableList<String>): LoreBuilder {
        for (text in lines) {
            line(text)
        }
        return this
    }

    fun lines(vararg lines: String): LoreBuilder {
        for (text in lines) {
            line(text)
        }
        return this
    }

    fun lines(index: Int, lines: MutableList<String>): LoreBuilder {
        for (i in lines.indices) {
            line(index + i, lines[i])
        }
        return this
    }

    fun linesIf(condition: Boolean, index: Int, lines: MutableList<String>): LoreBuilder {
        if (condition) {
            lines(index, lines)
        }
        return this
    }

    fun linesIf(condition: Boolean, vararg lines: String): LoreBuilder {
        if (condition) {
            for (text in lines) {
                line(text)
            }
        }
        return this
    }

    fun blank(): LoreBuilder {
        lines.add("")
        return this
    }

    fun blankIf(condition: Boolean): LoreBuilder {
        if (condition) {
            blank()
        }
        return this
    }

    fun splitAndAdd(vararg lines: String): LoreBuilder {
        for (text in lines) {
            splitAndAddLine(text)
        }
        return this
    }

    fun splitAndAddWithColor(colorText: String, vararg lines: String): LoreBuilder {
        for (text in lines) {
            splitAndAddLineWithColor(colorText, text)
        }
        return this
    }

    private fun splitAndAddLine(text: String) {
        if (text.isEmpty()) {
            return
        }

        val maxLineLength = 40
        var startIndex = 0
        var endIndex: Int

        while (startIndex < text.length) {
            endIndex = min(startIndex + maxLineLength, text.length)

            // Check if the substring contains a space character, so we don't split words in half
            if (endIndex < text.length && !Character.isWhitespace(text.get(endIndex - 1))) {
                // Move the endIndex backwards until a space character is found
                while (endIndex > startIndex && !Character.isWhitespace(text.get(endIndex - 1))) {
                    endIndex--
                }
            }

            // Add the line to the lore builder
            line(text.substring(startIndex, endIndex))

            startIndex = endIndex
        }
    }

    private fun splitAndAddLineWithColor(textColor: String, text: String) {
        if (text.isEmpty()) {
            return
        }

        val maxLineLength = 40
        var startIndex = 0
        var endIndex: Int

        while (startIndex < text.length) {
            endIndex = min(startIndex + maxLineLength, text.length)

            // Check if the substring contains a space character, so we don't split words in half
            if (endIndex < text.length && !Character.isWhitespace(text.get(endIndex - 1))) {
                // Move the endIndex backwards until a space character is found
                while (endIndex > startIndex && !Character.isWhitespace(text.get(endIndex - 1))) {
                    endIndex--
                }
            }

            // Add the line to the lore builder
            line(textColor + text.substring(startIndex, endIndex))

            startIndex = endIndex
        }
    }

    fun removeLastLine() {
        if (!lines.isEmpty()) {
            lines.removeLast()
        }
    }

    fun removeLastComponentLine() {
        if (!components.isEmpty()) {
            components.removeLast()
        }
    }

    fun replaceText(text: String, value: String): LoreBuilder {
        lines.replaceAll { s: String -> s.replace(text, value) }
        return this
    }

    /**
     * Replaces every line that is nothing but the placeholder with the given lines, one after the other.
     */
    fun replaceLineWithLines(placeholder: String, replacement: MutableList<String>): LoreBuilder {
        val expanded: MutableList<String> = mutableListOf()

        for (line in lines) {
            if (line.trim() != placeholder) {
                expanded.add(line)
                continue
            }

            replacement.forEach(Consumer { text: String -> expanded.add(text) })
        }

        this.lines = expanded
        return this
    }

    fun replaceTextComponent(match: String, replacement: String): LoreBuilder {
        components.replaceAll { c: Component ->
            c.replaceText { builder: TextReplacementConfig.Builder ->
                builder.matchLiteral(match).replacement(
                    Component.text(replacement)
                )
            }
        }
        return this
    }

    fun build(): MutableList<Component> {
        val combinedLines: MutableList<Component> = ArrayList(components)
        combinedLines.addAll(lines.stream().map { line: String ->
            TextBuilder.text(line).build().applyFallbackStyle({ style ->
                style.decoration(TextDecoration.ITALIC, persistItalic)
                style.colorIfAbsent(NamedTextColor.GRAY)
            })
        }.toList())
        return combinedLines
    }

    public override fun clone(): LoreBuilder {
        try {
            val cloned = super.clone() as LoreBuilder

            cloned.lines = ArrayList<String>(lines)
            cloned.components = ArrayList<Component>(components)

            return cloned
        } catch (ex: CloneNotSupportedException) {
            throw AssertionError(ex)
        }
    }


}