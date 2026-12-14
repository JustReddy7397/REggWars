package dev.joepdulk.whaleggwars.plugin.model.game.shop

import dev.joepdulk.whaleggwars.plugin.api.game.shop.ShopCategory
import dev.joepdulk.whaleggwars.plugin.api.game.shop.ShopGui
import dev.joepdulk.whaleggwars.plugin.api.game.shop.ShopItem
import org.bukkit.configuration.file.FileConfiguration


class ShopCategoryImpl(
    val config: FileConfiguration
) : ShopCategory {

    override val category: String = requireNotNull(config.getString("category")) { "Category must not be null" }
    override val items: MutableList<ShopItem> = mutableListOf()
    override var gui: ShopGui? = null

    init {
        loadItems()
    }

    private fun loadItems() {
        val section = config.getConfigurationSection("items") ?: return
        for (key in section.getKeys(false)) {
            val item = ShopItemImpl(section.getConfigurationSection(key)!!)
            this.items.add(item)
        }
    }
}