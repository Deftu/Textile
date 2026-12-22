package dev.deftu.textile.minecraft.platform

import dev.deftu.textile.minecraft.MCAudience
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer

/** Audiences on the server side. They are safe to use from any thread, and players don't need Textile. */
public object VanillaAudiences {
    @JvmStatic
    public fun wrap(player: ServerPlayer): MCAudience {
        return PlayerAudience(player)
    }

    /** Everyone who is online when something is sent. The server's console gets the chat messages too. */
    @JvmStatic
    public fun wrap(server: MinecraftServer): MCAudience {
        return ServerAudience(server)
    }
}
