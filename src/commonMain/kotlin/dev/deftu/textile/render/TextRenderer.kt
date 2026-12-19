package dev.deftu.textile.render

import dev.deftu.textile.Text

/** Turns a [Text] into a string for one target. [MarkupRenderer] covers most targets. */
public fun interface TextRenderer {
    public fun render(text: Text): String
}
