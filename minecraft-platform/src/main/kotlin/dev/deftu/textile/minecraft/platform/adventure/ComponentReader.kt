package dev.deftu.textile.minecraft.platform.adventure

import dev.deftu.textile.MutableText
import dev.deftu.textile.Text
import dev.deftu.textile.TextContent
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
import dev.deftu.textile.minecraft.TextColors
import dev.deftu.textile.minecraft.TranslatableTextContent
import dev.deftu.textile.minecraft.platform.ClickEvents
import dev.deftu.textile.minecraft.platform.EntityTooltipInfo
import dev.deftu.textile.minecraft.platform.HoverEvents
import dev.deftu.textile.minecraft.platform.PlatformHoverEvent
import dev.deftu.textile.minecraft.platform.VanillaContents
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.KeybindComponent
import net.kyori.adventure.text.ScoreComponent
import net.kyori.adventure.text.SelectorComponent
import net.kyori.adventure.text.TextComponent
import net.kyori.adventure.text.TranslatableComponent
import net.kyori.adventure.text.format.NamedTextColor
import net.kyori.adventure.text.format.Style
import net.kyori.adventure.text.format.TextDecoration
import net.kyori.adventure.text.event.ClickEvent as AdventureClickEvent
import net.kyori.adventure.text.event.HoverEvent as AdventureHoverEvent
import net.kyori.adventure.text.format.TextColor as AdventureTextColor
//? if <1.20
/*import net.minecraft.network.chat.HoverEvent as VanillaHoverEvent*/

//? if >=1.21.11 {
import net.minecraft.resources.Identifier
//?} else if >=1.21 {
/*import net.minecraft.resources.ResourceLocation as Identifier
*///?}

//? if >=1.21 {
import net.minecraft.core.registries.BuiltInRegistries
//?} else if >=1.20 {
/*import net.minecraft.world.entity.EntityType
*///?}

internal class ComponentReader(private val json: ComponentJson) {
    fun read(component: Component, depth: Int): MutableText {
        if (depth > TextLimits.MAX_DEPTH) {
            throw TextDepthException(depth)
        }

        val result = Text.of(contentOf(component, depth), styleOf(component.style(), depth))
        for (child in component.children()) {
            result.append(read(child, depth + 1))
        }

        return result
    }

    private fun contentOf(component: Component, depth: Int): TextContent {
        return when (component) {
            is TextComponent -> literalOf(component)

            is TranslatableComponent -> TranslatableTextContent(
                component.key(),
                component.fallback(),
                component.arguments().map { argument ->
                    val value = argument.value()
                    if (value is Component) read(value, depth + 1) else value
                }
            )

            is KeybindComponent -> KeybindTextContent(component.keybind())

            is ScoreComponent -> scoreOf(component)

            is SelectorComponent -> SelectorTextContent(
                component.pattern(),
                component.separator()?.let { separator -> read(separator, depth + 1) }
            )

            else -> {
                val bare = bareCopy(component)
                json.decode(bare)?.let { text -> VanillaContents.wrap(text, depth) } ?: AdventureTextContent(bare)
            }
        }
    }

    private fun literalOf(component: TextComponent): TextContent {
        val content = component.content()
        // A virtual component is a text component that carries more than its text.
        val bare = bareCopy(component)
        val literal = Component.text(content)
        return when {
            bare != literal || literal != bare -> AdventureTextContent(bare)
            content.isEmpty() -> TextContent.Empty
            else -> TextContent.Literal(content)
        }
    }

    // Servers stopped sending the value, but it is all that a resolved score has to show.
    @Suppress("DEPRECATION")
    private fun scoreOf(component: ScoreComponent): TextContent {
        return ScoreTextContent(component.name(), component.objective(), component.value())
    }

    private fun bareCopy(component: Component): Component {
        return component.children(emptyList()).style(Style.empty())
    }

