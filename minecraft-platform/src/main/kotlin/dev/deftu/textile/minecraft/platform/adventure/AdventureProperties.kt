package dev.deftu.textile.minecraft.platform.adventure

import dev.deftu.textile.TextStyle
import net.kyori.adventure.text.event.ClickEvent
import net.kyori.adventure.text.event.HoverEvent

/** Events this Minecraft version cannot hold. Other renderers skip the namespace. */
internal object AdventureProperties {
    val CLICK_EVENT_KEY: TextStyle.PropertyKey<ClickEvent> = TextStyle.PropertyKey("adventure", "click_event")

    val HOVER_EVENT_KEY: TextStyle.PropertyKey<HoverEvent<*>> = TextStyle.PropertyKey("adventure", "hover_event")
}
