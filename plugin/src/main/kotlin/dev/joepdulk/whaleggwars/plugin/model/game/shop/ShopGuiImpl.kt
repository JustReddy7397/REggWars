package dev.joepdulk.whaleggwars.plugin.model.game.shop

import dev.joepdulk.whaleggwars.plugin.api.entity.GamePlayer
import dev.joepdulk.whaleggwars.plugin.api.game.shop.ShopGui
import dev.joepdulk.whaleggwars.plugin.api.game.shop.ShopItem
import dev.joepdulk.whaleggwars.plugin.plugin
import dev.joepdulk.whaleggwars.plugin.utilities.builder.TextBuilder
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.configuration.file.FileConfiguration
import org.bukkit.inventory.Inventory
import org.bukkit.inventory.InventoryHolder
import kotlin.jvm.optionals.getOrNull

class ShopGuiImpl(private val config: FileConfiguration) : ShopGui, InventoryHolder {

    private val itemList: MutableMap<Int, ShopItem> = mutableMapOf()
    override val items: List<ShopItem> = itemList.values.toList()
    private val quickBuy: MutableMap<Int, ShopItem> = mutableMapOf()
    private val inventory: Inventory = Bukkit.createInventory(
        this,
        config.getInt("rows") * 9, TextBuilder.text(config.getString("title")!!).build()
    )

    init {
        loadItems()
    }

    override fun onClick(
        player: GamePlayer,
        slot: Int,
        shift: Boolean
    ) {
        val shopItem = itemList[slot]

        if (shopItem == null) {
            val quickItem = quickBuy[slot] ?: return
            quickItem.give(this, player, shift)
            return
        }

        shopItem.give(this, player, shift)
    }

    override fun open(player: GamePlayer) {
        val bukkitPlayer = player.getPlayer().getOrNull() ?: return
        bukkitPlayer.openInventory(inventory)
        if (config.isSet("quick-buy-slots")) {
            val section = plugin.settingsConfig.config.getConfigurationSection("gui.quickBuy") ?: return
            val item = ShopItemImpl(section, "emptyslot.")
            for (slot in config.getIntegerList("quick-buy-slots")) {
                quickBuy[slot] = item
                inventory.setItem(slot, item.item)
            }

            loadQuickBuy(player.profile.quickBuy)
        }
    }

    private fun loadItems() {
        val keySection = config.getConfigurationSection("items") ?: return

        for (key in keySection.getKeys(false)) {
            val section = keySection.getConfigurationSection(key) ?: continue
            val id = section.getString("id") ?: continue
            val shopItem = plugin.moduleManager
                .getModule(dev.joepdulk.whaleggwars.plugin.modules.ShopModule::class.java)
                ?.getItemById(id)
                ?: continue
            for (slot in shopItem.slots) {
                itemList[slot] = shopItem
                inventory.setItem(slot, shopItem.item)
            }
        }
    }

    private fun loadQuickBuy(items: Map<Int, String>) {
        for ((slot, id) in items) {
            val shopItem = plugin.moduleManager
                .getModule(dev.joepdulk.whaleggwars.plugin.modules.ShopModule::class.java)
                ?.getItemById(id)
                ?: continue
            val stack = inventory.getItem(slot) ?: continue
            if (stack.type != Material.RED_STAINED_GLASS_PANE) {
                continue
            }
            quickBuy[slot] = shopItem
            inventory.setItem(slot, shopItem.item)
        }
    }

    override fun getInventory(): Inventory = inventory


}