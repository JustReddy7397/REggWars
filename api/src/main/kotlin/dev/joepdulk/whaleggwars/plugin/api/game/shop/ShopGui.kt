package dev.joepdulk.whaleggwars.plugin.api.game.shop

import dev.joepdulk.whaleggwars.plugin.api.entity.GamePlayer

interface ShopGui : Cloneable {

    val items: List<ShopItem>

    fun onClick(player: GamePlayer, slot: Int, shift: Boolean)

    fun open(player: GamePlayer)

}