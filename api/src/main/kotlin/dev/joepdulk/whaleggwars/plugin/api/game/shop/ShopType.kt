package dev.joepdulk.whaleggwars.plugin.api.game.shop

enum class ShopType(val id: String) {

    NORMAL("normal"),
    UPGRADE("upgrade");

    companion object {

        fun getById(id: String): ShopType? {
            return entries.find { it.id == id }
        }
    }
}