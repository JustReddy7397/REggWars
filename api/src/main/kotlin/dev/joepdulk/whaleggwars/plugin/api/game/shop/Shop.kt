package dev.joepdulk.whaleggwars.plugin.api.game.shop

import dev.joepdulk.whaleggwars.plugin.api.entity.GamePlayer
import org.bukkit.Location

interface Shop {

    val shopType: ShopType
    val categories: List<ShopCategory>

    fun open(player: GamePlayer)
    fun spawn(location: Location)

}