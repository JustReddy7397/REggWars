package dev.joepdulk.whaleggwars.plugin.model.game.shop

import dev.joepdulk.whaleggwars.plugin.api.entity.GamePlayer
import dev.joepdulk.whaleggwars.plugin.api.game.shop.ShopGui
import dev.joepdulk.whaleggwars.plugin.api.game.shop.ShopItem
import dev.joepdulk.whaleggwars.plugin.api.game.shop.ShopPrice
import org.bukkit.Material
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.inventory.ItemStack
import java.util.UUID

class ShopItemImpl : ShopItem {

    override val id: String
    override val item: ItemStack
    override val price: ShopPrice?
    override val amount: Int
    override val slot: Int
    override val slots: IntArray
    override val shouldColor: Boolean
    override val isDummy: Boolean
    override val canQuickBuy: Boolean
    override val isCustomItem: Boolean
    override val customItem: ItemStack?

    constructor(material: Material) {
        id = material.name
        item = ItemStack(material)
        price = null
        amount = 0
        isDummy = true
        slots = intArrayOf(0)
        slot = 0
        shouldColor = false
        canQuickBuy = false
        isCustomItem = false
        customItem = null
    }

    constructor(section: ConfigurationSection, id: String) {
        canQuickBuy = false
        this.id = "$id${UUID.randomUUID().toString().substring(0..7)}"
        if (section.getString("material") == "FILLER") {

        }
    }

    override fun give(
        gui: ShopGui,
        player: GamePlayer,
        shift: Boolean
    ) {
        TODO("Not yet implemented")
    }
}