    private fun styleOf(style: Style, depth: Int): TextStyle {
        if (style.isEmpty) {
            return TextStyle.EMPTY
        }

        val clickEvent = style.clickEvent()?.let(::clickEventOf)
        val hoverEvent = style.hoverEvent()?.let { event -> hoverEventOf(event, depth + 1) }
        val result = MCTextStyle(
            isBold = stateOf(style, TextDecoration.BOLD),
            isItalic = stateOf(style, TextDecoration.ITALIC),
            isUnderlined = stateOf(style, TextDecoration.UNDERLINED),
            isStrikethrough = stateOf(style, TextDecoration.STRIKETHROUGH),
            isObfuscated = stateOf(style, TextDecoration.OBFUSCATED),
            color = style.color()?.let(::colorOf),
            clickEvent = clickEvent,
            hoverEvent = hoverEvent,
            insertion = style.insertion(),
            font = style.font()?.asString(),
            shadowColor = AdventureShadows.read(style)
        ).build()

        val kept = mutableListOf<TextStyle.Property<*>>()
        if (clickEvent == null) {
            style.clickEvent()?.let { event -> kept.add(TextStyle.Property(AdventureProperties.CLICK_EVENT_KEY, event)) }
        }

        if (hoverEvent == null) {
            style.hoverEvent()?.let { event -> kept.add(TextStyle.Property(AdventureProperties.HOVER_EVENT_KEY, event)) }
        }

        return result.with(*kept.toTypedArray())
    }

    private fun stateOf(style: Style, decoration: TextDecoration): Boolean? {
        return when (style.decoration(decoration)) {
            TextDecoration.State.TRUE -> true
            TextDecoration.State.FALSE -> false
            TextDecoration.State.NOT_SET -> null
        }
    }

    private fun colorOf(color: AdventureTextColor): TextColor {
        val preset = if (color is NamedTextColor) TextColors.presetOrNull(color.value()) else null
        return preset ?: TextColor(color.value())
    }

    /** `null` if this Minecraft version has no such event. */
    private fun clickEventOf(event: AdventureClickEvent): ClickEvent? {
        val value = json.valueOf(event)
        val simple = when (AdventureClickEvent.Action.NAMES.key(event.action())) {
            "open_url" -> value?.let { url -> ClickEvent.OpenUrl(url) }
            "open_file" -> value?.let { path -> ClickEvent.OpenFile(path) }
            "run_command" -> value?.let { command -> ClickEvent.RunCommand(command) }
            "suggest_command" -> value?.let { command -> ClickEvent.SuggestCommand(command) }
            "change_page" -> value?.toIntOrNull()?.let { page -> ClickEvent.ChangePage(page) }
            "copy_to_clipboard" -> value?.let { content -> ClickEvent.CopyToClipboard(content) }
            else -> null
        }
        return simple ?: json.decode(Component.empty().clickEvent(event))?.style?.clickEvent?.let(ClickEvents::wrap)
    }

    /** `null` if this Minecraft version has no such event. */
    private fun hoverEventOf(event: AdventureHoverEvent<*>, depth: Int): HoverEvent? {
        return when (val value = event.value()) {
            is Component -> HoverEvent.ShowText(read(value, depth))

            is AdventureHoverEvent.ShowEntity -> entityOf(value, depth)

            //? if <1.20 {
            /*is AdventureHoverEvent.ShowItem -> LegacyItems.read(value)?.let { item -> PlatformHoverEvent.ShowItem(item) }

            is String -> HoverEvents.wrap(
                VanillaHoverEvent(VanillaHoverEvent.Action.SHOW_ACHIEVEMENT, VanillaContents.literal(value))
            )

            *///?}
            else -> json.decode(Component.empty().hoverEvent(event))?.style?.hoverEvent?.let(HoverEvents::wrap)
                // 1.20.1 reads an unknown item as air.
                //? if >=1.20
                ?.takeUnless { result -> result is PlatformHoverEvent.ShowItem && result.value.isEmpty }
        }
    }

    private fun entityOf(entity: AdventureHoverEvent.ShowEntity, depth: Int): HoverEvent? {
        val name = entity.name()?.let { name -> read(name, depth) }
        //? if >=1.21 {
        val type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.parse(entity.type().asString())).orElse(null) ?: return null
        //?} else if >=1.20 {
        /*val type = EntityType.byString(entity.type().asString()).orElse(null) ?: return null
        *///?} else {
        /*if (!LegacyEntities.isKnown(entity.type())) {
            return null
        }

        val type = LegacyEntities.typeOf(entity.type())
        *///?}
        return PlatformHoverEvent.ShowEntity(EntityTooltipInfo(type, entity.id(), name))
    }
}
