package dev.joepdulk.whaleggwars.plugin.storage

import com.mongodb.ConnectionString
import com.mongodb.MongoClientSettings
import com.mongodb.client.MongoClient
import com.mongodb.client.MongoClients
import com.mongodb.client.MongoCollection
import com.mongodb.client.MongoDatabase
import com.mongodb.client.model.Filters
import com.mongodb.client.model.FindOneAndUpdateOptions
import com.mongodb.client.model.IndexOptions
import com.mongodb.client.model.Indexes
import com.mongodb.client.model.ReplaceOptions
import com.mongodb.client.model.ReturnDocument
import com.mongodb.client.model.Updates
import dev.joepdulk.whaleggwars.plugin.api.entity.PlayerProfile
import dev.joepdulk.whaleggwars.plugin.language.LanguageModule
import dev.joepdulk.whaleggwars.plugin.model.entity.PlayerProfileImpl
import dev.joepdulk.whaleggwars.plugin.plugin
import org.bson.Document
import org.bson.UuidRepresentation
import org.bson.conversions.Bson
import java.util.Optional
import java.util.UUID
import java.util.concurrent.CompletableFuture

class MongoStorage(uri: String) : Storage {

    val mongoClient: MongoClient = MongoClients.create(
        MongoClientSettings.builder()
            .applyConnectionString(ConnectionString(uri))
            .uuidRepresentation(UuidRepresentation.STANDARD)
            .build()
    )

    val database: MongoDatabase = mongoClient.getDatabase("WhaleEggWars")
    val profiles: MongoCollection<Document> = database.getCollection("profiles")

    override fun init() {
        profiles.createIndex(
            Indexes.ascending("uniqueId"),
            IndexOptions().unique(true)
        )
        profiles.createIndex(Indexes.ascending("cachedName"))
    }

    override fun saveProfile(profile: PlayerProfile) {
        val document = Document("uniqueId", profile.uniqueId)
            .append("cachedName", profile.cachedName)
            .append("language", profile.settings.language?.id)

        profiles.replaceOne(
            Filters.eq("uniqueId", profile.uniqueId),
            document,
            ReplaceOptions().upsert(true)
        )
    }

    override fun getProfile(uniqueId: UUID): CompletableFuture<Optional<PlayerProfile>> {
        return findProfile(Filters.eq("uniqueId", uniqueId))
    }

    override fun getProfile(cachedName: String): CompletableFuture<Optional<PlayerProfile>> {
        return findProfile(Filters.eq("cachedName", cachedName))
    }

    override fun getOrCreateProfile(uniqueId: UUID, cachedName: String): CompletableFuture<PlayerProfile> {
        return CompletableFuture.supplyAsync {
            val newProfile = PlayerProfileImpl(uniqueId, cachedName)
            val document = requireNotNull(
                profiles.findOneAndUpdate(
                    Filters.eq("uniqueId", uniqueId),
                    Updates.combine(
                        Updates.setOnInsert("cachedName", cachedName),
                        Updates.setOnInsert("language", newProfile.settings.language?.id)
                    ),
                    FindOneAndUpdateOptions().upsert(true).returnDocument(ReturnDocument.AFTER)
                )
            ) { "Failed to get or create profile for $uniqueId" }
            toProfile(document)
        }
    }

    private fun findProfile(filter: Bson): CompletableFuture<Optional<PlayerProfile>> {
        return CompletableFuture.supplyAsync {
            val document = profiles.find(filter).first()
                ?: return@supplyAsync Optional.empty<PlayerProfile>()

            Optional.of(toProfile(document))
        }
    }

    private fun toProfile(document: Document): PlayerProfile {
        val uniqueId = requireNotNull(document.get("uniqueId", UUID::class.java))
        val cachedName = requireNotNull(document.getString("cachedName"))
        val profile = PlayerProfileImpl(uniqueId, cachedName)

        val languageId = document.getString("language")
        profile.settings.language = if (languageId == null) {
            null
        } else {
            val languages = requireNotNull(
                plugin.moduleManager.getModule(LanguageModule::class.java)
            )
            requireNotNull(languages.get(languageId)) {
                "Unknown language: $languageId"
            }
        }
        return profile
    }
}