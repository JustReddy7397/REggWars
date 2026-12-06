package dev.joepdulk.whaleggwars.plugin.api.module

abstract class Module {

    abstract fun getModuleName(): String

    abstract fun onEnable()

    abstract fun onReload()

    abstract fun onDisable()

}