package dev.joepdulk.whaleggwars.plugin.api

import dev.joepdulk.whaleggwars.plugin.api.entity.IGamePlayer
import java.util.Optional
import java.util.UUID

interface EggWarsAPI {

    fun getGamePlayer(uniqueId: UUID): Optional<IGamePlayer>

}