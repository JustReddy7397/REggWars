package dev.joepdulk.whaleggwars.plugin.model.game.team

import dev.joepdulk.whaleggwars.plugin.api.entity.CachedPlayer
import dev.joepdulk.whaleggwars.plugin.api.entity.GamePlayer
import dev.joepdulk.whaleggwars.plugin.api.game.Game
import dev.joepdulk.whaleggwars.plugin.api.game.team.GameTeam
import dev.joepdulk.whaleggwars.plugin.api.game.team.Team
import dev.joepdulk.whaleggwars.plugin.utilities.Utilities
import org.bukkit.Location
import org.bukkit.configuration.ConfigurationSection

class GameTeamImpl(
    override val id: String,
    section: ConfigurationSection,
    override var game: Game,
) : GameTeam {

    override val players: MutableList<GamePlayer> = mutableListOf()
    override val cachedPlayers: MutableList<CachedPlayer> = mutableListOf()
    override val size: Int
        get() = players.size
    override val spawnLocation: Location =
        Utilities.fromStringLocation(requireNotNull(section.getString("spawn")) { "Missing team spawn location" })
    override val eggLocation: Location =
        Utilities.fromStringLocation(requireNotNull(section.getString("egg")) { "Missing team egg location" })
    override val team: Team =
        requireNotNull(Team.fromIdentifier(id)) { "Unknown team identifier: $id" }
    override var isEggGone: Boolean = false

    override fun addPlayer(player: GamePlayer) {
        if (contains(player)) {
            return
        }
        players.add(player)
    }

    override fun contains(player: GamePlayer): Boolean {
        return players.contains(player)
    }

    override fun removePlayer(player: GamePlayer) {
        players.remove(player)
    }

    override fun getAlivePlayers(): List<GamePlayer> {
        return players.filter { !it.isSpectator }
    }

    override fun getSpectatorPlayers(): List<GamePlayer> {
        return players.filter { it.isSpectator }
    }
}