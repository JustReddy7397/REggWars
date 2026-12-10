package dev.joepdulk.whaleggwars.plugin.api.game.team

import dev.joepdulk.whaleggwars.plugin.api.entity.CachedPlayer
import dev.joepdulk.whaleggwars.plugin.api.entity.GamePlayer
import dev.joepdulk.whaleggwars.plugin.api.game.Game
import org.bukkit.Location

interface GameTeam {

    val id: String
    val players: MutableList<GamePlayer>
    val cachedPlayers: MutableList<CachedPlayer>
    val size: Int
    val spawnLocation: Location
    val eggLocation: Location
    val team: Team
    var game: Game

    var isEggGone: Boolean

    fun addPlayer(player: GamePlayer)
    fun contains(player: GamePlayer): Boolean
    fun removePlayer(player: GamePlayer)

    fun getAlivePlayers(): List<GamePlayer>
    fun getSpectatorPlayers(): List<GamePlayer>


}