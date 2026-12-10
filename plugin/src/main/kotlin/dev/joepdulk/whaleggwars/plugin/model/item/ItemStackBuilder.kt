package dev.joepdulk.whaleggwars.plugin.model.item

import com.destroystokyo.paper.profile.PlayerProfile
import com.destroystokyo.paper.profile.ProfileProperty
import dev.joepdulk.whaleggwars.plugin.model.item.datatypes.CustomPersistentDataType
import dev.joepdulk.whaleggwars.plugin.utilities.builder.LoreBuilder
import dev.joepdulk.whaleggwars.plugin.utilities.builder.TextBuilder
import io.papermc.paper.datacomponent.DataComponentTypes
import io.papermc.paper.datacomponent.item.*
import io.papermc.paper.persistence.PersistentDataContainerView
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.TextComponent
import net.kyori.adventure.text.format.TextDecoration
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import org.bukkit.Bukkit
import org.bukkit.Color
import org.bukkit.Material
import org.bukkit.attribute.Attribute
import org.bukkit.attribute.AttributeModifier
import org.bukkit.enchantments.Enchantment
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemFlag
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import org.bukkit.potion.PotionEffect
import org.bukkit.potion.PotionEffectType
import org.checkerframework.checker.index.qual.NonNegative
import org.checkerframework.common.value.qual.IntRange
import org.jetbrains.annotations.UnknownNullability
import java.util.*
import java.util.function.Consumer


class ItemStackBuilder(var itemStack: ItemStack) {

    constructor(builder: ItemStackBuilder) : this(builder.itemStack.clone())

    constructor(material: Material) : this(ItemStack(material, 1))

    constructor(material: Material, amount: Int) : this(ItemStack(material, amount))

    constructor(stack: ItemStack, clone: Boolean) : this(if (clone) stack.clone() else stack)

    fun copy(): ItemStackBuilder {
        return ItemStackBuilder(this)
    }

    fun setMaterial(material: Material?): ItemStackBuilder {
        if (material == null || itemStack.type == material) {
            return this
        }
        this.itemStack = itemStack.withType(material)
        return this
    }

    fun setName(name: String?): ItemStackBuilder {
        if (name == null) {
            return this
        }

        itemStack.setData(DataComponentTypes.ITEM_NAME, TextBuilder.text(name).build())
        return this
    }

    fun setNameIf(name: String?, condition: Boolean): ItemStackBuilder? {
        if (name == null || !condition) {
            return this
        }
        return setName(name)
    }

    fun setName(component: TextComponent?): ItemStackBuilder {
        if (component == null) {
            return this
        }

        itemStack.setData(
            DataComponentTypes.ITEM_NAME,
            component.applyFallbackStyle({ style -> style.decoration(TextDecoration.ITALIC, false) })
        )
        return this
    }

    fun setName(component: Component?): ItemStackBuilder? {
        if (component == null) {
            return null
        }
        itemStack.setData(
            DataComponentTypes.ITEM_NAME,
            component.applyFallbackStyle({ style -> style.decoration(TextDecoration.ITALIC, false) })
        )
        return this
    }

    fun setLore(builder: LoreBuilder?): ItemStackBuilder {
        if (builder == null) {
            return this
        }

        itemStack.setData(DataComponentTypes.LORE, ItemLore.lore(builder.build()))
        return this
    }

    fun setLore(block: LoreBuilder.() -> Unit): ItemStackBuilder {
        return setLore(LoreBuilder().apply(block))
    }

    fun setLoreIf(block: LoreBuilder.() -> Unit, condition: Boolean): ItemStackBuilder {
        if (!condition) {
            return this
        }
        return setLore(block)
    }

    fun addLore(block: LoreBuilder.() -> Unit): ItemStackBuilder? {
        val currentLore = itemStack.getData<ItemLore?>(DataComponentTypes.LORE)
        val currentLines: MutableList<Component> =
            currentLore?.lines() ?: mutableListOf()

        val builder = LoreBuilder()
        currentLines.forEach(Consumer { current: Component ->
            builder.line(PlainTextComponentSerializer.plainText().serialize(current))
        })
        block(builder)
        return setLore(builder)
    }

