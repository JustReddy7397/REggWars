package dev.joepdulk.whaleggwars.plugin.model.item

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import dev.joepdulk.whaleggwars.plugin.model.item.texture.TextureData
import dev.joepdulk.whaleggwars.plugin.utilities.builder.LoreBuilder
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import java.nio.charset.StandardCharsets
import java.util.Base64
import java.util.UUID
import java.util.concurrent.CompletableFuture

class SkullBuilder(var uniqueId: UUID?, var texture: String?) {

    constructor(uniqueId: UUID) : this(uniqueId, null)

    constructor(texture: String) : this(null, texture)

    fun getItemStack(
        overrideName: String?,
        loreBuilder: LoreBuilder?,
        customModelData: Float
    ): CompletableFuture<ItemStack> {
        val future = CompletableFuture<ItemStack>()

        future.completeAsync {
            val builder = ItemStackBuilder(Material.PLAYER_HEAD)

            if (overrideName != null) {
                builder.setName(overrideName)
            }

            if (loreBuilder != null) {
                builder.setLore(loreBuilder)
            }

            builder.setCustomModelData(customModelData)


            if (texture != null) {
                return@completeAsync builder.setSkullTexture(texture).setCustomModelData(customModelData).build();
            }

            val player = Bukkit.getPlayer(uniqueId!!);

            if (player != null) {
                return@completeAsync builder.setSkullOwner(player).build();
            }

            return@completeAsync builder.setSkullTexture(fetchTexture()).build();
        }



        return future
    }

    fun fetchTexture(): String? {
        val textureData: TextureData = TextureData.fetchTexture(uniqueId!!) ?: return null

        val decodedValue = String(Base64.getDecoder().decode(textureData.value), StandardCharsets.UTF_8)
        val decodedJson: JsonObject = JsonParser.parseString(decodedValue).getAsJsonObject()
        val texturesWrapper: JsonObject = JsonObject()
        texturesWrapper.add("textures", decodedJson.getAsJsonObject("textures"))

        return Base64.getEncoder().encodeToString(texturesWrapper.toString().toByteArray(StandardCharsets.UTF_8))
    }
}