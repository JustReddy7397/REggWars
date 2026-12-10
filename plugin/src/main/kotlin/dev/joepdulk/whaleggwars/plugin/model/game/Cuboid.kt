package dev.joepdulk.whaleggwars.plugin.model.game

import dev.joepdulk.whaleggwars.plugin.api.game.Region
import org.bukkit.Location
import org.bukkit.World

class Cuboid(
    highPoints: Location,
    lowPoint: Location,
    override val protect: Boolean,
    override val lowY: Double = lowPoint.y,
) : Region {

    override var isCleared: Boolean = false

    val world: World = highPoints.world

    val x1 = highPoints.blockX.coerceAtMost(lowPoint.blockX)
    val x2 = highPoints.blockX.coerceAtLeast(lowPoint.blockX)

    val y1 = highPoints.blockY.coerceAtMost(lowPoint.blockY)
    val y2 = highPoints.blockY.coerceAtLeast(lowPoint.blockY)

    val z1 = highPoints.blockZ.coerceAtMost(lowPoint.blockZ)
    val z2 = highPoints.blockZ.coerceAtLeast(lowPoint.blockZ)

    override fun isInRegion(location: Location): Boolean {
        return location.getWorld() == world
                && location.blockX >= x1
                && location.blockX <= x2
                && location.blockY >= y1
                && location.blockY <= y2
                && location.blockZ >= z1
                && location.blockZ <= z2;

    }

    override fun isProtected(): Boolean {
        if (isCleared) {
            return false
        }
        return protect
    }

    override fun clear() {
        TODO("Not yet implemented")
    }

}