package dev.joepdulk.whaleggwars.plugin.utilities

import net.kyori.adventure.text.Component
import org.bukkit.entity.Player
import java.io.File
import dev.joepdulk.whaleggwars.plugin.api.module.Module
import dev.joepdulk.whaleggwars.plugin.plugin
import org.bukkit.Bukkit
import org.bukkit.Color
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.command.CommandSender
import org.bukkit.configuration.file.YamlConfiguration
import java.io.InputStreamReader
import java.lang.reflect.Modifier
import java.net.URL
import java.net.URLClassLoader
import java.util.jar.JarFile

object Utilities {
    private val moduleClassLoaders = mutableListOf<URLClassLoader>()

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
        val jarUrl = file.toURI().toURL()

        JarFile(file).use { jarFile ->
            val addonEntryYml = jarFile.getEntry("addon.yml") ?: return emptyList()
            val packageName = jarFile.getInputStream(addonEntryYml).use { inputStream ->
                InputStreamReader(inputStream).use { reader ->
                    YamlConfiguration.loadConfiguration(reader).getString("package")
                }
            }

            if (packageName.isNullOrEmpty()) {
                return emptyList()
            }

            val packagePath = "${packageName.replace('.', '/')}/"
            val loader = URLClassLoader(arrayOf(jarUrl), javaClass.classLoader)
            var keepLoaderOpen = false

            try {
                val classes = jarFile.entries().asSequence()
                    .filter { !it.isDirectory && it.name.startsWith(packagePath) && it.name.endsWith(".class") }
                    .map { it.name.removeSuffix(".class").replace('/', '.') }
                    .mapNotNull { className ->
                        try {
                            Class.forName(className, false, loader)
                        } catch (e: ClassNotFoundException) {
                            plugin.logger.warning("Could not load module class $className from ${file.name}: ${e.message}")
                            null
                        } catch (e: LinkageError) {
                            plugin.logger.warning("Could not load module class $className from ${file.name}: ${e.message}")
                            null
                        }
                    }
                    .filter {
                        Module::class.java.isAssignableFrom(it) &&
                            !it.isInterface &&
                            !Modifier.isAbstract(it.modifiers)
                    }
                    .map { it.asSubclass(Module::class.java) }
                    .toList()

                if (classes.isNotEmpty()) {
                    moduleClassLoaders += loader
                    keepLoaderOpen = true
                }
                return classes
            } finally {
                if (!keepLoaderOpen) {
                    loader.close()
                }
            }
        }
    }

    fun closeModuleClassLoaders() {
        moduleClassLoaders.forEach { loader ->
            try {
                loader.close()
            } catch (e: java.io.IOException) {
                plugin.logger.warning("Could not close module class loader: ${e.message}")
            }
        }
        moduleClassLoaders.clear()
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