package dev.deftu.textile.minecraft.platform.adventure

import dev.deftu.textile.Text
import dev.deftu.textile.TextDepthException
import dev.deftu.textile.TextLimits
import dev.deftu.textile.TextStyle
import dev.deftu.textile.minecraft.ClickEvent
import dev.deftu.textile.minecraft.HoverEvent
import dev.deftu.textile.minecraft.KeybindTextContent
import dev.deftu.textile.minecraft.MCTextStyle
import dev.deftu.textile.minecraft.ScoreTextContent
import dev.deftu.textile.minecraft.SelectorTextContent
import dev.deftu.textile.minecraft.TextColor
import dev.deftu.textile.minecraft.TranslatableTextContent
import dev.deftu.textile.minecraft.platform.ContentRuns
import dev.deftu.textile.minecraft.platform.EntityTooltipInfo
import dev.deftu.textile.minecraft.platform.PlatformHoverEvent
import dev.deftu.textile.minecraft.platform.VanillaBackedTextContent
import dev.deftu.textile.minecraft.platform.VanillaContents
import net.kyori.adventure.key.Key
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.ScoreComponent
import net.kyori.adventure.text.TranslationArgument
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.Style
import net.kyori.adventure.text.format.TextDecoration
import net.kyori.adventure.text.event.ClickEvent as AdventureClickEvent
import net.kyori.adventure.text.event.HoverEvent as AdventureHoverEvent
import net.kyori.adventure.text.format.TextColor as AdventureTextColor

//? if >=1.20
import net.minecraft.world.entity.EntityType

internal class ComponentWriter(private val json: ComponentJson) {
    fun write(text: Text, depth: Int): Component {
        if (depth > TextLimits.MAX_DEPTH) {
            throw TextDepthException(depth)
        }

        val component = contentOf(text, depth).style(styleOf(text.style, depth))
        if (text.siblings.isEmpty()) {
            return component
        }

        return component.children(component.children() + text.siblings.map { sibling -> write(sibling, depth + 1) })
    }

    private fun contentOf(text: Text, depth: Int): Component {
        return when (val content = text.content) {
            is AdventureTextContent -> content.component

            is TranslatableTextContent -> Component.translatable()
                .key(content.key)
                .fallback(content.fallback)
                .arguments(content.replacements.map { replacement -> argumentOf(replacement, depth + 1) })
                .build()

            is KeybindTextContent -> Component.keybind(content.key)

            is ScoreTextContent -> scoreOf(content)

            is SelectorTextContent -> Component.selector(
                content.pattern,
                content.separator?.let { separator -> write(separator, depth + 1) }
            )

            is VanillaBackedTextContent -> json.encode(content.toVanillaComponent()) ?: Component.text(content.string)

            else -> {
                val styled = ContentRuns.readStyled(content)
                if (styled == null) Component.text(content.string) else write(styled, depth)
            }
        }
    }

    private fun argumentOf(replacement: Any, depth: Int): TranslationArgument {
        return when (replacement) {
            is Text -> TranslationArgument.component(write(replacement, depth))
            is Number -> TranslationArgument.numeric(replacement)
            is Boolean -> TranslationArgument.bool(replacement)
            else -> TranslationArgument.component(Component.text(replacement.toString()))
        }
    }

    // Servers stopped sending the value, but it is all that a resolved score has to show.
    @Suppress("DEPRECATION")
    private fun scoreOf(content: ScoreTextContent): ScoreComponent {
        val score = Component.score(content.holder, content.objective)
        return if (content.value != null) score.value(content.value) else score
    }

    private fun styleOf(source: TextStyle, depth: Int): Style {
        if (source.isEmpty()) {
            return Style.empty()
        }

        val style = MCTextStyle.from(source)
        val builder = Style.style()
            .decoration(TextDecoration.BOLD, TextDecoration.State.byBoolean(style.isBold))
            .decoration(TextDecoration.ITALIC, TextDecoration.State.byBoolean(style.isItalic))
            .decoration(TextDecoration.UNDERLINED, TextDecoration.State.byBoolean(style.isUnderlined))
            .decoration(TextDecoration.STRIKETHROUGH, TextDecoration.State.byBoolean(style.isStrikethrough))
            .decoration(TextDecoration.OBFUSCATED, TextDecoration.State.byBoolean(style.isObfuscated))
            .color(style.color?.let(::colorOf))
            .insertion(style.insertion)
            .font(style.font?.takeIf { font -> Key.parseable(font) }?.let { font -> Key.key(font) })
            .clickEvent(style.clickEvent?.let(::clickEventOf) ?: source.valueOf(AdventureProperties.CLICK_EVENT_KEY))
            .hoverEvent(
                style.hoverEvent?.let { event -> hoverEventOf(event, depth + 1) }
                    ?: source.valueOf(AdventureProperties.HOVER_EVENT_KEY)
            )
        style.shadowColor?.let { argb -> AdventureShadows.write(builder, argb) }
        return builder.build()
    }

    private fun colorOf(color: TextColor): AdventureTextColor {
        val named = if (color.isCustom) null else NamedTextColor.namedColor(color.rgb)
        return named ?: AdventureTextColor.color(color.rgb)
    }

    private fun clickEventOf(event: ClickEvent): AdventureClickEvent? {
        return when (event) {
            is ClickEvent.OpenUrl -> linkTo(event.url)
            is ClickEvent.OpenFile -> AdventureClickEvent.openFile(event.path)
            is ClickEvent.RunCommand -> AdventureClickEvent.runCommand(event.command)
            is ClickEvent.SuggestCommand -> AdventureClickEvent.suggestCommand(event.command)
            is ClickEvent.ChangePage -> AdventureClickEvent.changePage(event.page)
            is ClickEvent.CopyToClipboard -> AdventureClickEvent.copyToClipboard(event.value)
            else -> json.encode(holderOf(MCTextStyle().clickEvent(event)))?.clickEvent()
        }
    }

    /** `null` if Adventure rejects [url], which it does for a broken address since 5.0. */
    private fun linkTo(url: String): AdventureClickEvent? {
        return try {
            AdventureClickEvent.openUrl(url)
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    private fun hoverEventOf(event: HoverEvent, depth: Int): AdventureHoverEvent<*>? {
        return when (event) {
            is HoverEvent.ShowText -> AdventureHoverEvent.showText(write(event.value, depth))

            is PlatformHoverEvent.ShowEntity -> AdventureHoverEvent.showEntity(entityOf(event.value, depth))

            //? if <1.20 {
            /*is PlatformHoverEvent.ShowItem -> AdventureHoverEvent.showItem(LegacyItems.write(event.value))

            *///?}
            else -> json.encode(holderOf(MCTextStyle().hoverEvent(event)))?.hoverEvent()
        }
    }

    private fun entityOf(entity: EntityTooltipInfo, depth: Int): AdventureHoverEvent.ShowEntity {
        //? if >=1.20 {
        val type = Key.key(EntityType.getKey(entity.type).toString())
        //?} else {
        /*val type = LegacyEntities.keyOf(entity.type)
        *///?}
        return AdventureHoverEvent.ShowEntity.showEntity(type, entity.uuid, entity.name?.let { name -> write(name, depth) })
    }

    private fun holderOf(style: MCTextStyle) = VanillaContents.literal("").also { text ->
        VanillaContents.applyStyle(text, style.build())
    }
}
