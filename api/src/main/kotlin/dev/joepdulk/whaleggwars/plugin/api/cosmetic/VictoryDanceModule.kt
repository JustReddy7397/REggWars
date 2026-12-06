package dev.joepdulk.whaleggwars.plugin.api.cosmetic

abstract class VictoryDanceModule(id: Int, name: String, permission: String) : CosmeticModule(id, name, permission, CosmeticType.VICTORY_DANCE) {

    abstract override fun onEnable()

    abstract override fun onDisable()

    override fun onReload() {}

}