package dev.joepdulk.whaleggwars.plugin.api.game.shop

import org.bukkit.Material

interface ShopPrice {

    val material: Material
    val price: Int

}