    fun addPotionEffect(type: PotionEffectType, duration: Int, amplifier: Int, color: Color): ItemStackBuilder {
        itemStack.setData(
            DataComponentTypes.POTION_CONTENTS,
            PotionContents.potionContents()
                .customColor(color)
                .addCustomEffect(
                    PotionEffect(type, duration * 20, amplifier)
                )
                .build()
        )
        return this
    }

    fun addEnchantment(enchantment: Enchantment?, level: Int): ItemStackBuilder {
        if (enchantment == null) {
            return this
        }

        val storedEnchantments: ItemEnchantments? =
            itemStack.getData<ItemEnchantments?>(DataComponentTypes.ENCHANTMENTS)
        val enchantments: MutableMap<Enchantment, Int> =
            if (storedEnchantments != null) {
                HashMap(storedEnchantments.enchantments())
            } else {
                HashMap()
            }
        enchantments[enchantment] = level

        itemStack.setData(DataComponentTypes.ENCHANTMENTS, ItemEnchantments.itemEnchantments(enchantments))

        return this
    }

    fun removeEnchantment(enchantment: Enchantment?): ItemStackBuilder {
        if (enchantment == null) {
            return this
        }

        val storedEnchantments: ItemEnchantments? =
            itemStack.getData<ItemEnchantments?>(DataComponentTypes.ENCHANTMENTS)
        if (storedEnchantments != null) {
            val enchantments: MutableMap<Enchantment, Int> = HashMap(storedEnchantments.enchantments())
            enchantments.remove(enchantment)
            itemStack.setData(DataComponentTypes.ENCHANTMENTS, ItemEnchantments.itemEnchantments(enchantments))
        }

        return this
    }

    fun addStoredEnchantment(enchantment: Enchantment?, level: Int): ItemStackBuilder {
        if (enchantment == null) {
            return this
        }

        val storedEnchantments: ItemEnchantments? =
            itemStack.getData<ItemEnchantments?>(DataComponentTypes.STORED_ENCHANTMENTS)
        val enchantments: MutableMap<Enchantment, Int> =
            if (storedEnchantments != null) HashMap(storedEnchantments.enchantments()) else HashMap()
        enchantments[enchantment] = level

        itemStack.setData(DataComponentTypes.STORED_ENCHANTMENTS, ItemEnchantments.itemEnchantments(enchantments))

        return this
    }

    fun removeStoredEnchantment(enchantment: Enchantment?): ItemStackBuilder {
        if (enchantment == null) {
            return this
        }

        val storedEnchantments: ItemEnchantments? =
            itemStack.getData<ItemEnchantments?>(DataComponentTypes.STORED_ENCHANTMENTS)
        if (storedEnchantments != null) {
            val enchantments: MutableMap<Enchantment, Int> = HashMap(storedEnchantments.enchantments())
            enchantments.remove(enchantment)
            itemStack.setData(DataComponentTypes.STORED_ENCHANTMENTS, ItemEnchantments.itemEnchantments(enchantments))
        }

        return this
    }

    fun addAttribute(attribute: Attribute?, attributeModifier: AttributeModifier): ItemStackBuilder {
        if (attribute == null) {
            return this
        }

        val modifiers: ItemAttributeModifiers? =
            itemStack.getData<ItemAttributeModifiers?>(DataComponentTypes.ATTRIBUTE_MODIFIERS)
        val attributes: MutableList<ItemAttributeModifiers.Entry> =
            if (modifiers != null) {
                ArrayList(modifiers.modifiers())
            } else {
                ArrayList()
            }

        val builder: ItemAttributeModifiers.Builder = ItemAttributeModifiers.itemAttributes()

        for (entry in attributes) {
            builder.addModifier(entry.attribute(), entry.modifier())
        }

        builder.addModifier(attribute, attributeModifier)

        itemStack.setData(DataComponentTypes.ATTRIBUTE_MODIFIERS, builder.build())

        return this
    }

