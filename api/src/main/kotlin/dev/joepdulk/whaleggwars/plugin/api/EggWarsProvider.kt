package dev.joepdulk.whaleggwars.plugin.api

object EggWarsProvider {

    @JvmStatic
    var api: EggWarsAPI? = null

    fun setAPI(api: EggWarsAPI) {
        this.api = api
    }

}