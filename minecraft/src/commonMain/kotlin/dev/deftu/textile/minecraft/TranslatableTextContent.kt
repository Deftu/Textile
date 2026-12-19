package dev.deftu.textile.minecraft

import dev.deftu.textile.StringVisitable
import dev.deftu.textile.StringVisitor
import dev.deftu.textile.Text
import dev.deftu.textile.TextContent
import dev.deftu.textile.TextStyle
import kotlin.concurrent.Volatile
import kotlin.jvm.JvmField

/** Resolves through the active language each time it is visited. */
public class TranslatableTextContent(
    public val key: String,
    public val fallback: String?,
    replacements: List<Any>
) : TextContent {
    public companion object {
        @JvmField
        public val TYPE: TextContent.ContentType<TranslatableTextContent> = TextContent.ContentType("translatable")

        private val REPLACEMENTS_REGEX = "%(?:(\\d+)\\$)?([A-Za-z%]|$)".toRegex()
        private val LITERAL_PERCENT = StringVisitable.plain("%")
    }

    public val replacements: List<Any> = replacements.toList()

    override val type: TextContent.ContentType<out TextContent>
        get() = TYPE

    // One object, so that no thread sees a new language with the parts of the old one.
    @Volatile
    private var cache: Translation? = null

    public constructor(key: String, fallback: String?, replacements: Array<out Any>) :
        this(key, fallback, replacements.asList())

    public constructor(key: String, replacements: Array<out Any>) : this(key, null, replacements.asList())

    public constructor(key: String, replacements: List<Any>) : this(key, null, replacements)

    /** The [replacements] that are text. Strings count as plain text, and numbers and the like do not. */
    override val children: List<Text>
        get() = replacements.mapNotNull { replacement ->
            when (replacement) {
                is Text -> replacement
                is String -> Text.literal(replacement)
                else -> null
            }
        }

    override fun withChildren(children: List<Text>): TranslatableTextContent {
        var index = 0
        val replaced = replacements.map { replacement ->
            when (replacement) {
                is Text -> children[index++]

                is String -> {
                    val child = children[index++]
                    if (child == Text.literal(replacement)) replacement else child
                }

                else -> replacement
            }
        }
        return TranslatableTextContent(key, fallback, replaced)
    }

    override fun visit(visitor: StringVisitor.Plain) {
        for (part in parts()) {
            part.visit(visitor)
        }
    }

    override fun visit(visitor: StringVisitor.Styled, style: TextStyle) {
        for (part in parts()) {
            part.visit(visitor, style)
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }

        return other is TranslatableTextContent &&
            key == other.key &&
            fallback == other.fallback &&
            replacements == other.replacements
    }

    override fun hashCode(): Int {
        var result = key.hashCode()
        result = 31 * result + (fallback?.hashCode() ?: 0)
        result = 31 * result + replacements.hashCode()
        return result
    }

    override fun toString(): String {
        return buildString {
            append("Translatable($key)")
            if (fallback != null || replacements.isNotEmpty()) {
                append(" { ")

                if (fallback != null) {
                    append("fallback=\"$fallback\"")
                }

                if (replacements.isNotEmpty()) {
                    if (fallback != null) {
                        append(", ")
                    }

                    append("replacements=$replacements")
                }

                append(" }")
            }
        }
    }

    private fun parts(): List<StringVisitable> {
        val language = MinecraftPlatform.current.language
        cache?.let { cached ->
            if (cached.language == language) {
                return cached.parts
            }
        }

        val translated = translate()
        cache = Translation(language, translated)
        return translated
    }

    private fun translate(): List<StringVisitable> {
        val value = MinecraftPlatform.current.translate(key, fallback)
        return try {
            val parts = mutableListOf<StringVisitable>()
            parse(value, parts::add)
            parts.toList()
        } catch (_: TranslationException) {
            listOf(StringVisitable.plain(value))
        }
    }

    private fun parse(translation: String, emit: (StringVisitable) -> Unit) {
        var lastIndex = 0
        var scanPos = 0

        for (match in REPLACEMENTS_REGEX.findAll(translation)) {
            val start = match.range.first
            val end = match.range.last + 1

            if (start > scanPos) {
                val segment = translation.substring(scanPos, start)
                if ('%' in segment) {
                    throw TranslationException("Unescaped % character")
                }

                emit(StringVisitable.plain(segment))
            }

            val specifier = match.groupValues[2]
            val token = translation.substring(start, end)
            if (specifier == "%" && token == "%%") {
                emit(LITERAL_PERCENT)
            } else {
                if (specifier != "s") {
                    throw TranslationException("Unsupported format: $token")
                }

                val index = match.groupValues[1]
                val replacementIndex = if (index.isNotEmpty()) {
                    (index.toIntOrNull() ?: Int.MAX_VALUE) - 1
                } else {
                    lastIndex++
                    lastIndex - 1
                }

                emit(arg(replacementIndex))
            }

            scanPos = end
        }

        if (scanPos < translation.length) {
            val tail = translation.substring(scanPos)
            if ('%' in tail) {
                throw TranslationException("Unescaped % character")
            }

            emit(StringVisitable.plain(tail))
        }
    }

    private fun arg(index: Int): StringVisitable {
        if (index < 0 || index >= replacements.size) {
            throw TranslationException("Invalid index $index requested for $this")
        }

        return when (val item = replacements[index]) {
            is StringVisitable -> item
            else -> StringVisitable.plain(item.toString())
        }
    }

    private class Translation(val language: Any, val parts: List<StringVisitable>)
}
