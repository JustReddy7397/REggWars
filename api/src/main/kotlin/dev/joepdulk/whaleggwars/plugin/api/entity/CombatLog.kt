package dev.joepdulk.whaleggwars.plugin.api.entity

interface CombatLog {

    val attacker: GamePlayer
    var defender: GamePlayer?
    val time: Long

    fun hasTarget(): Boolean

    fun isTimeCorrect() : Boolean

}