package dev.deftu.textile.minecraft.platform

import dev.deftu.textile.Text
import dev.deftu.textile.TextContent
import dev.deftu.textile.TextStyle
import dev.deftu.textile.minecraft.KeybindTextContent
import dev.deftu.textile.minecraft.ScoreTextContent
import dev.deftu.textile.minecraft.SelectorTextContent
import dev.deftu.textile.minecraft.TranslatableTextContent
import net.minecraft.network.chat.contents.TranslatableContents
import java.util.Optional
import net.minecraft.network.chat.Component as VanillaComponent

//? if >=1.20 {
import net.minecraft.network.chat.contents.KeybindContents
import net.minecraft.network.chat.contents.ScoreContents
import net.minecraft.network.chat.contents.SelectorContents
import net.minecraft.network.chat.MutableComponent as VanillaMutableComponent
//?} else {
/*import net.minecraft.client.Minecraft
import net.minecraft.client.Options
import net.minecraft.locale.I18n
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.Component as VanillaMutableComponent
import net.minecraft.text.LiteralText as LiteralContents
import net.minecraft.text.ScoreText as ScoreContents
import net.minecraft.text.SelectorText as SelectorContents
*///?}

//? if >=1.20.4 {
import net.minecraft.network.chat.contents.PlainTextContents as LiteralContents
//?} else if >=1.20 {
/*import net.minecraft.network.chat.contents.LiteralContents
*///?}

//? if >=26.1 {
import com.google.gson.JsonPrimitive
import com.mojang.brigadier.StringReader
import com.mojang.brigadier.exceptions.CommandSyntaxException
import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.JsonOps
import net.minecraft.commands.arguments.selector.EntitySelector
import net.minecraft.commands.arguments.selector.EntitySelectorParser
import net.minecraft.util.CompilableString
//?} else if >=1.21.2 {
/*import net.minecraft.commands.arguments.selector.SelectorPattern
*///?}

internal object VanillaContents {
    fun wrap(text: VanillaComponent, depth: Int): TextContent {
        return when (val contents = contentsOf(text)) {
            is TranslatableContents -> TranslatableTextContent(
                contents.key,
                //? if >=1.20 {
                contents.fallback,
                //?} else {
                /*null,
                *///?}
                contents.args.map { argument -> wrapArgument(argument, depth) },
            )

            is LiteralContents -> TextContent.Literal(literalOf(contents))

            //? if >=1.20
            is KeybindContents -> KeybindTextContent(contents.name)

            is ScoreContents -> ScoreTextContent(
                holderOf(contents),
                contents.objective,
                //? if <1.20
                /*contents.content?.takeIf { value -> value.isNotEmpty() },*/
            )

            is SelectorContents -> SelectorTextContent(patternOf(contents), separatorOf(contents, depth))

            else -> VanillaTextContent(text)
        }
    }

    fun convert(content: TextContent, depth: Int): VanillaMutableComponent {
        return when (content) {
            is VanillaBackedTextContent -> mutable(content.toVanillaComponent())

            is TranslatableTextContent -> translatable(
                content.key,
                content.fallback,
                content.replacements.map { replacement ->
                    if (replacement is Text) VanillaText.convertAt(replacement, depth + 1) else replacement
                }.toTypedArray()
            )

            is KeybindTextContent -> keybind(content.key)

            is ScoreTextContent -> score(content)

            is SelectorTextContent -> selector(content, depth)

            else -> {
                val styled = ContentRuns.readStyled(content)
                if (styled == null) literal(content.string) else mutable(VanillaText.convertAt(styled, depth))
            }
        }
    }

    private fun contentsOf(text: VanillaComponent): Any {
        //? if >=1.20 {
        return text.contents
        //?} else {
        /*return text
        *///?}
    }

    private fun wrapArgument(argument: Any, depth: Int): Any {
        return if (argument is VanillaComponent) VanillaText.wrapAt(argument, depth + 1) else argument
    }

    fun literal(text: String): VanillaMutableComponent {
        //? if >=1.20 {
        return VanillaComponent.literal(text)
        //?} else {
        /*return LiteralContents(text)
        *///?}
    }

    private fun translatable(key: String, fallback: String?, replacements: Array<Any>): VanillaMutableComponent {
        //? if >=1.20 {
        return VanillaComponent.translatableWithFallback(key, fallback, *replacements)
        //?} else {
        /*// 1.8.9 formats a missing key as if it were the translation, so the fallback can stand in for it.
        val resolvable = if (fallback != null && !I18n.hasTranslation(key)) fallback else key
        return TranslatableContents(resolvable, *replacements)
        *///?}
    }

