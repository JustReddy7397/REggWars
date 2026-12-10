package dev.joepdulk.whaleggwars.plugin.listeners

import dev.joepdulk.whaleggwars.plugin.api.entity.GamePlayer
import dev.joepdulk.whaleggwars.plugin.api.events.GamePlayerRegisteredEvent
import dev.joepdulk.whaleggwars.plugin.api.events.PlayerProfileReceivedEvent
import dev.joepdulk.whaleggwars.plugin.model.entity.GamePlayerImpl
import dev.joepdulk.whaleggwars.plugin.plugin
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import java.util.logging.Level

class ConnectionListener : Listener {

    @EventHandler
    fun onPlayerJoin(event: PlayerJoinEvent) {
        val player = event.player

        plugin.storage.getOrCreateProfile(player.uniqueId, player.name)
            .thenAcceptAsync { profile ->
                PlayerProfileReceivedEvent(profile).call()
            }
            .exceptionally { error ->
                plugin.logger.severe { "Could not load profile for ${player.uniqueId}: ${error.message}" }
                error.printStackTrace()
                Bukkit.getScheduler().runTask(plugin, Runnable {
                    if (player.isOnline) {
                        player.kick()
                    }
                })
                null
            }
    }

    @EventHandler
    fun onPlayerProfileReceived(event: PlayerProfileReceivedEvent) {
        val profile = event.profile

        plugin.logger.info { "Player profile received for ${profile.cachedName}" }
        val gamePlayer = GamePlayerImpl(profile)
        val registered = GamePlayerImpl.registerPlayer(gamePlayer)

        // The server received a player profile and attempted to register GamePlayer, but it was already present.
        if (!registered) {
            return
        }

        plugin.logger.info { "Player ${profile.cachedName} was registered" }
        GamePlayerRegisteredEvent(gamePlayer).call()

    }

}