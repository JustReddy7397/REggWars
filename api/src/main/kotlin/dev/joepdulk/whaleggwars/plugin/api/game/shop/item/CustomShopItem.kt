package dev.joepdulk.whaleggwars.plugin.api.game.shop.item

import dev.joepdulk.whaleggwars.plugin.api.entity.GamePlayer
import org.bukkit.inventory.ItemStack

/**
 * This class represents a custom shop item in the game.
 * It provides methods to manage the item's upgrades and interactions.
 */
abstract class CustomShopItem(val id: String, startedItem: ItemStack) {

    val upgrades: LinkedHashMap<Int, ItemStack> = linkedMapOf()
    val currentUpgrade: MutableMap<GamePlayer, Int> = mutableMapOf()

    init {
        addUpgrade(startedItem)
    }

    /**
     * Checks if this item is upgradable.
     *
     * @return true if this item is upgradable, false otherwise
     */
    abstract fun isUpgradable(): Boolean

    /**
     * Checks if this item is persistent after death.
     *
     * @return true if this item is persistent, false otherwise
     */
    abstract fun isPersistent(): Boolean

    /**
     * Returns the upgrade at the specified level.
     *
     * @param level the level of the upgrade
     * @return the ItemStack representing the upgrade at the specified level
     */

    fun getUpgrade(level: Int): ItemStack? {
        if (level < 0 || !upgrades.containsKey(level)) {
            return null
        }
        return upgrades[level]
    }

    /**
     * Returns the next upgrade for the specified player.
     *
     * @param player the player to get the next upgrade for
     * @return the ItemStack representing the next upgrade, or null if there is no next upgrade
     */
    fun nextUpgrade(player: GamePlayer): ItemStack? {
        if (!isUpgradable()) {
            return null
        }
        val currentLevel = currentUpgrade.getOrDefault(player, 0)
        val upgrade = getUpgrade(currentLevel) ?: return null
        currentUpgrade[player] = currentLevel + 1
        return upgrade
    }

    /**
     * Returns the previous upgrade for the specified player.
     *
     * @param player the player to get the previous upgrade for
     * @return the ItemStack representing the previous upgrade, or null if there is no previous upgrade
     */
    fun previousUpgrade(player: GamePlayer): ItemStack? {
        if (!isUpgradable()) return null
        val currentLevel = currentUpgrade.getOrDefault(player, 0)
        if (currentLevel == 0) return getUpgrade(0)
        val upgrade = getUpgrade(currentLevel - 1) ?: return null
        currentUpgrade[player] = currentLevel - 1
        return upgrade
    }

    /**
     * Returns the current upgrade for the specified player.
     * @param player the player to get the current upgrade for
     * @return the ItemStack representing the current upgrade
     */
    fun getCurrentUpgrade(player: GamePlayer): ItemStack? {
        return getUpgrade(currentUpgrade.getOrDefault(player, 0))
    }

    /**
     * Removes the specified player from the current upgrade map.
     *
     * @param player the player to remove
     */
    fun remove(player: GamePlayer) {
        currentUpgrade.remove(player)
    }

    /**
     * Defines the behavior of this item when the player dies.
     *
     * @param player the player who died
     */
    abstract fun onDeath(player: GamePlayer)

    /**
     * Defines the behavior of this item when the player respawns.
     * @param player the player who respawns
     */
    abstract fun onRespawn(player: GamePlayer)

    /**
     * Defines the behavior of this item when clicked.
     *
     * @param player the player who clicked the item
     * @param action the action performed by the player
     */
    abstract fun onClick(player: GamePlayer, action: ClickAction?)

    /**
     * Adds an upgrade to this item at the specified level.
     * @param level the level of the upgrade
     * @param upgrade the ItemStack representing the upgrade
     */
    fun addUpgrade(level: Int, upgrade: ItemStack) {
        upgrades[level] = upgrade!!
    }

    /**
     * Adds an upgrade to this item at the next level.
     * @param upgrade the ItemStack representing the upgrade
     */
    fun addUpgrade(upgrade: ItemStack) {
        upgrades[upgrades.size] = upgrade
    }

    /**
     * Removes the upgrade at the specified level.
     * @param level the level of the upgrade to remove
     */
    fun removeUpgrade(level: Int) {
        upgrades.remove(level)
    }


}