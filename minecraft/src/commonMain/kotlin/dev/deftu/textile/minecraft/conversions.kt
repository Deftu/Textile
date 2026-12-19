package dev.deftu.textile.minecraft

import dev.deftu.textile.Text

/** Click and hover events have no legacy form and are dropped. */
public fun Text.toLegacyString(renderer: LegacyTextRenderer = LegacyTextRenderer.DEFAULT): String {
    return renderer.render(this)
}
