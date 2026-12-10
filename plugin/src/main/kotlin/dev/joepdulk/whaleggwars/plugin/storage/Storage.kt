package dev.joepdulk.whaleggwars.plugin.storage

import dev.joepdulk.whaleggwars.plugin.api.entity.PlayerProfile
import java.util.Optional
import java.util.UUID
import java.util.concurrent.CompletableFuture

interface Storage {

    fun init()

    fun saveProfile(profile: PlayerProfile)

    fun getProfile(uniqueId: UUID): CompletableFuture<Optional<PlayerProfile>>

    fun getProfile(cachedName: String) : CompletableFuture<Optional<PlayerProfile>>

    fun getOrCreateProfile(uniqueId: UUID, cachedName: String): CompletableFuture<PlayerProfile>

}