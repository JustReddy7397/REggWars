package dev.joepdulk.whaleggwars.plugin.api.events

import dev.joepdulk.whaleggwars.plugin.api.entity.PlayerProfile

class PlayerProfileReceivedEvent(val profile: PlayerProfile) : EggWarsEvent(isAsync = true)