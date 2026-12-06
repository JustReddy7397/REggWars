package dev.joepdulk.whaleggwars.plugin.api

import dev.joepdulk.whaleggwars.plugin.api.entity.IGamePlayer
import java.util.Optional
import java.util.UUID

class ApiProvider : EggWarsAPI {
    override fun getGamePlayer(uniqueId: UUID): Optional<IGamePlayer> {
        return Optional.empty()
    }
}