package dev.deftu.textile.ansi

import kotlin.jvm.JvmStatic

/** How much colour the terminal can show. */
public enum class ColorLevel {
    /** No escape codes at all. */
    NONE,

    COLOR_16,

    COLOR_256,

    TRUECOLOR;

    public companion object {
        /**
         * Picks a level from the environment variables with the same names, which the caller reads:
         * there is no multiplatform way to do it here. Follows the [NO_COLOR](https://no-color.org)
         * convention.
         */
        @JvmStatic
        public fun fromEnvironment(
            noColor: String? = null,
            forceColor: String? = null,
            term: String? = null,
            colorTerm: String? = null
        ): ColorLevel {
            if (!noColor.isNullOrEmpty()) {
                return NONE
            }

            when (forceColor) {
                "0", "false" -> return NONE
                "1", "true" -> return COLOR_16
                "2" -> return COLOR_256
                "3" -> return TRUECOLOR
            }

            if (term == "dumb") {
                return NONE
            }

            val colorTermValue = colorTerm?.lowercase()
            if (colorTermValue == "truecolor" || colorTermValue == "24bit") {
                return TRUECOLOR
            }

            val termValue = term?.lowercase() ?: return if (forceColor != null) COLOR_16 else NONE
            return when {
                "256" in termValue -> COLOR_256
                "color" in termValue || "ansi" in termValue || "xterm" in termValue || "screen" in termValue -> COLOR_16
                else -> NONE
            }
        }
    }
}
