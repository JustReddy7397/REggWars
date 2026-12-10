package dev.joepdulk.whaleggwars.plugin.model.item.datatypes

import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import java.util.*

object CustomPersistentDataType {

    val uuid: PersistentDataType<ByteArray, UUID>
        get() = UUIDDataType()

    val itemStack: PersistentDataType<ByteArray, ItemStack>
        get() = ConfigurationSerializableDataType(ItemStack::class.java)

    fun <E : Enum<E>> asEnum(enumClazz: Class<E>): PersistentDataType<String, E> {
        return GenericDataType(
            String::class.java,
            enumClazz,
            { name -> java.lang.Enum.valueOf(enumClazz, name) },
            { enumValue -> enumValue.name }
        )
    }

    fun getNameSpacedKey(key: String): NamespacedKey {
        return NamespacedKey("eggwars", key.lowercase())
    }

}