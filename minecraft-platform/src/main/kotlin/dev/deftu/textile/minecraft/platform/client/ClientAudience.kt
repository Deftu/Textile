package dev.deftu.textile.minecraft.platform.client

import dev.deftu.textile.Text
import dev.deftu.textile.minecraft.MCAudience
import dev.deftu.textile.minecraft.MCTitle

//? if >=1.20 {
import dev.deftu.textile.minecraft.platform.asVanilla
//?} else {
/*import dev.deftu.textile.minecraft.toLegacyString
*///?}

/**
 * The player at this computer. Client only, and safe to use from any thread.
 *
 * Does nothing while the game is still starting.
 */
public object ClientAudience : MCAudience {
    /** Use [ClientChat.show] instead to change or remove the line later. */
    override fun sendChat(text: Text) {
        ClientChat.show(text)
    }

    override fun sendActionBar(text: Text) {
        //~ if <1.20 'asVanilla' -> 'toLegacyString'
        val message = text.asVanilla()
        ClientHud.run { hud -> hud.setOverlayMessage(message, false) }
    }

    override fun showTitle(title: MCTitle) {
        //~ if <1.20 'asVanilla' -> 'toLegacyString' {
        val main = title.title.asVanilla()
        val subtitle = title.subtitle.asVanilla()
        //~}
        ClientHud.run { hud ->
            //? if >=1.20 {
            hud.setTimes(title.fadeIn, title.stay, title.fadeOut)
            hud.setSubtitle(subtitle)
            hud.setTitle(main)
            //?} else {
            /*hud.setTitles(null, null, title.fadeIn, title.stay, title.fadeOut)
            hud.setTitles(null, subtitle, -1, -1, -1)
            hud.setTitles(main, null, -1, -1, -1)
            *///?}
        }
    }
}
