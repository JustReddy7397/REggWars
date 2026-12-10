package dev.joepdulk.whaleggwars.plugin.model.item.datatypes

import org.bukkit.persistence.PersistentDataAdapterContext
import org.bukkit.persistence.PersistentDataType
import java.nio.ByteBuffer
import java.util.*
import kotlin.ByteArray


class UUIDDataType : PersistentDataType<ByteArray, UUID> {

    override fun getPrimitiveType(): Class<ByteArray> {
        return ByteArray::class.java
    }

    override fun getComplexType(): Class<UUID> {
        return UUID::class.java
    }

    override fun toPrimitive(complex: UUID, context: PersistentDataAdapterContext): ByteArray {
        val bb: ByteBuffer = ByteBuffer.wrap(ByteArray(Long.SIZE_BYTES * 2))
        bb.putLong(complex.mostSignificantBits)
        bb.putLong(complex.leastSignificantBits)
        return bb.array()
    }

    override fun fromPrimitive(primitive: ByteArray, context: PersistentDataAdapterContext): UUID {
        val bb: ByteBuffer = ByteBuffer.wrap(primitive)
        val firstLong: Long = bb.getLong()
        val secondLong: Long = bb.getLong()
        return UUID(firstLong, secondLong)
    }
}