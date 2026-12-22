package dev.deftu.textile.minecraft

import dev.deftu.textile.Text
import kotlin.jvm.JvmStatic

/** Someone who can be shown text, such as a player, everyone on a server or a group of other audiences. */
public interface MCAudience {
    public companion object {
        @JvmStatic
        public fun of(vararg audiences: MCAudience): MCAudience {
            return GroupAudience(audiences.toList())
        }

        @JvmStatic
        public fun of(audiences: Iterable<MCAudience>): MCAudience {
            return GroupAudience(audiences.toList())
        }
    }

    public fun sendChat(text: Text)

    /** Shows [text] above the hotbar for a few seconds. */
    public fun sendActionBar(text: Text)

    /** Replaces the title that is on screen, if there is one. */
    public fun showTitle(title: MCTitle)
}
