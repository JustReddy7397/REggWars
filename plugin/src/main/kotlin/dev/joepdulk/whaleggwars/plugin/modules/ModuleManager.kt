package dev.joepdulk.whaleggwars.plugin.modules

import dev.joepdulk.whaleggwars.plugin.api.module.Module
import dev.joepdulk.whaleggwars.plugin.language.LanguageModule
import dev.joepdulk.whaleggwars.plugin.plugin
import dev.joepdulk.whaleggwars.plugin.utilities.Utilities
import java.io.File

class ModuleManager {

    val modules: ArrayList<Module> = ArrayList()

    fun start() {
        registerModule(LanguageModule())
        registerModule(ShopModule(plugin.settingsConfig.config))

        for (module in modules) {
            module.onEnable()
            println("Enabled module: ${module.getModuleName()}")
        }
    }

    fun stop() {
        try {
            for (module in modules) {
                module.onDisable()
                println("Disabled module: ${module.getModuleName()}")
            }
        } finally {
            Utilities.closeModuleClassLoaders()
        }
    }

    private fun registerModule(module: Module) {
        modules += module
    }

    private fun registerModule(file: File) {
        try {
            val modules = Utilities.findModules(file)

            for (module in modules) {
                val instance = module.getDeclaredConstructor().newInstance() as Module
                registerModule(instance)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun <T : Module> getModule(moduleClass: Class<T>): T {
        for (module in modules) {
            if (moduleClass.isInstance(module)) {
                return moduleClass.cast(module)
            }
        }
        throw IllegalArgumentException("Module not found: ${moduleClass.name}")
    }

}