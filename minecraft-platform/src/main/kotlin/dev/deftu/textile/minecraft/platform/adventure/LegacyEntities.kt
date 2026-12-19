//? if <1.20 {
/*package dev.deftu.textile.minecraft.platform.adventure

import net.kyori.adventure.key.Key
import net.minecraft.entity.Entities

/^* 1.8.9 names entities like `EntityHorse`, which an Adventure key cannot hold. ^/
internal object LegacyEntities {
    private val PLAYER = Key.key("player")

    fun keyOf(type: String?): Key {
        return if (type == null) PLAYER else Key.key(type.lowercase())
    }

    fun isKnown(key: Key): Boolean {
        return key == PLAYER || (key.namespace() == PLAYER.namespace() && typeOf(key) != null)
    }

    /^* `null` for a player, which has no name of its own. ^/
    fun typeOf(key: Key): String? {
        return Entities.getKeys().firstOrNull { name -> name.equals(key.value(), ignoreCase = true) }
    }
}
*///?}
