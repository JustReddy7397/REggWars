package dev.joepdulk.whaleggwars.plugin.model.game.shop

import dev.joepdulk.whaleggwars.plugin.api.entity.GamePlayer
import dev.joepdulk.whaleggwars.plugin.api.game.shop.ShopGui
import dev.joepdulk.whaleggwars.plugin.api.game.shop.ShopItem
import dev.joepdulk.whaleggwars.plugin.api.game.shop.ShopPrice
import dev.joepdulk.whaleggwars.plugin.model.item.ItemStackBuilder
import org.bukkit.Material
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.inventory.ItemStack
import java.util.UUID

class ShopItemImpl : ShopItem {

    override val id: String
    override val item: ItemStack
    override var price: ShopPrice? = null
    override var amount: Int = 0
    override val slots: IntArray
    override val shouldColor: Boolean
    override val isDummy: Boolean
    override val canQuickBuy: Boolean
    override var isCustomItem: Boolean = false
    override var customItem: ItemStack? = null
    override val actions: List<String>?

    constructor(material: Material) {
        id = material.name
        item = ItemStack(material)
        price = null
        amount = 0
        isDummy = true
        slots = intArrayOf(0)
        shouldColor = false
        actions = listOf()
        canQuickBuy = false
        isCustomItem = false
        customItem = null
    }

    constructor(section: ConfigurationSection, id: String) {
        canQuickBuy = false
        this.id = "$id${UUID.randomUUID().toString().substring(0..7)}"
        var builder: ItemStackBuilder
        if (section.getString("material") == "FILLER") {
            builder = ItemStackBuilder(Material.GRAY_STAINED_GLASS_PANE)
            // TODO
        } else {
            val material: Material? = Material.matchMaterial(section.getString("material", null)!!)
            builder = ItemStackBuilder(material ?: Material.AIR)
        }
        isDummy = true
        if (section.contains("name")) {
            builder.setName(section.getString("name", ""))
        }
        if (section.contains("lore")) {
            builder.setLore {
                section.getStringList("lore").forEach {
                    line(it)
                }
            }
        }
        item = builder.build()
        slots = intArrayOf(0)
        shouldColor = false
        actions = listOf()
        if (section.contains("customItem")) {
            isCustomItem = true
            customItem = null // TODO: Load custom item from configuration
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