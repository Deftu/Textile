package dev.deftu.textile.minecraft.platform.client

import net.minecraft.client.Minecraft

//? if >=26.2 {
import net.minecraft.client.gui.Hud
//?} else {
/*import net.minecraft.client.gui.Gui as Hud
*///?}

internal object ClientHud {
    /** Runs [action] on the game's thread, or not at all while the game is still starting. */
    // Minecraft declares both of these as never null, but they are until startup gets that far.
    @Suppress("SENSELESS_COMPARISON")
    fun run(action: (Hud) -> Unit) {
        val minecraft = Minecraft.getInstance()
        if (minecraft == null) {
            return
        }

        if (!minecraft.isSameThread) {
            //? if >=1.20 {
            minecraft.execute { run(action) }
            //?} else {
            /*minecraft.submit { run(action) }
            *///?}
            return
        }

        if (minecraft.gui != null) {
            //? if >=26.2 {
            action(minecraft.gui.hud)
            //?} else {
            /*action(minecraft.gui)
            *///?}
        }
    }
}
