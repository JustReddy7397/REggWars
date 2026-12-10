package dev.joepdulk.whaleggwars.plugin.api.entity.data

import com.azure.json.JsonSerializable
import com.google.gson.JsonDeserializer

interface CustomPlayerData : JsonSerializable<CustomPlayerData>, JsonDeserializer<CustomPlayerData> {

    val id: String

}