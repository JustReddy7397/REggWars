package dev.joepdulk.whaleggwars.plugin.model.game.shop

import dev.joepdulk.whaleggwars.plugin.api.game.shop.ShopPrice
import org.bukkit.Material

class ShopPriceImpl(override val material: Material, override val price: Int) : ShopPrice {
}