    fun removeAttribute(attribute: Attribute?, attributeModifier: AttributeModifier?): ItemStackBuilder {
        if (attribute == null) {
            return this
        }

        val modifiers: ItemAttributeModifiers? =
            itemStack.getData<ItemAttributeModifiers?>(DataComponentTypes.ATTRIBUTE_MODIFIERS)
        if (modifiers != null) {
            val attributes: MutableList<ItemAttributeModifiers.Entry> = ArrayList(modifiers.modifiers())
            val builder: ItemAttributeModifiers.Builder = ItemAttributeModifiers.itemAttributes()

            for (entry in attributes) {
                if (attributeModifier == null) {
                    if (entry.attribute() != attribute) {
                        builder.addModifier(entry.attribute(), entry.modifier())
                    }
                } else {
                    if (entry.attribute() != attribute && entry.modifier() != attributeModifier) {
                        builder.addModifier(entry.attribute(), entry.modifier())
                    }
                }
            }

            itemStack.setData(DataComponentTypes.ATTRIBUTE_MODIFIERS, builder.build())
        }

        return this
    }

    fun setAttribute(attribute: Attribute?, attributeModifier: AttributeModifier): ItemStackBuilder {
        return removeAttribute(attribute, null).addAttribute(attribute, attributeModifier)
    }

    fun setAmount(amount: Int): ItemStackBuilder {
        itemStack.amount = amount
        return this
    }

    fun addItemFlags(flags: @UnknownNullability MutableList<ItemFlag?>): ItemStackBuilder {
        for (flag in flags) {
            itemStack.addItemFlags(flag!!)
        }
        return this
    }

    fun clearFlags(): ItemStackBuilder {
        for (flag in ItemFlag.entries) {
            if (itemStack.hasItemFlag(flag)) {
                itemStack.removeItemFlags(flag)
            }
        }
        return this
    }

    fun setUnbreakable(): ItemStackBuilder {
        itemStack.setData(DataComponentTypes.UNBREAKABLE)
        return this
    }

    fun removeUnbreakable(): ItemStackBuilder {
        itemStack.unsetData(DataComponentTypes.UNBREAKABLE)
        return this
    }

    fun setCustomModelData(customModelData: Float): ItemStackBuilder {
        itemStack.setData(
            DataComponentTypes.CUSTOM_MODEL_DATA, CustomModelData.customModelData()
                .addFloat(customModelData).build()
        )
        return this
    }

    fun hideTooltip(): ItemStackBuilder {
        itemStack.setData(DataComponentTypes.TOOLTIP_DISPLAY, TooltipDisplay.tooltipDisplay().hideTooltip(true).build())
        return this
    }

    fun setUnstackable(): ItemStackBuilder {
        itemStack.setData<@IntRange(from = 1L, to = 99L) Int>(DataComponentTypes.MAX_STACK_SIZE, 1)
        return this
    }

    fun setArmorColor(color: Color?): ItemStackBuilder {
        if (color == null) {
            return this
        }

        itemStack.setData(DataComponentTypes.DYED_COLOR, DyedItemColor.dyedItemColor().color(color).build())
        return this
    }

    fun setArmorColor(hexColor: String): ItemStackBuilder {
        return setArmorColor(hexToRGB(hexColor))
    }

    fun setDamage(damage: Int): ItemStackBuilder {
        itemStack.setData<@NonNegative Int>(DataComponentTypes.DAMAGE, damage)
        return this
    }

