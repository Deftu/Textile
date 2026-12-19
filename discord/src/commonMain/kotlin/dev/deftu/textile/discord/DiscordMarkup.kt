package dev.deftu.textile.discord

import dev.deftu.textile.StringVisitor
import dev.deftu.textile.TextContent
import dev.deftu.textile.TextStyle
import kotlin.jvm.JvmField
import kotlin.jvm.JvmOverloads
import kotlin.jvm.JvmStatic

/**
 * Markup that is written out without escaping, and never split between two messages.
 *
 * The functions below check their input. Never pass text from a user to the constructor.
 */
public data class DiscordMarkup(public val markup: String) : TextContent {
    public companion object {
        @JvmField
        public val TYPE: TextContent.ContentType<DiscordMarkup> = TextContent.ContentType("discord_markup")

        private val EMOJI_NAME = Regex("[A-Za-z0-9_]{2,32}")
        private const val MAX_COMMAND_LENGTH = 98

        @JvmStatic
        public fun user(id: Long): DiscordMarkup {
            return user(id.toString())
        }

        @JvmStatic
        public fun user(id: String): DiscordMarkup {
            return DiscordMarkup("<@${requireId(id)}>")
        }

        @JvmStatic
        public fun role(id: Long): DiscordMarkup {
            return role(id.toString())
        }

        @JvmStatic
        public fun role(id: String): DiscordMarkup {
            return DiscordMarkup("<@&${requireId(id)}>")
        }

        @JvmStatic
        public fun channel(id: Long): DiscordMarkup {
            return channel(id.toString())
        }

        @JvmStatic
        public fun channel(id: String): DiscordMarkup {
            return DiscordMarkup("<#${requireId(id)}>")
        }

        /** [name] includes the subcommand, for example `tag create`. */
        @JvmStatic
        public fun slashCommand(name: String, id: Long): DiscordMarkup {
            return slashCommand(name, id.toString())
        }

        @JvmStatic
        public fun slashCommand(name: String, id: String): DiscordMarkup {
            require(name.length in 1..MAX_COMMAND_LENGTH && name.all(::isCommandCharacter)) {
                "Invalid slash command name '$name'"
            }

            return DiscordMarkup("</$name:${requireId(id)}>")
        }

        @JvmStatic
        @JvmOverloads
        public fun emoji(name: String, id: Long, animated: Boolean = false): DiscordMarkup {
            return emoji(name, id.toString(), animated)
        }

        @JvmStatic
        @JvmOverloads
        public fun emoji(name: String, id: String, animated: Boolean = false): DiscordMarkup {
            require(EMOJI_NAME.matches(name)) { "Invalid emoji name '$name'" }
            return DiscordMarkup("<${if (animated) "a" else ""}:$name:${requireId(id)}>")
        }

        @JvmStatic
        @JvmOverloads
        public fun timestamp(
            epochSeconds: Long,
            format: TimestampFormat = TimestampFormat.SHORT_DATE_TIME
        ): DiscordMarkup {
            return DiscordMarkup("<t:$epochSeconds:${format.code}>")
        }

        private fun requireId(id: String): String {
            require(id.length in 1..20 && id.all { character -> character in '0'..'9' }) { "Invalid Discord id '$id'" }
            return id
        }

        private fun isCommandCharacter(character: Char): Boolean {
            return character.isLetterOrDigit() || character in "_-' "
        }
    }

    override val type: TextContent.ContentType<out TextContent>
        get() = TYPE

    override val isAtomic: Boolean
        get() = true

    override fun visit(visitor: StringVisitor.Plain) {
        visitor.visit(markup)
    }

    override fun visit(visitor: StringVisitor.Styled, style: TextStyle) {
        visitor.visit(markup, style.with(TextStyle.Property(DiscordTextStyleProperties.MARKUP_KEY, true)))
    }

    override fun toString(): String {
        return "DiscordMarkup($markup)"
    }
}
