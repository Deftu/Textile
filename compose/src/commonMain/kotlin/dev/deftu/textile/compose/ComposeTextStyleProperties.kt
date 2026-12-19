package dev.deftu.textile.compose

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.unit.TextUnit
import dev.deftu.textile.TextStyle

public object ComposeTextStyleProperties {
    public const val NAMESPACE: String = "compose"

    public val COLOR_KEY: TextStyle.PropertyKey<Color> = key("color")
    public val BACKGROUND_KEY: TextStyle.PropertyKey<Color> = key("background")
    public val FONT_SIZE_KEY: TextStyle.PropertyKey<TextUnit> = key("font_size")
    public val FONT_WEIGHT_KEY: TextStyle.PropertyKey<FontWeight> = key("font_weight")
    public val FONT_STYLE_KEY: TextStyle.PropertyKey<FontStyle> = key("font_style")
    public val FONT_FAMILY_KEY: TextStyle.PropertyKey<FontFamily> = key("font_family")
    public val LETTER_SPACING_KEY: TextStyle.PropertyKey<TextUnit> = key("letter_spacing")
    public val BASELINE_SHIFT_KEY: TextStyle.PropertyKey<BaselineShift> = key("baseline_shift")
    public val SHADOW_KEY: TextStyle.PropertyKey<Shadow> = key("shadow")
    public val UNDERLINED_KEY: TextStyle.PropertyKey<Boolean> = key("underlined")
    public val STRIKETHROUGH_KEY: TextStyle.PropertyKey<Boolean> = key("strikethrough")
    public val LINK_KEY: TextStyle.PropertyKey<LinkAnnotation> = key("link")

    /** For everything without a key of its own. The other keys win over it. */
    public val SPAN_STYLE_KEY: TextStyle.PropertyKey<SpanStyle> = key("span_style")

    public fun color(color: Color): TextStyle.Property<Color> {
        return TextStyle.Property(COLOR_KEY, color)
    }

    public fun background(background: Color): TextStyle.Property<Color> {
        return TextStyle.Property(BACKGROUND_KEY, background)
    }

    public fun fontSize(fontSize: TextUnit): TextStyle.Property<TextUnit> {
        return TextStyle.Property(FONT_SIZE_KEY, fontSize)
    }

    public fun fontWeight(fontWeight: FontWeight): TextStyle.Property<FontWeight> {
        return TextStyle.Property(FONT_WEIGHT_KEY, fontWeight)
    }

    public fun fontStyle(fontStyle: FontStyle): TextStyle.Property<FontStyle> {
        return TextStyle.Property(FONT_STYLE_KEY, fontStyle)
    }

    public fun fontFamily(fontFamily: FontFamily): TextStyle.Property<FontFamily> {
        return TextStyle.Property(FONT_FAMILY_KEY, fontFamily)
    }

    public fun letterSpacing(letterSpacing: TextUnit): TextStyle.Property<TextUnit> {
        return TextStyle.Property(LETTER_SPACING_KEY, letterSpacing)
    }

    public fun baselineShift(baselineShift: BaselineShift): TextStyle.Property<BaselineShift> {
        return TextStyle.Property(BASELINE_SHIFT_KEY, baselineShift)
    }

    public fun shadow(shadow: Shadow): TextStyle.Property<Shadow> {
        return TextStyle.Property(SHADOW_KEY, shadow)
    }

    /** Sets the font weight to bold or normal. */
    public fun bold(enabled: Boolean = true): TextStyle.Property<FontWeight> {
        return fontWeight(if (enabled) FontWeight.Bold else FontWeight.Normal)
    }

    /** Sets the font style to italic or normal. */
    public fun italic(enabled: Boolean = true): TextStyle.Property<FontStyle> {
        return fontStyle(if (enabled) FontStyle.Italic else FontStyle.Normal)
    }

    public fun underlined(enabled: Boolean = true): TextStyle.Property<Boolean> {
        return TextStyle.Property(UNDERLINED_KEY, enabled)
    }

    public fun strikethrough(enabled: Boolean = true): TextStyle.Property<Boolean> {
        return TextStyle.Property(STRIKETHROUGH_KEY, enabled)
    }

    public fun link(link: LinkAnnotation): TextStyle.Property<LinkAnnotation> {
        return TextStyle.Property(LINK_KEY, link)
    }

    public fun link(url: String): TextStyle.Property<LinkAnnotation> {
        return link(LinkAnnotation.Url(url))
    }

    public fun spanStyle(spanStyle: SpanStyle): TextStyle.Property<SpanStyle> {
        return TextStyle.Property(SPAN_STYLE_KEY, spanStyle)
    }

    private fun <T> key(name: String): TextStyle.PropertyKey<T> {
        return TextStyle.PropertyKey(NAMESPACE, name)
    }
}
