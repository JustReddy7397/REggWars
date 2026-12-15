package dev.joepdulk.whaleggwars.plugin.modules

import dev.joepdulk.whaleggwars.plugin.api.game.shop.Shop
import dev.joepdulk.whaleggwars.plugin.api.game.shop.ShopCategory
import dev.joepdulk.whaleggwars.plugin.api.game.shop.ShopItem
import dev.joepdulk.whaleggwars.plugin.api.game.shop.ShopType
import dev.joepdulk.whaleggwars.plugin.api.game.shop.item.CustomShopItem
import dev.joepdulk.whaleggwars.plugin.api.module.Module
import dev.joepdulk.whaleggwars.plugin.model.game.shop.ShopCategoryImpl
import dev.joepdulk.whaleggwars.plugin.model.game.shop.ShopGuiImpl
import dev.joepdulk.whaleggwars.plugin.model.game.shop.ShopImpl
import dev.joepdulk.whaleggwars.plugin.model.game.shop.ShopItemImpl
import dev.joepdulk.whaleggwars.plugin.plugin
import org.bukkit.Material
import org.bukkit.configuration.file.FileConfiguration
import org.bukkit.configuration.file.YamlConfiguration
import java.io.File


class ShopModule(private val config: FileConfiguration) : Module() {

    private val shops = mutableMapOf<String, Shop>()
    private val categories = mutableMapOf<String, ShopCategory>()
    private val items = mutableMapOf<String, ShopItem>()
    private val customShopItems = mutableMapOf<String, CustomShopItem>()
    private val shopFolder: File = File(plugin.dataFolder, "shops")
    private val categoryFolder: File = File("${plugin.dataFolder}/shops", "categories")
    val fillerMaterial: Material =
        Material.matchMaterial(config.getString("gui.filler", "BLACK_STAINED_GLASS_PANE")!!)
            ?: Material.BLACK_STAINED_GLASS_PANE

    init {
        if (!shopFolder.exists()) {
            shopFolder.mkdirs()
        }
        if (!categoryFolder.exists()) {
            categoryFolder.mkdirs()
        }

        val file = File(shopFolder, "main_shop.yml")
        if (!file.exists()) {
            plugin.saveResource("shops/main_shop.yml", false)
        }

        val upgradeFile = File(shopFolder, "upgrade_shop.yml")
        if (!upgradeFile.exists()) {
            plugin.saveResource("shops/upgrade_shop.yml", false)
        }

    }

    override fun getModuleName() = "Shop"

    override fun onEnable() {
        loadCategories()

        for (category in categories.values) {
            val shopCategoryImpl = category as ShopCategoryImpl
            for (item in category.items) {
                items.putIfAbsent(item.id, item)
            }
            shopCategoryImpl.gui = ShopGuiImpl(shopCategoryImpl.config)
        }

        loadShops()
    }

    override fun onReload() {
        onDisable()
        onEnable()
    }

    override fun onDisable() {
        shops.clear()
        categories.clear()
        items.clear()
        customShopItems.clear()
    }

    fun registerCustomShopItem(customItem: CustomShopItem) {
        customShopItems[customItem.id] = customItem
    }

    private fun loadShops() {
        shopFolder.listFiles()
            ?.filter { it.isFile && it.name.endsWith("_shop.yml") }
            ?.filter { it.name != "main_shop.yml" && it.name != "upgrade_shop.yml" }
            ?.forEach { file ->

                val name = file.name.removeSuffix("_shop.yml")
                registerShop(name, YamlConfiguration.loadConfiguration(file))
            }
    }

    private fun loadCategories() {
        categoryFolder.listFiles()
            ?.filter { it.isFile && it.name.endsWith("_category.yml") }
            ?.forEach { file ->
                val name = file.name.removeSuffix("_category.yml")
                registerCategory(name, YamlConfiguration.loadConfiguration(file))
            }
    }

    private fun registerShop(name: String, config: FileConfiguration) {
        if (shops.containsKey(name)) return

        val section = config.getConfigurationSection("items") ?: return

        for (key in section.getKeys(false)) {
            val item = ShopItemImpl(section.getConfigurationSection(key) ?: continue)
            items[key] = item
        }

        val resolvedCategories = config.getStringList("categories").mapNotNull(categories::get)
        shops[name] = ShopImpl(config, resolvedCategories)
    }

    private fun registerCategory(name: String, config: FileConfiguration) {
        if (categories.containsKey(name)) {
            return
        }
        categories[name] = ShopCategoryImpl(config)
    }

    fun getShopById(id: String): Shop? {
        return shops[id]
    }

    fun getShopByType(type: ShopType): Shop? {
        return shops.values.firstOrNull { it.shopType == type }
    }

    fun getCategoryById(id: String): ShopCategory? {
        return categories[id]
    }

    fun getItemById(id: String): ShopItem? {
        return items[id]
    }

    fun getCustomItem(id: String): CustomShopItem? {
        return customShopItems[id]
    }

}