package dev.joepdulk.whaleggwars.plugin.utilities

import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import java.io.File
import dev.joepdulk.whaleggwars.plugin.api.module.Module
import org.bukkit.Bukkit
import org.bukkit.Color
import org.bukkit.Location
import org.bukkit.Material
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

    fun toStringLocation(location: Location): String {
        if (location.world == null) return ""
        return "${location.world.name} : ${location.x} : ${location.y} : ${location.z}"
    }

    fun fromStringLocation(locationString: String): Location {
        val parts = locationString.split(" : ")
        val worldName = parts[0]
        val x = parts[1].toDouble()
        val y = parts[2].toDouble()
        val z = parts[3].toDouble()
        val world = Bukkit.getWorld(worldName)
        return Location(world, x, y, z)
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

    fun getWoolMaterialByColor(color: Color): Material {
        return when (color) {
            Color.RED -> Material.RED_WOOL
            Color.BLUE -> Material.BLUE_WOOL
            Color.GREEN -> Material.GREEN_WOOL
            Color.YELLOW -> Material.YELLOW_WOOL
            Color.AQUA -> Material.LIGHT_BLUE_WOOL
            Color.PURPLE -> Material.PURPLE_WOOL
            Color.WHITE -> Material.WHITE_WOOL
            Color.BLACK -> Material.BLACK_WOOL
            Color.ORANGE -> Material.ORANGE_WOOL
            Color.GRAY -> Material.GRAY_WOOL
            Color.LIME -> Material.LIME_WOOL
            Color.MAROON -> Material.RED_WOOL
            Color.NAVY -> Material.BLUE_WOOL
            Color.OLIVE -> Material.GREEN_WOOL
            Color.SILVER -> Material.LIGHT_GRAY_WOOL
            Color.TEAL -> Material.CYAN_WOOL
            Color.FUCHSIA -> Material.PINK_WOOL
            else -> Material.WHITE_WOOL
        }
    }

}