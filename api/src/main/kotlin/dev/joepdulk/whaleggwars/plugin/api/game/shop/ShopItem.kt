package dev.joepdulk.whaleggwars.plugin.api.game.shop

import dev.joepdulk.whaleggwars.plugin.api.entity.GamePlayer
import org.bukkit.inventory.ItemStack

interface ShopItem {

    val id: String
    val item: ItemStack
    val price: ShopPrice?
    val amount: Int
    val slot: Int
    val slots: IntArray
    val shouldColor: Boolean
    val isDummy: Boolean
    val canQuickBuy: Boolean
    val isCustomItem: Boolean
    val customItem: ItemStack? // TODO

    fun give(gui: ShopGui, player: GamePlayer, shift: Boolean)

}