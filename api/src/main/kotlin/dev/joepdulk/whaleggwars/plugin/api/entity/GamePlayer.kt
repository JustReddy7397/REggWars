package dev.joepdulk.whaleggwars.plugin.api.entity

import dev.joepdulk.whaleggwars.plugin.api.entity.data.CustomPlayerData
import dev.joepdulk.whaleggwars.plugin.api.game.Game
import dev.joepdulk.whaleggwars.plugin.api.game.team.GameTeam
import dev.joepdulk.whaleggwars.plugin.api.language.Message
import dev.joepdulk.whaleggwars.plugin.api.language.Replacable
import org.bukkit.Location
import org.bukkit.Sound
import org.bukkit.entity.Player
import java.util.*

interface GamePlayer {

    /** The unique identifier of the player. */
    val uniqueId: UUID
    /** The cached name of the player. */
    val cachedName: String

    /**
     * Whether the player is alive and participating in the game.
     *
     * This is `false` if the player has been eliminated or is spectating.
     */
    var isAlive: Boolean;
    /** Whether the player is currently spectating the game. */
    var isSpectator: Boolean
    /** The [Game] the player is currently participating in, if any. */
    var game: Game?
    /** The [GameTeam] the player is currently a member of, if any. */
    var gameTeam: GameTeam?

    /** The [CombatLog] associated with the player, if any. */
    val combatLog: CombatLog

    /** The [PlayerProfile] associated with the player. */
    var profile: PlayerProfile

    fun sendLegacyMessage(message: String)

    fun sendMessage(message: Message)

    fun sendTitle(title: Message, subTitle: Message, vararg replaceables: Replacable)

    fun sendActionBar(message: Message)

    fun sendActionBar(message: Message, vararg replaceables: Replacable)

    fun sendSound(sound: Sound, volume: Float = 1f, pitch: Float = 1f)

    fun teleport(location: Location)

    fun <T : CustomPlayerData> getCustomPlayerData(id: String): T?


    /**
     * Gets the Bukkit player associated with this game player, if available.
     *
     * @return an [Optional] containing the Bukkit player, or [Optional.empty]
     * if no player is available
     */
    fun getPlayer(): Optional<Player>
}