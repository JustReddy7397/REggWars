package dev.joepdulk.whaleggwars.plugin.api.game.team

import org.bukkit.Color

enum class Team(
    val identifier: String, val displayName: String,
    val chatName: String, val color: Color, val bold: String,
    val tag: String, val weight: Int
) {

    RED("red", "<red>Red", "<red>[RED]", Color.RED, "<red><b>Red", "<red>[R] ", 1),
    BLUE("blue", "<blue>Blue", "<blue>[BLUE]", Color.BLUE, "<blue><b>Blue", "<blue>[B] ", 2),
    GREEN("green", "<green>Green", "<green>[GREEN]", Color.LIME, "<green><b>Green", "<green>[G] ", 3),
    YELLOW("yellow", "<yellow>Yellow", "<yellow>[YELLOW]", Color.YELLOW, "<yellow><b>Yellow", "<yellow>[Y] ", 4),
    AQUA("aqua", "<aqua>Aqua", "<aqua>[AQUA]", Color.AQUA, "<aqua><b>Aqua", "<aqua>[A] ", 5),
    WHITE("white", "<white>White", "<white>[WHITE]", Color.WHITE, "<white><b>White", "<white>[W] ", 6),
    PINK("pink", "<light_purple>Pink", "<light_purple>[PINK]", Color.FUCHSIA, "<light_purple><b>Pink", "<light_purple>[P] ", 7),
    GRAY("gray", "<gray>Gray", "<gray>[GRAY]", Color.GRAY, "<gray><b>Gray", "<gray>[G] ", 8);

    companion object {
        fun fromIdentifier(identifier: String): Team? {
            return entries.firstOrNull { it.identifier == identifier }
        }
    }
}