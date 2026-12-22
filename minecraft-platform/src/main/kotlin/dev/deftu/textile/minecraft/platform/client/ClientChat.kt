package dev.deftu.textile.minecraft.platform.client

import dev.deftu.textile.Text
import dev.deftu.textile.minecraft.platform.asVanilla

/** Shows chat lines that only this player sees. Client only, and safe to use from any thread. */
public object ClientChat {
    /** Does nothing while the game is still starting. */
    @JvmStatic
    public fun show(text: Text): ChatLine {
        val line = ChatLine(text.asVanilla())
        ClientHud.run { hud -> line.show(hud.chat) }
        return line
    }
}
