package dev.joepdulk.whaleggwars.plugin.api.entity

import dev.joepdulk.whaleggwars.plugin.api.entity.data.PlayerSettings
import java.util.UUID

interface PlayerProfile {

    val uniqueId: UUID
    val cachedName: String

    var settings: PlayerSettings
    var quickBuy: MutableMap<Int, String>

}