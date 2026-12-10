package dev.joepdulk.whaleggwars.plugin.model.item.datatypes

import org.bukkit.persistence.PersistentDataAdapterContext
import org.bukkit.persistence.PersistentDataContainer
import org.bukkit.persistence.PersistentDataType

class GenericDataType<T : Any, Z : Any>(
    private val primitiveType: Class<T>,
    private val complexType: Class<Z>,
    private val toComplex: (T) -> Z,
    private val toPrimitive: (Z) -> T
) : PersistentDataType<T, Z> {

    init {
        require(primitiveType in allowedTypes) {
            "Not a valid primitive type: ${primitiveType.name}. " +
                "Valid primitive types are: ${allowedTypes.joinToString { it.simpleName }}"
        }
    }

    override fun getPrimitiveType(): Class<T> = primitiveType

    override fun getComplexType(): Class<Z> = complexType

    override fun toPrimitive(
        complex: Z,
        context: PersistentDataAdapterContext
    ): T = toPrimitive(complex)

    override fun fromPrimitive(
        primitive: T,
        context: PersistentDataAdapterContext
    ): Z = toComplex(primitive)

    companion object {
        private val allowedTypes: Set<Class<*>> = setOf(
            Byte::class.java,
            ByteArray::class.java,
            Double::class.java,
            Float::class.java,
            Int::class.java,
            IntArray::class.java,
            Long::class.java,
            LongArray::class.java,
            Short::class.java,
            String::class.java,
            PersistentDataContainer::class.java,
            Array<PersistentDataContainer>::class.java
        )
    }
}