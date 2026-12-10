package dev.joepdulk.whaleggwars.plugin.model.item.texture

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.util.*
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class TextureData(val value: String, val signature: String) {

    companion object {
        private val client: HttpClient = HttpClient.newHttpClient()
        private val cacheExpireTime: Long = TimeUnit.HOURS.toMillis(1)
        private val textureCache: ConcurrentHashMap<UUID, CacheEntry> = ConcurrentHashMap()

        fun fetchTexture(uuid: UUID): TextureData? {

            try {
                val cacheEntry: CacheEntry? = textureCache[uuid]

                if (cacheEntry != null && !cacheEntry.isExpired()) {
                    return cacheEntry.data
                }

                val request: HttpRequest = HttpRequest.newBuilder()
                    .uri(
                        URI.create(
                            String.format(
                                "https://sessionserver.mojang.com/session/minecraft/profile/%s?unsigned=false",
                                uuid.toString().replace("-", "")
                            )
                        )
                    )
                    .GET()
                    .build();

                val response: HttpResponse<String> = client.send(request, HttpResponse.BodyHandlers.ofString())

                if (response.statusCode() != 200) {
                    return null
                }

                val root: JsonObject = JsonParser.parseString(response.body()).asJsonObject
                val properties: JsonArray = root.getAsJsonArray("properties") ?: return null

                for (element in properties) {
                    val property: JsonObject = element.asJsonObject

                    if ("textures" != property.get("name").asString) {
                        continue
                    }

                    val base64EncodedValue = property.get("value").asString
                    val signature = if (property.has("signature")) {
                        property.get("signature").asString
                    } else {
                        null
                    }

                    val textureData = TextureData(base64EncodedValue, signature!!)
                    textureCache[uuid] = CacheEntry(textureData, System.currentTimeMillis() + cacheExpireTime)

                    return textureData
                }

                return null
            } catch (ex: Exception) {
                return null
            }
        }

    }

}