package dev.joepdulk.whaleggwars.plugin.utilities

import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import java.io.File
import dev.joepdulk.whaleggwars.plugin.api.module.Module
import org.bukkit.command.CommandSender
import org.bukkit.configuration.file.YamlConfiguration
import java.io.InputStreamReader
import java.net.URL
import java.net.URLClassLoader
import java.util.jar.JarFile

object Utilities {

    fun Player.sendLanguageMessage(message: Component) {
        sendMessage { message }
    }

    fun findModules(file: File): List<Class<out Module>> {
        val classes: MutableList<Class<out Module>> = mutableListOf()

        val jarUrl = file.toURI().toURL()

        JarFile(file).use { jarFile ->
            URLClassLoader(arrayOf(jarUrl), javaClass.classLoader)
                .use { loader ->
                    val addonEntryYml = jarFile.getEntry("addon.yml") ?: return classes

                    var mainClassName: String? = null

                    jarFile.getInputStream(addonEntryYml)
                        .use { inputStream ->
                            InputStreamReader(inputStream).use { reader ->
                                val config = YamlConfiguration.loadConfiguration(reader)
                                mainClassName = config.getString("main-class")
                            }
                        }


                    if (mainClassName.isNullOrEmpty()) {
                        return classes
                    }

                    try {
                        val loadedClass = Class.forName(mainClassName, true, loader)
                        if (Module::class.java.isAssignableFrom(loadedClass)) {
                            classes += loadedClass.asSubclass(Module::class.java)
                        }
                    } catch (e: ClassNotFoundException) {
                    } catch (e: NoClassDefFoundError) {
                    }
                }
        }
        return classes
    }

}