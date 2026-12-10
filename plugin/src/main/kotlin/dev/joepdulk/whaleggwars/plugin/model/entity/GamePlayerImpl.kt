package dev.joepdulk.whaleggwars.plugin.model.entity

import dev.joepdulk.whaleggwars.plugin.api.entity.CombatLog
import dev.joepdulk.whaleggwars.plugin.api.entity.GamePlayer
import dev.joepdulk.whaleggwars.plugin.api.entity.data.CustomPlayerData
import dev.joepdulk.whaleggwars.plugin.api.entity.PlayerProfile
import dev.joepdulk.whaleggwars.plugin.api.game.Game
import dev.joepdulk.whaleggwars.plugin.api.game.team.GameTeam
import dev.joepdulk.whaleggwars.plugin.api.language.Message
import dev.joepdulk.whaleggwars.plugin.api.language.Replacable
import dev.joepdulk.whaleggwars.plugin.utilities.builder.TextBuilder
import org.bukkit.Bukkit
import org.bukkit.Location
import org.bukkit.Sound
import org.bukkit.entity.Player
import java.util.Optional
import java.util.UUID

class GamePlayerImpl(
    override var profile: PlayerProfile,
) : GamePlayer {

    override val uniqueId: UUID = profile.uniqueId
    override val cachedName: String = profile.cachedName
    override var isAlive: Boolean = false;
    override var isSpectator: Boolean = false;
    override var game: Game? = null;
    override var gameTeam: GameTeam? = null;
    override val combatLog: CombatLog = CombatLogImpl(this);

    override fun sendLegacyMessage(message: String) {
        getPlayer().ifPresent { it.sendMessage(TextBuilder.text(message).build()) }
    }

    override fun sendMessage(message: Message) {
        val language = profile.settings.language ?: return
        language.sendMessage(this, message)
    }

    override fun sendTitle(
        title: Message,
        subTitle: Message,
        vararg replaceables: Replacable
    ) {
        val language = profile.settings.language ?: return
        language.sendTitle(this, title, subTitle, *replaceables)
    }

    override fun sendActionBar(message: Message) {
        val language = profile.settings.language ?: return
        language.sendActionBar(this, message)
    }

    override fun sendActionBar(
        message: Message,
        vararg replaceables: Replacable
    ) {
        val language = profile.settings.language ?: return
        language.sendActionBar(this, message, *replaceables)
    }

    override fun sendSound(sound: Sound, volume: Float, pitch: Float) {
        getPlayer().ifPresent { it.playSound(it.location, sound, volume, pitch) }
    }

    override fun teleport(location: Location) {
        getPlayer().ifPresent { it.teleport(location) }
    }

    override fun <T : CustomPlayerData> getCustomPlayerData(id: String): T? {
        TODO("Not yet implemented")
    }

    override fun getPlayer(): Optional<Player> {
        return Optional.ofNullable(Bukkit.getPlayer(uniqueId))
    }

    companion object {
        private val players: MutableMap<UUID, GamePlayer> = mutableMapOf()

        fun getPlayer(uniqueId: UUID): Optional<GamePlayer> {
            return Optional.ofNullable(players[uniqueId])
        }

        fun registerPlayer(player: GamePlayer): Boolean {
            if (!players.containsKey(player.uniqueId) && player.getPlayer().isPresent) {
                players[player.uniqueId] = player
                return true
            }
            return false
        }

        fun unregisterPlayer(player: GamePlayer) {
            players.remove(player.uniqueId)
        }

    }


}