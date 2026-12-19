package dev.deftu.textile.ansi

import dev.deftu.textile.MutableText
import dev.deftu.textile.Text
import dev.deftu.textile.TextStyle
import dev.deftu.textile.TextStyleBuilder
import dev.deftu.textile.render.CollapseMode
import dev.deftu.textile.render.MarkupRenderer
import dev.deftu.textile.render.TextRenderer
import kotlin.jvm.JvmOverloads
import kotlin.jvm.JvmStatic

public object AnsiText {
    public const val ESC: String = "\u001B"

    public const val RESET: String = "\u001B[0m"

    // Kotlin/JS compiles this with the unicode flag, where an unescaped `]` is a syntax error.
    private val ANSI_PATTERN: Regex =
        Regex("\u001B\\[[0-9;?]*[ -/]*[@-~]|\u001B\\][^\u0007\u001B]*(?:\u0007|\u001B\\\\)")

    public operator fun invoke(baseStyle: TextStyle = TextStyle.EMPTY, block: AnsiTextBuilder.() -> Unit): MutableText {
        return AnsiTextBuilder(style = baseStyle).apply(block).build()
    }

    public operator fun invoke(baseStyle: TextStyleBuilder, block: AnsiTextBuilder.() -> Unit): MutableText {
        return invoke(baseStyle.build(), block)
    }

    @JvmStatic
    @JvmOverloads
    public fun renderer(
        colorLevel: ColorLevel = ColorLevel.TRUECOLOR,
        mode: CollapseMode = CollapseMode.AUTO
    ): TextRenderer {
        return MarkupRenderer(AnsiSyntax(colorLevel), mode)
    }

    @JvmStatic
    @JvmOverloads
    public fun render(
        text: Text,
        colorLevel: ColorLevel = ColorLevel.TRUECOLOR,
        mode: CollapseMode = CollapseMode.AUTO
    ): String {
        return renderer(colorLevel, mode).render(text)
    }

    /** Removes the control characters a terminal would act on. Keeps newlines and tabs. */
    @JvmStatic
    public fun sanitize(content: String): String {
        if (!content.any(::isControl)) {
            return content
        }

        return buildString(content.length) {
            for (character in content) {
                if (!isControl(character)) {
                    append(character)
                }
            }
        }
    }

    /** Makes [url] safe inside an OSC 8 hyperlink, which a control character would end early. */
    @JvmStatic
    public fun sanitizeUrl(url: String): String {
        return buildString(url.length) {
            for (character in url) {
                val code = character.code
                when {
                    code < 0x20 || code == 0x7F || code in 0x80..0x9F -> Unit
                    // OSC parameters are semicolon-separated.
                    character == ';' -> append("%3B")
                    character == ' ' -> append("%20")
                    else -> append(character)
                }
            }
        }
    }

    /** Removes the escape sequences from rendered text, for example to measure its width. */
    @JvmStatic
    public fun strip(value: String): String {
        return if (ESC in value) ANSI_PATTERN.replace(value, "") else value
    }

    @JvmStatic
    public fun sgr(vararg parameters: Int): String {
        return parameters.joinToString(separator = ";", prefix = "\u001B[", postfix = "m")
    }

    private fun isControl(character: Char): Boolean {
        if (character == '\n' || character == '\t') {
            return false
        }

        val code = character.code
        return code < 0x20 || code == 0x7F || code in 0x80..0x9F
    }
}
