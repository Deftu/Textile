package dev.deftu.textile.compose.minecraft

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.font.FontFamily
import dev.deftu.textile.StyleMapping
import dev.deftu.textile.compose.ComposeTextStyleProperties
import dev.deftu.textile.minecraft.ClickEvent
import dev.deftu.textile.minecraft.MCTextStyleProperties
import dev.deftu.textile.minecraft.TextColor

/**
 * Turns Minecraft styles into Compose ones: bold, italic, underline, strikethrough, colour, font and
 * clicks. Compose has nothing like obfuscated text, hover events or insertion, and a shadow would
 * need to know the font size, so those are left alone.
 */
public object MCComposeMapping {
    private const val CLICK_TAG = "minecraft:click_event"

    /** Only web links can be clicked, and Minecraft's fonts are ignored. */
    public val DEFAULT: StyleMapping = invoke()

    /**
     * Create this once and keep it, since every mapping makes its own click handlers.
     *
     * @param color for example to keep dark colours readable on a dark background.
     * @param font finds the font for an identifier such as `minecraft:uniform`, or `null` to ignore it.
     * @param onClick gets every click event, web links too. Without it, `http` and `https` links open
     * in the browser and nothing else can be clicked.
     */
    public operator fun invoke(
        color: (TextColor) -> Color = ::opaque,
        font: (String) -> FontFamily? = { null },
        onClick: ((ClickEvent) -> Unit)? = null
    ): StyleMapping {
        return StyleMapping {
            map(MCTextStyleProperties.BOLD_KEY) { enabled -> ComposeTextStyleProperties.bold(enabled) }
            map(MCTextStyleProperties.ITALIC_KEY) { enabled -> ComposeTextStyleProperties.italic(enabled) }
            map(MCTextStyleProperties.UNDERLINED_KEY, ComposeTextStyleProperties.UNDERLINED_KEY)
            map(MCTextStyleProperties.STRIKETHROUGH_KEY, ComposeTextStyleProperties.STRIKETHROUGH_KEY)
            map(MCTextStyleProperties.COLOR_KEY) { value -> ComposeTextStyleProperties.color(color(value)) }
            map(MCTextStyleProperties.FONT_KEY) { id -> font(id)?.let(ComposeTextStyleProperties::fontFamily) }
            map(MCTextStyleProperties.CLICK_EVENT_KEY) { event ->
                link(event, onClick)?.let { link -> ComposeTextStyleProperties.link(link) }
            }
        }
    }

    private fun opaque(color: TextColor): Color {
        return Color(color.red, color.green, color.blue)
    }

    private fun link(event: ClickEvent, onClick: ((ClickEvent) -> Unit)?): LinkAnnotation? {
        if (onClick != null) {
            return LinkAnnotation.Clickable(CLICK_TAG) { onClick(event) }
        }

        // The text may come from a server, and other schemes can open files or programs.
        return (event as? ClickEvent.OpenUrl)
            ?.takeIf { link -> isWebAddress(link.url) }
            ?.let { link -> LinkAnnotation.Url(link.url) }
    }

    private fun isWebAddress(url: String): Boolean {
        return url.startsWith("https://", ignoreCase = true) || url.startsWith("http://", ignoreCase = true)
    }
}