    @Suppress("UNCHECKED_CAST")
    fun setCustomData(key: String, value: Any): ItemStackBuilder {
        val nskey = CustomPersistentDataType.getNameSpacedKey(key)

        itemStack.editPersistentDataContainer {
            when (value) {
                is String -> it.set(nskey, PersistentDataType.STRING, value)
                is UUID -> {
                    val keyType = CustomPersistentDataType.getNameSpacedKey("${key}Type")
                    it.set(keyType, PersistentDataType.STRING, "UUID");
                    it.set(nskey, CustomPersistentDataType.uuid, value);
                }

                is Double -> it.set(nskey, PersistentDataType.DOUBLE, value)
                is Long -> it.set(nskey, PersistentDataType.LONG, value)
                is Int -> it.set(nskey, PersistentDataType.INTEGER, value)
                is Boolean -> it.set(nskey, PersistentDataType.BOOLEAN, value)
                is ItemStack -> {
                    val keyType = CustomPersistentDataType.getNameSpacedKey("${key}Type")
                    it.set(keyType, PersistentDataType.STRING, "ItemStack")
                    it.set(nskey, CustomPersistentDataType.itemStack, value)
                }

                is Enum<*> -> {
                    val enumClass = value.declaringJavaClass as Class<*>
                    val dataType = CustomPersistentDataType.asEnum(enumClass as Class<Nothing>)
                    it.set(nskey, dataType as PersistentDataType<String, Enum<*>>, value)
                }

                is List<*> -> {
                    val keyType = CustomPersistentDataType.getNameSpacedKey("${key}Type")
                    it.set(keyType, PersistentDataType.STRING, "List")
                    it.set(nskey, PersistentDataType.STRING, value.joinToString(","))
                }
            }
        }

        return this
    }

    fun setCustomData(pdc: PersistentDataContainerView?): ItemStackBuilder {
        if (pdc != null) {
            itemStack.editPersistentDataContainer { pdc.copyTo(it, true) }
        }

        return this
    }

    fun setSkullOwner(player: Player?): ItemStackBuilder {
        if (player == null || itemStack.type != Material.PLAYER_HEAD) {
            return this
        }


        setCustomData("skullOwner", player.uniqueId)
        val playerProfile: PlayerProfile = player.playerProfile
        val resolvableProfile: ResolvableProfile = ResolvableProfile.resolvableProfile(playerProfile)
        itemStack.setData(DataComponentTypes.PROFILE, resolvableProfile)
        return this
    }

    fun setSkullTexture(texture: String?): ItemStackBuilder {
        if (texture == null || itemStack.type != Material.PLAYER_HEAD) {
            return this
        }

        setCustomData("skullTexture", texture)
        val profile = Bukkit.createProfile(UUID.randomUUID())
        profile.setProperty(ProfileProperty("textures", texture))
        val resolvableProfile: ResolvableProfile = ResolvableProfile.resolvableProfile(profile)
        itemStack.setData(DataComponentTypes.PROFILE, resolvableProfile)
        return this
    }

    fun hasPersistentData(key: String, type: PersistentDataType<*, *>): Boolean {
        val nskey = CustomPersistentDataType.getNameSpacedKey(key)
        return itemStack.persistentDataContainer.has(nskey, type)
    }

    fun <P : Any, T : Any> getPersistentData(key: String, type: PersistentDataType<P, T>
    ): T? {
        val nskey = CustomPersistentDataType.getNameSpacedKey(key)
        return itemStack.persistentDataContainer.get(nskey, type)
    }

    fun build(): ItemStack {
        return itemStack
    }



    companion object {

        fun copy(stack: ItemStack): ItemStackBuilder {
            return ItemStackBuilder(stack, true)
        }

        fun hexToRGB(hexColor: String): Color {
            var hexColor = hexColor
            if (hexColor.startsWith("#")) {
                hexColor = hexColor.substring(1)
            }
            val r = hexColor.substring(0, 2).toInt(16)
            val g = hexColor.substring(2, 4).toInt(16)
            val b = hexColor.substring(4, 6).toInt(16)
            return Color.fromRGB(r, g, b)
        }


    }
}