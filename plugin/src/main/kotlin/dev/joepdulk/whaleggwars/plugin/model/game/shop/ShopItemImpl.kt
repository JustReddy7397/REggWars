package dev.joepdulk.whaleggwars.plugin.model.game.shop

import dev.joepdulk.whaleggwars.plugin.api.entity.GamePlayer
import dev.joepdulk.whaleggwars.plugin.api.game.shop.ShopGui
import dev.joepdulk.whaleggwars.plugin.api.game.shop.ShopItem
import dev.joepdulk.whaleggwars.plugin.api.game.shop.ShopPrice
import dev.joepdulk.whaleggwars.plugin.model.item.ItemStackBuilder
import dev.joepdulk.whaleggwars.plugin.model.item.datatypes.CustomPersistentDataType
import dev.joepdulk.whaleggwars.plugin.utilities.Utilities
import io.papermc.paper.registry.RegistryAccess
import io.papermc.paper.registry.RegistryKey
import net.kyori.adventure.key.Key
import org.bukkit.Material
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import java.util.*
import kotlin.jvm.optionals.getOrNull

class ShopItemImpl : ShopItem {

    override val id: String
    override val item: ItemStack
    override var price: ShopPrice? = null
    override var amount: Int = 0
    override var slots: IntArray = intArrayOf(0)
    override val shouldColor: Boolean
    override val isDummy: Boolean
    override val canQuickBuy: Boolean
    override var isCustomItem: Boolean = false
    override var customItem: ItemStack? = null
    override var actions: List<String> = listOf()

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
        val builder: ItemStackBuilder = if (section.getString("material") == "FILLER") {
            ItemStackBuilder(Material.GRAY_STAINED_GLASS_PANE)
        } else {
            val material: Material? = Material.matchMaterial(section.getString("material", null)!!)
            ItemStackBuilder(material ?: Material.AIR)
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
        builder.setCustomData("itemId", id)
        item = builder.build()
        slots = intArrayOf(0)
        shouldColor = false
        actions = listOf()
        if (section.contains("customItem")) {
            isCustomItem = true
            customItem = null // TODO: Load custom item from configuration
        }

    }

    constructor(section: ConfigurationSection) {
        id = section.getString("id", "")!!
        val builder: ItemStackBuilder = if (section.getString("material") == "FILLER") {
            isDummy = true
            ItemStackBuilder(Material.GRAY_STAINED_GLASS_PANE)
        } else {
            val material: Material? = Material.matchMaterial(section.getString("material", null)!!)
            isDummy = section.getBoolean("dummy", false)
            ItemStackBuilder(material ?: Material.AIR)
        }

        if (!isDummy) {
            val priceMaterial: Material = Material.matchMaterial(section.getString("price", null)!!)
                ?: throw IllegalArgumentException("Invalid price material: ${section.getString("price", null)}")

            val price = section.getInt("priceAmount", 1)
            this.price = ShopPriceImpl(priceMaterial, price)
            amount = section.getInt("amount", 1)
        }

        if (section.contains("item.name")) {
            builder.setName(section.getString("item.name", "")!!)
        }

        if (section.contains("item.lore")) {
            builder.setLore {
                section.getStringList("item.lore").forEach {
                    line(it.replace("<price>", price?.price.toString()))
                }
            }
        }
        builder.setCustomData("itemId", id)
        item = builder.build()
        canQuickBuy = section.getBoolean("quick-buy", false)

        if (section.contains("enchantments")) {
            for (key in section.getStringList("enchantments")) {
                val split = key.split(":")
                if (split.size != 2) {
                    throw IllegalArgumentException("Invalid enchantment format: $key")
                }
                val enchantment = RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT)
                    .get(Key.key(split[0])) ?: throw IllegalArgumentException("Invalid enchantment: ${split[0]}")

                val level = split[1].toIntOrNull()
                    ?: throw IllegalArgumentException("Invalid enchantment level: ${split[1]}")
                item.addUnsafeEnchantment(enchantment, level)
            }
        }

        if (section.contains("slots")) {
            val slots = section.getString("slots", "")!!.split(",").map { it.trim().toInt() }
            this.slots = IntArray(slots.size)
            for ((i, element) in slots.withIndex()) {
                this.slots[i] = element
            }
        } else if (section.contains("slot")) {
            slots = intArrayOf(section.getInt("slot"))
        }

        shouldColor = section.getBoolean("color");
        actions = section.getStringList("actions")

        if (amount != 0) {
            item.amount = amount
        }

        if (section.contains("customItem")) {
            isCustomItem = true
            val customItem = section.getString("customItem", null)
            if (customItem != null) {
                // Handle custom item logic here
                this.customItem = null
            }
        }

    }

    override fun give(
        gui: ShopGui,
        player: GamePlayer,
        shift: Boolean
    ) {

        if (shift && canQuickBuy) {
            TODO("Quickbuy GUI not impl yet")
        }

        for (action in actions) {
            val split = action.split(":")

            if (split[0].lowercase() == "category") {
               TODO("Shop categories and manager not impl yet")
            }


            if (!isDummy && split[0].lowercase() == "give") {
                if (!hasEnough(player)) {
                    // Player does not have enough items to buy this shop item
                    // TODO - send message
                    return
                }

                val bukkitPlayer = player.getPlayer().getOrNull() ?: return
                val inventory = bukkitPlayer.inventory


                var builder: ItemStackBuilder

                if (!isCustomItem) {
                    builder = ItemStackBuilder(item)
                    if (item.itemMeta.hasEnchants()) {
                        for ((enchant, level) in item.itemMeta.enchants) {
                            builder.addEnchantment(enchant, level)
                        }
                    }

                    if (shouldColor) {
                        val team = player.gameTeam ?: return
                        val color = team.team.color
                        val type = Utilities.getWoolMaterialByColor(color)
                        builder.setMaterial(type)
                    }

                    builder.setAmount(amount)
                    take(player)
                    inventory.addItem(builder.build())
                } else {
                    TODO("Custom item logic not implemented yet")
                }

            }

        }

    }

    private fun hasEnough(player: GamePlayer): Boolean {
        val bukkitPlayer = player.getPlayer().getOrNull() ?: return false
        val price = requireNotNull(price) { "Shop item has no price" }
        val inventory = bukkitPlayer.inventory

        if (!inventory.contains(price.material)) return false

        val itemIdKey = CustomPersistentDataType.getNameSpacedKey("itemId")
        var amount = 0

        for (item in inventory.contents) {
            if (item == null) continue

            val itemId = item.persistentDataContainer
                .get(itemIdKey, PersistentDataType.STRING)

            if (itemId == id) {
                amount += item.amount
                if (amount >= price.price) return true
            }
        }

        return amount >= price.price
    }

    private fun take(player: GamePlayer) {
        val bukkitPlayer = player.getPlayer().getOrNull() ?: return
        val price = requireNotNull(price) { "Shop item has no price" }
        val inventory = bukkitPlayer.inventory

        val itemIdKey = CustomPersistentDataType.getNameSpacedKey("itemId")
        var remaining = price.price

        for (item in inventory.contents) {
            if (item == null) continue

            val itemId = item.persistentDataContainer
                .get(itemIdKey, PersistentDataType.STRING)

            if (itemId == id) {
                if (item.amount >= remaining) {
                    item.amount -= remaining
                    return
                } else {
                    remaining -= item.amount
                    item.amount = 0
                }
            }
        }
        bukkitPlayer.updateInventory()
    }
}