package dev.deftu.textile.minecraft

import dev.deftu.textile.Text

/** What shows up over hovered text. Textile's mod adds items and entities. */
public interface HoverEvent {
    public data class ShowText(public val value: Text) : HoverEvent
}
