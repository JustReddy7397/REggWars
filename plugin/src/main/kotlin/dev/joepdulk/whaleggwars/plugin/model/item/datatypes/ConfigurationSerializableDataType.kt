package dev.joepdulk.whaleggwars.plugin.model.item.datatypes

import com.google.common.io.ByteArrayDataOutput
import org.apache.commons.io.output.ByteArrayOutputStream
import org.bukkit.configuration.serialization.ConfigurationSerializable
import org.bukkit.persistence.PersistentDataAdapterContext
import org.bukkit.persistence.PersistentDataType
import org.bukkit.util.io.BukkitObjectInputStream
import org.bukkit.util.io.BukkitObjectOutputStream
import java.io.ByteArrayInputStream

class ConfigurationSerializableDataType<T : ConfigurationSerializable>(val clazz: Class<T>) :
    PersistentDataType<ByteArray, T> {

    override fun getPrimitiveType(): Class<ByteArray> {
        return ByteArray::class.java
    }

    override fun getComplexType(): Class<T> {
        return clazz
    }

    override fun toPrimitive(
        complex: T,
        context: PersistentDataAdapterContext
    ): ByteArray {
        return ByteArrayOutputStream().use {
            BukkitObjectOutputStream(it).use { stream ->
                stream.writeObject(complex)
            }
            it.toByteArray()
        }
    }

    override fun fromPrimitive(
        primitive: ByteArray,
        context: PersistentDataAdapterContext
    ): T {
        ByteArrayInputStream(primitive).use {
            BukkitObjectInputStream(it).use { stream ->
                return stream.readObject() as T
            }
        }
    }


}