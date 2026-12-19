package dev.deftu.textile.minecraft.platform

import dev.deftu.textile.TextStyle
import dev.deftu.textile.minecraft.MCTextStyle
import net.minecraft.network.chat.Style

//? if >=1.21.11 {
import net.minecraft.resources.Identifier
//?} else if >=1.20 {
/*import net.minecraft.resources.ResourceLocation as Identifier
*///?}

//? if >=1.21.9
import net.minecraft.network.chat.FontDescription

public object VanillaStyles {
    //? if >=1.21.9
    private val FONT_KEY: TextStyle.PropertyKey<FontDescription> = TextStyle.PropertyKey("vanilla", "font")

    // Laid under a style, this shows which attributes it sets itself and which it leaves to its parent.
    private val EVERYTHING_ON = convert(
        MCTextStyle(
            isBold = true,
            isItalic = true,
            isUnderlined = true,
            isStrikethrough = true,
            isObfuscated = true,
            font = "textile:inherited"
        ).build()
    )

    @JvmStatic
    public fun wrap(style: Style): TextStyle {
        return wrapAt(style, 0)
    }

    @JvmStatic
    public fun convert(style: TextStyle): Style {
        return apply(style, emptyStyle())
    }

    /** Returns [vanilla] with everything that [style] sets. */
    @JvmStatic
    public fun apply(style: TextStyle, vanilla: Style): Style {
        if (style.isEmpty()) {
            return vanilla
        }

        val source = MCTextStyle.from(style)
        var result = vanilla
        //~ if <1.20 'result.with' -> 'result.set' {
        source.isBold?.let { result = result.withBold(it) }
        source.isItalic?.let { result = result.withItalic(it) }
        source.isUnderlined?.let { result = result.withUnderlined(it) }
        source.isStrikethrough?.let { result = result.withStrikethrough(it) }
        source.isObfuscated?.let { result = result.withObfuscated(it) }
        //? if >=1.20 {
        source.color?.let { result = result.withColor(VanillaColors.convert(it)) }
        //?} else {
        /*source.color?.let { result = result.withColor(VanillaColors.convertFormatting(it)) }
        *///?}
        source.clickEvent?.let(ClickEvents::convert)?.let { result = result.withClickEvent(it) }
        source.hoverEvent?.let(HoverEvents::convert)?.let { result = result.withHoverEvent(it) }
        source.insertion?.let { result = result.withInsertion(it) }
        //~}
        //? if >=1.21.9 {
        style.valueOf(FONT_KEY)?.let { result = result.withFont(it) }
        source.font?.let(Identifier::tryParse)?.let { result = result.withFont(FontDescription.Resource(it)) }
        //?} else if >=1.20 {
        /*source.font?.let(Identifier::tryParse)?.let { result = result.withFont(it) }
        *///?}
        //? if >=1.21.4
        source.shadowColor?.let { result = result.withShadowColor(it) }
        return result
    }

    internal fun wrapAt(style: Style, depth: Int): TextStyle {
        //? if >=1.20 {
        if (style.isEmpty) {
        //?} else {
        /*// isEmpty leaves the insertion out.
        if (style.isEmpty && style.insertion == null) {
        *///?}
            return TextStyle.EMPTY
        }

        //? if >=1.20 {
        val own = style
        val inherited = style.applyTo(EVERYTHING_ON)
        //?} else {
        /*// Despite the names, copy() writes inherited values into the result and deepCopy() does not.
        val own = style.deepCopy().setParent(emptyStyle())
        val inherited = style.deepCopy().setParent(EVERYTHING_ON)
        *///?}
        //? if >=1.21.9 {
        val font = own.font.takeIf { font -> font != FontDescription.DEFAULT || font == inherited.font }
        //?} else if >=1.20 {
        /*val font = own.font.takeIf { font -> font != Style.DEFAULT_FONT || font == inherited.font }
        *///?}
        val result = MCTextStyle(
            isBold = declared(own.isBold, inherited.isBold),
            isItalic = declared(own.isItalic, inherited.isItalic),
            isUnderlined = declared(own.isUnderlined, inherited.isUnderlined),
            isStrikethrough = declared(own.isStrikethrough, inherited.isStrikethrough),
            isObfuscated = declared(own.isObfuscated, inherited.isObfuscated),
            //? if >=1.20 {
            color = own.color?.let(VanillaColors::wrap),
            //?} else {
            /*color = own.color?.let(VanillaColors::wrapFormatting),
            *///?}
            clickEvent = own.clickEvent?.let(ClickEvents::wrap),
            hoverEvent = own.hoverEvent?.let { event -> HoverEvents.wrapAt(event, depth + 1) },
            insertion = own.insertion,
            //? if >=1.21.9 {
            font = (font as? FontDescription.Resource)?.id()?.toString(),
            //?} else if >=1.20 {
            /*font = font?.toString(),
            *///?}
            //? if >=1.21.4
            shadowColor = own.shadowColor,
        ).build()
        //? if >=1.21.9 {
        // Only resource fonts have an identifier.
        return if (font == null || font is FontDescription.Resource) result else result.with(TextStyle.Property(FONT_KEY, font))
        //?} else {
        /*return result
        *///?}
    }

    private fun declared(own: Boolean, inherited: Boolean): Boolean? {
        return if (own || !inherited) own else null
    }

    private fun emptyStyle(): Style {
        //? if >=1.20 {
        return Style.EMPTY
        //?} else {
        /*return Style()
        *///?}
    }
}
