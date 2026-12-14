package dev.joepdulk.whaleggwars.plugin.model.entity

import dev.joepdulk.whaleggwars.plugin.api.entity.PlayerProfile
import dev.joepdulk.whaleggwars.plugin.api.entity.data.PlayerSettings
import dev.joepdulk.whaleggwars.plugin.model.entity.data.PlayerSettingsImpl
import java.util.UUID

class PlayerProfileImpl(override val uniqueId: UUID, override val cachedName: String) : PlayerProfile {

    override var settings: PlayerSettings = PlayerSettingsImpl()
    override var quickBuy: MutableMap<Int, String> = mutableMapOf()

}