    fun applyStyle(component: VanillaMutableComponent, style: TextStyle) {
        component.setStyle(VanillaStyles.apply(style, component.style))
    }

    fun keybind(key: String): VanillaMutableComponent {
        //? if >=1.20 {
        return VanillaComponent.keybind(key)
        //?} else {
        /*return literal(keybindName(key))
        *///?}
    }

    //? if <1.20 {
    /*private fun keybindName(key: String): String {
        // Throws on a dedicated server, which has no client classes, and before options are loaded.
        return runCatching {
            val binding = Minecraft.getInstance().options.keyMappings.firstOrNull { binding -> binding.name == key }
            binding?.let { Options.getKeyName(it.keyCode) }
        }.getOrNull() ?: key
    }
    *///?}

    fun score(score: ScoreTextContent): VanillaMutableComponent {
        //? if >=1.21.2 {
        // Given as a plain name, a selector such as @s would be looked up as a player called "@s".
        val selector = parseSelector(score.holder) ?: return VanillaComponent.score(score.holder, score.objective)
        return VanillaComponent.score(selector, score.objective)
        //?} else if >=1.20 {
        /*return VanillaComponent.score(score.holder, score.objective)
        *///?} else {
        /*return ScoreContents(score.holder, score.objective).also { text -> score.value?.let(text::setValue) }
        *///?}
    }

    private fun selector(content: SelectorTextContent, depth: Int): VanillaMutableComponent {
        //? if >=1.20 {
        val separator = content.separator?.let { separator -> VanillaText.convertAt(separator, depth + 1) }
        return VanillaComponent.selector(selectorOf(content.pattern), Optional.ofNullable(separator))
        //?} else {
        /*return SelectorContents(content.pattern)
        *///?}
    }

    private fun mutable(component: VanillaComponent): VanillaMutableComponent {
        //? if >=1.20 {
        return component as VanillaMutableComponent
        //?} else {
        /*return component
        *///?}
    }

    fun plainCopy(component: VanillaComponent): VanillaMutableComponent {
        //? if >=1.20 {
        return VanillaMutableComponent.create(component.contents)
        //?} else {
        /*return component.copy().also { copy ->
            copy.siblings.clear()
            copy.setStyle(Style())
        }
        *///?}
    }

    private fun literalOf(contents: LiteralContents): String {
        //? if >=1.20 {
        return contents.text()
        //?} else {
        /*return contents.rawString
        *///?}
    }

    private fun holderOf(contents: ScoreContents): String {
        //? if >=26.1 {
        return contents.name().map({ selector -> selector.source() }, { holder -> holder })
        //?} else if >=1.21.2 {
        /*return contents.name().map({ selector -> selector.pattern() }, { holder -> holder })
        *///?} else if >=1.20 {
        /*return contents.name
        *///?} else {
        /*return contents.owner
        *///?}
    }

    private fun patternOf(contents: SelectorContents): String {
        //? if >=26.1 {
        return contents.selector().source()
        //?} else if >=1.21.2 {
        /*return contents.selector().pattern()
        *///?} else {
        /*return contents.pattern
        *///?}
    }

    private fun separatorOf(contents: SelectorContents, depth: Int): Text? {
        //? if >=1.20 {
        return contents.separator.map { separator -> VanillaText.wrapAt(separator, depth + 1) }.orElse(null)
        //?} else {
        /*return null
        *///?}
    }

    //? if >=26.1 {
    // CompilableString has a private constructor, so its codec is the only way to build one.
    private val SELECTOR_CODEC: Codec<CompilableString<EntitySelector>> = CompilableString.codec { source ->
        try {
            DataResult.success(EntitySelectorParser(StringReader(source), true).parse())
        } catch (exception: CommandSyntaxException) {
            DataResult.error { "Invalid entity selector '$source': ${exception.message}" }
        }
    }

    private fun selectorOf(pattern: String): CompilableString<EntitySelector> {
        return requireNotNull(parseSelector(pattern)) { "Invalid entity selector '$pattern'" }
    }

    private fun parseSelector(pattern: String): CompilableString<EntitySelector>? {
        return SELECTOR_CODEC.parse(JsonOps.INSTANCE, JsonPrimitive(pattern)).result().orElse(null)
    }
    //?} else if >=1.21.2 {
    /*private fun selectorOf(pattern: String): SelectorPattern {
        return requireNotNull(parseSelector(pattern)) { "Invalid entity selector '$pattern'" }
    }

    private fun parseSelector(pattern: String): SelectorPattern? {
        return SelectorPattern.parse(pattern).result().orElse(null)
    }
    *///?} else if >=1.20 {
    /*private fun selectorOf(pattern: String): String {
        return pattern
    }
    *///?}
}
