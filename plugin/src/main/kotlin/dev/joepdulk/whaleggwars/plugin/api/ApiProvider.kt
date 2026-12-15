package dev.joepdulk.whaleggwars.plugin.api

import dev.joepdulk.whaleggwars.plugin.api.entity.GamePlayer
import dev.joepdulk.whaleggwars.plugin.api.game.shop.item.CustomShopItem
import dev.joepdulk.whaleggwars.plugin.modules.ShopModule
import dev.joepdulk.whaleggwars.plugin.plugin
import java.util.Optional
import java.util.UUID

class ApiProvider : EggWarsAPI {

    override fun getGamePlayer(uniqueId: UUID): Optional<GamePlayer> {
        return Optional.empty()
    }

    override fun registerCustomShopItem(customItem: CustomShopItem) {
        plugin.moduleManager.getModule(ShopModule::class.java)
            .registerCustomShopItem(customItem)
    }
}