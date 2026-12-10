package dev.joepdulk.whaleggwars.plugin.api

import dev.joepdulk.whaleggwars.plugin.api.entity.GamePlayer
import java.util.Optional
import java.util.UUID

class ApiProvider : EggWarsAPI {
    override fun getGamePlayer(uniqueId: UUID): Optional<GamePlayer> {
        return Optional.empty()
    }
}