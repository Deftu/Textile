package dev.deftu.textile.minecraft.platform

import dev.deftu.textile.Text
import dev.deftu.textile.TextStyle
import dev.deftu.textile.minecraft.ClickEvent
import dev.deftu.textile.minecraft.HoverEvent
import dev.deftu.textile.minecraft.MCAudience
import net.minecraft.network.chat.Style
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerPlayer
import net.minecraft.network.chat.ClickEvent as VanillaClickEvent
import net.minecraft.network.chat.Component as VanillaComponent
import net.minecraft.network.chat.HoverEvent as VanillaHoverEvent

//? if >=1.20 {
import net.minecraft.network.chat.FormattedText
import net.minecraft.util.FormattedCharSequence
//?}

public fun Text.asVanilla(): VanillaComponent {
    return VanillaText.convert(this)
}

public fun TextStyle.asVanilla(): Style {
    return VanillaStyles.convert(this)
}

/** `null` if this Minecraft version cannot hold the event. */
public fun ClickEvent.asVanilla(): VanillaClickEvent? {
    return ClickEvents.convert(this)
}

/** `null` for an event that is not from Textile. */
public fun HoverEvent.asVanilla(): VanillaHoverEvent? {
    return HoverEvents.convert(this)
}

public fun VanillaComponent.asTextile(): Text {
    return VanillaText.wrap(this)
}

public fun Style.asTextile(): TextStyle {
    return VanillaStyles.wrap(this)
}

public fun VanillaClickEvent.asTextile(): ClickEvent {
    return ClickEvents.wrap(this)
}

public fun VanillaHoverEvent.asTextile(): HoverEvent {
    return HoverEvents.wrap(this)
}

/** The player doesn't need Textile. */
public fun ServerPlayer.asAudience(): MCAudience {
    return VanillaAudiences.wrap(this)
}

/** Everyone who is online when something is sent. The server's console gets the chat messages too. */
public fun MinecraftServer.asAudience(): MCAudience {
    return VanillaAudiences.wrap(this)
}

//? if >=1.20 {

/** Only a component keeps its structure. Anything else becomes literal text. */
public fun FormattedText.asTextile(): Text {
    return if (this is VanillaComponent) VanillaText.wrap(this) else FormattedSequences.read(this)
}

public fun FormattedCharSequence.asTextile(): Text {
    return FormattedSequences.read(this)
}

/**
 * This sequence with [transform] applied to its styles as it is drawn.
 *
 * Runs again on every read, once for each stretch of one style, so it has to be fast.
 */
public fun FormattedCharSequence.mapStyles(transform: (Style) -> Style): FormattedCharSequence {
    return FormattedSequences.mapStyles(this, transform)
}
//?}
