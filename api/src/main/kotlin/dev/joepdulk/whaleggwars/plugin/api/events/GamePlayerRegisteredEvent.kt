package dev.joepdulk.whaleggwars.plugin.api.events

import dev.joepdulk.whaleggwars.plugin.api.entity.GamePlayer

class GamePlayerRegisteredEvent(val gamePlayer: GamePlayer) : EggWarsEvent(true)