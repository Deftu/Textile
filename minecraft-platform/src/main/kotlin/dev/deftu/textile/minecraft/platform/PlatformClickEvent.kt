package dev.deftu.textile.minecraft.platform

import dev.deftu.textile.minecraft.ClickEvent
import net.minecraft.network.chat.ClickEvent as VanillaClickEvent

//? if >=1.21.6 {
import net.minecraft.core.Holder
import net.minecraft.nbt.Tag
import net.minecraft.resources.Identifier
import net.minecraft.server.dialog.Dialog
import java.util.Optional
//?}

/** A click event that needs game objects. */
public interface PlatformClickEvent : ClickEvent {
    //? if >=1.21.6 {
    public data class ShowDialog(public val dialog: Holder<Dialog>) : PlatformClickEvent {
        override fun toVanilla(): VanillaClickEvent {
            return VanillaClickEvent.ShowDialog(dialog)
        }
    }

    public data class Custom(public val identifier: Identifier, public val payload: Tag?) : PlatformClickEvent {
        override fun toVanilla(): VanillaClickEvent {
            return VanillaClickEvent.Custom(identifier, Optional.ofNullable(payload))
        }
    }
    //?}

    /** An event Textile has no type for, or one whose data is broken, kept as it came. */
    public data class Vanilla(public val event: VanillaClickEvent) : PlatformClickEvent {
        override fun toVanilla(): VanillaClickEvent {
            return event
        }
    }

    public fun toVanilla(): VanillaClickEvent
}
