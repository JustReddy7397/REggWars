package dev.joepdulk.whaleggwars.plugin.api

import dev.joepdulk.whaleggwars.plugin.api.entity.GamePlayer
import dev.joepdulk.whaleggwars.plugin.api.game.shop.item.CustomShopItem
import java.util.Optional
import java.util.UUID

interface EggWarsAPI {

    fun getGamePlayer(uniqueId: UUID): Optional<GamePlayer>

    fun registerCustomShopItem(customItem: CustomShopItem)


}