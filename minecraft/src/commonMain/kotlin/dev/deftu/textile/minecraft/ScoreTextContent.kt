package dev.deftu.textile.minecraft

import dev.deftu.textile.StringVisitor
import dev.deftu.textile.TextContent
import dev.deftu.textile.TextStyle
import kotlin.jvm.JvmField
import kotlin.jvm.JvmOverloads

/** Shows a scoreboard value. Only the server can resolve it, so a client shows nothing. */
public class ScoreTextContent @JvmOverloads public constructor(
    /** A player name, a selector such as `@s`, or `*`. */
    public val holder: String,
    public val objective: String,
    /** The result, once a server has resolved it. Only 1.8.9 sends one to the client. */
    public val value: String? = null
) : TextContent {
    public companion object {
        @JvmField
        public val TYPE: TextContent.ContentType<ScoreTextContent> = TextContent.ContentType("score")
    }

    override val type: TextContent.ContentType<out TextContent>
        get() = TYPE

    public val resolved: String
        get() = value ?: MinecraftPlatform.current.scoreValue(holder, objective)

    override fun visit(visitor: StringVisitor.Plain) {
        resolved.takeIf { content -> content.isNotEmpty() }?.let(visitor::visit)
    }

    override fun visit(visitor: StringVisitor.Styled, style: TextStyle) {
        resolved.takeIf { content -> content.isNotEmpty() }?.let { content -> visitor.visit(content, style) }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }

        return other is ScoreTextContent &&
            holder == other.holder &&
            objective == other.objective &&
            value == other.value
    }

    override fun hashCode(): Int {
        var result = holder.hashCode()
        result = 31 * result + objective.hashCode()
        result = 31 * result + (value?.hashCode() ?: 0)
        return result
    }

    override fun toString(): String {
        return if (value == null) "Score($holder, $objective)" else "Score($holder, $objective, value=$value)"
    }
}
