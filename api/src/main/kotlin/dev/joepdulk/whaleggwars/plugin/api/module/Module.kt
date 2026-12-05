package dev.joepdulk.whaleggwars.plugin.api.module

abstract class Module {

    abstract fun getModuleName(): String

    abstract fun onEnable()

    abstract fun onDisable()

    fun poop() {
        println("poop")
    }



}