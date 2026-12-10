package dev.joepdulk.whaleggwars.plugin.model.entity

import dev.joepdulk.whaleggwars.plugin.api.entity.CombatLog
import dev.joepdulk.whaleggwars.plugin.api.entity.GamePlayer

class CombatLogImpl(
    override val attacker: GamePlayer,
) : CombatLog {

    override var defender: GamePlayer? = null
        set(value) {
            field = value
            time = System.currentTimeMillis()
        }
    override var time: Long = 0
        private set

    override fun hasTarget(): Boolean {
        return defender != null
    }

    override fun isTimeCorrect(): Boolean {
        return (System.currentTimeMillis() - time) / 1000L < 8L;
    }
}