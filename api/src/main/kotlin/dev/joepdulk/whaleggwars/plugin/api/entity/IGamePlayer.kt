package dev.joepdulk.whaleggwars.plugin.api.entity

import org.bukkit.entity.Player
import java.util.Optional

interface IGamePlayer {

    fun getPlayer() : Optional<Player>

}