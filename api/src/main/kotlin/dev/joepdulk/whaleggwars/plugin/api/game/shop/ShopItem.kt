package dev.joepdulk.whaleggwars.plugin.api.game.shop

import dev.joepdulk.whaleggwars.plugin.api.entity.GamePlayer
import org.bukkit.inventory.ItemStack

interface ShopItem {

    val id: String
    val item: ItemStack
    var price: ShopPrice?
    var amount: Int
    val slot: Int
        get() = slots[0]
    var slots: IntArray
    val shouldColor: Boolean
    val isDummy: Boolean
    val canQuickBuy: Boolean
    var isCustomItem: Boolean
    var customItem: ItemStack? // TODO
    val actions: List<String>?

    fun give(gui: ShopGui, player: GamePlayer, shift: Boolean)

}