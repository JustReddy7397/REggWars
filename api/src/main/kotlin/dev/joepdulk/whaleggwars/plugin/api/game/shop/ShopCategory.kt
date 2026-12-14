package dev.joepdulk.whaleggwars.plugin.api.game.shop

interface ShopCategory {

    val category: String
    val items: List<ShopItem>
    val gui: ShopGui?

}