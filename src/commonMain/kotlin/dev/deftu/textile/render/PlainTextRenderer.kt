package dev.deftu.textile.render

import dev.deftu.textile.Text

public object PlainTextRenderer : TextRenderer {
    override fun render(text: Text): String {
        return text.string
    }
}
