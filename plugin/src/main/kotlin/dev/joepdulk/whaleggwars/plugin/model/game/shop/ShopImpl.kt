package dev.joepdulk.whaleggwars.plugin.model.game.shop

import dev.joepdulk.whaleggwars.plugin.api.entity.GamePlayer
import dev.joepdulk.whaleggwars.plugin.api.game.shop.Shop
import dev.joepdulk.whaleggwars.plugin.api.game.shop.ShopCategory
import dev.joepdulk.whaleggwars.plugin.api.game.shop.ShopType
import org.bukkit.Location
import org.bukkit.configuration.file.FileConfiguration
import org.bukkit.entity.Villager

class ShopImpl(
    private val config: FileConfiguration,
    overrideCategories: List<ShopCategory> = emptyList()
) : Shop {

    override val shopType: ShopType =
        ShopType.getById(config.getString("type").orEmpty())
            ?: throw IllegalArgumentException("Unknown shop type: ${config.getString("type")}")
    override val categories: MutableList<ShopCategory> =
        overrideCategories.toMutableList()


    override fun open(player: GamePlayer) {
        val cloned = ShopGuiImpl(config)
        cloned.open(player)
    }

    override fun spawn(location: Location) {
        location.world.spawn(location, Villager::class.java) {
            it.isSilent = true
            it.isInvulnerable = true
            it.isAware = false
        }
    }
}