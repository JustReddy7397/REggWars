package dev.joepdulk.whaleggwars.plugin.api.cosmetic

import dev.joepdulk.whaleggwars.plugin.api.module.Module

abstract class CosmeticModule(val id: Int, val name: String, val permission: String, val type: CosmeticType) : Module() {}