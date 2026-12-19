package dev.deftu.textile.discord

import kotlin.jvm.JvmOverloads
import kotlin.jvm.JvmStatic

/** The language is validated because it ends up in the fence, which a newline or backtick would close. */
public data class CodeBlock @JvmOverloads public constructor(
    public val language: String? = null
) {
    public companion object {
        private val VALID_LANGUAGE = Regex("[A-Za-z0-9+#._-]{1,32}")

        /** For a [language] you did not write yourself. An invalid one gives an untagged block. */
        @JvmStatic
        public fun orPlain(language: String?): CodeBlock {
            return if (language != null && VALID_LANGUAGE.matches(language)) CodeBlock(language) else CodeBlock()
        }
    }

    init {
        require(language == null || VALID_LANGUAGE.matches(language)) {
            "Invalid code block language '$language' - expected 1-32 characters matching ${VALID_LANGUAGE.pattern}"
        }
    }

    public val openingTag: String
        get() = if (language != null) "```$language\n" else "```\n"

    public val closingTag: String
        get() = "\n```"
}
